package dev.afana.minecoloniesbeauty.client.warehouse;

import dev.afana.minecoloniesbeauty.warehouse.WarehouseIntegration;
import net.minecraft.client.gui.screens.MenuScreens;

/** Optional SSN class references stay behind the mod-presence check. */
public final class WarehouseClient {
    public static void register() {
        WarehouseIntegration.clientReceiver = WarehouseInventoryWindow::receive;
        MenuScreens.register(WarehouseIntegration.MENU.get(), WarehouseSsnScreen::new);
        MenuScreens.register(WarehouseIntegration.EQUIPMENT.get(), WarehouseEquipmentScreen::new);
    }
    private WarehouseClient() { }
}
