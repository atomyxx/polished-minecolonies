package dev.afana.minecoloniesbeauty;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(BeautyAddon.MOD_ID)
public final class BeautyAddon {
    public static final String MOD_ID = "polishedminecolonies";

    public BeautyAddon() {
        dev.afana.minecoloniesbeauty.migration.ConfigMigration.beforeRegistration();
        dev.afana.minecoloniesbeauty.map.ColonyMapItems.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
        dev.afana.minecoloniesbeauty.map.MapTeleportNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        dev.afana.minecoloniesbeauty.composter.ComposterNetwork.register();
        dev.afana.minecoloniesbeauty.crusher.CrusherNetwork.register();
        dev.afana.minecoloniesbeauty.townhall.OptimizerNetwork.register();
        dev.afana.minecoloniesbeauty.recipes.RecipeOrderNetwork.register();
        dev.afana.minecoloniesbeauty.students.StudentsNetwork.register();
        ServiceCapabilities.register();
        dev.afana.minecoloniesbeauty.history.HistoryNetwork.register();
        if (net.minecraftforge.fml.ModList.get().isLoaded("storagenetwork"))
            dev.afana.minecoloniesbeauty.warehouse.WarehouseIntegration.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
    }
}






