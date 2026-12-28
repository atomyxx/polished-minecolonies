package dev.afana.minecoloniesbeauty.client.recipes;

import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import dev.afana.minecoloniesbeauty.recipes.TeachingPlan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.BitSet;
import java.util.List;
import java.util.function.Consumer;

final class TeachingReview extends Screen {
    private static final ResourceLocation PAPER = ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_paper.png");

    static void returnToList(AbstractContainerScreen<?> editor, CraftingModuleView module) {
        var mc = Minecraft.getInstance();
        if (mc.screen != editor || mc.player == null || mc.player.containerMenu != editor.getMenu()) return;
        editor.onClose();
        if (mc.screen == null) module.getWindow().open();
    }

    record Row(ItemStack output, List<ItemStack> inputs, int gridWidth) {}
    private final ItemStack target;
    private final List<Row> rows;
    private final int free;
    private final boolean finalKnown;
    private final BitSet selected = new BitSet();
    private final Consumer<BitSet> submit;
    private int first, count, left, top, panelWidth;
    private Button done;

    TeachingReview(ItemStack target, List<Row> rows, int free, boolean finalKnown, Consumer<BitSet> submit) {
        super(target.getHoverName());
        this.target = target.copy();
        this.rows = rows;
        this.free = Math.max(0, free);
        this.finalKnown = finalKnown;
        this.submit = submit;
        selected.set(0, rows.size());
    }

    private int cost() { return TeachingPlan.slots(selected, finalKnown); }

