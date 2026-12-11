package dev.afana.minecoloniesbeauty.client.research;

import com.ldtteam.blockui.BOGuiGraphics;
import com.ldtteam.blockui.views.ZoomDragView;

/** Keep buffered text/item rendering inside the viewport until its buffers have been submitted. */
public final class ClippedResearchView extends ZoomDragView {
    public Runnable beforeDraw = () -> { };
    @Override public void drawSelf(BOGuiGraphics graphics, double mx, double my) {
        beforeDraw.run();
        graphics.flush();
        scissorsStart(graphics.pose(), getWidth(), getHeight());
        try { super.drawSelf(graphics, mx, my); graphics.flush(); }
        finally { scissorsEnd(graphics); }
    }
    @Override public void drawSelfLast(BOGuiGraphics graphics, double mx, double my) {
        graphics.flush();
        scissorsStart(graphics.pose(), getWidth(), getHeight());
        try { super.drawSelfLast(graphics, mx, my); graphics.flush(); }
        finally { scissorsEnd(graphics); }
    }
}
