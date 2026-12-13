package dev.afana.minecoloniesbeauty.client.recipes;

import com.ldtteam.blockui.*;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.*;
import com.minecolonies.core.colony.buildings.moduleviews.CraftingModuleView;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.recipes.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@net.neoforged.fml.common.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class RecipeMoveWindow {
    private static Drag drag;
    private static boolean pending;
    private static BOWindow renderedWindow;
    private static boolean renderedAvailable;
    private static final class Drag {
        final BOWindow window; final ScrollingList list; final CraftingModuleView module;
        final int from, count; final String snapshot; final double pitch;
        double previousY=Double.NaN; boolean down=true;
        int to; long lastFrame = System.nanoTime();
        Drag(Pane row, CraftingModuleView module, int index) {
            window = row.getWindow(); list = window.findPaneOfTypeByID("recipes", ScrollingList.class);
            this.module = module; from = to = index; snapshot = snapshot(module); count = module.getRecipes().size();
            pitch = count > 1 ? (double)(list.getContainer().getContentHeight() - row.getHeight()) / (count - 1) : row.getHeight();
        }
    }
    public static boolean available() {
        var c = Minecraft.getInstance().getConnection();
        return dev.afana.minecoloniesbeauty.ClientConfig.RECIPE_REORDER.get()
            && dev.afana.minecoloniesbeauty.client.ClientServices.recipes()
            && c != null && RecipeOrderNetwork.CHANNEL.isRemotePresent(c.getConnection());
    }
    public static void addButton(Pane row, CraftingModuleView module, int index) {
        if (!available()) {
            var old = row.findPaneByID("beautyMove");
            if (old != null) {
                old.hide();
                row.findPaneByID("up").show(); row.findPaneByID("down").show();
            }
            return;
        }
        row.findPaneByID("up").hide(); row.findPaneByID("down").hide();
        var button = row.findPaneOfTypeByID("beautyMove", ButtonImage.class);
        if (button == null) {
            button = new ButtonImage(); button.setID("beautyMove"); button.setPosition(1, 12); button.setSize(16, 24);
            button.setTextOffset(0, 0);
            button.setTextRenderBox(16, 24);
            button.setTextAlignment(com.ldtteam.blockui.Alignment.MIDDLE);
            button.setText(Component.literal("=")); ((View)row).addChild(button);
            PaneBuilders.tooltipBuilder().hoverPane(button).append(Component.literal("Drag to reorder. Esc cancels.")).build();
        }
        button.setEnabled(!pending);
        button.show();
        button.setHandler(b -> { if (!pending && available()) { Pane.clearFocus(); drag = new Drag(row,module,index); } });
    }
    private static String snapshot(CraftingModuleView module) {
        return RecipeOrderNetwork.snapshot(module.getRecipes().stream().map(r -> r.getToken()).toList());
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
        if (event.getScreen() instanceof BOScreen screen) {
            boolean enabled = available();
            if (renderedWindow == screen.getWindow() && renderedAvailable != enabled) {
                var list = renderedWindow.findPaneOfTypeByID("recipes", ScrollingList.class);
                if (list != null) list.refreshElementPanes();
            }
            renderedWindow = screen.getWindow(); renderedAvailable = enabled;
        }
        if (!available()) { reset(); return; }
        if (drag == null) return;
        var d = drag;
        if (!(event.getScreen() instanceof BOScreen screen) || screen.getWindow() != d.window
            || d.count != d.module.getRecipes().size()) { drag = null; return; }
        double scale = screen.getRenderScale() / screen.getVanillaGuiScale();
        double ox = Math.floor((screen.getFramebufferWidth() - d.window.getWidth() * screen.getRenderScale()) / 2) / screen.getVanillaGuiScale();
        double oy = Math.floor((screen.getFramebufferHeight() - d.window.getHeight() * screen.getRenderScale()) / 2) / screen.getVanillaGuiScale();
        double top = position(d.list, true), left = position(d.list, false);
        double my = (event.getMouseY() - oy) / scale;
        long now = System.nanoTime(); double seconds = Math.min(.1, (now - d.lastFrame) / 1e9); d.lastFrame = now;
        d.list.setScrollY(d.list.getScrollY()+RecipeDragMath.speed(my-top,d.list.getHeight())*seconds);
        if(!Double.isNaN(d.previousY)&&my!=d.previousY)d.down=my>d.previousY;d.previousY=my;
        var drop=RecipeDragMath.drop(d.count,d.pitch,d.list.getScrollY(),my-top,d.list.getHeight(),d.from,d.down);d.to=drop.index();
        double line=Math.max(top,Math.min(top+d.list.getHeight()-1,top+drop.boundary()*d.pitch-d.list.getScrollY()));
        var g = event.getGuiGraphics(); g.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(256, Minecraft.ON_OSX);
        g.pose().pushPose(); g.pose().translate(0,0,600);
        g.fill((int)(ox + left * scale),(int)(oy + line * scale),
            (int)(ox + (left + d.list.getWidth() - 8) * scale),(int)(oy + line * scale) + 2,0xFF4B9841);
        g.renderTooltip(Minecraft.getInstance().font,d.module.getRecipes().get(d.from).getPrimaryOutput().getHoverName(),event.getMouseX()+8,event.getMouseY());
        g.pose().popPose();
    }
    @SubscribeEvent public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        if (drag == null || event.getButton() != 0) return;
        var d = drag; drag = null; event.setCanceled(true); BOScreen.isMouseLeftDown = false;
        if (!available() || !(event.getScreen() instanceof BOScreen screen) || screen.getWindow() != d.window
            || d.from == d.to || !d.snapshot.equals(snapshot(d.module))) return;
        double scale = screen.getRenderScale() / screen.getVanillaGuiScale();
        double ox = Math.floor((screen.getFramebufferWidth() - d.window.getWidth() * screen.getRenderScale()) / 2) / screen.getVanillaGuiScale();
        double x = (event.getMouseX() - ox) / scale;
        if (x < position(d.list,false) - 20 || x > position(d.list,false) + d.list.getWidth() + 20) return;
        long request = java.util.concurrent.ThreadLocalRandom.current().nextLong(); pending = true;
        RecipeOrderNetwork.receiver = result -> {
            if (result.request() != request) return;
            pending = false;
            RecipeOrderNetwork.receiver = ignored -> { };
            if (!available() || !(Minecraft.getInstance().screen instanceof BOScreen current)
                || current.getWindow() != d.window) return;
            if (result.accepted() && d.snapshot.equals(snapshot(d.module))) RecipeOrder.move(d.module.getRecipes(),d.from,d.to);
            if (!result.accepted() && Minecraft.getInstance().player != null)
                Minecraft.getInstance().player.displayClientMessage(Component.literal(result.message()),true);
            d.list.refreshElementPanes();
        };
        RecipeOrderNetwork.CHANNEL.sendToServer(new RecipeOrderNetwork.Move(d.module.getBuildingView().getID(),d.module.getProducer().getRuntimeID(),d.from,d.to,d.snapshot,request));
    }
    @SubscribeEvent public static void key(ScreenEvent.KeyPressed.Pre event) {
        if (drag != null && event.getKeyCode() == 256) { drag = null; BOScreen.isMouseLeftDown = false; event.setCanceled(true); }
    }
    @SubscribeEvent public static void opening(net.neoforged.neoforge.client.event.ScreenEvent.Opening event) {
        reset();
        renderedWindow = null;
    }
    private static void reset() {
        if (drag != null) BOScreen.isMouseLeftDown = false;
        drag = null; pending = false;
        RecipeOrderNetwork.receiver = ignored -> { };
    }
    private RecipeMoveWindow() { }
}
