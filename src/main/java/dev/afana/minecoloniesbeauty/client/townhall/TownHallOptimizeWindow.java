package dev.afana.minecoloniesbeauty.client.townhall;

import com.ldtteam.blockui.controls.ButtonImage;
import com.ldtteam.blockui.controls.Text;
import com.ldtteam.blockui.views.BOWindow;
import com.minecolonies.core.client.gui.townhall.AbstractWindowTownHall;
import com.minecolonies.core.client.gui.townhall.WindowCitizenPage;
import com.minecolonies.core.colony.buildings.workerbuildings.BuildingTownHall;
import dev.afana.minecoloniesbeauty.townhall.OptimizerNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class TownHallOptimizeWindow extends AbstractWindowTownHall {
    private final BuildingTownHall.View hall;
    private final ButtonImage homes, jobs, all;
    private final Text status;
    public TownHallOptimizeWindow(BuildingTownHall.View hall) {
        super(hall, "windowtownhall.xml");
        this.hall = hall;
        // Keep the shared book layout's window size: the citizen page inherits it too.
        arrow(this, false, () -> new WindowCitizenPage(hall).open());
        label(100, 65, 148, 18, "Optimize citizens", 0x3A2D1D);
        jobs = button(86, "Optimize jobs", () -> run(OptimizerNetwork.Mode.JOBS));
        homes = button(112, "Optimize homes", () -> run(OptimizerNetwork.Mode.HOMES));
        all = button(138, "Optimize all", () -> run(OptimizerNetwork.Mode.ALL));
        hint(jobs, "Assign adult citizens, including unemployed citizens, to the best-suited jobs. Occupied jobs take priority.");
        hint(homes, "Assign citizens, including homeless citizens, to available beds. Minimize total distance to work. Ties favor houses over taverns. When houses are full, taverns can provide housing.");
        hint(all, "Optimize jobs first, then optimize homes using the new workplaces. Includes unemployed and homeless citizens. Uses the same rules as the two separate actions.");
        label(100, 168, 148, 38, "Warning: These actions cannot be undone. Use at your own risk.", 0xBB0000).setTextScale(0.8);
        status = label(100, 211, 148, 18, "", 0x3A2D1D);
        status.setTextScale(0.8);
        OptimizerNetwork.clientReceiver = TownHallOptimizeWindow::receive;
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null || !OptimizerNetwork.CHANNEL.isRemotePresent(connection.getConnection())) {
            homes.disable(); jobs.disable(); all.disable(); status.setText(Component.literal("Server addon required."));
            hint(status, "Install the same addon version on the client and server to use these actions.");
        }
    }
    @Override protected String getWindowId() { return "citizens"; }
    public static void arrow(BOWindow window, boolean next, Runnable action) {
        var arrow = new ButtonImage(); arrow.setPosition(next ? 406 : 100, 24); arrow.setSize(18, 10);
        arrow.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/turn_page_" + (next ? "right" : "left") + ".png"));
        arrow.setHandler(button -> action.run()); window.addChild(arrow);
    }
    private ButtonImage button(int y, String title, Runnable action) {
        var button = new ButtonImage(); button.setPosition(100, y); button.setSize(148, 22);
        button.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_button_medium.png"));
        button.setTextOffset(2, 1); button.setTextRenderBox(144, 20);
        button.setText(Component.literal(title)); button.setColors(0x3A2D1D, 0x3A2D1D, 0x888888);
        button.setHandler(b -> action.run()); addChild(button); return button;
    }
    private Text label(int x, int y, int w, int h, String value, int color) {
        var text = new Text(); text.setPosition(x, y); text.setSize(w, h);
        text.setTextWrap(true); text.setTextAlignment(com.ldtteam.blockui.Alignment.TOP_LEFT);
        text.setText(Component.literal(value)); text.setColors(color); addChild(text); return text;
    }
    private static void hint(com.ldtteam.blockui.Pane pane, String text) {
        com.ldtteam.blockui.PaneBuilders.tooltipBuilder().hoverPane(pane).append(Component.literal(text)).build();
    }
    private void run(OptimizerNetwork.Mode mode) {
        homes.disable(); jobs.disable(); all.disable(); status.setHoverPane(null); status.setText(Component.literal("Optimizing..."));
        OptimizerNetwork.CHANNEL.sendToServer(new OptimizerNetwork.Run(hall.getID(), mode));
    }
    private static void receive(OptimizerNetwork.Result result) {
        if (Minecraft.getInstance().screen instanceof com.ldtteam.blockui.BOScreen screen
            && screen.getWindow() instanceof TownHallOptimizeWindow window && window.hall.getID().equals(result.pos())) {
            window.status.setText(Component.literal("Result: hover for details.")); hint(window.status, result.message());
            window.homes.enable(); window.jobs.enable(); window.all.enable();
        }
    }
}



