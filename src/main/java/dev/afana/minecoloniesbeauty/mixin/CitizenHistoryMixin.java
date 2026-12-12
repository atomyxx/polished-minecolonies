package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.colony.CitizenData;
import dev.afana.minecoloniesbeauty.history.HistoryStore;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=CitizenData.class,remap=false)
public abstract class CitizenHistoryMixin {
    @Unique private boolean beauty$historyReady;
    @Inject(method="deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V",at=@At("HEAD"))
    private void beauty$loading(CallbackInfo ci) { beauty$historyReady=false; }
    @Inject(method="update",at=@At("TAIL"))
    private void beauty$observe(int tickRate, CallbackInfo ci) {
        beauty$historyReady=true; HistoryStore.observe((CitizenData)(Object)this);
    }
    @Inject(method={"setHomeBuilding","setJob(Lcom/minecolonies/api/colony/jobs/IJob;Z)V"},at=@At("TAIL"))
    private void beauty$changed(CallbackInfo ci) {
        if(beauty$historyReady) HistoryStore.observe((CitizenData)(Object)this);
    }
}
