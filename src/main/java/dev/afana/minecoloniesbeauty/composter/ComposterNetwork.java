package dev.afana.minecoloniesbeauty.composter;

import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class ComposterNetwork {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation("polishedminecolonies", "composter"), () -> "1",
        version -> version.equals("1") || version.equals(NetworkRegistry.ABSENT.version()) || version.equals(NetworkRegistry.ACCEPTVANILLA),
        version -> version.equals("1") || version.equals(NetworkRegistry.ABSENT.version()) || version.equals(NetworkRegistry.ACCEPTVANILLA));
    public static Consumer<Snapshot> clientReceiver = snapshot -> { };
    public record Edit(BlockPos pos, boolean write, String item, int value) { }
    public record Snapshot(ResourceLocation dimension, BlockPos pos, boolean enabled, boolean accepted, Map<String, Integer> values) { }
    public static void register() {
        CHANNEL.messageBuilder(Edit.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((message, buffer) -> {
                buffer.writeBlockPos(message.pos()); buffer.writeBoolean(message.write());
                buffer.writeUtf(message.item(), 256); buffer.writeInt(message.value());
            }).decoder(buffer -> new Edit(buffer.readBlockPos(), buffer.readBoolean(), buffer.readUtf(256), buffer.readInt()))
            .consumerMainThread((message, context) -> {
                var player = context.get().getSender();
                if (player == null) return;
                var candidate = IColonyManager.getInstance().getBuilding(player.level(), message.pos());
                if (!(candidate instanceof BuildingComposter building)
                    || !building.getColony().getPermissions().hasPermission(player, Action.ACCESS_HUTS)) return;
                var values = ((ComposterStock) building).beautyStock();
                boolean accepted = !message.write();
                if (message.write() && ServerConfig.COMPOSTER_STOCK.get() && StockRules.valid(message.value())
                    && building.getColony().getPermissions().hasPermission(player, Action.MANAGE_HUTS)) {
                    var id = ResourceLocation.tryParse(message.item());
                    var item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
                    boolean compostable = item != null && IColonyManager.getInstance().getCompatibilityManager().getCompostInputs()
                        .stream().anyMatch(input -> input.getItem() == item);
                    if (compostable && (values.size() < 4096 || values.containsKey(message.item()))) {
                        if (message.value() == StockRules.INHERIT) values.remove(message.item());
                        else values.put(message.item(), message.value());
                        building.markDirty(); accepted = true;
                    }
                }
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Snapshot(player.level().dimension().location(),
                    message.pos(), ServerConfig.COMPOSTER_STOCK.get(), accepted, Map.copyOf(values)));
            }).add();
        CHANNEL.messageBuilder(Snapshot.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((message, buffer) -> {
                buffer.writeResourceLocation(message.dimension()); buffer.writeBlockPos(message.pos());
                buffer.writeBoolean(message.enabled()); buffer.writeBoolean(message.accepted());
                buffer.writeVarInt(message.values().size());
                message.values().forEach((item, value) -> { buffer.writeUtf(item, 256); buffer.writeInt(value); });
            }).decoder(ComposterNetwork::readSnapshot)
            .consumerMainThread((message, context) -> clientReceiver.accept(message)).add();
    }
    private static Snapshot readSnapshot(FriendlyByteBuf buffer) {
        var dimension = buffer.readResourceLocation(); var pos = buffer.readBlockPos();
        boolean enabled = buffer.readBoolean(), accepted = buffer.readBoolean();
        int size = buffer.readVarInt();
        if (size < 0 || size > 4096) throw new IllegalArgumentException("Invalid composter stock count");
        Map<String, Integer> values = new HashMap<>();
        for (int i = 0; i < size; i++) values.put(buffer.readUtf(256), buffer.readInt());
        return new Snapshot(dimension, pos, enabled, accepted, values);
    }
    private ComposterNetwork() { }
}
