package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.crafting.IRecipeStorage;
import com.minecolonies.api.entity.ai.statemachine.states.*;
import com.minecolonies.api.entity.citizen.VisibleCitizenStatus;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.Network;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import com.minecolonies.core.colony.jobs.JobCrusher;
import com.minecolonies.core.entity.ai.workers.crafting.AbstractEntityAICrafting;
import com.minecolonies.core.entity.ai.workers.crafting.EntityAIWorkCrusher;
import com.minecolonies.core.network.messages.client.LocalizedParticleEffectMessage;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.crusher.*;
import net.minecraft.world.InteractionHand;
import com.minecolonies.api.util.Tuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
import java.util.Map;

@Mixin(value = EntityAIWorkCrusher.class, remap = false)
public abstract class CrusherAiMixin extends AbstractEntityAICrafting<JobCrusher, BuildingCrusher> {
    @Unique private int beauty$cursor;
    @Unique private int beauty$progress;
    protected CrusherAiMixin(JobCrusher job) { super(job); }
    @Unique private boolean beauty$active() { return building != null && ServerConfig.CRUSHER_PROCESSING.get(); }
    @Unique private boolean beauty$ordered() { return !job.getTaskQueue().isEmpty() && job.getCurrentTask() != null; }
    @Unique private List<IRecipeStorage> beauty$recipes() {
        var policy = CrusherRecipes.policy(building);
        return CrusherRecipes.available(building).stream().filter(recipe -> policy.rule(CrusherRecipes.key(recipe)).enabled()).toList();
    }
    @Inject(method = "hasWorkToDo", at = @At("HEAD"), cancellable = true)
    private void beauty$work(CallbackInfoReturnable<Boolean> callback) {
        if (beauty$active()) callback.setReturnValue(beauty$ordered() || !beauty$recipes().isEmpty());
    }
    @Inject(method = "decide", at = @At("HEAD"), cancellable = true)
    private void beauty$decide(CallbackInfoReturnable<IAIState> callback) {
        if (building != null && (!beauty$active() || beauty$ordered())) {
            CrusherRequests.cancel(building);
            beauty$progress = 0;
        }
        if (beauty$active() && !beauty$ordered())
            callback.setReturnValue(beauty$recipes().isEmpty() ? AIWorkerState.IDLE : AIWorkerState.CRUSH);
    }
    @Inject(method = "crush", at = @At("HEAD"), cancellable = true)
    private void beauty$crush(CallbackInfoReturnable<IAIState> callback) {
        if (!beauty$active() || getState() == AIWorkerState.CRAFT) return; // Colony orders use the original body unchanged.
        if (beauty$ordered()) { beauty$progress = 0; callback.setReturnValue(AIWorkerState.START_WORKING); return; }
        callback.setReturnValue(beauty$automatic());
    }
    @Unique private IAIState beauty$automatic() {
        if (!walkToBuilding()) return AIWorkerState.CRUSH;
        var recipes = beauty$recipes();
        var outputs = CrusherPickup.terminalOutputs(recipes);
        CrusherPickup.request(building,outputs);
        if (CrusherPickup.needsDump(worker.getItemHandlerCitizen(),outputs)) return AIWorkerState.INVENTORY_FULL;
        if (inventoryNeedsDump()) return AIWorkerState.INVENTORY_FULL;
        if (recipes.isEmpty()) return AIWorkerState.START_WORKING;
        var policy = CrusherRecipes.policy(building);
        IRecipeStorage candidate = null;
        int chosen = 0;
        boolean heldBelowReserve = false;
        // Round-robin prevents a permanently abundant input from starving other enabled recipes.
        for (int pass = 0; pass < 2 && candidate == null; pass++) {
            for (int i = 0; i < recipes.size(); i++) {
                int index = Math.floorMod(beauty$cursor + i, recipes.size());
                var recipe = recipes.get(index); var input = recipe.getCleanedInput().get(0);
                int held = InventoryUtils.getItemCountInItemHandler(worker.getItemHandlerCitizen(),
                    stack -> input.equals(new com.minecolonies.api.crafting.ItemStorage(stack)));
                boolean local = held + InventoryUtils.hasBuildingEnoughElseCount(building, input, input.getAmount()) >= input.getAmount();
                int reserve = policy.reserve(CrusherRecipes.key(recipe));
                boolean permitted;
                if (pass == 0) {
                    boolean reserveMet = local && CrusherRequests.reserveSatisfied(building, input, reserve);
                    if (held > 0 && local && !reserveMet) heldBelowReserve = true;
                    permitted = local && reserveMet;
                } else {
                    permitted = CrusherRequests.surplus(building, input, reserve) >= input.getAmount();
                }
                if (permitted) {
                    candidate = recipe; chosen = index; break;
                }
            }
        }
        if (candidate == null) {
            beauty$progress = 0;
            // Put intermediate products back into the building for normal courier pickup,
            // rather than keeping them in the worker until they can be crushed again.
            return heldBelowReserve ? AIWorkerState.INVENTORY_FULL : AIWorkerState.START_WORKING;
        }
        var input = candidate.getCleanedInput().get(0);
        if (!candidate.canFullFillRecipe(1, Map.of(), worker.getItemHandlerCitizen())) {
            int local = InventoryUtils.getItemCountInItemHandler(worker.getItemHandlerCitizen(), stack -> input.equals(new com.minecolonies.api.crafting.ItemStorage(stack)));
            if (InventoryUtils.hasBuildingEnoughElseCount(building, input, input.getAmount()) >= input.getAmount() - local) {
                needsCurrently = new Tuple<>(stack -> input.equals(new com.minecolonies.api.crafting.ItemStorage(stack)), input.getAmount());
                return AIWorkerState.GATHERING_REQUIRED_MATERIALS;
            }
            CrusherRequests.request(building, worker.getCitizenData(), input, policy.reserve(CrusherRecipes.key(candidate)));
            return AIWorkerState.START_WORKING;
        }
        worker.getCitizenData().setVisibleStatus(VisibleCitizenStatus.WORKING);
        // Recheck at consumption as well, including items delivered before a reserve was raised.
        if (!CrusherRequests.reserveSatisfied(building, input, policy.reserve(CrusherRecipes.key(candidate)))) {
            beauty$progress = 0;
            return AIWorkerState.INVENTORY_FULL;
        }
        beauty$progress += 40;
        Network.getNetwork().sendToTrackingEntity(new LocalizedParticleEffectMessage(input.getItemStack().copy(), building.getID()), worker);
        if (beauty$progress > 50 - Math.min(getSecondarySkillLevel() / 2 + 1, 50)) {
            beauty$progress = 0;
            if (candidate.fullfillRecipe(getLootContext(), List.of(worker.getItemHandlerCitizen()))) {
                worker.swing(InteractionHand.MAIN_HAND); job.playSound(building.getID(), (com.minecolonies.core.entity.citizen.EntityCitizen) worker);
                worker.decreaseSaturationForContinuousAction(); worker.getCitizenExperienceHandler().addExperience(0.1);
                recordCraftingBuildingStats(null, candidate);
                beauty$cursor = chosen + 1;
                // Standard dumping handles produced items; order task counters remain untouched.
                return AIWorkerState.START_WORKING;
            }
            return AIWorkerState.INVENTORY_FULL;
        }
        return AIWorkerState.CRUSH;
    }
}
