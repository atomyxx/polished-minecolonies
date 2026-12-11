package dev.afana.minecoloniesbeauty.recipes;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.api.colony.requestsystem.token.IToken;
import com.minecolonies.api.colony.requestsystem.StandardFactoryController;
import com.minecolonies.core.colony.buildings.modules.AbstractCraftingBuildingModule;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.List;
import java.util.function.Consumer;

public final class RecipeOrderNetwork {
    private static final dev.afana.minecoloniesbeauty.network.RequestCooldown<net.minecraft.server.level.ServerPlayer> MOVES =
        new dev.afana.minecoloniesbeauty.network.RequestCooldown<>(5);
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("polishedminecolonies", "recipe_order"),
        () -> "1", RecipeOrderNetwork::compatible, RecipeOrderNetwork::compatible);
    private static boolean compatible(String v) { return v.equals("1") || v.equals(NetworkRegistry.ABSENT.version()) || v.equals(NetworkRegistry.ACCEPTVANILLA); }
    public record Move(BlockPos pos, int module, int from, int to, String snapshot, long request) { }
    public record Result(boolean accepted, String message, long request) { }
    public static Consumer<Result> receiver = r -> { };
    public static String snapshot(List<? extends IToken<?>> tokens) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            for (var token : tokens) {
                digest.update(StandardFactoryController.getInstance().serialize(token).toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                digest.update((byte)0);
            }
            return java.util.HexFormat.of().formatHex(digest.digest());
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
    public static void register() {
        CHANNEL.messageBuilder(Move.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b) -> { b.writeBlockPos(m.pos()); b.writeInt(m.module()); b.writeInt(m.from()); b.writeInt(m.to()); b.writeUtf(m.snapshot(),64); b.writeLong(m.request()); })
            .decoder(b -> new Move(b.readBlockPos(),b.readInt(),b.readInt(),b.readInt(),b.readUtf(64),b.readLong()))
            .consumerMainThread((m,ctx) -> {
                var player = ctx.get().getSender(); if (player == null) return;
                if (!MOVES.allow(player, player.serverLevel().getGameTime())) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new Result(false, "Please wait before moving another recipe.", m.request()));
                    return;
                }
                if (!dev.afana.minecoloniesbeauty.ServerConfig.RECIPE_REORDER.get()) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new Result(false, "Recipe reordering is disabled by the server.", m.request()));
                    return;
                }
                boolean accepted = false; String message = "Recipe move unavailable or permission denied.";
                var building = IColonyManager.getInstance().getBuilding(player.level(),m.pos());
                if (building != null && player.isAlive() && player.blockPosition().distSqr(m.pos()) <= 64 * 64
                    && building.getColony().getPermissions().hasPermission(player, Action.MANAGE_HUTS)
                    && building.getModule(m.module()) instanceof AbstractCraftingBuildingModule module) {
                    var recipes = module.getRecipes();
                    if (recipes.size() <= 4096 && RecipeOrder.valid(recipes.size(),m.from(),m.to()) && snapshot(recipes).equals(m.snapshot())) {
                        int step = Integer.compare(m.to(),m.from());
                        for (int i = m.from(); i != m.to(); i += step) module.switchOrder(i,i + step,false);
                        accepted = true; message = "Recipe moved.";
                    } else message = "The recipe list changed. Reopen it and try again.";
                }
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),new Result(accepted,message,m.request()));
            }).add();
        CHANNEL.messageBuilder(Result.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((m,b) -> { b.writeBoolean(m.accepted()); b.writeUtf(m.message(),256); b.writeLong(m.request()); })
            .decoder(b -> new Result(b.readBoolean(),b.readUtf(256),b.readLong()))
            .consumerMainThread((m,ctx) -> receiver.accept(m)).add();
    }
    private RecipeOrderNetwork() { }
}


