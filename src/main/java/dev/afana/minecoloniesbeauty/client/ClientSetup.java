package dev.afana.minecoloniesbeauty.client;

import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import dev.afana.minecoloniesbeauty.client.resources.ResourceScrollEvents;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @net.neoforged.bus.api.SubscribeEvent
    public static void menus(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        if (net.neoforged.fml.ModList.get().isLoaded("storagenetwork"))
            dev.afana.minecoloniesbeauty.client.warehouse.WarehouseClient.register(event);
    }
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
        
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
            () -> (container, parent) -> new BeautyConfigScreen(parent));
    }
}



