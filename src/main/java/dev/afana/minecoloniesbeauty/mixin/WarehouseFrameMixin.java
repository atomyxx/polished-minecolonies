package dev.afana.minecoloniesbeauty.mixin;
import com.ldtteam.blockui.*;
import com.ldtteam.blockui.views.BOWindow;
import dev.afana.minecoloniesbeauty.client.warehouse.WarehouseFramePass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=BOScreen.class,remap=false)
public abstract class WarehouseFrameMixin {
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lcom/ldtteam/blockui/views/BOWindow;draw(Lcom/ldtteam/blockui/BOGuiGraphics;DD)V"))
    private void beauty$background(BOWindow window,BOGuiGraphics g,double x,double y) {
        if(window!=WarehouseFramePass.target||!WarehouseFramePass.tooltipsOnly)window.draw(g,x,y);
        if(window==WarehouseFramePass.target)g.flush();
    }
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lcom/ldtteam/blockui/views/BOWindow;drawLast(Lcom/ldtteam/blockui/BOGuiGraphics;DD)V"))
    private void beauty$hover(BOWindow window,BOGuiGraphics g,double x,double y) {
        if(window!=WarehouseFramePass.target||WarehouseFramePass.tooltipsOnly)window.drawLast(g,x,y);
        if(window==WarehouseFramePass.target)g.flush();
    }
}
