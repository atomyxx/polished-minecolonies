package dev.afana.minecoloniesbeauty.mixin;

import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import dev.afana.minecoloniesbeauty.ClientConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hide only the crusher's crafting page; keep its recipes/modules available for colony orders. */
@Mixin(value = CraftingModuleView.class, remap = false)
public abstract class CrusherCraftingTabMixin {
    @Inject(method = "isPageVisible", at = @At("RETURN"), cancellable = true)
    private void beauty$hide(CallbackInfoReturnable<Boolean> callback) {
        if (!ClientConfig.CRUSHER_MENU.get()) return;
        var building = ((CraftingModuleView) (Object) this).getBuildingView();
        if (building == null) return;
        var settings = building.getModuleViewByType(SettingsModuleView.class);
        if (settings != null && settings.getSetting(BuildingCrusher.MODE) != null) callback.setReturnValue(false);
    }
}
