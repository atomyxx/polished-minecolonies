package dev.afana.minecoloniesbeauty.mixin;

import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.crusher.CrusherWindow;
import dev.afana.minecoloniesbeauty.crusher.CrusherNetwork;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SettingsModuleView.class, remap = false)
public abstract class CrusherWindowMixin {
    @Inject(method = "getWindow", at = @At("HEAD"), cancellable = true)
    private void beauty$window(CallbackInfoReturnable<BOWindow> callback) {
        var module = (SettingsModuleView) (Object) this;
        var connection = Minecraft.getInstance().getConnection();
        if (ClientConfig.CRUSHER_MENU.get() && module.getSetting(BuildingCrusher.MODE) != null
            && connection != null && CrusherNetwork.CHANNEL.isRemotePresent(connection.getConnection()))
            callback.setReturnValue(new CrusherWindow(module));
    }
}
