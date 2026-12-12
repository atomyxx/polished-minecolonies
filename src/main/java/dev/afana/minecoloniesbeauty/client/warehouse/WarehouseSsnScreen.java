package dev.afana.minecoloniesbeauty.client.warehouse;

import com.lothrazar.storagenetwork.block.inventory.ScreenNetworkInventory;
import dev.afana.minecoloniesbeauty.warehouse.WarehouseSsnMenu;
import dev.afana.minecoloniesbeauty.ClientConfig;
import com.lothrazar.storagenetwork.api.EnumSortType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The unmodified SSN inventory screen is the content; MineColonies draws its actual sidebar around it. */
public final class WarehouseSsnScreen extends ScreenNetworkInventory implements WarehouseInventoryScreenMarker {
    private com.ldtteam.blockui.BOScreen frame;
    private WarehouseInventoryWindow window;
    private final WarehouseSsnMenu warehouse;
    private int frameMouseX = -1, frameMouseY = -1;
    public WarehouseSsnScreen(com.lothrazar.storagenetwork.block.inventory.ContainerNetworkInventory menu, Inventory inventory, Component title) {
        super(menu, inventory, title); warehouse = (WarehouseSsnMenu) menu;
        setSort(EnumSortType.valueOf(ClientConfig.WAREHOUSE_SORT.get()));
        setDownwards(ClientConfig.WAREHOUSE_DOWNWARDS.get());
        setJeiSearchSynced(ClientConfig.WAREHOUSE_JEI_SYNC.get());
        setAutoFocus(ClientConfig.WAREHOUSE_AUTO_FOCUS.get());
    }
    @Override public void syncDataToServer() {
        // SSN normally writes these to a placed inventory block. Our virtual inventory
        // is recreated on every open, so persist its presentation preferences locally.
        ClientConfig.WAREHOUSE_SORT.set(getSort().name());
        ClientConfig.WAREHOUSE_DOWNWARDS.set(getDownwards());
        ClientConfig.WAREHOUSE_JEI_SYNC.set(isJeiSearchSynced());
        ClientConfig.WAREHOUSE_AUTO_FOCUS.set(getAutoFocus());
        ClientConfig.SPEC.save();
    }
    @Override public void init() {
        int actualWidth=minecraft.getWindow().getGuiScaledWidth(),actualHeight=minecraft.getWindow().getGuiScaledHeight();
        var building = com.minecolonies.api.colony.IColonyManager.getInstance().getBuildingView(minecraft.level.dimension(), warehouse.warehousePos);
        if (building != null) {
            window = new WarehouseInventoryWindow(building, false);
            frame = window.getScreen(); frame.init(minecraft, actualWidth, actualHeight); frame.tick();
            // Preserve SSN native layout and render it over the standard book.
        }
        width=actualWidth;height=actualHeight;
        super.init();
    }
    @Override public void renderBackground(GuiGraphics graphics,int mx,int my,float partial) {
        if (frame != null) {
            graphics.flush();
            WarehouseFramePass.render(frame, graphics, frameMouseX, frameMouseY, 0, false);
            graphics.flush();
            com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
        }
        else super.renderBackground(graphics,mx,my,partial);
    }
    @Override public void render(GuiGraphics graphics, int mx, int my, float partialTick) {
        frameMouseX = mx; frameMouseY = my;
        super.render(graphics, mx, my, partialTick);
        graphics.flush();
        if (frame != null) {
            graphics.flush();
            com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
            WarehouseFramePass.render(frame, graphics, mx, my, partialTick, true);
        }
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (frame != null && (x < leftPos || x >= leftPos + imageWidth || y < topPos || y >= topPos + imageHeight)) {
            boolean handled = frame.mouseClicked(x, y, button);
            if (minecraft.screen != this) {
                var next = minecraft.screen;
                double cursorX=minecraft.mouseHandler.xpos(),cursorY=minecraft.mouseHandler.ypos();
                minecraft.player.closeContainer();
                minecraft.setScreen(next);
                org.lwjgl.glfw.GLFW.glfwSetCursorPos(minecraft.getWindow().getWindow(),cursorX,cursorY);
                return true;
            }
            if (handled) return true;
        }
        return super.mouseClicked(x, y, button);
    }
    @Override public void containerTick() { super.containerTick(); if (frame != null) frame.tick(); }
    @Override public void removed() { if (frame != null) frame.removed(); super.removed(); }
}


