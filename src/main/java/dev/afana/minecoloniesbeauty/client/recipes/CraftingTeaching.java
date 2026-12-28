package dev.afana.minecoloniesbeauty.client.recipes;

import com.minecolonies.api.colony.buildings.modules.ICraftingBuildingModule;
import com.minecolonies.api.colony.buildings.registry.BuildingEntry;
import com.minecolonies.api.crafting.GenericRecipe;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.core.Network;
import com.minecolonies.core.client.gui.containers.WindowCrafting;
import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import com.minecolonies.core.network.messages.server.colony.building.worker.AddRemoveRecipeMessage;
import com.mojang.logging.LogUtils;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.recipes.TeachingPlan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import java.util.*;
import java.util.stream.IntStream;

public final class CraftingTeaching {
    private record Step(CraftingRecipe recipe, List<ItemStack> grid, ItemStack result, List<ItemStack> returns) {}
    private static WindowCrafting replay;
    private static final Map<WindowCrafting, Set<String>> submitted = new WeakHashMap<>();

    private static List<String> snapshot(WindowCrafting screen) {
        var matrix = screen.getMenu().craftMatrix;
        return IntStream.range(0, matrix.getContainerSize()).mapToObj(i -> BrewingTeaching.key(matrix.getItem(i))).toList();
    }

    private static CraftingModuleView module(WindowCrafting screen) {
        return (CraftingModuleView)screen.getBuildingView().getModuleView(screen.getMenu().getModuleId());
    }

    private static boolean hasFinal(CraftingModuleView view, ItemStack output, List<String> grid) {
        return view.getRecipes().stream().anyMatch(r -> r.getIntermediate() == Blocks.AIR
            && ItemStack.matches(r.getPrimaryOutput(), output)
            && r.getInput().stream().map(i -> BrewingTeaching.key(i.getItemStack())).toList().equals(grid));
    }

    public static boolean review(WindowCrafting screen, Button button) {
        var mc = Minecraft.getInstance();
        if (screen == replay || !ClientConfig.RECIPE_CHAINS.get() || mc.screen != screen
                || mc.level == null || mc.player == null || mc.player.containerMenu != screen.getMenu()) return false;
        var output = screen.getMenu().craftResult.getItem(0).copy();
        if (output.isEmpty()) return false;
        try {
            var view = module(screen);
            if (!(BuildingEntry.produceModuleWithoutBuilding(view.getProducer().key) instanceof ICraftingBuildingModule worker)
                    || worker.getCraftingJob() == null) return false;
            var known = new HashSet<String>();
            for (var recipe : view.getRecipes()) known.add(BrewingTeaching.key(recipe.getPrimaryOutput()));
            known.addAll(submitted.getOrDefault(screen, Set.of()));
            var root = BrewingTeaching.key(output);
            var original = snapshot(screen);
            var level = mc.level;
            int width = screen.isCompleteCrafting() ? 3 : 2;
            var choices = new HashMap<Item, List<CraftingRecipe>>();
            for (var recipe : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
                if (!(recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe)
                        || recipe.isSpecial() || !recipe.canCraftInDimensions(width, width)) continue;
                var result = recipe.getResultItem(level.registryAccess());
                if (!result.isEmpty()) choices.computeIfAbsent(result.getItem(), k -> new ArrayList<>()).add(recipe);
            }
            var items = new HashMap<String, ItemStack>();
            var inputs = new ArrayList<String>();
            for (int i = 0; i < width * width; i++) {
                var input = screen.getMenu().craftMatrix.getItem(i);
                if (!input.isEmpty()) inputs.add(register(items, input));
            }
            List<Step> steps = TeachingPlan.missing(root, inputs, known, key -> {
                var candidates = new ArrayList<TeachingPlan.Step<String, Step>>();
                for (var recipe : choices.getOrDefault(items.get(key).getItem(), List.of())) {
                    var step = resolve(level, worker, recipe, width, items.get(key), known);
                    if (step == null) continue;
                    var keys = step.grid.stream().filter(s -> !s.isEmpty()).map(s -> register(items, s)).distinct().toList();
                    candidates.add(new TeachingPlan.Step<>(keys, step));
                }
                candidates.sort(Comparator.comparingInt((TeachingPlan.Step<String, Step> c) ->
                    (int)c.inputs().stream().filter(k -> !known.contains(k)).count())
                    .thenComparing(c -> c.recipe().recipe.getId().toString()));
                return candidates;
            });
            if (steps.isEmpty()) return false;
            var rows = steps.stream().map(step -> new TeachingReview.Row(step.result, step.grid, width)).toList();
            boolean finalKnown = hasFinal(view, output, original);
            mc.pushGuiLayer(new TeachingReview(output, rows, view.getMaxRecipes() - view.getActiveRecipes(), finalKnown, selected -> {
                if (mc.screen != screen || mc.level != level || mc.player == null || mc.player.containerMenu != screen.getMenu()
                        || !ClientConfig.RECIPE_CHAINS.get() || !original.equals(snapshot(screen))
                        || !ItemStack.matches(output, screen.getMenu().craftResult.getItem(0))) return;
                var current = module(screen);
                var pending = submitted.computeIfAbsent(screen, k -> new HashSet<>());
                var existing = new HashSet<>(pending);
                current.getRecipes().forEach(r -> existing.add(BrewingTeaching.key(r.getPrimaryOutput())));
                var chosen = selected.stream().mapToObj(steps::get)
                    .filter(s -> !existing.contains(BrewingTeaching.key(s.result))).toList();
                boolean alreadyKnown = hasFinal(current, output, original);
                if ((finalKnown && !alreadyKnown) || chosen.size() + (alreadyKnown ? 0 : 1) > current.getMaxRecipes() - current.getActiveRecipes()
                        || chosen.stream().anyMatch(s -> !valid(level, s, width))) {
                    BrewingTeaching.message("Recipes or available slots changed. Review the recipe again.");
                    return;
                }
                for (Step step : chosen) {
                    var input = step.grid.stream().map(s -> new ItemStorage(s.copy())).toList();
                    Network.getNetwork().sendToServer(new AddRemoveRecipeMessage(screen.getBuildingView(), input,
                        width, step.result, step.returns, false, current.getProducer().getRuntimeID()));
                    pending.add(BrewingTeaching.key(step.result));
                }
                if (!alreadyKnown) {
                    replay = screen;
                    try { button.onPress(); } finally { replay = null; }
                }
                TeachingReview.returnToList(screen, current);
            }));
            return true;
        } catch (RuntimeException ex) {
            LogUtils.getLogger().warn("Cannot preview intermediate recipes for {}", output, ex);
            return false;
        }
    }

