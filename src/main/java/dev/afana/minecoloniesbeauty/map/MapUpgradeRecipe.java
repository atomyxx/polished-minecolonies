package dev.afana.minecoloniesbeauty.map;

import com.minecolonies.api.items.component.ColonyId;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class MapUpgradeRecipe extends ShapedRecipe {
    private MapUpgradeRecipe(ShapedRecipe base) {
        super(base.getGroup(), base.category(), base.pattern, base.getResultItem(RegistryAccess.EMPTY), base.showNotification());
    }

    @Override public boolean matches(CraftingInput grid, Level level) {
        return ColonyMapItems.enabled() && super.matches(grid, level);
    }

    @Override public ItemStack assemble(CraftingInput grid, HolderLookup.Provider access) {
        if (!ColonyMapItems.enabled()) return ItemStack.EMPTY;
        var output = super.assemble(grid, access);
        var binding = ColonyId.readFromItemStack(grid.getItem(1, 1));
        if (binding.hasColonyId()) binding.writeToItemStack(output);
        return output;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ColonyMapItems.UPGRADE.get(); }

    public static final class Serializer implements RecipeSerializer<MapUpgradeRecipe> {
        private final ShapedRecipe.Serializer delegate = new ShapedRecipe.Serializer();
        public MapCodec<MapUpgradeRecipe> codec() {
            return delegate.codec().xmap(MapUpgradeRecipe::new, recipe -> recipe);
        }
        public StreamCodec<RegistryFriendlyByteBuf, MapUpgradeRecipe> streamCodec() {
            return delegate.streamCodec().map(MapUpgradeRecipe::new, recipe -> recipe);
        }
    }
}
