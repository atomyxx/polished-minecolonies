package dev.afana.minecoloniesbeauty;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Optional advertisement only. Each operation still checks its authoritative server flag. */
@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID)
public final class ServiceCapabilities {
    public record Snapshot(boolean recipeReorder, boolean studentProgress) { }
    public static Snapshot remote;
    private static Snapshot lastBroadcast;
    private static int ticks;
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(BeautyAddon.MOD_ID, "services"), () -> "1",
        ServiceCapabilities::compatible, ServiceCapabilities::compatible);

    private static boolean compatible(String version) {
        return version.equals("1") || version.equals(NetworkRegistry.ABSENT.version()) || version.equals(NetworkRegistry.ACCEPTVANILLA);
    }

    public static void register() {
        CHANNEL.messageBuilder(Snapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((s, b) -> { b.writeBoolean(s.recipeReorder()); b.writeBoolean(s.studentProgress()); })
            .decoder(b -> new Snapshot(b.readBoolean(), b.readBoolean()))
            .consumerMainThread((s, context) -> remote = s).add();
    }

    private static Snapshot current() {
        return new Snapshot(ServerConfig.RECIPE_REORDER.get(), ServerConfig.STUDENT_PROGRESS.get());
    }

    private static void send(ServerPlayer player, Snapshot snapshot) {
        if (CHANNEL.isRemotePresent(player.connection.connection))
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), snapshot);
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) send(player, current());
    }

    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % 20 != 0) return;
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
