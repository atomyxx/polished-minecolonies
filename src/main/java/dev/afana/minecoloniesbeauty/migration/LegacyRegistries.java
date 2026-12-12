package dev.afana.minecoloniesbeauty.migration;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.map.ColonyMapItems;
import net.minecraft.resources.ResourceLocation;

public final class LegacyRegistries {
    public static void register() {
        ColonyMapItems.ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("minecoloniesbeauty", "colony_map_2"),
            ResourceLocation.fromNamespaceAndPath(BeautyAddon.MOD_ID, "colony_map_2"));
        ColonyMapItems.RECIPES.addAlias(ResourceLocation.fromNamespaceAndPath("minecoloniesbeauty", "map_upgrade"),
            ResourceLocation.fromNamespaceAndPath(BeautyAddon.MOD_ID, "map_upgrade"));
    }
    private LegacyRegistries() {}
}
