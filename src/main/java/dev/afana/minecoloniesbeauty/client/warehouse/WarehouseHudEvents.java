package dev.afana.minecoloniesbeauty.client.warehouse;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class WarehouseHudEvents {
    @SubscribeEvent public static void overlay(RenderGuiLayerEvent.Pre event) {
        if (Minecraft.getInstance().screen instanceof WarehouseInventoryScreenMarker) event.setCanceled(true);
    }
}

