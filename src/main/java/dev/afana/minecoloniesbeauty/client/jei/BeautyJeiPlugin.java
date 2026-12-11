package dev.afana.minecoloniesbeauty.client.jei;

import com.minecolonies.core.client.gui.containers.WindowCrafting;
import com.minecolonies.core.client.gui.containers.WindowFurnaceCrafting;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

/** Only JEI loads this class; blocks 1 and 2 also work when JEI is absent. */
@JeiPlugin
public final class BeautyJeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;
    private static Boolean mapVisible;
    private static boolean listenerRegistered;
    @Override public ResourceLocation getPluginUid() {
        return new ResourceLocation(BeautyAddon.MOD_ID, "recipe_teaching");
    }
    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // JEI 15.56 stores a LIST of handlers per screen. Original ingredient targets remain intact.
        registration.addGhostIngredientHandler(WindowCrafting.class,
            new OutputGhostHandler<WindowCrafting>(0, RecipeTypes.CRAFTING));
        registration.addGhostIngredientHandler(WindowFurnaceCrafting.class,
            new OutputGhostHandler<WindowFurnaceCrafting>(1, RecipeTypes.SMELTING));
    }
    @Override public void onRuntimeAvailable(IJeiRuntime available) {
        runtime = available;
        mapVisible = null;
        if (!listenerRegistered) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(BeautyJeiPlugin::tick);
            listenerRegistered = true;
        }
        updateMapVisibility();
    }
    @Override public void onRuntimeUnavailable() { runtime = null; mapVisible = null; }
    private static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) updateMapVisibility();
    }
    private static void updateMapVisibility() {
        if (runtime == null) return;
        boolean enabled = dev.afana.minecoloniesbeauty.map.ColonyMapItems.enabled();
        if (mapVisible != null && mapVisible == enabled) return;
        var maps = java.util.List.of(new net.minecraft.world.item.ItemStack(
            dev.afana.minecoloniesbeauty.map.ColonyMapItems.MAP.get()));
        var recipes = runtime.getRecipeManager().createRecipeLookup(RecipeTypes.CRAFTING).includeHidden()
            .get().filter(recipe -> recipe instanceof dev.afana.minecoloniesbeauty.map.MapUpgradeRecipe).toList();
        if (enabled) {
            if (Boolean.FALSE.equals(mapVisible)) {
                runtime.getIngredientManager().addIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, maps);
                runtime.getRecipeManager().unhideRecipes(RecipeTypes.CRAFTING, recipes);
            }
        } else {
            runtime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, recipes);
            runtime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, maps);
        }
        mapVisible = enabled;
    }
    static IJeiRuntime runtime() { return runtime; }
}
