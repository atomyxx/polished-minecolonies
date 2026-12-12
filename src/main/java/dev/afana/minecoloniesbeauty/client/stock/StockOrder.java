package dev.afana.minecoloniesbeauty.client.stock;

import dev.afana.minecoloniesbeauty.ClientConfig;
import com.minecolonies.api.colony.buildings.modules.IMinimumStockModuleView;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import java.util.*;

final class StockOrder {
    static String key(ItemStack stack) { return hash(stack.copyWithCount(1).save(net.minecraft.client.Minecraft.getInstance().level.registryAccess()).toString()); }
    static String context(IMinimumStockModuleView module) {
        var mc = Minecraft.getInstance();
        String world = mc.getSingleplayerServer() != null ? mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toString()
            : mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "unknown";
        var building = module.getBuildingView();
        return hash(world + "|" + mc.level.dimension().location() + "|" + building.getColony().getID()
            + "|" + building.getID() + "|" + module.getProducer().getRuntimeID());
    }
    static List<String> load(String context) {
        return ClientConfig.MINIMUM_STOCK_ORDER.get().stream().filter(s -> s.startsWith(context + "="))
            .findFirst().map(s -> List.of(s.substring(65).split(","))).orElse(List.of());
    }
    static void save(String context, List<String> order) {
        var entries = new ArrayList<String>(ClientConfig.MINIMUM_STOCK_ORDER.get());
        entries.removeIf(s -> s.startsWith(context + "="));
        if (!order.isEmpty()) entries.add(context + "=" + String.join(",", order));
        ClientConfig.MINIMUM_STOCK_ORDER.set(entries);
        ClientConfig.SPEC.save();
    }
    private static String hash(String value) {
        try { return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
