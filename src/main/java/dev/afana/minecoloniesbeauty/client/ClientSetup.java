package dev.afana.minecoloniesbeauty.client;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import dev.afana.minecoloniesbeauty.client.resources.ResourceScrollEvents;

@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(ResourceScrollEvents.INTERACT);
    }
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        dev.afana.minecoloniesbeauty.map.ColonyMapItems.openClient = dev.afana.minecoloniesbeauty.client.map.TeleportColonyMap::open;
        dev.afana.minecoloniesbeauty.crusher.CrusherNetwork.clientReceiver =
            dev.afana.minecoloniesbeauty.client.crusher.CrusherWindow::receive;
        dev.afana.minecoloniesbeauty.composter.ComposterNetwork.clientReceiver =
            dev.afana.minecoloniesbeauty.client.composter.ComposterWindow::receive;
        if (net.minecraftforge.fml.ModList.get().isLoaded("storagenetwork")) event.enqueueWork(dev.afana.minecoloniesbeauty.client.warehouse.WarehouseClient::register);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new BeautyConfigScreen(parent)));
    }
}



