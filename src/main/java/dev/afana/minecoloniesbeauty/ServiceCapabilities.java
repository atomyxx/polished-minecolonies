package dev.afana.minecoloniesbeauty;
import dev.afana.minecoloniesbeauty.network.PayloadGroup;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.*;

import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Optional advertisement only. Each operation still checks its authoritative server flag. */
@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID)
public final class ServiceCapabilities {
    public record Snapshot(boolean recipeReorder, boolean studentProgress) { }
    public static Snapshot remote;
    private static Snapshot lastBroadcast;
    private static int ticks;
    public static final PayloadGroup CHANNEL = new PayloadGroup(ResourceLocation.fromNamespaceAndPath(BeautyAddon.MOD_ID, "services"), "1");

    

    public static void register() {
        CHANNEL.messageBuilder(Snapshot.class, 0, PayloadGroup.Flow.CLIENT)
            .encoder((s, b) -> { b.writeBoolean(s.recipeReorder()); b.writeBoolean(s.studentProgress()); })
            .decoder(b -> new Snapshot(b.readBoolean(), b.readBoolean()))
            .consumerMainThread((s, context) -> remote = s).add();
    }

    private static Snapshot current() {
        return new Snapshot(ServerConfig.RECIPE_REORDER.get(), ServerConfig.STUDENT_PROGRESS.get());
    }

    private static void send(ServerPlayer player, Snapshot snapshot) {
        if (CHANNEL.isRemotePresent(player.connection.getConnection()))
            CHANNEL.send(player, snapshot);
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) send(player, current());
    }

    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (++ticks % 20 != 0) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        var snapshot = current();
        if (snapshot.equals(lastBroadcast)) return;
        lastBroadcast = snapshot;
        for (var player : server.getPlayerList().getPlayers()) send(player, snapshot);
    }

    @SubscribeEvent public static void stopped(ServerStoppedEvent event) {
        lastBroadcast = null;
        ticks = 0;
    }

    private ServiceCapabilities() { }
}
