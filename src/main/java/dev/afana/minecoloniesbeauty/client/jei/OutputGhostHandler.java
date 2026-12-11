package dev.afana.minecoloniesbeauty.client.jei;

import dev.afana.minecoloniesbeauty.ClientConfig;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;

import java.util.List;

final class OutputGhostHandler<S extends AbstractContainerScreen<?>> implements IGhostIngredientHandler<S> {
    private final int outputSlot;
    private final RecipeType<?> recipeType;
    OutputGhostHandler(int outputSlot, RecipeType<?> recipeType) {
        this.outputSlot = outputSlot;
        this.recipeType = recipeType;
    }
    @Override public <I> List<Target<I>> getTargetsTyped(S screen, ITypedIngredient<I> ingredient, boolean doStart) {
        if (!ClientConfig.RECIPE_TEACHING.get() || BeautyJeiPlugin.runtime() == null
                || !(ingredient.getIngredient() instanceof ItemStack stack) || stack.isEmpty()) return List.of();
        var slot = screen.getMenu().getSlot(outputSlot);
        if (!slot.isActive()) return List.of();
        Rect2i area = new Rect2i(screen.getGuiLeft() + slot.x, screen.getGuiTop() + slot.y, 16, 16);
        return List.of(new Target<>() {
            @Override public Rect2i getArea() { return area; }
            @Override public void accept(I value) {
                if (!(value instanceof ItemStack output) || output.isEmpty()) return;
                ItemStack requested = output.copy();
                boolean choose = Screen.hasShiftDown();
                // Finish JEI's drag before opening its recipe chooser or changing the ghost grid.
                Minecraft.getInstance().tell(() -> RecipeDropTransfer.apply(screen, requested, recipeType, choose));
            }
        });
    }
    @Override public void onComplete() { }
}
