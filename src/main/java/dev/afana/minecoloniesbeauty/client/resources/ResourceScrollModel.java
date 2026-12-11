package dev.afana.minecoloniesbeauty.client.resources;

import com.minecolonies.core.Network;
import com.minecolonies.core.client.gui.WindowResourceList;
import com.minecolonies.core.colony.buildings.moduleviews.BuildingResourcesModuleView;
import com.minecolonies.core.colony.buildings.utils.BuildingBuilderResource;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingBuilder;
import com.minecolonies.core.network.messages.server.colony.building.MarkBuildingDirtyMessage;
import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/** Adapter locked to MineColonies 1.1.1301. Reuses its inventory/delivery accounting. */
public final class ResourceScrollModel {
    public record Row(ItemStack stack, int required, int available, int inventory, int delivery, int warehouse,
                      int missing, String availability) {
        public String name() { return stack.getHoverName().getString(); }
        public int toCollect() { return ResourceListLogic.toCollect(required, available, inventory); }
    }
    private final WindowResourceList original;
    private final BuildingBuilder.View builder;
    private final Field resourcesField;
    private final Map<String, Integer> warehouse;
    private final ClientLevel level;
    private List<Row> rows = List.of();
    private long lastTick = Long.MIN_VALUE;
    private boolean initialized;

    @SuppressWarnings("unchecked")
    public ResourceScrollModel(WindowResourceList original) throws ReflectiveOperationException {
        this.original = original;
        builder = (BuildingBuilder.View) field("builder").get(original);
        resourcesField = field("resources");
        warehouse = Map.copyOf((Map<String, Integer>) field("warehouseSnapshot").get(original));
        level = Minecraft.getInstance().level;
    }
    private static Field field(String name) throws ReflectiveOperationException {
        Field field = WindowResourceList.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
    WindowResourceList window() { return original; }
    BuildingBuilder.View builder() { return builder; }
    Map<String, Integer> warehouse() { return warehouse; }
    void alreadyOpened() { initialized = true; }
    @SuppressWarnings("unchecked")
    List<BuildingBuilderResource> originalRows() {
        try { return (List<BuildingBuilderResource>) resourcesField.get(original); }
        catch (IllegalAccessException exception) { throw new IllegalStateException(exception); }
    }
    public boolean valid() {
        var mc = Minecraft.getInstance();
        return level != null && mc.level == level && mc.player != null
            && builder.getColony().getClientBuildingManager().getBuilding(builder.getID()) != null;
    }
    @SuppressWarnings("unchecked")
    public void update() throws ReflectiveOperationException {
        if (!valid()) { rows = List.of(); return; }
        long tick = level.getGameTime();
        if (lastTick != Long.MIN_VALUE && tick >= lastTick && tick - lastTick < 10) return;
        if (!initialized) {
            original.onOpened(); // Includes MineColonies' initial request for current building data.
            initialized = true;
        } else {
            original.onUpdate();
            // The original scroll requests data on opening. A pinned panel stays open much longer.
            if (tick / 100 != lastTick / 100) Network.getNetwork().sendToServer(new MarkBuildingDirtyMessage(builder));
        }
        lastTick = tick;
        List<BuildingBuilderResource> resources = (List<BuildingBuilderResource>) resourcesField.get(original);
        rows = resources.stream().map(resource -> {
            ItemStack stack = resource.getItemStack().copy();
            stack.setCount(1);
            int tagHash = stack.hasTag() ? stack.getTag().hashCode() : 0;
            int stored = warehouse.getOrDefault(resource.getItem().getDescriptionId() + "-" + tagHash, 0);
            return new Row(stack, resource.getAmount(), resource.getAvailable(), resource.getPlayerAmount(),
                resource.getAmountInDelivery(), stored, resource.getMissingFromPlayer(), resource.getAvailabilityStatus().name());
        }).toList(); // Keep MineColonies' availability/delivery comparator and tie-breaking order.
    }
    public List<Row> rows() { return rows; }
    public String workerName() { return builder.getWorkerName(); }
    public String construction() {
        var module = builder.getModuleViewByType(BuildingResourcesModuleView.class);
        if (module == null) return "";
        var order = builder.getColony().getWorkOrder(module.getWorkOrderId());
        return order == null ? "" : order.getDisplayName().getString().replace('\n', ' ');
    }
    public int progress() {
        var module = builder.getModuleViewByType(BuildingResourcesModuleView.class);
        return module == null ? 0 : module.getProgress();
    }
}
