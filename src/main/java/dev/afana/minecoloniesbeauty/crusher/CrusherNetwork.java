package dev.afana.minecoloniesbeauty.crusher;
import dev.afana.minecoloniesbeauty.network.PayloadGroup;

import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingCrusher;
import dev.afana.minecoloniesbeauty.ServerConfig;
import dev.afana.minecoloniesbeauty.composter.StockRules;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.*;

import java.util.*;
import java.util.function.Consumer;

public final class CrusherNetwork {
    public static final PayloadGroup CHANNEL = new PayloadGroup(ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "crusher"), "1");
    
    public static Consumer<Snapshot> clientReceiver = snapshot -> { };
    // Query = 0, general reserve = 1, enabled = 2, per-recipe reserve = 3.
    public record Edit(BlockPos pos, int operation, String recipe, int value) { }
    public record Row(String id, ItemStack input, ItemStack output, boolean enabled, int reserve) { }
    public record Snapshot(ResourceLocation dimension, BlockPos pos, boolean enabled, boolean accepted, int general, List<Row> rows) { }
    public static void register() {
        CHANNEL.messageBuilder(Edit.class, 0, PayloadGroup.Flow.SERVER).encoder((msg, buf) -> {
            buf.writeBlockPos(msg.pos()); buf.writeVarInt(msg.operation()); buf.writeUtf(msg.recipe(), 64); buf.writeInt(msg.value());
        }).decoder(buf -> new Edit(buf.readBlockPos(), buf.readVarInt(), buf.readUtf(64), buf.readInt()))
        .consumerMainThread((msg, context) -> {
            var player = (context.player() instanceof net.minecraft.server.level.ServerPlayer sender ? sender : null);
            if (player == null || !(IColonyManager.getInstance().getBuilding(player.level(), msg.pos()) instanceof BuildingCrusher building)
                || !building.getColony().getPermissions().hasPermission(player, Action.ACCESS_HUTS)) return;
            var policy = CrusherRecipes.policy(building);
            var recipes = CrusherRecipes.available(building);
            boolean accepted = msg.operation() == 0;
            if (ServerConfig.CRUSHER_PROCESSING.get() && building.getColony().getPermissions().hasPermission(player, Action.MANAGE_HUTS)) {
                if (msg.operation() == 1 && msg.value() >= 0 && StockRules.valid(msg.value())) { policy.general = msg.value(); accepted = true; }
                else if ((msg.operation() == 2 || msg.operation() == 3) && recipes.stream().anyMatch(r -> CrusherRecipes.key(r).equals(msg.recipe()))
                    && (policy.rules.size() < 4096 || policy.rules.containsKey(msg.recipe()))) {
                    var old = policy.rule(msg.recipe());
                    if (msg.operation() == 2 && (msg.value() == 0 || msg.value() == 1)) {
                        policy.rules.put(msg.recipe(), new CrusherPolicy.Rule(msg.value() == 1, old.reserve())); accepted = true;
                    } else if (msg.operation() == 3 && StockRules.valid(msg.value())) {
                        policy.rules.put(msg.recipe(), new CrusherPolicy.Rule(old.enabled(), msg.value())); accepted = true;
                    }
                }
                if (accepted && msg.operation() != 0) { CrusherRequests.cancel(building); building.markDirty(); }
            }
            var rows = recipes.stream().limit(4096).map(recipe -> {
                String id = CrusherRecipes.key(recipe); var rule = policy.rule(id);
                var input = recipe.getCleanedInput().get(0).getItemStack().copy(); input.setCount(recipe.getCleanedInput().get(0).getAmount());
                return new Row(id, input, recipe.getPrimaryOutput().copy(), rule.enabled(), rule.reserve());
            }).toList();
            CHANNEL.send(player, new Snapshot(player.level().dimension().location(), msg.pos(),
                ServerConfig.CRUSHER_PROCESSING.get(), accepted, policy.general, rows));
        }).add();
        CHANNEL.messageBuilder(Snapshot.class, 1, PayloadGroup.Flow.CLIENT).encoder((msg, buf) -> {
            buf.writeResourceLocation(msg.dimension()); buf.writeBlockPos(msg.pos()); buf.writeBoolean(msg.enabled());
            buf.writeBoolean(msg.accepted()); buf.writeInt(msg.general()); buf.writeVarInt(msg.rows().size());
            for (var row : msg.rows()) {
                buf.writeUtf(row.id(), 64); net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, row.input()); net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, row.output());
                buf.writeBoolean(row.enabled()); buf.writeInt(row.reserve());
            }
        }).decoder(CrusherNetwork::read).consumerMainThread((msg, context) -> clientReceiver.accept(msg)).add();
    }
    private static Snapshot read(RegistryFriendlyByteBuf buf) {
        var dimension = buf.readResourceLocation(); var pos = buf.readBlockPos();
        boolean enabled = buf.readBoolean(), accepted = buf.readBoolean(); int general = buf.readInt(), size = buf.readVarInt();
        if (size < 0 || size > 4096) throw new IllegalArgumentException("Invalid crusher recipe count");
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < size; i++) rows.add(new Row(buf.readUtf(64), net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readBoolean(), buf.readInt()));
        return new Snapshot(dimension, pos, enabled, accepted, general, rows);
    }
    private CrusherNetwork() { }
}
