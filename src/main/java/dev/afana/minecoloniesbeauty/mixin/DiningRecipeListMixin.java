package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.core.client.gui.modules.building.WindowListRecipes;
import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.dining.DiningMenuPicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WindowListRecipes.class, remap = false)
public abstract class DiningRecipeListMixin {
    @Unique private CraftingModuleView beauty$module;
    @Inject(method = "<init>", at = @At("TAIL"))
    private void beauty$remember(CraftingModuleView module, CallbackInfo ci) { beauty$module = module; }
    @Inject(method = "onOpened", at = @At("TAIL"))
    private void beauty$menuButtons(CallbackInfo ci) {
        if (!ClientConfig.DINING_MENU.get() && !ClientConfig.RECIPE_REORDER.get()) return;
        var window = (WindowListRecipes)(Object)this;
        DiningMenuPicker.install(window, beauty$module);
    }
}

