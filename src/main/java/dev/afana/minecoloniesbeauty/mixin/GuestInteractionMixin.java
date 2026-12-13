package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.controls.Button;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.IVisitorViewData;
import com.minecolonies.api.colony.interactionhandling.IInteractionResponseHandler;
import com.minecolonies.core.client.gui.WindowInteraction;
import com.minecolonies.core.client.gui.citizen.MainWindowCitizen;
import com.minecolonies.core.colony.interactionhandling.RecruitmentInteraction;
import dev.afana.minecoloniesbeauty.ClientConfig;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;
@Mixin(value = WindowInteraction.class, remap = false)
public abstract class GuestInteractionMixin {
    @Shadow @Final private ICitizenDataView citizen;
    @Shadow @Final private List<IInteractionResponseHandler> interactions;
    @Shadow private int currentInteraction;
    @ModifyArg(method = "setupInteraction", index = 0, at = @At(value = "INVOKE",
        target = "Lcom/ldtteam/blockui/controls/ButtonImage;setTextAlignment(Lcom/ldtteam/blockui/Alignment;)V"))
    private com.ldtteam.blockui.Alignment beauty$centerGuestResponse(com.ldtteam.blockui.Alignment original) {
        if (ClientConfig.TAVERN_GUESTS.get() && citizen instanceof IVisitorViewData
            && currentInteraction >= 0 && currentInteraction < interactions.size()
            && interactions.get(currentInteraction) instanceof RecruitmentInteraction)
            return com.ldtteam.blockui.Alignment.MIDDLE;
        return original;
    }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void beauty$noImplicitStats(ICitizenDataView citizen, CallbackInfo ci) {
        if (ClientConfig.TAVERN_GUESTS.get() && citizen instanceof IVisitorViewData)
            ((GuestWindowParentAccessor)this).beauty$parent(null);
    }
    @Inject(method = "onButtonClicked", at = @At("HEAD"), cancellable = true)
    private void beauty$explicitStats(Button button, CallbackInfo ci) {
        if (!ClientConfig.TAVERN_GUESTS.get() || !(citizen instanceof IVisitorViewData)
            || !button.getID().equals("response_1") || currentInteraction >= interactions.size()
            || !(interactions.get(currentInteraction) instanceof RecruitmentInteraction)) return;
        var previous = ((GuestWindowParentAccessor)this).beauty$parent();
        var stats = new MainWindowCitizen(citizen);
        ((GuestWindowParentAccessor)stats).beauty$parent(previous);
        stats.open(); ci.cancel();
    }
}
