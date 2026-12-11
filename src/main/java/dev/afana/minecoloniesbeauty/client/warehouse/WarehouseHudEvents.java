package dev.afana.minecoloniesbeauty.client.warehouse;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class WarehouseHudEvents {
    @SubscribeEvent public static void overlay(RenderGuiOverlayEvent.Pre event) {
        if (Minecraft.getInstance().screen instanceof WarehouseInventoryScreenMarker) event.setCanceled(true);
    }
}