    private static String register(Map<String, ItemStack> items, ItemStack stack) {
        String key = BrewingTeaching.key(stack);
        items.putIfAbsent(key, stack);
        return key;
    }

    private static Step resolve(Level level, ICraftingBuildingModule worker, CraftingRecipe recipe, int width,
                                ItemStack target, Set<String> known) {
        if (!ItemStack.isSameItemSameTags(recipe.getResultItem(level.registryAccess()), target)) return null;
        var grid = new ArrayList<>(Collections.nCopies(width * width, ItemStack.EMPTY));
        int stride = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : width;
        if (stride <= 0 || stride > width) return null;
        int index = 0;
        for (var ingredient : recipe.getIngredients()) {
            int slot = index / stride * width + index % stride;
            index++;
            if (ingredient.isEmpty()) continue;
            ItemStack input = ItemStack.EMPTY;
            for (var option : ingredient.getItems()) {
                if (option.isEmpty() || !ingredient.test(option)) continue;
                if (input.isEmpty()) input = option;
                if (known.contains(BrewingTeaching.key(option))) { input = option; break; }
            }
            if (input.isEmpty() || slot >= grid.size()) return null;
            grid.set(slot, input.copyWithCount(1));
        }
        var matrix = matrix(grid, width);
        if (!recipe.matches(matrix, level)) return null;
        var result = recipe.assemble(matrix, level.registryAccess());
        if (!ItemStack.isSameItemSameTags(result, target)) return null;
        var returns = recipe.getRemainingItems(matrix).stream().filter(s -> !s.isEmpty()).map(ItemStack::copy).toList();
        var concrete = GenericRecipe.builder().withRecipeId(recipe.getId()).withIntermediate(Blocks.AIR)
            .withGridSize(width).withInputs(grid.stream().filter(s -> !s.isEmpty()).map(List::of).toList())
            .withOutput(result).withAdditionalOutputs(returns).build();
        if (!worker.isRecipeCompatible(concrete)) return null;
        return new Step(recipe, grid, result, returns);
    }

    private static boolean valid(Level level, Step step, int width) {
        var grid = matrix(step.grid, width);
        return level.getRecipeManager().byKey(step.recipe.getId()).orElse(null) == step.recipe
            && step.recipe.matches(grid, level) && ItemStack.matches(step.result, step.recipe.assemble(grid, level.registryAccess()));
    }

    private static TransientCraftingContainer matrix(List<ItemStack> grid, int width) {
        // Never mutate the live ghost grid or trigger its transfer callbacks while exploring recipes.
        var menu = new AbstractContainerMenu(null, -1) {
            @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(Player player) { return false; }
        };
        var matrix = new TransientCraftingContainer(menu, width, width);
        for (int i = 0; i < grid.size(); i++) matrix.setItem(i, grid.get(i).copy());
        return matrix;
    }

    private CraftingTeaching() {}
}
