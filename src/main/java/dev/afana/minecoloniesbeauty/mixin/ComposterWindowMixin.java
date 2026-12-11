package dev.afana.minecoloniesbeauty.mixin;

import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.colony.buildings.moduleviews.ItemListModuleView;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.composter.ComposterWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemListModuleView.class, remap = false)
public abstract class ComposterWindowMixin {
    @Inject(method = "getWindow", at = @At("HEAD"), cancellable = true)
    private void beauty$window(CallbackInfoReturnable<BOWindow> callback) {
        var module = (ItemListModuleView) (Object) this;
        if (ClientConfig.COMPOSTER_MENU.get() && module.getId().equals("compostables"))
            callback.setReturnValue(new ComposterWindow(module));
    }
}
