package dev.afana.minecoloniesbeauty.map;

import dev.afana.minecoloniesbeauty.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandlerModifiable;
import java.util.*;

/** Server-only replacement in loaded inventories; never loads chunks or edits region files. */
@Mod.EventBusSubscriber(modid=BeautyAddon.MOD_ID)
public final class MapConversionEvents {
    private static final Map<ServerLevel,ArrayDeque<LevelChunk>> CHUNKS=new IdentityHashMap<>();
    private static Boolean lastEnabled;
    @SubscribeEvent public static void loaded(ChunkEvent.Load event) {
        if(event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk)
            level.getServer().execute(()->{
                var queue=CHUNKS.computeIfAbsent(level,k->new ArrayDeque<>());
                if(!queue.contains(chunk))queue.addLast(chunk);
            });
    }
    @SubscribeEvent public static void unloaded(ChunkEvent.Unload event) {
        if(event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk)
            level.getServer().execute(()->{var queue=CHUNKS.get(level);if(queue!=null)queue.remove(chunk);});
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) { CHUNKS.clear(); lastEnabled=null; }
    @SubscribeEvent public static void availability(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        boolean enabled=ColonyMapItems.enabled();
        if(lastEnabled!=null && lastEnabled==enabled)return;
        lastEnabled=enabled;
        // Refresh open crafting results when the world setting changes, including the player's 2x2 grid.
        for(var player:event.getServer().getPlayerList().getPlayers()) {
            player.inventoryMenu.slotsChanged(player.getInventory());
            if(player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu menu)
                menu.slotsChanged(player.getInventory());
        }
    }
    private static boolean disabled() { return ServerConfig.SPEC.isLoaded() && !ServerConfig.COLONY_MAP_TELEPORT.get(); }
    @SubscribeEvent public static void player(TickEvent.PlayerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || player.tickCount%20!=0 || !disabled())return;
        boolean changed=convert(player.getInventory()) | convert(player.getEnderChestInventory());
        var carried=player.containerMenu.getCarried();var replacement=MapDowngrade.convert(carried);
        if(replacement!=carried){player.containerMenu.setCarried(replacement);changed=true;}
        if(changed){player.inventoryMenu.broadcastChanges();player.containerMenu.broadcastChanges();}
    }
    @SubscribeEvent public static void level(TickEvent.LevelTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
            || level.getGameTime()%20!=0 || !disabled())return;
        for(var entity:level.getAllEntities()) {
            if(entity instanceof ServerPlayer)continue;
            if(entity instanceof ItemEntity item) {
                var old=item.getItem();var replacement=MapDowngrade.convert(old);
                if(replacement!=old)item.setItem(replacement);
            } else if(entity instanceof Container container)convert(container);
            else entity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler->{
                if(handler instanceof IItemHandlerModifiable inventory)convert(inventory);
            });
        }
        // Bound the work per second. Every loaded chunk is visited in rotation.
        var queue=CHUNKS.get(level);if(queue==null)return;
        int count=Math.min(32,queue.size());
        for(int i=0;i<count;i++) {
            var chunk=queue.removeFirst();queue.addLast(chunk);
            if(!level.hasChunkAt(chunk.getPos().getWorldPosition()))continue;
            for(var block:List.copyOf(chunk.getBlockEntities().values())) {
                if(block.isRemoved())continue;
                if(block instanceof Container container)convert(container);
                else block.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler->{
                    if(handler instanceof IItemHandlerModifiable inventory && convert(inventory))block.setChanged();
                });
            }
        }
    }
    private static boolean convert(Container inventory) {
        boolean changed=false;
        for(int i=0;i<inventory.getContainerSize();i++) {
            var old=inventory.getItem(i);var replacement=MapDowngrade.convert(old);
            if(replacement!=old){inventory.setItem(i,replacement);changed=true;}
        }
        if(changed)inventory.setChanged();return changed;
    }
    private static boolean convert(IItemHandlerModifiable inventory) {
        boolean changed=false;
        for(int i=0;i<inventory.getSlots();i++) {
            var old=inventory.getStackInSlot(i);var replacement=MapDowngrade.convert(old);
            if(replacement!=old){inventory.setStackInSlot(i,replacement);changed=true;}
        }
        return changed;
    }
    private MapConversionEvents() { }
}
