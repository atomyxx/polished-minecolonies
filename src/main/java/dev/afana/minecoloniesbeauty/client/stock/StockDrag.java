package dev.afana.minecoloniesbeauty.client.stock;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.BOScreen;
import com.ldtteam.blockui.views.*;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.recipes.RecipeDragMath;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class StockDrag {
    private static Drag drag;
    private static final class Drag {
        final MinimumStockWindow window;
        final int from, count;
        final String snapshot;
        final double pitch;
        double previousY=Double.NaN; boolean down=true;
        int to;
        long lastFrame = System.nanoTime();
        Drag(MinimumStockWindow window, int index, Pane row) {
            this.window = window; from = to = index; count = window.rows.size(); snapshot = window.fingerprint();
            pitch = count > 1 ? (double)(window.list.getContainer().getContentHeight() - row.getHeight()) / (count - 1) : row.getHeight();
        }
    }
    static void begin(MinimumStockWindow window, int index, Pane row) {
        if (index >= 0 && index < window.rows.size()) { Pane.clearFocus(); drag = new Drag(window,index,row); }
    }
    private static double position(Pane pane, boolean vertical) {
        double result = 0;
        for (Pane p = pane; p != null && !(p instanceof BOWindow); p = p.getParent()) {
            result += vertical ? p.getY() : p.getX();
            if (vertical && p.getParent() instanceof ScrollingContainer c) result -= c.getScrollY();
        }
        return result;
    }
    @SubscribeEvent public static void render(ScreenEvent.Render.Post event) {
        if (drag == null) return;
        var d = drag;
        if (!(event.getScreen() instanceof BOScreen screen) || screen.getWindow() != d.window
            || !d.snapshot.equals(d.window.fingerprint())) { drag = null; return; }
        var list = d.window.list;
        double scale = screen.getRenderScale() / screen.getVanillaGuiScale();
        double ox = Math.floor((screen.getFramebufferWidth() - d.window.getWidth()*screen.getRenderScale())/2)/screen.getVanillaGuiScale();
        double oy = Math.floor((screen.getFramebufferHeight() - d.window.getHeight()*screen.getRenderScale())/2)/screen.getVanillaGuiScale();
        double top = position(list,true), left = position(list,false), my = (event.getMouseY()-oy)/scale;
        long now = System.nanoTime(); double seconds = Math.min(.1,(now-d.lastFrame)/1e9); d.lastFrame=now;
        list.setScrollY(list.getScrollY()+RecipeDragMath.speed(my-top,list.getHeight())*seconds);
        if(!Double.isNaN(d.previousY)&&my!=d.previousY)d.down=my>d.previousY;d.previousY=my;
        var drop=RecipeDragMath.drop(d.count,d.pitch,list.getScrollY(),my-top,list.getHeight(),d.from,d.down);d.to=drop.index();
        double line=Math.max(top,Math.min(top+list.getHeight()-1,top+drop.boundary()*d.pitch-list.getScrollY()));
        var g = event.getGuiGraphics(); g.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        g.pose().pushPose(); g.pose().translate(0,0,600);
        g.fill((int)(ox+left*scale),(int)(oy+line*scale),(int)(ox+(left+list.getWidth()-8)*scale),(int)(oy+line*scale)+2,0xFF4B9841);
        g.renderTooltip(Minecraft.getInstance().font,d.window.rows.get(d.from).getA().getItemStack().getHoverName(),event.getMouseX()+8,event.getMouseY());
        g.pose().popPose();
    }
    @SubscribeEvent public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        if (drag == null || event.getButton()!=0) return;
        var d=drag; drag=null; event.setCanceled(true); BOScreen.isMouseLeftDown=false;
        if (!(event.getScreen() instanceof BOScreen screen) || screen.getWindow()!=d.window || !d.snapshot.equals(d.window.fingerprint())) return;
        double scale=screen.getRenderScale()/screen.getVanillaGuiScale();
        double ox=Math.floor((screen.getFramebufferWidth()-d.window.getWidth()*screen.getRenderScale())/2)/screen.getVanillaGuiScale();
        double x=(event.getMouseX()-ox)/scale, left=position(d.window.list,false);
        if(x>=left-20 && x<=left+d.window.list.getWidth()+20) d.window.move(d.from,d.to);
    }
    @SubscribeEvent public static void key(ScreenEvent.KeyPressed.Pre event) {
        if(drag!=null && event.getKeyCode()==256) { drag=null; BOScreen.isMouseLeftDown=false; event.setCanceled(true); }
    }
    @SubscribeEvent public static void opening(ScreenEvent.Opening event) { drag=null; }
    private StockDrag() { }
}
