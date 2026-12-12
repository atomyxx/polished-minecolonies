package dev.afana.minecoloniesbeauty.client.composter;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.Button;
import com.ldtteam.blockui.controls.ItemIcon;
import com.ldtteam.blockui.controls.Text;
import com.ldtteam.blockui.controls.TextField;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.api.colony.buildings.modules.IItemListModuleView;
import com.minecolonies.core.client.gui.modules.building.ItemListModuleWindow;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingComposter;
import dev.afana.minecoloniesbeauty.composter.ComposterNetwork;
import dev.afana.minecoloniesbeauty.composter.StockRules;
import dev.afana.minecoloniesbeauty.composter.StockInput;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

public final class ComposterWindow extends ItemListModuleWindow {
    private static WeakReference<ComposterWindow> current = new WeakReference<>(null);
    private final Map<String, Integer> overrides = new HashMap<>();
    private final Map<TextField, String> bindings = new java.util.WeakHashMap<>();
    private final Map<String, String> drafts = new HashMap<>();
    private final Map<String, Integer> timers = new HashMap<>();
    private boolean updatingField;
    private boolean loaded, enabled;
    private int refreshTicks;
    private final TextField general;
    private int generalTimer;
    private Integer generalDraft;
    public ComposterWindow(IItemListModuleView module) {
        super(module, ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/composter.xml"));
        general=findPaneOfTypeByID("general",TextField.class);
        general.setHandler(field -> {
            if(updatingField)return;
            try {
                int value=StockInput.parse(field.getText());
                if(value<0)throw new IllegalArgumentException();
                generalDraft=value;generalTimer=10;field.setTextColor(0xFFFFFF);
            } catch(IllegalArgumentException invalid) {
                generalDraft=null;generalTimer=0;field.setTextColor(0xFF5555);
            }
        });
        com.ldtteam.blockui.PaneBuilders.tooltipBuilder().hoverPane(findPaneByID("generalRow"))
            .append(Component.literal("Per-item values override this default.")).build();
        registerButton("switch", button -> {
            var item = currentDisplayedList.get(resourceList.getListElementIndexByPane(button));
            if (moduleView.isAllowedItem(item)) moduleView.removeItem(item); else moduleView.addItem(item);
            resourceList.refreshElementPanes();
        });
    }
    public static void receive(ComposterNetwork.Snapshot snapshot) {
        var window = current.get(); var mc = Minecraft.getInstance();
        if (window == null || mc.level == null || !snapshot.dimension().equals(mc.level.dimension().location())
            || !snapshot.pos().equals(window.buildingView.getID())) return;
        window.overrides.clear(); window.overrides.putAll(snapshot.values());
        window.loaded = true; window.enabled = snapshot.enabled();
        if (!snapshot.accepted()) window.drafts.keySet().removeIf(id -> !window.timers.containsKey(id));
        window.status(!snapshot.enabled() ? "Disabled by the server." : snapshot.accepted()
            ? "" : "Not saved: permission or value rejected.");
        if (snapshot.accepted()) window.drafts.entrySet().removeIf(entry -> {
            try { return !window.timers.containsKey(entry.getKey()) && StockInput.parse(entry.getValue()) == snapshot.values().getOrDefault(entry.getKey(), -1); }
            catch (IllegalArgumentException ignored) { return false; }
        });
        window.resourceList.refreshElementPanes();
    }
    @Override public void onOpened() {
        current = new WeakReference<>(this);
        super.onOpened();
        layoutFooter();
        findPaneOfTypeByID("desc", Text.class).setText(Component.literal("Compostable items"));
        var mc = Minecraft.getInstance();
        if (mc.getConnection() == null || !ComposterNetwork.CHANNEL.isRemotePresent(mc.getConnection().getConnection())) {
            status("Requires MineColonies Beauty Addon on the server."); return;
        }
        status("Loading per-item reserves...");
        query();
    }
    private void query() {
        ComposterNetwork.CHANNEL.sendToServer(new ComposterNetwork.Edit(buildingView.getID(), false, "", -1));
    }
    @Override public void onUpdate() {
        super.onUpdate();
        layoutFooter();
        for (String id : java.util.List.copyOf(timers.keySet())) {
            int ticks = timers.get(id) - 1;
            if (ticks <= 0) { timers.remove(id); commit(id); } else timers.put(id, ticks);
        }
        var settings = buildingView.getModuleViewByType(com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView.class);
        general.setEnabled(settings!=null && settings.getSetting(BuildingComposter.MIN)!=null
            && Minecraft.getInstance().player!=null && buildingView.getColony().getPermissions()
                .hasPermission(Minecraft.getInstance().player,com.minecolonies.api.colony.permissions.Action.MANAGE_HUTS));
        if(generalTimer>0 && --generalTimer==0)commitGeneral();
        if(settings!=null && settings.getSetting(BuildingComposter.MIN)!=null && !general.isFocus() && generalTimer==0) {
            updatingField=true;general.setText(Integer.toString(settings.getSetting(BuildingComposter.MIN).getValue()));updatingField=false;
        }
        // Keep other players' changes visible without sending packets for every keystroke.
        if (loaded && ++refreshTicks >= 100 && !(Pane.getFocus() instanceof TextField)) {
            refreshTicks = 0; query();
        }
    }
    @Override protected void updateResourceList() {
        resourceList.setDataProvider(new ScrollingList.DataProvider() {
            @Override public int getElementCount() { return currentDisplayedList.size(); }
            @Override public void updateElement(int index, Pane row) {
                var item = currentDisplayedList.get(index);
                String id = BuiltInRegistries.ITEM.getKey(item.getItem()).toString();
                row.findPaneOfTypeByID("resourceIcon", ItemIcon.class).setItem(item.getItemStack());
                row.findPaneOfTypeByID("resourceName", Text.class).setText(item.getItemStack().getHoverName());
                row.findPaneOfTypeByID("switch", Button.class).setText(Component.literal(moduleView.isAllowedItem(item) ? "On" : "Off"));
                TextField field = row.findPaneOfTypeByID("reserve", TextField.class);
                if (!id.equals(bindings.put(field, id))) {
                    if (field.isFocus()) Pane.clearFocus();
                    field.setTextColor(0xFFFFFF);
                }
                // Never replace a number currently being edited with a periodic refresh.
                updatingField = true;
                if (!field.isFocus()) field.setText(drafts.getOrDefault(id, StockInput.display(overrides.getOrDefault(id, -1))));
                updatingField = false;
                boolean active = loaded && enabled && moduleView.isAllowedItem(item);
                if (!active && field.isFocus()) Pane.clearFocus();
                field.setEnabled(active);
                field.setHandler(input -> {
                    if (updatingField || !active) return;
                    try {
                        StockInput.parse(input.getText());
                        drafts.put(id, input.getText()); timers.put(id, 10);
                        input.setTextColor(0xFFFFFF);
                    } catch (IllegalArgumentException exception) {
                        timers.remove(id); drafts.remove(id);
                        input.setTextColor(0xFF5555);
                    }
                });
            }
        });
    }
    private void commit(String id) {
        if (!loaded || !enabled || !drafts.containsKey(id)) return;
        int value = StockInput.parse(drafts.get(id));
        if (value != overrides.getOrDefault(id, -1)) send(id, value); else drafts.remove(id);
    }
    @Override public void onClosed() {
        if(generalTimer>0)commitGeneral();
        for (String id : java.util.List.copyOf(timers.keySet())) { timers.remove(id); commit(id); }
        super.onClosed();
    }
    private void commitGeneral() {
        generalTimer=0;
        var settings=buildingView.getModuleViewByType(com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView.class);
        if(generalDraft==null || settings==null || !general.isEnabled())return;
        var setting=settings.getSetting(BuildingComposter.MIN);
        if(setting!=null && setting.getValue()!=generalDraft.intValue()) {
            setting.setValue(generalDraft);settings.trigger(BuildingComposter.MIN);
        }
        generalDraft=null;
    }
    private void send(String item, int value) {
        status("Saving...");
        ComposterNetwork.CHANNEL.sendToServer(new ComposterNetwork.Edit(buildingView.getID(), true, item, value));
    }
    private void status(String value) { findPaneOfTypeByID("status", Text.class).setText(Component.literal(value)); }

    private void layoutFooter() {
        // Optional buttons injected by other addons: preserve their handlers without depending on those mods.
        Pane toggle = findPaneByID("toggleInCurrent");
        Pane reset = findPaneByID("resetInCurrent");
        boolean extra = toggle != null || reset != null;
        for (Pane pane : new Pane[] {toggle, reset}) {
            if (pane == null) continue;
            pane.setPosition(pane == toggle ? 13 : 97, 202); pane.setSize(80, 16);
            if (pane instanceof Button button) button.setTextScale(0.65);
        }
        int height = extra ? 99 : 113;
        if (resourceList.getHeight() != height) resourceList.setSize(164, height);
        findPaneByID("status").setPosition(13, extra ? 183 : 197);
    }
}
