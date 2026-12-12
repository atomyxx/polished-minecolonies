package dev.afana.minecoloniesbeauty.client.jei;

import com.mojang.logging.LogUtils;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.recipes.TeachingDecision;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

final class RecipeDropTransfer {
    static <R> void apply(AbstractContainerScreen<?> screen, ItemStack output, RecipeType<R> type, boolean forceChoice) {
        var mc = Minecraft.getInstance();
        var runtime = BeautyJeiPlugin.runtime();
        if (!ClientConfig.RECIPE_TEACHING.get() || runtime == null || mc.screen != screen || mc.player == null
                || mc.level == null || mc.player.containerMenu != screen.getMenu()) return;
        try {
            var manager = runtime.getRecipeManager();
            var category = manager.getRecipeCategory(type);
            var focusFactory = runtime.getJeiHelpers().getFocusFactory();
            List<IFocus<?>> focuses = List.of(focusFactory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, output));
            var focusGroup = focusFactory.createFocusGroup(focuses);
            // Retain NBT: a similarly named or differently configured output is not the requested item.
            var recipes = manager.createRecipeLookup(type).limitFocus(focuses).get()
                .filter(recipe -> !(recipe instanceof Recipe<?> vanilla)
                    || ItemStack.isSameItemSameComponents(vanilla.getResultItem(mc.level.registryAccess()), output))
                .toList();
            if (recipes.isEmpty()) {
                message("no_recipe");
                return;
            }
            net.minecraft.world.inventory.AbstractContainerMenu menu = screen.getMenu();
            var handler = runtime.getRecipeTransferManager().getRecipeTransferHandler(menu, category);
            if (handler.isEmpty()) { message("unsupported"); return; }
            var layout = recipes.size() == 1
                ? manager.createRecipeLayoutDrawable(category, recipes.get(0), focusGroup)
                : java.util.Optional.<mezz.jei.api.gui.IRecipeLayoutDrawable<R>>empty();
            boolean canTransfer = layout.isPresent() && handler.get().transferRecipe(menu, recipes.get(0),
                layout.get().getRecipeSlotsView(), mc.player, false, false) == null;
            switch (TeachingDecision.decide(recipes.size(), canTransfer, forceChoice)) {
                case TRANSFER -> {
                    var error = handler.get().transferRecipe(menu, recipes.get(0),
                        layout.orElseThrow().getRecipeSlotsView(), mc.player, false, true);
                    // Ghost-grid transfer only. The original Done button performs AddRemoveRecipeMessage.
                    if (error != null) message("rejected");
                }
                case CHOOSE -> {
                    message(canTransfer || recipes.size() > 1 ? "choose" : "rejected");
                    runtime.getRecipesGui().showRecipes(category, recipes, focuses);
                }
                case NO_RECIPE -> message("no_recipe");
            }
        } catch (RuntimeException exception) {
            LogUtils.getLogger().error("Cannot transfer the requested teaching recipe", exception);
            message("failed");
        }
    }
    private static void message(String key) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.translatable("polishedminecolonies.teaching." + key), false);
    }
    private RecipeDropTransfer() { }
}
