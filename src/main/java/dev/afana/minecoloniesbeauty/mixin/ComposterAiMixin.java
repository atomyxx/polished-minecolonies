package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.requestsystem.requestable.IRequestable;
import com.minecolonies.api.colony.requestsystem.token.IToken;
import com.minecolonies.core.entity.ai.workers.production.agriculture.EntityAIWorkComposter;
import dev.afana.minecoloniesbeauty.composter.ComposterRequests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import com.minecolonies.core.colony.jobs.JobComposter;
import com.minecolonies.core.entity.ai.workers.AbstractEntityAIInteract;
import com.minecolonies.api.entity.ai.statemachine.states.*;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;

@Mixin(value = EntityAIWorkComposter.class, remap = false)
public abstract class ComposterAiMixin extends AbstractEntityAIInteract<JobComposter, BuildingComposter> {
    protected ComposterAiMixin(JobComposter job) { super(job); }
    @Unique private Predicate<ItemStack> beauty$allowed(Predicate<ItemStack> original) {
        var cache = new java.util.HashMap<com.minecolonies.api.crafting.ItemStorage, Boolean>();
        return stack -> original.test(stack) && cache.computeIfAbsent(new com.minecolonies.api.crafting.ItemStorage(stack),
            key -> ComposterRequests.mayConsume(building, stack));
    }
    @Group(name = "pmcHas", min = 1, max = 1)
    @ModifyArg(method = "getMaterials", require = 0, expect = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;hasItemInProvider(Lnet/minecraftforge/common/capabilities/ICapabilityProvider;Ljava/util/function/Predicate;)Z"))
    private Predicate<ItemStack> beauty$hasAllowedLegacy(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Group(name = "pmcHas", min = 1, max = 1)
    @ModifyArg(method = "getMaterials", require = 0, expect = 0, index = 0,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/core/colony/buildings/workerbuildings/BuildingComposter;hasItem(Ljava/util/function/Predicate;)Z"))
    private Predicate<ItemStack> beauty$hasAllowed(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Group(name = "pmcExtract", min = 1, max = 1)
    @ModifyArg(method = "getMaterials", require = 0, expect = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;findFirstSlotInProviderNotEmptyWith(Lnet/minecraftforge/common/capabilities/ICapabilityProvider;Ljava/util/function/Predicate;)I"))
    private Predicate<ItemStack> beauty$buildingSlotLegacy(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Group(name = "pmcExtract", min = 1, max = 1)
    @ModifyArg(method = "getMaterials", require = 0, expect = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/core/colony/buildings/workerbuildings/BuildingComposter;extractInto(Lnet/minecraftforge/items/IItemHandler;Ljava/util/function/Predicate;I)I"))
    private Predicate<ItemStack> beauty$buildingSlot(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Group(name = "pmcSlot", min = 2, max = 2)
    @ModifyArg(method = {"getMaterials", "fillBarrels"}, require = 0, expect = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;findFirstSlotInItemHandlerWith(Lnet/minecraftforge/items/IItemHandler;Ljava/util/function/Predicate;)I"))
    private Predicate<ItemStack> beauty$workerSlotLegacy(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Group(name = "pmcSlot", min = 2, max = 2)
    @ModifyArg(method = {"getMaterials", "fillBarrels"}, require = 0, expect = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;getMatchingSlot(Lnet/minecraftforge/items/IItemHandler;Ljava/util/function/Predicate;)I"))
    private Predicate<ItemStack> beauty$workerSlot(Predicate<ItemStack> predicate) {
        return beauty$allowed(predicate);
    }
    @Inject(method = "fillBarrels", at = @At("HEAD"))
    private void beauty$clearBlockedHand(CallbackInfoReturnable<IAIState> callback) {
        if (!ComposterRequests.mayConsume(building, worker.getItemInHand(InteractionHand.MAIN_HAND)))
            worker.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }
    @Inject(method = "fillBarrels", at = @At(value = "INVOKE", target = "Lcom/minecolonies/core/tileentities/TileEntityBarrel;addItem(Lnet/minecraft/world/item/ItemStack;)Z"), cancellable = true)
    private void beauty$checkBeforeConsumption(CallbackInfoReturnable<IAIState> callback) {
        if (!ComposterRequests.mayConsume(building, worker.getItemInHand(InteractionHand.MAIN_HAND))) {
            worker.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            setDelay(40);
            callback.setReturnValue(AIWorkerState.GET_MATERIALS);
        }
    }
    @Redirect(method = "getMaterials", at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/colony/ICitizenData;createRequestAsync(Lcom/minecolonies/api/colony/requestsystem/requestable/IRequestable;)Lcom/minecolonies/api/colony/requestsystem/token/IToken;"))
    private IToken<?> beauty$request(ICitizenData citizen, IRequestable request) {
        return ComposterRequests.request(citizen, request);
    }
}
