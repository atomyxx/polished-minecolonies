package dev.afana.minecoloniesbeauty.client.resources;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.ButtonImage;
import com.ldtteam.blockui.controls.TextFieldVanilla;
import com.ldtteam.blockui.views.ScrollingList;
import com.minecolonies.core.client.gui.WindowResourceList;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingBuilder;
import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/** Keeps the original XML, row renderer, textures, progress and warehouse/delivery icons. */
public final class ClassicResourceWindow extends WindowResourceList {
    private final ResourceScrollModel model;
    private TextFieldVanilla search;
    private ScrollingList list;
    private String query = "";
    private final Map<Pane, com.ldtteam.blockui.controls.AbstractTextElement> tooltips = new java.util.WeakHashMap<>();
    private ClassicResourceWindow(BuildingBuilder.View builder, Map<String, Integer> warehouse) throws ReflectiveOperationException {
        super(builder, warehouse);
        model = new ResourceScrollModel(this);
    }
    static ClassicResourceWindow from(WindowResourceList source) throws ReflectiveOperationException {
        var data = new ResourceScrollModel(source);
        return new ClassicResourceWindow(data.builder(), data.warehouse());
    }
    @Override public void onOpened() {
        super.onOpened();
        model.alreadyOpened();
        list = findPaneOfTypeByID("resources", ScrollingList.class);
        if (search == null) {
            search = new TextFieldVanilla(); search.setPosition(15, 60); search.setSize(160, 18);
            search.setID("beautySearch");
            search.setMaxTextLength(128); search.putInside(this);
            search.setHandler(field -> { query = field.getText(); list.setScrollY(0); list.refreshElementPanes(); });
            var pin = new ButtonImage(); pin.setPosition(5, 3); pin.setSize(22, 15);
            pin.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_button_very_small.png"));
            pin.setTextOffset(1, 1); pin.setTextRenderBox(20, 13);
            pin.setText(Component.literal("←")); pin.setTextScale(1.0); pin.setTextColor(0);
            pin.setHandler(button -> {
                var panel = new ResourcePanel(model); panel.setQuery(query);
                ResourceScrollEvents.pin(panel);
            }); pin.putInside(this);
            com.ldtteam.blockui.PaneBuilders.tooltipBuilder().hoverPane(pin).build()
                .setText(Component.translatable("polishedminecolonies.resources.pin_help"));
        }
        search.setText(query);
        try {
            var field = ScrollingList.class.getDeclaredField("dataProvider"); field.setAccessible(true);
            var original = (ScrollingList.DataProvider) field.get(list);
            list.setDataProvider(new ScrollingList.DataProvider() {
                private List<Integer> indices() {
                    var rows = model.originalRows();
                    return IntStream.range(0, rows.size()).filter(i -> ResourceListLogic.matches(
                        rows.get(i).getItemStack().getHoverName().getString(), query)).boxed().toList();
                }
                @Override public int getElementCount() { return indices().size(); }
                @Override public void updateElement(int index, Pane row) {
                    var visible = indices();
                    if (index < visible.size()) {
                        int sourceIndex = visible.get(index);
                        original.updateElement(sourceIndex, row);
                        var resource = model.originalRows().get(sourceIndex);
                        var tip = tooltips.computeIfAbsent(row, pane -> {
                            var tooltip = new ResourceRowTooltip(pane.findPaneOfTypeByID("resourceIcon", com.ldtteam.blockui.controls.ItemIcon.class));
                            pane.setHoverPane(tooltip); return tooltip;
                        });
                        tip.setText(ResourceTooltips.details(resource.getItemStack(), resource.getAmount(), resource.getAvailable(),
                            resource.getPlayerAmount(), resource.getAmountInDelivery()).stream().map(Component::copy).toList());
                    }
                }
            });
        } catch (ReflectiveOperationException exception) { throw new IllegalStateException(exception); }
        layoutSearch();
    }
    private void layoutSearch() {
        if (search == null) return;
        boolean show = !model.originalRows().isEmpty();
        search.setVisible(show); search.setEnabled(show);
        if (!show && search.isFocus()) Pane.clearFocus();
        int targetY = show ? 82 : 60;
        if (list.getY() != targetY) {
            list.setPosition(13, targetY);
            list.setSize(164, show ? 152 : 174);
        }
    }
    @Override public void onUpdate() { super.onUpdate(); layoutSearch(); }
    void setQuery(String value) { query = value; if (search != null) search.setText(value); }
    public List<Component> itemDetails(net.minecraft.world.item.ItemStack stack) {
        return model.originalRows().stream().filter(row -> net.minecraft.world.item.ItemStack.isSameItemSameComponents(row.getItemStack(), stack))
            .findFirst().map(row -> ResourceTooltips.details(row.getItemStack(), row.getAmount(), row.getAvailable(),
                row.getPlayerAmount(), row.getAmountInDelivery())).orElse(null);
    }
}


