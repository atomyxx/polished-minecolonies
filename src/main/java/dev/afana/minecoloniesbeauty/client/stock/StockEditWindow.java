package dev.afana.minecoloniesbeauty.client.stock;

import com.ldtteam.blockui.controls.*;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.Tuple;

import com.minecolonies.core.client.gui.AbstractWindowSkeleton;
import com.minecolonies.core.network.messages.server.colony.building.AddMinimumStockToBuildingModuleMessage;
import dev.afana.minecoloniesbeauty.stock.StockDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class StockEditWindow extends AbstractWindowSkeleton {
    private final TextField amount;
    private final Text total;
    private final Button save;
    private final int stackSize;
    StockEditWindow(MinimumStockWindow parent, Tuple<ItemStorage,Integer> entry) {
        super(parent,ResourceLocation.fromNamespaceAndPath("polishedminecolonies","gui/minimum_stock_edit.xml"));
        var item = entry.getA().getItemStack().copyWithCount(1); stackSize = item.getMaxStackSize();
        findPaneOfTypeByID("item",ItemIcon.class).setItem(item);
        findPaneOfTypeByID("name",Text.class).setText(item.getHoverName());
        amount = findPaneOfTypeByID("amount",TextField.class);
        total = findPaneOfTypeByID("total",Text.class); save = findPaneOfTypeByID("save",Button.class);
        amount.setText(Integer.toString(entry.getB())); amount.setHandler(field -> updateTotal());
        registerButton("cancel",parent::open);
        registerButton("save", () -> {
            int value;
            try { value = StockDisplay.parse(amount.getText(),stackSize); } catch (IllegalArgumentException invalid) { return; }
            if (!parent.canEdit() || parent.stock.getStock().stream().noneMatch(e -> e.getA().equals(entry.getA()) && e.getB().equals(entry.getB()))) {
                total.setText(Component.literal("The entry changed. Reopen it and try again.")); save.disable(); return;
            }
            // Native addMinimumStock overwrites the quantity of an existing key, even at the entry limit.
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new AddMinimumStockToBuildingModuleMessage(parent.stock.getBuildingView(),item,value));
            parent.open();
        });
        updateTotal();
    }
    private void updateTotal() {
        try {
            int stacks = StockDisplay.parse(amount.getText(),stackSize);
            if (Long.parseLong(amount.getText()) > StockDisplay.MAX_STACKS) {
                amount.setText(Integer.toString(stacks));
            }
            total.setText(Component.literal(stacks + (stacks == 1 ? " stack = " : " stacks = ") + StockDisplay.items(stacks,stackSize) + " items"));
            amount.setTextColor(0xFFFFFF); save.enable();
        } catch (IllegalArgumentException invalid) {
            amount.setTextColor(0xFF5555); save.disable();
            total.setText(Component.literal("Enter a whole number from 1 to " + StockDisplay.MAX_STACKS + "."));
        }
    }
}
