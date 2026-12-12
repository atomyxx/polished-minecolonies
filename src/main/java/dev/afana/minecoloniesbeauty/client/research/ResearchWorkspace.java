package dev.afana.minecoloniesbeauty.client.research;

import com.ldtteam.blockui.Pane;
import com.ldtteam.blockui.PaneBuilders;
import com.ldtteam.blockui.controls.*;
import com.ldtteam.blockui.views.ZoomDragView;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.research.IGlobalResearchTree;
import com.minecolonies.api.research.util.ResearchState;
import com.minecolonies.core.client.gui.WindowResearchTree;
import com.minecolonies.core.client.gui.modules.building.UniversityModuleWindow;
import dev.afana.minecoloniesbeauty.research.ResearchNavigation;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Original research cards, requirements, costs, arrows and actions inside a full-screen workspace. */
public final class ResearchWorkspace extends WindowResearchTree {
    private record Camera(double zoom, double x, double y) { }
    private static final class Session {
        final Map<ResourceLocation, Camera> cameras = new HashMap<>();
        String query = "";

    }
    private final ResourceLocation selected;
    private final IBuildingView university;
    private final UniversityModuleWindow previous;
    private final Session session;
    private final ClippedResearchView tree;
    private final List<ResearchTreeAccess.Node> nodes;
    private final List<Pane> chrome = new ArrayList<>(), highlights = new ArrayList<>();
    private List<ResearchTreeAccess.Node> matches = List.of();
    private Text resultText, progressText, staffingText;
    private int matchIndex = -1, screenWidth, screenHeight;
    private boolean handlingResearch;
    private boolean searchResultFocused;
    private Camera beforeSearchFocus;
    private record Geometry(int x, int y, int width, int height) { }
    private final Map<Pane, Geometry> originalGeometry = new LinkedHashMap<>();
    private double expansion = 1.0;
    private int originalRight, originalBottom;

