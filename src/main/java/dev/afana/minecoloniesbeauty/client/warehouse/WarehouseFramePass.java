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
    private WarehouseFramePass() { }
}
