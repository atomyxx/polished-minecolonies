package dev.afana.minecoloniesbeauty.client.warehouse;
import com.ldtteam.blockui.BOScreen;
import com.ldtteam.blockui.views.BOWindow;
import net.minecraft.client.gui.GuiGraphics;
/** Scoped to a single render call; the second pass draws only BlockUI hover panes. */
public final class WarehouseFramePass {
    public static BOWindow target;
    public static boolean tooltipsOnly;
    public static void render(BOScreen frame,GuiGraphics g,int x,int y,float tick,boolean tips) {
        target=frame.getWindow();tooltipsOnly=tips;
        try { frame.render(g,x,y,tick); }
        finally { target=null;tooltipsOnly=false; }
    }
    // The destination tab is already open. LocalPlayer.closeContainer() would
    // momentarily switch to the game and capture the mouse at screen center.
    static void leaveContainer(net.minecraft.client.Minecraft client, net.minecraft.world.inventory.AbstractContainerMenu menu) {
        var player = client.player;
        if (player == null || player.containerMenu != menu) return;
        player.connection.send(new net.minecraft.network.protocol.game.ServerboundContainerClosePacket(menu.containerId));
        player.containerMenu = player.inventoryMenu;
    }

    static void background(BOScreen frame, GuiGraphics g, int x, int y, float tick) {
        if (frame == null) return;
        g.flush();
        render(frame, g, x, y, tick, false);
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
    }
    private WarehouseFramePass() { }
}
