package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import dev.afana.minecoloniesbeauty.crusher.*;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BuildingCrusher.class, remap = false)
public abstract class CrusherBuildingMixin implements CrusherAccess {
    @Unique private final CrusherPolicy beauty$crusher = new CrusherPolicy();
    @Override public CrusherPolicy beautyCrusher() { return beauty$crusher; }
    @Inject(method = "serializeNBT(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"))
    private void beauty$save(CallbackInfoReturnable<CompoundTag> callback) {
        callback.getReturnValue().put("minecoloniesbeauty_crusher", beauty$crusher.save());
    }
    @Inject(method = "deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void beauty$load(net.minecraft.core.HolderLookup.Provider registries, CompoundTag tag, CallbackInfo callback) { beauty$crusher.load(tag.getCompound("minecoloniesbeauty_crusher")); }
}