    @Override protected void init() {
        panelWidth = Math.min(232, width - 16);
        left = (width - panelWidth) / 2;
        count = Math.min(rows.size(), Math.max(1, (height - 116) / 23));
        first = Math.min(first, rows.size() - count);
        top = (height - count * 23 - 100) / 2;
        for (int i = 0; i < count; i++) {
            int index = i + first;
            Row row = rows.get(index);
            int y = top + 39 + i * 23;
            var box = Checkbox.builder(Component.empty(), font).pos(left + 7, y)
                .selected(selected.get(index)).onValueChange((button, checked) -> {
                    selected.set(index, checked);
                    refresh();
                }).build();
            box.setWidth(panelWidth - 14);
            box.setHeight(20);
            box.setMessage(row.output.getHoverName());
            addRenderableWidget(box);
        }
        int y = top + count * 23 + 72;
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
            .bounds(left + 6, y, panelWidth / 2 - 8, 20).build());
        done = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            if (minecraft.screen != this || !b.active) return;
            b.active = false;
            onClose();
            submit.accept((BitSet)selected.clone());
        }).bounds(width / 2 + 2, y, panelWidth / 2 - 8, 20).build());
        refresh();
    }

    private void refresh() { done.active = cost() > 0 && cost() <= free; }
    @Override public void onClose() { minecraft.popGuiLayer(); }
    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double delta) {
        int next = Math.max(0, Math.min(rows.size() - count, first - (int)Math.signum(delta)));
        if (next != first) { first = next; rebuildWidgets(); }
        return true;
    }

    @Override public void render(GuiGraphics g, int x, int y, float tick) {
        renderTransparentBackground(g);
        g.blit(PAPER, left - 3, top - 4, panelWidth + 6, count * 23 + 108, 8, 5, 176, 230, 192, 240);
        String name = title.getString();
        int available = panelWidth - 36;
        boolean shortened = font.width(name) > available;
        if (shortened) name = font.plainSubstrByWidth(name, available - font.width("...")) + "...";
        int iconX = (width - font.width(name) - 20) / 2;
        g.renderItem(target, iconX, top + 4);
        g.drawString(font, name, iconX + 20, top + 8, 0x302417, false);
        String range = count < rows.size() ? " (" + (first + 1) + "-" + (first + count) + "/" + rows.size() + ")" : "";
        centered(g, "Missing intermediate recipes" + range, top + 23, 0x60492F);
        g.hLine(left + 7, left + panelWidth - 8, top + 34, 0x998B7049);
        for (int i = 0; i < count; i++) {
            var stack = rows.get(i + first).output;
            int rowY = top + 41 + i * 23;
            g.renderItem(stack, left + 33, rowY);
            g.drawString(font, font.plainSubstrByWidth(stack.getHoverName().getString(), panelWidth - 64),
                left + 55, rowY + 4, selected.get(i + first) ? 0x251B12 : 0x867C70, false);
        }
        int needed = cost();
        String text;
        if (needed > free) {
            text = "Needs " + needed + (needed == 1 ? " slot" : " slots") + ", " + free + " available";
        } else if (free == 1) {
            text = needed == 1 ? "Uses the last available slot" : "Uses no slots";
        } else {
            text = "Uses " + needed + " of " + free + " available slots";
        }
        g.hLine(left + 7, left + panelWidth - 8, top + 40 + count * 23, 0x998B7049);
        centered(g, text, top + 52 + count * 23, needed > free ? 0xAA1717 : 0x285321);
        // Screen.render would blur the panel again before drawing the controls.
        for (var widget : renderables) widget.render(g, x, y, tick);
        int offset = y - top - 39;
        if (x >= left + 7 && x < left + panelWidth - 7 && offset >= 0 && offset < count * 23 && offset % 23 < 20)
            renderRecipe(g, rows.get(first + offset / 23), x, y);
        if (shortened && x >= iconX && x < iconX + 20 + font.width(name) && y >= top + 4 && y < top + 20)
            g.renderTooltip(font, title, x, y);
    }

    private void renderRecipe(GuiGraphics g, Row row, int mouseX, int mouseY) {
        var lines = font.split(row.output.getHoverName(), Math.min(200, width - 20));
        int w = Math.max(106, lines.stream().mapToInt(font::width).max().orElse(0) + 12);
        int start = lines.size() * 10 + 10;
        int h = start + Math.max(1, row.gridWidth) * 18 + 6;
        int x = mouseX + w + 16 <= width ? mouseX + 12 : mouseX - w - 12;
        int y = Math.max(4, Math.min(mouseY - 12, height - h - 4));
        g.flush();
        g.pose().pushPose();
        g.pose().translate(Math.max(4, Math.min(x, width - w - 4)), y, 400);
        g.fill(-1, -1, w + 1, h + 1, 0xFF514474);
        g.fill(0, 0, w, h, 0xF0100010);
        for (int i = 0; i < lines.size(); i++)
            g.drawString(font, lines.get(i), 6, 5 + i * 10, 0xFFFFFF, false);
        int mid = start + Math.max(1, row.gridWidth) * 9;
        if (row.gridWidth == 0) {
            item(g, row.inputs.get(0), 7, mid - 8);
            g.drawString(font, "+", 30, mid - 4, 0xAAAAAA, false);
            item(g, row.inputs.get(1), 43, mid - 8);
        } else {
            for (int i = 0; i < row.inputs.size(); i++) {
                int sx = 7 + i % row.gridWidth * 18;
                int sy = start + 1 + i / row.gridWidth * 18;
                g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF444444);
                g.fill(sx, sy, sx + 16, sy + 16, 0xFF100010);
                item(g, row.inputs.get(i), sx, sy);
            }
        }
        int arrow = row.gridWidth == 2 ? 48 : 66;
        g.drawString(font, ">", arrow, mid - 4, 0xAAAAAA, false);
        item(g, row.output, arrow + 15, mid - 8);
        g.flush();
        g.pose().popPose();
    }

    private void item(GuiGraphics g, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        g.renderItem(stack, x, y);
        g.renderItemDecorations(font, stack, x, y);
    }

    private void centered(GuiGraphics g, String text, int y, int color) {
        String line = font.plainSubstrByWidth(text, panelWidth - 16);
        g.drawString(font, line, (width - font.width(line)) / 2, y, color, false);
    }
}
