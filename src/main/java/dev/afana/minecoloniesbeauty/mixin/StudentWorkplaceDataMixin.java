package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.CitizenData;
import dev.afana.minecoloniesbeauty.students.PreviousWorkplace;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=CitizenData.class,remap=false)
public abstract class StudentWorkplaceDataMixin implements PreviousWorkplace.Access {
    @Unique private PreviousWorkplace beauty$previousWorkplace;
    public PreviousWorkplace beauty$previousWorkplace() { return beauty$previousWorkplace; }
    public void beauty$previousWorkplace(PreviousWorkplace value) {
        beauty$previousWorkplace=value; ((CitizenData)(Object)this).markDirty(0);
    }
    @Inject(method="serializeNBT(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;",at=@At("RETURN"))
    private void beauty$save(CallbackInfoReturnable<CompoundTag> ci) {
        if(beauty$previousWorkplace!=null)ci.getReturnValue().put("polishedminecolonies_previous_workplace",beauty$previousWorkplace.save());
    }
    @Inject(method="deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V",at=@At("RETURN"))
    private void beauty$load(net.minecraft.core.HolderLookup.Provider registries, CompoundTag tag,CallbackInfo ci) {
        beauty$previousWorkplace=PreviousWorkplace.load(tag.getCompound("polishedminecolonies_previous_workplace"));
    }
}
