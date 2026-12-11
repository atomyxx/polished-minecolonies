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
import com.minecolonies.api.util.InventoryUtils;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import java.util.function.Predicate;

@Mixin(value = EntityAIWorkComposter.class, remap = false)
public abstract class ComposterAiMixin extends AbstractEntityAIInteract<JobComposter, BuildingComposter> {
    protected ComposterAiMixin(JobComposter job) { super(job); }
    @Unique private Predicate<ItemStack> beauty$allowed(Predicate<ItemStack> original) {
        var cache = new java.util.HashMap<com.minecolonies.api.crafting.ItemStorage, Boolean>();
        return stack -> original.test(stack) && cache.computeIfAbsent(new com.minecolonies.api.crafting.ItemStorage(stack),
            key -> ComposterRequests.mayConsume(building, stack));
    }
    @Redirect(method = "getMaterials", at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;hasItemInProvider(Lnet/minecraftforge/common/capabilities/ICapabilityProvider;Ljava/util/function/Predicate;)Z"))
    private boolean beauty$hasAllowed(ICapabilityProvider provider, Predicate<ItemStack> predicate) {
        return InventoryUtils.hasItemInProvider(provider, beauty$allowed(predicate));
    }
    @Redirect(method = "getMaterials", at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;findFirstSlotInProviderNotEmptyWith(Lnet/minecraftforge/common/capabilities/ICapabilityProvider;Ljava/util/function/Predicate;)I"))
    private int beauty$buildingSlot(ICapabilityProvider provider, Predicate<ItemStack> predicate) {
        return InventoryUtils.findFirstSlotInProviderNotEmptyWith(provider, beauty$allowed(predicate));
    }
    @Redirect(method = {"getMaterials", "fillBarrels"}, at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;findFirstSlotInItemHandlerWith(Lnet/minecraftforge/items/IItemHandler;Ljava/util/function/Predicate;)I"), require = 2)
    private int beauty$workerSlot(IItemHandler inventory, Predicate<ItemStack> predicate) {
        return InventoryUtils.findFirstSlotInItemHandlerWith(inventory, beauty$allowed(predicate));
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
