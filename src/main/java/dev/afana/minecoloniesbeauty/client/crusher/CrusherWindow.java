package dev.afana.minecoloniesbeauty.client.crusher;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.core.client.gui.AbstractModuleWindow;
import com.minecolonies.core.client.gui.modules.building.SettingsModuleWindow;
import com.minecolonies.core.colony.buildings.moduleviews.SettingsModuleView;
import dev.afana.minecoloniesbeauty.composter.StockInput;
import dev.afana.minecoloniesbeauty.crusher.CrusherNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.lang.ref.WeakReference;
import java.util.*;

public final class CrusherWindow extends AbstractModuleWindow<SettingsModuleView> {
    private static WeakReference<CrusherWindow> current = new WeakReference<>(null);
    private List<CrusherNetwork.Row> rows = List.of(), filtered = List.of();
    private final Map<String, String> drafts = new HashMap<>();
    private final Map<String, Integer> timers = new HashMap<>();
    private final Map<TextField, String> bindings = new WeakHashMap<>();
    private final ScrollingList list;
    private final TextField general;
    private boolean updating, loaded;
    private int refreshTicks;

    public CrusherWindow(SettingsModuleView module) {
        super(module, ResourceLocation.fromNamespaceAndPath("polishedminecolonies", "gui/crusher.xml"));
        list = findPaneOfTypeByID("recipes", ScrollingList.class);
        general = findPaneOfTypeByID("general", TextField.class); general.disable();
        general.setHandler(field -> edit("", field));
        com.ldtteam.blockui.PaneBuilders.tooltipBuilder().hoverPane(findPaneByID("generalRow")).build()
            .setText(Component.literal("Per-item values override this default."));
        registerButton("toggle", button -> {
            if (!loaded) return;
            var row = filtered.get(list.getListElementIndexByPane(button));
            send(2, row.id(), row.enabled() ? 0 : 1);
        });
        list.setDataProvider(new ScrollingList.DataProvider() {
            @Override public int getElementCount() { return filtered.size(); }
            @Override public void updateElement(int index, Pane pane) {
                var row = filtered.get(index);
                pane.findPaneOfTypeByID("inputIcon", ItemIcon.class).setItem(row.input());
                pane.findPaneOfTypeByID("outputIcon", ItemIcon.class).setItem(row.output());
                var button = pane.findPaneOfTypeByID("toggle", Button.class);
                button.setText(Component.literal(row.enabled() ? "On" : "Off")); button.setEnabled(loaded);
                TextField field = pane.findPaneOfTypeByID("reserve", TextField.class);
                if (!row.id().equals(bindings.put(field, row.id()))) {
                    if (field.isFocus()) Pane.clearFocus();
                    field.setTextColor(0xFFFFFF);
                }
                updating = true;
                if (!field.isFocus()) field.setText(drafts.getOrDefault(row.id(), StockInput.display(row.reserve())));
                updating = false;
                boolean active = loaded && row.enabled();
                if (!active && field.isFocus()) Pane.clearFocus();
                field.setEnabled(active);
                field.setHandler(input -> { if (active) edit(row.id(), input); });
            }
        });
    }
    @Override public void onOpened() { super.onOpened(); current = new WeakReference<>(this); send(0, "", 0); }
    private void edit(String id, TextField field) {
        if (updating || !loaded) return;
        try {
            int value = StockInput.parse(field.getText());
            if (id.isEmpty() && value < 0) throw new IllegalArgumentException();
            drafts.put(id, field.getText()); timers.put(id, 10); field.setTextColor(0xFFFFFF);
        } catch (IllegalArgumentException error) { timers.remove(id); drafts.remove(id); field.setTextColor(0xFF5555); }
    }
    private void send(int op, String id, int value) {
        CrusherNetwork.CHANNEL.sendToServer(new CrusherNetwork.Edit(buildingView.getID(), op, id, value));
    }
    private void commit(String id) {
        if (drafts.containsKey(id)) send(id.isEmpty() ? 1 : 3, id, StockInput.parse(drafts.get(id)));
    }
    private void flush() { for (String id : List.copyOf(timers.keySet())) { timers.remove(id); commit(id); } }
    @Override public void onClosed() { flush(); super.onClosed(); }
    @Override public void onUpdate() {
        super.onUpdate();
        for (String id : List.copyOf(timers.keySet())) {
            int remaining = timers.get(id) - 1;
            if (remaining <= 0) { timers.remove(id); commit(id); } else timers.put(id, remaining);
        }
        if (++refreshTicks >= 100 && !(Pane.getFocus() instanceof TextField)) { refreshTicks = 0; send(0, "", 0); }
    }
    private void filter() {
        filtered = rows;
        list.refreshElementPanes();
    }
    public static void receive(CrusherNetwork.Snapshot snapshot) {
        var window = current.get(); var mc = Minecraft.getInstance();
        if (window == null || mc.level == null || !snapshot.dimension().equals(mc.level.dimension().location())
            || !snapshot.pos().equals(window.buildingView.getID())) return;
        if (!snapshot.enabled()) {
            window.loaded = false; window.drafts.clear(); window.timers.clear();
            if (mc.screen == window.getScreen()) new SettingsModuleWindow(window.moduleView).open();
            return;
        }
        window.loaded = true; window.rows = snapshot.rows();
        window.drafts.entrySet().removeIf(entry -> {
            if (window.timers.containsKey(entry.getKey())) return false;
            if (!snapshot.accepted()) return true;
            int value = entry.getKey().isEmpty() ? snapshot.general() : snapshot.rows().stream()
                .filter(row -> row.id().equals(entry.getKey())).map(CrusherNetwork.Row::reserve).findFirst().orElse(-1);
            return StockInput.parse(entry.getValue()) == value;
        });
        window.updating = true;
        if (!window.general.isFocus()) window.general.setText(window.drafts.getOrDefault("", Integer.toString(snapshot.general())));
        window.general.enable(); window.updating = false;
        window.findPaneOfTypeByID("status", Text.class).setText(Component.literal(snapshot.accepted() ? "" : "Not saved: permission or value rejected."));
        window.filter();
    }
}
