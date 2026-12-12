package dev.afana.minecoloniesbeauty.client.stock;

import com.ldtteam.blockui.*;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.*;
import com.minecolonies.api.colony.buildings.modules.IMinimumStockModuleView;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.Tuple;

import com.minecolonies.core.client.gui.AbstractModuleWindow;
import com.ldtteam.structurize.client.gui.WindowSelectRes;
import com.minecolonies.api.util.ItemStackUtils;
import com.minecolonies.core.network.messages.server.colony.building.AddMinimumStockToBuildingModuleMessage;
import com.minecolonies.core.network.messages.server.colony.building.RemoveMinimumStockFromBuildingModuleMessage;
import dev.afana.minecoloniesbeauty.stock.StockDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

public final class MinimumStockWindow extends AbstractModuleWindow<IMinimumStockModuleView> {
    final ScrollingList list;
    final IMinimumStockModuleView stock;
    List<Tuple<ItemStorage,Integer>> rows = List.of();
    private final String context;
    private List<String> order;
    private String snapshot = "";
    private int ticks;
    public MinimumStockWindow(IMinimumStockModuleView module) {
        super(module, ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/minimum_stock.xml"));
        stock = module; context = StockOrder.context(module); order = StockOrder.load(context);
        list = findPaneOfTypeByID("resourcesstock", ScrollingList.class);
        registerButton("addStock", button -> {
            if (!canEdit() || stock.hasReachedLimit()) return;
            new WindowSelectRes(this, Component.empty(), null,
                ItemStackUtils.allItemsPlusInventory(Minecraft.getInstance().player),
                (stack, qty) -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new AddMinimumStockToBuildingModuleMessage(buildingView, stack, qty)),
                true, Component.translatable("com.minecolonies.coremod.gui.scan.select.stack")).open();
        });
        registerButton("removeStock", button -> {
            if (!canEdit()) return;
            var item = rows.get(list.getListElementIndexByPane(button)).getA().getItemStack();
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new RemoveMinimumStockFromBuildingModuleMessage(buildingView,item,stock.getProducer().getRuntimeID()));
            stock.getStock().removeIf(entry -> entry.getA().equals(new ItemStorage(item)));
            refresh(true);
        });
        registerButton("editStock", button -> {
            if (canEdit()) new StockEditWindow(this, rows.get(list.getListElementIndexByPane(button))).open();
        });
        registerButton("moveStock", button -> StockDrag.begin(this, list.getListElementIndexByPane(button), button.getParent()));
    }
    boolean canEdit() {
        var player = Minecraft.getInstance().player;
        return player != null && buildingView.getColony().getPermissions().hasPermission(player, Action.MANAGE_HUTS);
    }
    String fingerprint() { return stock.getStock().stream().map(e -> StockOrder.key(e.getA().getItemStack())+":"+e.getB()).collect(java.util.stream.Collectors.joining("|")); }
    @Override public void onOpened() { super.onOpened(); refresh(true); }
    @Override public void onUpdate() { super.onUpdate(); if (++ticks % 10 == 0) refresh(false); }
    private void refresh(boolean force) {
        String next = fingerprint();
        if (!force && next.equals(snapshot)) return;
        snapshot = next;
        var entries = new LinkedHashMap<String,Tuple<ItemStorage,Integer>>();
        for (var entry : stock.getStock()) entries.put(StockOrder.key(entry.getA().getItemStack()),entry);
        order = StockDisplay.reconcile(order,new ArrayList<>(entries.keySet()));
        rows = order.stream().map(entries::get).toList();
        var add = findPaneOfTypeByID("addStock",Button.class);
        ((ButtonImage)add).setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_button_medium.png"));
        add.setEnabled(canEdit() && !stock.hasReachedLimit());
        add.setText(Component.literal(stock.hasReachedLimit() ? "Limit reached" : "Add item"));
        list.setDataProvider(new ScrollingList.DataProvider() {
            public int getElementCount() { return rows.size(); }
            public void updateElement(int index, Pane row) {
                if(row.findPaneByID("beautyBorder")==null){
                    Pane border=new Pane(){@Override public void drawSelf(BOGuiGraphics g,double x,double y){g.renderOutline(getX(),getY(),getWidth(),getHeight(),0xFF9C9277);}};
                    border.setID("beautyBorder");border.setSize(row.getWidth(),row.getHeight());border.disable();((View)row).addChild(border);
                }
                var entry = rows.get(index); var item = entry.getA().getItemStack();
                row.findPaneOfTypeByID("resourceIcon",ItemIcon.class).setItem(item.copyWithCount(1));
                row.findPaneOfTypeByID("resourceName",Text.class).setText(item.getHoverName());
                row.findPaneOfTypeByID("editStock",Button.class).setText(Component.literal(entry.getB()+ (entry.getB()==1?" stack":" stacks")));
                row.findPaneOfTypeByID("itemTotal",Text.class).setText(Component.literal("= " + StockDisplay.items(entry.getB(),item.getMaxStackSize()) + " items"));
                PaneBuilders.tooltipBuilder().hoverPane(row.findPaneByID("itemTotal"))
                    .append(Component.literal(entry.getB()+" stacks = "+StockDisplay.items(entry.getB(),item.getMaxStackSize())+" items")).build();
                row.findPaneOfTypeByID("editStock",Button.class).setEnabled(canEdit());
                row.findPaneOfTypeByID("removeStock",Button.class).setEnabled(canEdit());
                PaneBuilders.tooltipBuilder().hoverPane(row.findPaneByID("resourceName")).append(item.getHoverName()).build();
                PaneBuilders.tooltipBuilder().hoverPane(row.findPaneByID("editStock")).append(Component.literal("Edit number of stacks.")).build();
                PaneBuilders.tooltipBuilder().hoverPane(row.findPaneByID("moveStock")).append(Component.literal("Drag to reorder. Esc cancels.")).build();
            }
        });
    }
    void move(int from, int to) {
        if (from == to) return;
        var changed = new ArrayList<>(order);
        changed.add(to,changed.remove(from)); order = changed;
        StockOrder.save(context,order); refresh(true);
    }
}
