package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.client.gui.townhall.WindowCitizenPage;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingTownHall;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.townhall.TownHallOptimizeWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WindowCitizenPage.class, remap = false)
public abstract class TownHallCitizensMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void beauty$optimizerPage(BuildingTownHall.View hall, CallbackInfo ci) {
        if (ClientConfig.TOWNHALL_OPTIMIZER.get()) TownHallOptimizeWindow.arrow((WindowCitizenPage)(Object)this, true,
            () -> new TownHallOptimizeWindow(hall).open());
    }
}
