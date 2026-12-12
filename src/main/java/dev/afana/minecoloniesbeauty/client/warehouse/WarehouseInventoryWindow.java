package dev.afana.minecoloniesbeauty.client.warehouse;

import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.core.client.gui.AbstractBuildingWindow;
import com.ldtteam.blockui.controls.Text;
import dev.afana.minecoloniesbeauty.warehouse.WarehouseIntegration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class WarehouseInventoryWindow extends AbstractBuildingWindow<IBuildingView> {
    private final boolean request;
    private final boolean automatic;
    private int ticks;
    public WarehouseInventoryWindow(IBuildingView building, boolean request) {
        this(building, request, false);
    }
    public WarehouseInventoryWindow(IBuildingView building, boolean request, boolean automatic) {
        super(building, ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/warehouse_inventory.xml"));
        this.request = request;
        this.automatic = automatic;
        lightbox = false;
        if (!request) findPaneByID("status").hide();
    }
    @Override public void onOpened() { super.onOpened(); if (request) query(); }
    @Override public void onUpdate() { super.onUpdate(); if (request && !automatic && ++ticks % 40 == 0) query(); }
    private void query() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null || !WarehouseIntegration.CHANNEL.isRemotePresent(connection.getConnection())) {
            if (automatic) { buildingView.getWindow().open(); return; }
            message("Install MineColonies Beauty Addon and Simple Storage Network on the server to use this tab."); return;
        }
        if (automatic) WarehouseIntegration.CHANNEL.sendToServer(new WarehouseIntegration.TryOpen(buildingView.getID()));
        else WarehouseIntegration.CHANNEL.sendToServer(new WarehouseIntegration.Open(buildingView.getID()));
    }
    private void message(String value) { findPaneOfTypeByID("status", Text.class).setText(Component.literal(value)); }
    public static void receive(WarehouseIntegration.Status status) {
        if (Minecraft.getInstance().screen instanceof com.ldtteam.blockui.BOScreen screen
            && screen.getWindow() instanceof WarehouseInventoryWindow window && window.buildingView.getID().equals(status.pos())) {
            if (window.automatic) window.buildingView.getWindow().open();
            else window.message(status.message());
        }
    }
}
