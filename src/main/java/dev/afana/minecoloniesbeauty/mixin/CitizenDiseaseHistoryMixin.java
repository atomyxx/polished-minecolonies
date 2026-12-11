package dev.afana.minecoloniesbeauty.mixin;
import com.minecolonies.core.entity.citizen.citizenhandlers.CitizenDiseaseHandler;
import com.minecolonies.api.colony.ICitizenData;
import dev.afana.minecoloniesbeauty.history.HistoryStore;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=CitizenDiseaseHandler.class,remap=false)
public abstract class CitizenDiseaseHistoryMixin {
    @Shadow @Final private ICitizenData citizenData;
    @Inject(method={"cure","onCollission"},at=@At("TAIL"))
    private void beauty$changed(CallbackInfo ci){HistoryStore.observe(citizenData);}
    @Inject(method="setDisease",at=@At("RETURN"))
    private void beauty$infected(CallbackInfoReturnable<Boolean> cir){if(cir.getReturnValue())HistoryStore.observe(citizenData);}
}