    public ResearchWorkspace(ResourceLocation branch, IBuildingView building, UniversityModuleWindow last) {
        this(branch, building, last, new Session());
    }
    private ResearchWorkspace(ResourceLocation branch, IBuildingView building, UniversityModuleWindow last, Session session) {
        super(branch, building, last);
        this.selected = branch; this.university = building; this.previous = last; this.session = session;
        ZoomDragView originalView = findPaneOfTypeByID("dragView", ZoomDragView.class);
        tree = new ClippedResearchView(); tree.setID("dragView");
        removeChild(originalView); addChild(tree);
        for (Pane pane : List.copyOf(originalView.getChildren())) { originalView.removeChild(pane); tree.addChild(pane); }
        nodes = ((ResearchTreeAccess) (Object) this).beautyNodes();
        for (Pane pane : List.copyOf(getChildren()))
            if (pane instanceof Image || pane.getID().equals("cancel")) removeChild(pane);
        windowRenderType = WindowRenderType.VANILLA; lightbox = false;
        int right = originalRight = nodes.stream().mapToInt(node -> node.x() + 180).max().orElse(200);
        int bottom = originalBottom = nodes.stream().mapToInt(node -> node.y() + 60).max().orElse(100);
        // Preserve MineColonies' university-level restrictions, but trim the oversized last-column background.
        for (Pane pane : List.copyOf(tree.getChildren())) {
            if (pane instanceof Gradient shade && pane.getY() == 0 && pane.getHeight() > 70) {
                if (pane.getX() >= right) tree.removeChild(pane);
                else {
                    shade.setSize(ResearchNavigation.columnWidth(shade.getX(), right), bottom);
                    shade.setGradientStart(80, 70, 55, 65); shade.setGradientEnd(60, 55, 45, 75);
                }
            }
        }
        for (Pane pane : List.copyOf(tree.getChildren())) {
            if (pane instanceof Text text && pane.getY() == 10) {
                if (pane.getX() > right) tree.removeChild(pane);
                else { text.setSize(160, 14); text.setPosition(Math.max(0, pane.getX() - 25), 8); text.setTextScale(0.85); }
            }
        }
        // Keep original node positions and hit boxes; tighten oversized name labels so text does not overlap neighbours.
        for (Pane pane : tree.getChildren()) if (pane instanceof Text text && text.getTextScale() > 1.3) {
            text.setTextScale(1.0); text.setSize(151, 18); text.setTextWrap(false);
        }
        for (Pane pane : tree.getChildren()) originalGeometry.put(pane, new Geometry(pane.getX(), pane.getY(), pane.getWidth(), pane.getHeight()));
        tree.setMaxScale(1.0); tree.computeContentSize();
        layout();
        Camera camera = session.cameras.get(branch);
        if (camera == null) { tree.setScaleRaw(tree.getMinScale()); tree.setScrollX(0); tree.setScrollY(0); }
        else { tree.setScaleRaw(camera.zoom()); tree.setScrollX(camera.x()); tree.setScrollY(camera.y()); }
        search(false);


    }
    public static List<ResourceLocation> branches(UniversityModuleWindow previous) {
        var global = IGlobalResearchTree.getInstance();
        return global.getBranches().stream().filter(branch -> !global.getBranchData(branch).getHidden()
            || previous.getHidingRequirementDesc(branch).isEmpty())
            .sorted(Comparator.comparingInt(branch -> global.getBranchData(branch).getSortOrder())).toList();
    }
    private static Component branchName(ResourceLocation branch) { return MutableComponent.create(IGlobalResearchTree.getInstance().getBranchData(branch).getName()); }
    private void layout() {
        var window = Minecraft.getInstance().getWindow();
        screenWidth = window.getGuiScaledWidth(); screenHeight = window.getGuiScaledHeight();
        setSize(screenWidth, screenHeight);
        for (Pane pane : chrome) removeChild(pane);
        chrome.clear();
        Image paper = new Image(); paper.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_paper_wide.png"), false);
        paper.setSize(screenWidth, screenHeight); paper.disable(); addChild(paper, 0); chrome.add(paper);
        int insetX = Math.max(14, (int) Math.ceil(screenWidth * 0.045));
        int insetY = Math.max(10, (int) Math.ceil(screenHeight * 0.04));
        int rightEdge = screenWidth - insetX, bottomEdge = screenHeight - insetY;
        int side = 76;
        Gradient sidebar = gradient(insetX, insetY, side - 3, screenHeight - 2 * insetY, 133, 105, 59, 28); addChild(sidebar, 1); chrome.add(sidebar);
        int left = insetX + side + 12, width = rightEdge - left;
        tree.setPosition(left, insetY + 65); tree.setSize(width, Math.max(30, bottomEdge - insetY - 83));
        text("Research", insetX + 6, insetY + 6, side - 15, 16, 0.8, true);
        text(branchName(selected).getString(), left, insetY + 5, width - 28, 18, 1.15, true);
        button("X", rightEdge - 25, insetY + 2, 20, 20, () -> Minecraft.getInstance().setScreen(null));
        var categories = branches(previous);
        int categoryHeight = Math.min(32, Math.max(20, (screenHeight - 133) / Math.max(1, categories.size())));
        int row = 0;
        for (ResourceLocation branch : categories) {
            int y = insetY + 29 + row++ * categoryHeight;
            ButtonImage button = button("", insetX + 12, y, side - 30, categoryHeight - 2,
                () -> switchBranch(branch), new net.minecraft.world.item.ItemStack(branchIcon(branch)));
            if (selected.equals(branch)) {
                Gradient marker = gradient(insetX + 8, y + 2, 3, categoryHeight - 6, 76, 115, 45, 255);
                addChild(marker); chrome.add(marker);
            }
            PaneBuilders.tooltipBuilder().hoverPane(button).build().setText(branchName(branch));
            var requirements = previous.getHidingRequirementDesc(branch);
            if (!requirements.isEmpty()) {
                button.disable(); PaneBuilders.tooltipBuilder().hoverPane(button).build().setText(requirements);
            }
        }
        TextFieldVanilla search = new TextFieldVanilla(); search.setID("beautySearch"); search.setPosition(left + 2, insetY + 30); search.setSize(Math.max(50, width - 115), 18);
        search.setMaxTextLength(128); search.setText(session.query); addChild(search); chrome.add(search);
        PaneBuilders.tooltipBuilder().hoverPane(search).build().setText(Component.literal("Search research names and effects in this tree"));
        search.setHandler(field -> {
            boolean cleared = !session.query.isEmpty() && field.getText().isEmpty();
            session.query = field.getText(); search(true);
            if (cleared && beforeSearchFocus != null) {
                tree.setScaleRaw(beforeSearchFocus.zoom());
                tree.setScrollX(beforeSearchFocus.x()); tree.setScrollY(beforeSearchFocus.y());
                beforeSearchFocus = null; saveCamera();
            }
        });
        button("<", rightEdge - 54, insetY + 29, 23, 20, () -> focus(-1));
        button(">", rightEdge - 28, insetY + 29, 23, 20, () -> focus(1));
        resultText = text("", rightEdge - 110, insetY + 34, 53, 12, 0.75, false);
        staffingText = text("", left, insetY + 51, width, 12, 0.7, false);
        progressText = text("", left, bottomEdge - 12, width, 12, 0.7, false);
        reflow();
        updateStatus();
    }
    private static net.minecraft.world.item.Item branchIcon(ResourceLocation branch) {
        String id = branch.getPath().toLowerCase(Locale.ROOT);
        if (id.contains("combat")) return net.minecraft.world.item.Items.IRON_SWORD;
        if (id.contains("civil")) return net.minecraft.world.item.Items.WHEAT;
        if (id.contains("techn")) return net.minecraft.world.item.Items.REDSTONE;
        if (id.contains("unlock")) return net.minecraft.world.item.Items.TRIPWIRE_HOOK;
        return net.minecraft.world.item.Items.BOOK;
    }
    private Text text(String value, int x, int y, int w, int h, double scale, boolean bold) {
        Text text = new Text(); text.setPosition(x, y); text.setSize(w, h); text.setTextScale(scale); text.setColors(0x3A2D1D);
        text.setText(Component.literal(value).withStyle(style -> style.withBold(bold))); text.disable(); addChild(text); chrome.add(text); return text;
    }
    private ButtonImage button(String label, int x, int y, int w, int h, Runnable action) {
        return button(label, x, y, w, h, action, net.minecraft.world.item.ItemStack.EMPTY);
    }
    private ButtonImage button(String label, int x, int y, int w, int h, Runnable action, net.minecraft.world.item.ItemStack icon) {
        ButtonImage button = new ButtonImage() {
            @Override public void drawSelf(com.ldtteam.blockui.BOGuiGraphics graphics, double mx, double my) {
                super.drawSelf(graphics, mx, my);
                if (!icon.isEmpty()) graphics.renderItem(icon, getX() + (getWidth() - 16) / 2, getY() + (getHeight() - 16) / 2);
            }
        };
        button.setPosition(x, y); button.setSize(w, h);
        button.setImage(ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/gui/builderhut/builder_button_medium.png"));
        button.setTextOffset(2, 1); button.setTextRenderBox(w - 4, h - 2);
        button.setText(Component.literal(label)); button.setTextScale(0.8); button.setTextColor(0x3A2D1D);
        button.setHandler(ignored -> action.run()); addChild(button); chrome.add(button); return button;
    }
    private static Gradient gradient(int x, int y, int w, int h, int r, int g, int b, int a) {
        Gradient pane = new Gradient(); pane.setPosition(x, y); pane.setSize(w, h);
        pane.setGradientStart(r, g, b, a); pane.setGradientEnd(r, g, b, a); pane.disable(); return pane;
    }
    private void reflow() {
        expansion = 1.0;
        originalGeometry.forEach((pane, geometry) -> {
            pane.setPosition(geometry.x(), geometry.y());
            pane.setSize(geometry.width(), geometry.height());
        });
        double minimum = ResearchNavigation.minimumZoom(selected.getPath(), tree.getWidth(), tree.getHeight(), originalRight, originalBottom);
        tree.setMinScale(minimum); tree.setScaleRaw(Math.max(minimum, tree.getScale()));


    }
    private int nodeX(ResearchTreeAccess.Node node) { return (int) Math.round(node.x() * expansion); }
    private void saveCamera() { session.cameras.put(selected, new Camera(tree.getScale(), tree.getScrollX(), tree.getScrollY())); }
    private void switchBranch(ResourceLocation branch) {
        if (selected.equals(branch)) return;
        saveCamera(); new ResearchWorkspace(branch, university, previous, session).open();
    }
    private void search(boolean move) {
        searchResultFocused = false;
        matches = nodes.stream().filter(node -> {
            var research = node.research();
            StringBuilder searchable = new StringBuilder(MutableComponent.create(research.getName()).getString())
                .append(' ').append(MutableComponent.create(research.getSubtitle()).getString());
            research.getEffects().forEach(effect -> searchable.append(' ').append(Component.translatable(effect.getName().getKey()).getString()));
            return ResearchNavigation.matches(searchable.toString(), session.query);
        }).toList();
        matchIndex = matches.isEmpty() ? -1 : 0;
        paintMatches();
        updateStatus();
    }
    private void paintMatches() {
        for (Pane pane : highlights) tree.removeChild(pane);
        highlights.clear();
        if (session.query.isBlank()) return;
        for (int i = 0; i < matches.size(); i++) {
            var node = matches.get(i); boolean selected = i == matchIndex;
            int r = selected ? 174 : 95, g = selected ? 116 : 130;
            int x = nodeX(node), w = (int) Math.round(175 * expansion) + 9;
            int[][] edges = {{x - 5, node.y() - 6, w, 2}, {x - 5, node.y() + 52, w, 2},
                {x - 5, node.y() - 6, 2, 60}, {x + w - 7, node.y() - 6, 2, 60}};
            for (int[] edge : edges) {
                Gradient mark = gradient(edge[0], edge[1], edge[2], edge[3], r, g, 36, 210);
                tree.addChild(mark, 0); highlights.add(mark);
            }
        }
        tree.computeContentSize();
    }
    private void focus(int direction) {
        matchIndex = ResearchNavigation.nextIndex(matchIndex, direction, matches.size());
        if (matchIndex >= 0) {
            center(matches.get(matchIndex));
            searchResultFocused = true;
        }
        paintMatches(); updateStatus();
    }
    @Override public boolean onKeyTyped(char character, int key) {
        if (character == 0 && (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER
            || key == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) && !session.query.isBlank()) {
            if (matchIndex >= 0) {
                if (searchResultFocused) focus(1);
                else {
                    center(matches.get(matchIndex));
                    searchResultFocused = true;
                }
            }
            return true;
        }
        return super.onKeyTyped(character, key);
    }
    private void center(ResearchTreeAccess.Node node) {
        if (!session.query.isBlank() && beforeSearchFocus == null)
            beforeSearchFocus = new Camera(tree.getScale(), tree.getScrollX(), tree.getScrollY());
        tree.setScaleRaw(Math.max(0.65, tree.getScale()));
        tree.setScrollX((node.x() + 85) * expansion * tree.getScale() - tree.getWidth() / 2.0);
        tree.setScrollY((node.y() + 20) * tree.getScale() - tree.getHeight() / 2.0);
    }
    private void updateStatus() {
        if (resultText == null) return;
        resultText.setText(Component.literal(session.query.isBlank() ? "" : (matchIndex + 1) + "/" + matches.size()));
        var workers = university.getModuleViews(com.minecolonies.core.colony.buildings.moduleviews.WorkerBuildingModuleView.class).stream()
            .filter(module -> module.getJobEntry() == com.minecolonies.api.colony.jobs.ModJobs.researcher.get()).toList();
        int researchers = workers.stream().flatMap(module -> module.getAssignedCitizens().stream()).collect(java.util.stream.Collectors.toSet()).size();
        int capacity = workers.stream().mapToInt(module -> module.getMaxInhabitants()).sum();
        int started = university.getColony().getResearchManager().getResearchTree().getResearchInProgress().size();
        var staffing = new dev.afana.minecoloniesbeauty.research.ResearchStaffing(researchers,capacity,started);
        staffingText.setText(Component.literal(staffing.summary()));
        progressText.setText(Component.literal("Drag to pan · Scroll to zoom"));
    }
    @Override public void drawSelfLast(com.ldtteam.blockui.BOGuiGraphics graphics, double mouseX, double mouseY) {
        // Item counts use vanilla's elevated decoration depth. Submit the whole tree first,
        // then give BlockUI's tooltip pass a fresh depth buffer without erasing its colours.
        graphics.flush();
        com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        super.drawSelfLast(graphics, mouseX, mouseY);
        graphics.flush();
    }
    @Override public void onUpdate() {
        super.onUpdate();
        var window = Minecraft.getInstance().getWindow();
        if (screenWidth != window.getGuiScaledWidth() || screenHeight != window.getGuiScaledHeight()) { layout(); search(false); }
        updateStatus();
    }
    @Override public void onButtonClicked(Button button) {
        if (chrome.contains(button)) return;
        handlingResearch = true;
        try { super.onButtonClicked(button); } finally { handlingResearch = false; }
    }
    @Override public void close() {
        if (handlingResearch) {
            saveCamera(); Minecraft.getInstance().tell(() -> new ResearchWorkspace(selected, university, previous, session).open());
        } else Minecraft.getInstance().setScreen(null);
    }
}




