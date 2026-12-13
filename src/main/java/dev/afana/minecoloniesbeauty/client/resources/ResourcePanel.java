package dev.afana.minecoloniesbeauty.client.resources;

import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import static com.minecolonies.core.client.gui.modules.building.WindowBuilderResModule.*;

/** One list/search state, used both in the full scroll and as a non-modal overlay. */
public final class ResourcePanel {
    private static final int ROW_HEIGHT = 30;
    private static final net.minecraft.resources.ResourceLocation DELIVERY = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        "minecolonies", "textures/gui/citizen/delivery_16x16.png");
    private static final net.minecraft.resources.ResourceLocation PAPER = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
        "minecolonies", "textures/gui/builderhut/builder_paper_sketch.png");
    final ResourceScrollModel model;
    private final EditBox search;
    private int x, y, width, height, offset;
    private int paperX, paperY, paperWidth, paperHeight;
    private boolean pinned, dragging, captured;
    private boolean hasResources;
    private List<ResourceScrollModel.Row> filtered = List.of();
    private int listTop;
    private int visibleRows;

    public ResourcePanel(ResourceScrollModel model) {
        this.model = model;
        search = new EditBox(Minecraft.getInstance().font, 0, 0, 100, 18, tr("search"));
        search.setMaxLength(128);
        search.setHint(Component.literal("Search").withStyle(style -> style.withColor(0x888888)));
        search.setTextColor(0xE0E0E0);
        search.setTextColorUneditable(0x666655);
        search.setBordered(true);
        search.setResponder(value -> { offset = 0; refreshFilter(); });
    }
    void setQuery(String query) { search.setValue(query); }
    String query() { return search.getValue(); }
    public void layout(int x, int y, int width, int height, boolean pinned) {
        paperX = x; paperY = y; paperWidth = width; paperHeight = height;
        int insetX = (int) Math.round(Math.max(9, (int) Math.ceil(width * 0.08)) / 2.0);
        int insetY = (int) Math.round(Math.max(9, (int) Math.ceil(height * 0.035)) / 2.0);
        if (pinned) insetY += 3;
        this.x = x += insetX; this.y = y += insetY;
        this.width = width -= insetX * 2;
        // The sketch texture includes transparent pixels and a border at the bottom.
        // Clip rows and the scrollbar to the actual paper interior, not its image bounds.
        this.height = ResourceListLogic.paperContentBottom(paperY, paperHeight) - this.y;
        this.pinned = pinned;
        search.setX(x + 5);
        search.setY(y + 44);
        search.setWidth(width - 9);
        refreshFilter();
    }
    public void tick() {

        refreshFilter();
    }
    private void refreshFilter() {
        hasResources = !model.rows().isEmpty();
        search.visible = hasResources;
        search.active = hasResources;
        if (!hasResources) search.setFocused(false);
        filtered = model.rows().stream().filter(row -> ResourceListLogic.matches(row.name(), search.getValue())).toList();
        listTop = y + (hasResources ? 70 : 46);
        visibleRows = Math.max(1, (height - (listTop - y)) / ROW_HEIGHT);
        offset = ResourceListLogic.clampOffset(offset, filtered.size(), visibleRows);
    }
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshFilter();
        var font = Minecraft.getInstance().font;
        graphics.blit(PAPER, paperX, paperY, paperWidth, paperHeight, 0, 0, 190, 244, 190, 244);
        clipped(graphics, tr("title").getString(), x + 6, y + 6, width - (pinned ? 48 : 57), 0x303020);
        if (pinned) {
            button(graphics, x + width - 40, y + 3, 17, "+", mouseX, mouseY);
            button(graphics, x + width - 20, y + 3, 17, "×", mouseX, mouseY);
        } else button(graphics, x + width - 53, y + 3, 50, tr("pin").getString(), mouseX, mouseY);
        clipped(graphics, model.workerName(), x + 6, y + 21, width - 12, 0x303060);
        clipped(graphics, model.construction(), x + 6, y + 33, width - 12, 0x494331);
        if (hasResources) {
            search.render(graphics, mouseX, mouseY, partialTick);
        }
        if ((hasResources && filtered.isEmpty()) || (!hasResources && !pinned)) {
            graphics.drawWordWrap(font, tr(hasResources ? "no_matches" : "empty"),
                x + 8, listTop + 8, width - 16, 0x494331);
        }
        ResourceScrollModel.Row hovered = null;
        boolean hoveredIcon = false;
        graphics.enableScissor(x, listTop, x + width, y + height);
        for (int i = 0; i < visibleRows + 1 && offset + i < filtered.size(); i++) {
            var row = filtered.get(offset + i);
            int top = listTop + i * ROW_HEIGHT;
            boolean over = mouseY < y + height && inside(mouseX, mouseY, x + 3, top, width - 10, ROW_HEIGHT);
            if (over) graphics.fill(x + 3, top, x + width - 7, top + ROW_HEIGHT - 1, 0x33FFFFFF);
            graphics.renderItem(row.stack(), x + 4, top + 2);
            int color = switch (row.availability()) {
                case "DONT_HAVE" -> RED;
                case "NEED_MORE" -> ORANGE;
                case "HAVE_ENOUGH" -> DARKGREEN;
                default -> BLACK;
            };
            clipped(graphics, row.name(), x + 21, top + 3, width - 30, color);
            // Same three values as the original: negative shortage, builder stock / required.
            String shortage = row.missing() < 0 ? Integer.toString(row.missing()) : "";
            String stock = row.available() + " / " + row.required();
            String delivery = row.delivery() > 0 ? Integer.toString(row.delivery()) : "";
            int deliveryWidth = delivery.isEmpty() ? 0 : 18 + font.width(delivery) + 4;
            int valuesWidth = width - 10 - deliveryWidth;
            int stockLeft = x + valuesWidth / 2;
            if (delivery.isEmpty()) {
                clipped(graphics, shortage, x + width / 4 - font.width(shortage) / 2, top + 18, width / 3, color);
                clipped(graphics, stock, x + width * 2 / 3 - font.width(stock) / 2, top + 18, width / 2, color);
            } else {
                clipped(graphics, shortage, x + valuesWidth / 4 - font.width(shortage) / 2, top + 18, valuesWidth / 2, color);
                clipped(graphics, stock, stockLeft + Math.max(0, (valuesWidth / 2 - font.width(stock)) / 2),
                    top + 18, valuesWidth / 2, color);
            }
            if (!delivery.isEmpty()) {
                int deliveryX = x + width - 10 - deliveryWidth;
                graphics.blit(DELIVERY, deliveryX, top + 12, 0, 0, 16, 16, 16, 16);
                graphics.drawString(font, delivery, deliveryX + 18, top + 18, 0x008000, false);
            }
            graphics.renderOutline(x + 3, top, width - 10, ROW_HEIGHT, 0xFF000000);
            if (over) { hovered = row; hoveredIcon = inside(mouseX, mouseY, x + 4, top + 2, 16, 16); }
        }
        graphics.flush();
        graphics.disableScissor();
        if (filtered.size() > visibleRows) {
            int track = y + height - listTop;
            int thumb = Math.max(12, track * visibleRows / filtered.size());
            int thumbY = listTop + (track - thumb) * offset / (filtered.size() - visibleRows);
            graphics.fill(x + width - 5, listTop, x + width - 2, listTop + track, 0xFF303B4C);
            graphics.fill(x + width - 5, thumbY, x + width - 2, thumbY + thumb, 0xFFB8C6DB);
        }
        if (hovered != null) {
            if (hoveredIcon) graphics.renderTooltip(font, hovered.stack(), mouseX, mouseY);
            else {
                List<Component> tooltip = ResourceTooltips.details(hovered.stack(), hovered.required(), hovered.available(), hovered.inventory(), hovered.delivery());
                graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
            }
        } else if (inside(mouseX, mouseY, x + width - (pinned ? 40 : 53), y + 3, pinned ? 37 : 50, 16)) {
            graphics.renderTooltip(font, tr(pinned ? "pinned_help" : "pin_help"), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, x + 6, y + 21, width - 12, 24)) {
            graphics.renderComponentTooltip(font, List.of(Component.literal(model.workerName()),
                Component.literal(model.construction())), mouseX, mouseY);
        }
    }
    private static void clipped(GuiGraphics graphics, String text, int x, int y, int width, int color) {
        var font = Minecraft.getInstance().font;
        String shown = font.width(text) <= width ? text : font.plainSubstrByWidth(text, Math.max(0, width - font.width("…"))) + "…";
        graphics.drawString(font, shown, x, y, color, false);
    }
    private static void button(GuiGraphics g, int x, int y, int width, String label, int mx, int my) {
        g.fill(x, y, x + width, y + 16, inside(mx, my, x, y, width, 16) ? 0xFFDFCB9B : 0xFFC1A778);
        g.renderOutline(x, y, width, 16, 0xFF75603C);
        g.drawString(Minecraft.getInstance().font, label, x + (width - Minecraft.getInstance().font.width(label)) / 2, y + 4, 0x302918, false);
    }
    public boolean contains(double mx, double my) { return inside(mx, my, x, y, width, height); }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    public boolean click(double mx, double my, int button) {
        if (!contains(mx, my)) { search.setFocused(false); return false; }
        captured = true;
        if (button != 0) return true;
        if (inside(mx, my, x + width - (pinned ? 20 : 53), y + 3, pinned ? 17 : 50, 16)) {
            if (pinned) ResourceScrollEvents.unpin(); else ResourceScrollEvents.pin(this);
            return true;
        }
        if (pinned && inside(mx, my, x + width - 40, y + 3, 17, 16)) {
            ResourceScrollEvents.expand(this);
            return true;
        }
        search.setFocused(hasResources && search.isMouseOver(mx, my));
        if (search.isFocused()) search.mouseClicked(mx, my, button);
        if (filtered.size() > visibleRows && inside(mx, my, x + width - 8, listTop, 8, y + height - listTop)) {
            dragging = true;
            drag(mx, my);
        }
        return true;
    }
    public boolean drag(double mx, double my) {
        if (dragging) {
            double fraction = Math.max(0, Math.min(1, (my - listTop) / (y + height - listTop)));
            offset = ResourceListLogic.clampOffset((int) Math.round(fraction * (filtered.size() - visibleRows)), filtered.size(), visibleRows);
        }
        return captured;
    }
    public boolean release(double mx, double my) {
        boolean consumed = captured;
        captured = false; dragging = false;
        return consumed;
    }
    public boolean scroll(double mx, double my, double delta) {
        if (!contains(mx, my)) return false;
        offset = ResourceListLogic.clampOffset(offset - (int) Math.signum(delta) * 3, filtered.size(), visibleRows);
        return true;
    }
    public boolean key(int key, int scanCode, int modifiers) {
        if (!search.isFocused()) return false;
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) search.setFocused(false);
        else search.keyPressed(key, scanCode, modifiers);
        return true; // Do not let typing trigger inventory hotkeys or close a chest.
    }
    public boolean character(char code, int modifiers) {
        if (!search.isFocused()) return false;
        search.charTyped(code, modifiers);
        return true;
    }
    public boolean focused() { return search.isFocused(); }
    public void blur() { search.setFocused(false); dragging = false; captured = false; }
    static Component tr(String key, Object... args) {
        return Component.translatable("polishedminecolonies.resources." + key, args);
    }
}


