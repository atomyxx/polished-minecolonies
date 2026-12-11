package dev.afana.minecoloniesbeauty.migration;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.map.ColonyMapItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID)
public final class LegacyRegistries {
    @SubscribeEvent
    public static void remap(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, "minecoloniesbeauty")) {
            if (mapping.getKey().getPath().equals("colony_map_2")) mapping.remap(ColonyMapItems.MAP.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.RECIPE_SERIALIZERS, "minecoloniesbeauty")) {
            if (mapping.getKey().getPath().equals("map_upgrade")) mapping.remap(ColonyMapItems.UPGRADE.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.MENU_TYPES, "minecoloniesbeauty")) {
            String path = mapping.getKey().getPath();
            if (!path.equals("warehouse_ssn") && !path.equals("warehouse_equipment")) continue;
            var target = ForgeRegistries.MENU_TYPES.getValue(new ResourceLocation(BeautyAddon.MOD_ID, path));
            if (target != null) mapping.remap(target);
        }
    }

    private LegacyRegistries() { }
}
