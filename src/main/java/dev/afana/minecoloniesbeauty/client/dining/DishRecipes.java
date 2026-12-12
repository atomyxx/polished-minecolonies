package dev.afana.minecoloniesbeauty.client.dining;

import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.core.colony.crafting.CustomRecipeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import java.util.*;

public final class DishRecipes {
    public record Preview(boolean grid, List<List<ItemStack>> inputs, ItemStack output) { }
    public static List<Preview> find(ItemStack dish) {
        var level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        List<Preview> crafting = new ArrayList<>(), other = new ArrayList<>();
        var recipes = level.getRecipeManager().getRecipes().stream().sorted(Comparator.comparing(r -> r.id().toString())).toList();
        for (var holder : recipes) {
            var recipe = holder.value();
            if (recipe.isSpecial()) continue;
            ItemStack output = recipe.getResultItem(level.registryAccess());
            if (!ItemStack.isSameItemSameComponents(output, dish) || recipe.getIngredients().isEmpty()) continue;
            Preview preview=preview(recipe,output);
            (preview.grid() ? crafting : other).add(preview);
        }
        // Only a real player crafting recipe justifies showing crafting slots.
        if (!crafting.isEmpty()) return crafting;
        List<Preview> worker = new ArrayList<>();
        CustomRecipeManager.getInstance().getRecipeByOutput(new ItemStorage(dish)).stream()
            .sorted(Comparator.comparing(r -> r.getRecipeId().toString())).forEach(recipe -> {
                var inputs = recipe.getInputs().stream().filter(i -> !i.getItemStack().isEmpty())
                    .map(i -> List.of(i.getItemStack().copyWithCount(i.getAmount()))).toList();
                if (!inputs.isEmpty()) worker.add(new Preview(false, inputs, recipe.getPrimaryOutput().copy()));
            });
        return worker.isEmpty() ? other : worker;
    }
    /** Use the original recipe's slots, before MineColonies merges equal ingredients. */
    public static Preview preview(Recipe<?> recipe, ItemStack output) {
        boolean grid=recipe instanceof CraftingRecipe && recipe.canCraftInDimensions(3,3);
        List<List<ItemStack>> inputs=new ArrayList<>();
        if(grid) {
            for(int i=0;i<9;i++)inputs.add(List.of());
            int width=recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            if(width<1 || width>3 || recipe.getIngredients().size()>width*3)grid=false;
            else for(int i=0;i<recipe.getIngredients().size();i++)
                inputs.set(i/width*3+i%width,alternatives(recipe.getIngredients().get(i)));
        }
        if(!grid) {
            inputs.clear();
            for(var ingredient:recipe.getIngredients())if(!ingredient.isEmpty())inputs.add(alternatives(ingredient));
        }
        return new Preview(grid,inputs,output.copy());
    }
    public static Preview workerPreview(com.minecolonies.api.crafting.IGenericRecipe recipe) {
        var level=Minecraft.getInstance().level;
        if(level!=null && recipe.getRecipeId()!=null) {
            var source=level.getRecipeManager().byKey(recipe.getRecipeId()).map(RecipeHolder::value).orElse(null);
            if(source instanceof CraftingRecipe && !source.isSpecial()
                && ItemStack.isSameItemSameComponents(source.getResultItem(level.registryAccess()),recipe.getPrimaryOutput())) {
                return preview(source,recipe.getPrimaryOutput());
            }
        }
        return new Preview(false,recipe.getInputs(),recipe.getPrimaryOutput());
    }
    private static List<ItemStack> alternatives(Ingredient ingredient) {
        return Arrays.stream(ingredient.getItems()).map(ItemStack::copy).toList();
    }
    private DishRecipes() { }
}
