package dev.afana.minecoloniesbeauty.townhall;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingTownHall;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public final class OptimizerNetwork {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("polishedminecolonies", "optimizer"),
        () -> "2", OptimizerNetwork::compatible, OptimizerNetwork::compatible);
    private static boolean compatible(String v) { return v.equals("2") || v.equals(NetworkRegistry.ABSENT.version()) || v.equals(NetworkRegistry.ACCEPTVANILLA); }
    private static final Map<IColony, Long> LAST_USE = new WeakHashMap<>();
    public static Consumer<Result> clientReceiver = result -> { };
    public enum Mode { HOMES, JOBS, ALL }
    public record Run(BlockPos pos, Mode mode) { }
    public record Result(BlockPos pos, String message) { }
    public static void register() {
        CHANNEL.messageBuilder(Run.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((m, b) -> { b.writeBlockPos(m.pos()); b.writeEnum(m.mode()); })
            .decoder(b -> new Run(b.readBlockPos(), b.readEnum(Mode.class)))
            .consumerMainThread((m, ctx) -> {
                var player = ctx.get().getSender();
                if (player == null) return;
                String message = "You cannot optimize this colony from here.";
                if (player.isAlive() && player.blockPosition().distSqr(m.pos()) <= 64 * 64
                    && IColonyManager.getInstance().getBuilding(player.level(), m.pos()) instanceof BuildingTownHall hall
                    && hall.getColony().getPermissions().hasPermission(player, Action.ACCESS_HUTS)
                    && hall.getColony().getPermissions().hasPermission(player, Action.MANAGE_HUTS)) {
                    var colony = hall.getColony();
                    long now = player.level().getGameTime();
                    if (!ServerConfig.TOWNHALL_OPTIMIZER.get()) message = "Colony optimization is disabled on this server.";
                    else if (now - LAST_USE.getOrDefault(colony, now - 100) < 100) message = "Please wait five seconds between optimizations.";
                    else {
                        LAST_USE.put(colony, now);
                        try { message = m.mode() == Mode.ALL
                            ? ColonyOptimizer.run(colony, true) + " " + ColonyOptimizer.run(colony, false)
                            : ColonyOptimizer.run(colony, m.mode() == Mode.JOBS); }
                        catch (RuntimeException error) {
                            com.mojang.logging.LogUtils.getLogger().error("Colony optimization failed", error);
                            message = "Optimization stopped. Earlier changes may have completed. Check assignments and the server log.";
                        }
                    }
                }
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Result(m.pos(), message));
            }).add();
        CHANNEL.messageBuilder(Result.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((m, b) -> { b.writeBlockPos(m.pos()); b.writeUtf(m.message(), 1024); })
            .decoder(b -> new Result(b.readBlockPos(), b.readUtf(1024)))
            .consumerMainThread((m, ctx) -> clientReceiver.accept(m)).add();
    }
    private OptimizerNetwork() { }
}

