package dev.afana.minecoloniesbeauty;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(BeautyAddon.MOD_ID)
public final class BeautyAddon {
    public static final String MOD_ID = "polishedminecolonies";

    public BeautyAddon(net.neoforged.bus.api.IEventBus bus, ModContainer container) {
        dev.afana.minecoloniesbeauty.migration.ConfigMigration.beforeRegistration();
        dev.afana.minecoloniesbeauty.migration.LegacyRegistries.register();
        dev.afana.minecoloniesbeauty.map.ColonyMapItems.register(bus);
        dev.afana.minecoloniesbeauty.map.MapTeleportNetwork.register();
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        dev.afana.minecoloniesbeauty.composter.ComposterNetwork.register();
        dev.afana.minecoloniesbeauty.crusher.CrusherNetwork.register();
        dev.afana.minecoloniesbeauty.townhall.OptimizerNetwork.register();
        dev.afana.minecoloniesbeauty.recipes.RecipeOrderNetwork.register();
        dev.afana.minecoloniesbeauty.students.StudentsNetwork.register();
        ServiceCapabilities.register();
        bus.addListener(dev.afana.minecoloniesbeauty.network.PayloadGroup::register);
        dev.afana.minecoloniesbeauty.history.HistoryNetwork.register();
        if (net.neoforged.fml.ModList.get().isLoaded("storagenetwork"))
            dev.afana.minecoloniesbeauty.warehouse.WarehouseIntegration.register(bus);
    }
}






