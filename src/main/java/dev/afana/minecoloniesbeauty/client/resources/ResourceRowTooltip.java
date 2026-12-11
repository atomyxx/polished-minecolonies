package dev.afana.minecoloniesbeauty.client.resources;
import com.ldtteam.blockui.BOGuiGraphics;
import com.ldtteam.blockui.controls.ItemIcon;
import com.ldtteam.blockui.controls.Tooltip;
public final class ResourceRowTooltip extends Tooltip {
    private final ItemIcon icon;
    public ResourceRowTooltip(ItemIcon icon){this.icon=icon;}
    @Override public void drawSelfLast(BOGuiGraphics g,double x,double y){
        if(icon==null||!icon.wasCursorInPane())super.drawSelfLast(g,x,y);
    }
}
