package dev.afana.minecoloniesbeauty.client.jei;

import com.minecolonies.core.client.gui.containers.WindowBrewingstandCrafting;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.client.recipes.BrewingTeaching;
import dev.afana.minecoloniesbeauty.recipes.RecipeChain;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.neoforged.neoforge.common.brewing.BrewingRecipeRegistry;
import java.util.*;

public final class BrewingOutputGhostHandler {
    public static boolean handles(ItemStack stack) {
        return ClientConfig.RECIPE_TEACHING.get() && BeautyJeiPlugin.runtime() != null && stack.getItem() instanceof PotionItem;
    }
    public static <I> List<IGhostIngredientHandler.Target<I>> targets(WindowBrewingstandCrafting screen, ITypedIngredient<I> ingredient) {
        List<IGhostIngredientHandler.Target<I>> targets = new ArrayList<>();
        for (int index = 0; index < BrewingTeaching.BOTTLE_COUNT; index++) {
            var slot = screen.getMenu().getSlot(index);
            var bounds = new Rect2i(screen.getGuiLeft() + slot.x, screen.getGuiTop() + slot.y, 16, 16);
            targets.add(new IGhostIngredientHandler.Target<>() {
                public Rect2i getArea() { return bounds; }
                public void accept(I value) {
                    if (value instanceof ItemStack stack) {
                        var copy = stack.copy();
                        Minecraft.getInstance().tell(() -> fill(screen, copy));
                    }
                }
            });
        }
        return targets;
    }
    private static void fill(WindowBrewingstandCrafting screen, ItemStack output) {
        var mc = Minecraft.getInstance();
        if (!handles(output) || mc.screen != screen || mc.player == null || mc.player.containerMenu != screen.getMenu()) return;
        Set<String> roots = new LinkedHashSet<>();
        var module = BrewingTeaching.module(screen);
        for (var recipe : module.getRecipes())
            if (!module.isDisabled(recipe) && !BrewingTeaching.key(recipe.getPrimaryOutput()).equals(BrewingTeaching.key(output)))
                roots.add(BrewingTeaching.key(recipe.getPrimaryOutput()));
        var chain = resolve(output, roots);
        if (chain.isEmpty()) { BrewingTeaching.message("No supported brewing chain found. The recipe was not changed."); return; }
        BrewingTeaching.preview(screen, chain.get());
    }
    public static Optional<List<BrewingTeaching.Step>> resolve(ItemStack output, Collection<String> knownInputs) {
        if (!handles(output)) return Optional.empty();
        var edges = new ArrayList<RecipeChain.Edge<String, BrewingTeaching.Step>>();
        for (var recipe : BeautyJeiPlugin.runtime().getRecipeManager().createRecipeLookup(RecipeTypes.BREWING).get().toList()) {
            for (var input : recipe.getPotionInputs()) for (var ingredient : recipe.getIngredients()) {
                var result = net.minecraft.client.Minecraft.getInstance().level.potionBrewing().mix(ingredient,input);
                if (result.isEmpty() || !ItemStack.isSameItemSameComponents(result, recipe.getPotionOutput())) continue;
                if (edges.size() >= 16384) return Optional.empty();
                edges.add(new RecipeChain.Edge<>(BrewingTeaching.key(input), BrewingTeaching.key(result), new BrewingTeaching.Step(input.copy(), ingredient.copy(), result.copy())));
            }
        }
        // Prefer brewing the ordinary potion before changing its bottle type when paths are equally short.
        edges.sort(Comparator.comparingInt(edge -> edge.recipe().output().is(Items.POTION) ? 0
            : edge.recipe().output().is(Items.SPLASH_POTION) ? 1 : 2));
        String target = BrewingTeaching.key(output);
        String water = BrewingTeaching.key(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, Potions.WATER));
        // A known intermediate may itself lack prerequisites; still inspect the complete water-based chain.
        var complete = RecipeChain.find(target, List.of(water), edges, 32);
        if (complete.isPresent()) return complete;
        Set<String> roots = new LinkedHashSet<>(knownInputs);
        roots.remove(target);
        roots.add(water);
        return RecipeChain.find(target, roots, edges, 32);
    }
    private BrewingOutputGhostHandler() { }
}
