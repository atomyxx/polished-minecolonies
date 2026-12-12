package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.colony.requestsystem.factory.IFactoryController;
import com.minecolonies.api.colony.requestsystem.requestable.StackList;
import com.minecolonies.api.colony.requestsystem.requestable.IDeliverable;
import dev.afana.minecoloniesbeauty.composter.SafeStockRequest;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Disk format stays usable by unmodified MineColonies; no custom request type is registered. */
@Mixin(value = StackList.class, remap = false)
public abstract class SafeStockRequestMixin implements SafeStockRequest {
    @Shadow private int leftOver;
    @Unique private int beauty$fallback = -1;
    @Override public void beautyFallback(int value) { beauty$fallback = value; }
    @Override public int beautyFallback() { return beauty$fallback; }
    @Inject(method = "getLeftOver", at = @At("RETURN"), cancellable = true)
    private void beauty$effectiveReserve(CallbackInfoReturnable<Integer> callback) {
        // Keep the stored override intact for re-enable/save. Warehouse resolution (including
        // child requests) must consult the live server switch, not only its value at load time.
        if (beauty$fallback >= 0 && !dev.afana.minecoloniesbeauty.ServerConfig.COMPOSTER_STOCK.get())
            callback.setReturnValue(beauty$fallback);
    }
    @Inject(method = "serialize(Lnet/minecraft/core/HolderLookup$Provider;Lcom/minecolonies/api/colony/requestsystem/factory/IFactoryController;Lcom/minecolonies/api/colony/requestsystem/requestable/StackList;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"))
    private static void beauty$save(net.minecraft.core.HolderLookup.Provider registries, IFactoryController factory, StackList request, CallbackInfoReturnable<CompoundTag> callback) {
        int fallback = ((SafeStockRequest) request).beautyFallback();
        if (fallback < 0) return;
        int storedOverride = ((SafeStockRequestMixin) (Object) request).leftOver;
        dev.afana.minecoloniesbeauty.composter.StockSaveFormat.write(callback.getReturnValue(), fallback, storedOverride);
    }
    @Inject(method = "deserialize(Lnet/minecraft/core/HolderLookup$Provider;Lcom/minecolonies/api/colony/requestsystem/factory/IFactoryController;Lnet/minecraft/nbt/CompoundTag;)Lcom/minecolonies/api/colony/requestsystem/requestable/StackList;", at = @At("RETURN"))
    private static void beauty$load(net.minecraft.core.HolderLookup.Provider registries, IFactoryController factory, CompoundTag tag, CallbackInfoReturnable<StackList> callback) {
        int override = dev.afana.minecoloniesbeauty.composter.StockSaveFormat.readOverride(tag);
        if (override < 0) return;
        var request = (SafeStockRequestMixin) (Object) callback.getReturnValue();
        request.beauty$fallback = request.leftOver;
        request.leftOver = override;
    }
    @Inject(method = "copyWithCount", at = @At("RETURN"))
    private void beauty$copy(int count, CallbackInfoReturnable<IDeliverable> callback) {
        if (callback.getReturnValue() instanceof SafeStockRequest copy) copy.beautyFallback(beauty$fallback);
    }
}
