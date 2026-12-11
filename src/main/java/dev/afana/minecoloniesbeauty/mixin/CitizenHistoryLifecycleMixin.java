package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.core.colony.managers.CitizenManager;
import dev.afana.minecoloniesbeauty.history.HistoryStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CitizenManager.class, remap = false)
public abstract class CitizenHistoryLifecycleMixin {
    @Inject(method = "createAndRegisterCivilianData()Lcom/minecolonies/api/colony/ICitizenData;", at = @At("RETURN"))
    private void beauty$newCitizen(CallbackInfoReturnable<ICitizenData> ci) {
        HistoryStore.created(ci.getReturnValue());
    }
}
