package dev.afana.minecoloniesbeauty.client.dining;

import com.ldtteam.blockui.BOGuiGraphics;
import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.controls.ItemIcon;
import com.ldtteam.blockui.controls.Tooltip;
import com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class DishTooltip extends Tooltip {
    private final ItemStack dish;
    private final List<DishRecipes.Preview> recipes;
    private final List<Component> lines;
    public DishTooltip(ItemIcon icon) {
        dish = icon.getItem().copy(); recipes = DishRecipes.find(dish);
        lines = new ArrayList<>();
        lines.add(Component.translatable("com.minecolonies.core.gui.restaurant.foodquality",
            com.minecolonies.api.util.FoodUtils.getBuildingLevelForFood(dish)));
        var original = icon.getModifiedItemStackTooltip();
        if (original.size() > 1) lines.addAll(original.subList(1, original.size()));
        setTextOld(lines);
    }
    public boolean matches(ItemStack stack) { return ItemStack.isSameItemSameComponents(dish, stack); }
    public boolean hasRecipe() { return !recipes.isEmpty(); }
    public static boolean applicable(ItemIcon icon) {
        if (!(icon.getWindow() instanceof RestaurantMenuModuleWindow) || icon.getItem() == null || icon.getItem().isEmpty()) return false;
        for (Pane parent = icon.getParent(); parent != null; parent = parent.getParent())
            if ("resources".equals(parent.getID()) || "resourcesstock".equals(parent.getID())) return true;
        return false;
    }
    @Override public void drawSelfLast(BOGuiGraphics graphics, double mx, double my) {
        if (recipes.isEmpty()) { super.drawSelfLast(graphics, mx, my); return; }
        var font = Minecraft.getInstance().font;
        long tick = System.currentTimeMillis() / 2000;
        var preview = recipes.get((int)(tick % recipes.size()));
        var title = font.split(lines.isEmpty() ? dish.getHoverName() : lines.get(0), 200);
        List<FormattedCharSequence> details = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) details.addAll(font.split(lines.get(i), 200));
        int rows = Math.max(1, (preview.inputs().size() + 2) / 3);
        int panelHeight = rows * 18 + 6;
        int recipeY = title.size() * 10 + 7;
        int width = Math.max(106, title.stream().mapToInt(font::width).max().orElse(0) + 8);
        width = Math.max(width, details.stream().mapToInt(font::width).max().orElse(0) + 8);
        int height = recipeY + panelHeight + details.size() * 10 + (recipes.size() > 1 ? 12 : 2) + 4;
        var screen = getWindow().getScreen();
        double scale = screen.getRenderScale();
        int x = (int)mx + 12, y = (int)my - 12;
        double absoluteX = screen.getAbsoluteMouseX() * screen.getVanillaGuiScale();
        double absoluteY = screen.getAbsoluteMouseY() * screen.getVanillaGuiScale();
        if (absoluteX + (width + 16) * scale > screen.getFramebufferWidth()) x = (int)mx - width - 12;
        y -= (int)Math.max(0, (absoluteY - 12 * scale + (height + 4) * scale - screen.getFramebufferHeight()) / scale);
        y += (int)Math.max(0, (4 - (absoluteY + (y - my) * scale)) / scale);
        // BlockUI item counts otherwise remain in the depth buffer above hover panes.
        graphics.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(256, Minecraft.ON_OSX);
        graphics.pose().pushPose(); graphics.pose().translate(x, y, 200);
        graphics.fill(-1, -1, width + 1, height + 1, 0xFF514474);
        graphics.fill(0, 0, width, height, 0xF0100010);
        int lineY = 4;
        for (var line : title) { graphics.drawString(font, line, 4, lineY, 0xFFFFFF, false); lineY += 10; }

        for (int i = 0; i < preview.inputs().size(); i++) {
            int sx = 7 + i % 3 * 18, sy = recipeY + 3 + i / 3 * 18;
            if (preview.grid()) {
                graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF444444);
                graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF100010);
            }
            var options = preview.inputs().get(i);
            if (!options.isEmpty()) item(graphics, options.get((int)(tick % options.size())), sx, sy);
        }
        graphics.drawString(font, ">", 65, recipeY + panelHeight / 2 - 4, 0xFFAAAAAA, false);
        item(graphics, preview.output(), 80, recipeY + panelHeight / 2 - 8);
        lineY = recipeY + panelHeight + 3;
        if (recipes.size() > 1) { graphics.drawString(font, "Recipe " + (tick % recipes.size() + 1) + "/" + recipes.size(), 4, lineY, 0xAAAAAA, false); lineY += 12; }
        for (var line : details) { graphics.drawString(font, line, 4, lineY, 0xFFFFFF, false); lineY += 10; }
        graphics.flush(); graphics.pose().popPose();
    }
    private void item(BOGuiGraphics graphics, ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y); graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
    }
}

