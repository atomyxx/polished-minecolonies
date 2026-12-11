package dev.afana.minecoloniesbeauty.client.resources;

import com.ldtteam.blockui.BOScreen;
import com.minecolonies.core.client.gui.WindowResourceList;
import com.mojang.logging.LogUtils;
import dev.afana.minecoloniesbeauty.BeautyAddon;
import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.resources.ResourceListLogic;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;


@Mod.EventBusSubscriber(modid = BeautyAddon.MOD_ID, value = Dist.CLIENT)
public final class ResourceScrollEvents {
    public static final KeyMapping INTERACT = new KeyMapping("polishedminecolonies.resources.interact_key",
        GLFW.GLFW_KEY_UNKNOWN, "key.categories.polishedminecolonies");
    private static ResourcePanel pinned;
    private static final class InteractionScreen extends Screen {
        InteractionScreen() { super(ResourcePanel.tr("title")); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void render(GuiGraphics graphics, int x, int y, float partialTick) { }
    }

    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (pinned != null && event.getNewScreen() instanceof net.minecraft.client.gui.screens.PauseScreen) {
            var mc = Minecraft.getInstance();
            boolean focused = mc.isWindowActive();
            if (focused && (mc.screen == null || mc.screen instanceof InteractionScreen)) {
                unpin();
                if (focused) event.setCanceled(true);
                return;
            }
        }
        if (pinned != null) pinned.blur();
        if (!ClientConfig.RESOURCE_SCROLL.get()) return;
        if (event.getNewScreen() instanceof BOScreen screen && screen.getWindow() instanceof WindowResourceList list) {
            if (list instanceof ClassicResourceWindow) return;
            try {
                var window = ClassicResourceWindow.from(list);
                unpin();
                event.setNewScreen(window.getScreen());
            } catch (ReflectiveOperationException | RuntimeException exception) {
                // A changed upstream API must leave the original scroll usable.
                LogUtils.getLogger().error("Cannot adapt MineColonies resource scroll; keeping original screen", exception);
            }
        }
    }
    static boolean update(ResourcePanel panel) {
        if (!ClientConfig.RESOURCE_SCROLL.get() || !panel.model.valid()) return false;
        try {
            panel.model.update();
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LogUtils.getLogger().error("Resource panel update failed; closing panel to avoid showing stale counts", exception);
            return false;
        }
    }
    public static void pin(ResourcePanel panel) {
        pinned = panel;
        panel.blur();
        Minecraft.getInstance().setScreen(null);
    }
    public static void unpin() {
        if (pinned != null) pinned.blur();
        pinned = null;
    }
    public static void expand(ResourcePanel panel) {
        unpin();
        if (panel.model.window() instanceof ClassicResourceWindow window) window.setQuery(panel.query());
        Minecraft.getInstance().setScreen(panel.model.window().getScreen());
    }
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (pinned != null) {
            if ((!Minecraft.getInstance().isWindowActive() && Minecraft.getInstance().isPaused()) || !update(pinned)) unpin();
            else pinned.tick();
        }
        if (pinned == null && Minecraft.getInstance().screen instanceof InteractionScreen) Minecraft.getInstance().setScreen(null);
        while (INTERACT.consumeClick()) {
            if (pinned != null && Minecraft.getInstance().screen == null) {
                Minecraft.getInstance().setScreen(new InteractionScreen());
            }
        }
    }
    private static boolean active(Screen screen) {
        return pinned != null && ClientConfig.RESOURCE_SCROLL.get() && pinned.model.valid()
            && !(screen instanceof BOScreen bo && bo.getWindow() instanceof WindowResourceList);
    }
    private static void layout(Screen screen) {
        var mc = Minecraft.getInstance();
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        int panelWidth = ResourceListLogic.pinnedWidth(width);
        pinned.layout(ResourceListLogic.pinnedPaperLeft(panelWidth), 8, panelWidth, height - 16, true);
    }
    @SubscribeEvent
    public static void initialized(ScreenEvent.Init.Post event) {
        if (active(event.getScreen())) layout(event.getScreen());
    }
    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        if (active(event.getScreen())) layout(event.getScreen());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(ScreenEvent.Render.Post event) {
        if (!active(event.getScreen())) return;
        renderPanel(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
    }
    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.screen != null || mc.options.hideGui || !active(null)) return;
        layout(null);
        pinned.blur();
        renderPanel(event.getGuiGraphics(), -1, -1, event.getPartialTick());
    }
    private static void renderPanel(GuiGraphics graphics, int x, int y, float partialTick) {
        graphics.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(256, Minecraft.ON_OSX);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 500);
        pinned.render(graphics, x, y, partialTick);
        graphics.pose().popPose();
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        if (active(event.getScreen()) && pinned.click(event.getMouseX(), event.getMouseY(), event.getButton())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        if (active(event.getScreen()) && pinned.release(event.getMouseX(), event.getMouseY())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drag(ScreenEvent.MouseDragged.Pre event) {
        if (active(event.getScreen()) && pinned.drag(event.getMouseX(), event.getMouseY())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void scroll(ScreenEvent.MouseScrolled.Pre event) {
        if (active(event.getScreen()) && pinned.scroll(event.getMouseX(), event.getMouseY(), event.getScrollDelta())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void key(ScreenEvent.KeyPressed.Pre event) {
        if (pinned != null && event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE) {
            pinned.blur();
            if (event.getScreen() instanceof InteractionScreen) {
                unpin(); event.getScreen().onClose(); event.setCanceled(true); return;
            }
        }
        if (event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE && event.getScreen() instanceof BOScreen screen
            && com.ldtteam.blockui.Pane.getFocus() instanceof com.ldtteam.blockui.controls.TextField) {
            com.ldtteam.blockui.Pane.clearFocus();
            screen.getWindow().close();
            event.setCanceled(true); return;
        }
        // Let the foreground menu handle Escape, even when the overlay search had focus.
        if (event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE) return;
        if (active(event.getScreen()) && pinned.key(event.getKeyCode(), event.getScanCode(), event.getModifiers())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void keyReleased(ScreenEvent.KeyReleased.Pre event) {
        if (active(event.getScreen()) && pinned.focused()) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void character(ScreenEvent.CharacterTyped.Pre event) {
        if (active(event.getScreen()) && pinned.character(event.getCodePoint(), event.getModifiers())) event.setCanceled(true);
    }
    private ResourceScrollEvents() { }
}

