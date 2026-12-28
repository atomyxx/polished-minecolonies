package dev.afana.minecoloniesbeauty.client;

import dev.afana.minecoloniesbeauty.ClientConfig;
import dev.afana.minecoloniesbeauty.ServerConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.ArrayList;
import java.util.List;

public final class BeautyConfigScreen extends Screen {
    private final Screen parent;
    private final ForgeConfigSpec.BooleanValue[] options = {ClientConfig.CITIZEN_MENU, ClientConfig.RESOURCE_SCROLL,
        ClientConfig.RECIPE_TEACHING, ClientConfig.COMPOSTER_MENU, ClientConfig.CRUSHER_MENU, ClientConfig.RESEARCH_MENU,
        ClientConfig.WAREHOUSE_INVENTORY, ClientConfig.TOWNHALL_OPTIMIZER, ClientConfig.DINING_MENU, ClientConfig.TAVERN_GUESTS, ClientConfig.STUDENTS, ClientConfig.CITIZEN_HISTORY, ClientConfig.DEATH_LOCATIONS, ServerConfig.COLONY_MAP_TELEPORT, ClientConfig.BUILDING_SCROLL,
        ServerConfig.MINE_GUARD_FIRE_RESISTANCE, ServerConfig.HERDER_GATE_PASSAGE, ClientConfig.MINIMUM_STOCK, ClientConfig.RECIPE_REORDER, ClientConfig.RECIPE_CHAINS};
    private final String[] labels = {"Citizen skills and profession tooltips", "Searchable Resource Scroll with side panel",
        "Recipe autofill", "Composter stock controls",
        "Crusher processing and stock controls", "Single-screen research browser",
        "Warehouse SSN inventory", "Town Hall job and housing optimization buttons",
        "Kitchen and Bakery Dining Hall menu controls", "Guest list in Tavern menu", "Student management and skill progress",
        "Citizen history tab", "Grave coordinates in chat and Graveyard", "New item: Colony Map 2", "Building information in Build Tool",
        "Hot Boots research for mine patrol guards", "Animal herders pass through closed gates", "Edit and reorder minimum stock", "Reorder recipes", "Choose intermediate recipes"};
    private final boolean[] selected = new boolean[options.length];
    private final List<Checkbox> displayed = new ArrayList<>();
    private static final int PAGE_SIZE = 8;
    // Change presentation order only; selected values retain their original option binding.
    private final int[] visible = {0, 11, 1, 2, 19, 18, 17, 9, 5, 6, 3, 4, 7, 8, 10, 12, 14, 15, 16, 13};
    private int page;
    public BeautyConfigScreen(Screen parent) {
        super(Component.translatable("polishedminecolonies.config.title")); this.parent = parent;
        for (int i = 0; i < options.length; i++)
            selected[i] = !serverOption(i) || ServerConfig.SPEC.isLoaded() ? options[i].get() : options[i]!=ServerConfig.COLONY_MAP_TELEPORT;
    }
    private boolean serverOption(int index) { return options[index] == ServerConfig.MINE_GUARD_FIRE_RESISTANCE || options[index] == ServerConfig.HERDER_GATE_PASSAGE || options[index] == ServerConfig.COLONY_MAP_TELEPORT; }
    private String help(int index, boolean editable) {
        String description = switch (index) {
            case 0 -> "Shows professions beside citizen names and explains which jobs use each skill. Select skills to find matching professions.";
            case 1 -> "Adds item search and a pinnable side panel to the Resource Scroll. Keep resource counts visible while using chests and other menus.";
            case 2 -> "Drag an item or potion from JEI to fill its teaching recipe. Press Done to teach the recipe.";
            case 3 -> "Set a warehouse reserve for each compostable item. Leave a field blank to use the general reserve.";
            case 4 -> "Choose materials for automatic crushing and set warehouse reserves. Colony orders work as usual.";
            case 5 -> "Browse all research branches as tabs on one fullscreen University screen, with search, zoom and panning.";
            case 6 -> "Adds an Inventory tab to the Warehouse. Insert a Storage Inventory and Storage Network Root to access connected racks.";
            case 7 -> "Adds buttons to the Town Hall Citizens page to optimize jobs, homes, or both.";
            case 8 -> "Adds recipe buttons in the Chef's Kitchen and Bakery to add or remove dishes from a selected Dining Hall menu. Also shows recipe previews in Dining Hall tooltips.";
            case 9 -> "Adds a Guests tab to the Tavern, allowing you to inspect and recruit visitors.";
            case 10 -> "Adds a Students tab with hiring controls and progress toward the next skill level in the Library, Archery and Combat Academy.";
            case 11 -> "Adds a History tab showing changes to a citizen's jobs, homes and health.";
            case 12 -> "Shows grave coordinates in the Graveyard menu and citizen death messages in chat.";
            case 13 -> "Teleport to buildings and citizens, subject to world rules and permissions. Disabling replaces upgraded maps with ordinary Colony Maps; re-enabling does not restore them.";
            case 14 -> "Adds an information button to the Build Tool with building descriptions, crafting recipes, research requirements and construction materials.";
            case 15 -> "Extends Hot Boots fire resistance to guards assigned to patrol a mine. Requires completed Hot Boots research in the guard's own colony.";
            case 16 -> "Allows animal herders to pass through closed fence gates inside their own workplace without opening them, keeping animals inside.";
            case 17 -> "Edit stack counts, see total item quantities, and drag entries to reorder the list. Display order does not change supply priorities.";
            case 19 -> "Choose which missing steps to teach and see how many slots they use. For potions, drag the result from JEI with Recipe autofill enabled.";
            case 18 -> "Drag the handle beside a learned recipe to move it. Hold near the list edge to scroll.";
            default -> throw new IllegalArgumentException("Unknown option: " + index);
        };
        String support = switch (index) {
            case 3, 4, 6, 7, 9, 10, 11, 12, 18 -> "Required on client and server. Server settings take priority.";
            case 13 -> "Required on client and server. Controlled by the server for everyone, or by you in an open single-player world.";
            case 15, 16 -> "The server setting applies to all players in the world."
                + (editable ? "" : " Change it in the server configuration.");
            default -> "Only required on the client.";
        };
        String extra = switch (index) {
            case 2 -> "JEI on the client.";
            case 6 -> "Simple Storage Network is required on both client and server.";
            default -> "";
        };
        return description + "\n\nSupport: " + support + (extra.isEmpty() ? "" : "\n\nAdditional mods: " + extra);
    }
    private void capture() {
        for (int i = 0; i < displayed.size(); i++) selected[visible[page * PAGE_SIZE + i]] = displayed.get(i).selected();
        displayed.clear();
    }
    private void changePage(int next) { capture(); page = next; rebuildWidgets(); }
    @Override protected void init() {
        capture();
        int top = Math.max(24, height / 2 - 96);
        int rowWidth = Math.min(width - 24, Math.max(290,
            java.util.Arrays.stream(labels).mapToInt(font::width).max().orElse(0) + 28));
        for (int row = page * PAGE_SIZE; row < Math.min(visible.length,(page + 1) * PAGE_SIZE); row++) {
            int i=visible[row];
            var checkbox = new Checkbox((width - rowWidth) / 2, top + displayed.size() * 22, rowWidth, 20,
                Component.literal(labels[i]), selected[i], false) {
                @Override public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                    super.renderWidget(graphics, mouseX, mouseY, partialTick);
                    float scale = Math.min(1f, (getWidth() - 24f) / Math.max(1, font.width(getMessage())));
                    graphics.pose().pushPose();
                    graphics.pose().translate(getX() + 24, getY() + (20 - 9 * scale) / 2f, 0);
                    graphics.pose().scale(scale, scale, 1);
                    graphics.drawString(font, getMessage(), 0, 0, active ? 0xFFFFFF : 0xA0A0A0);
                    graphics.pose().popPose();
                }
            };
            if (serverOption(i))
                checkbox.active = minecraft.getSingleplayerServer() != null && ServerConfig.SPEC.isLoaded();
            checkbox.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(help(i, checkbox.active))));
            displayed.add(addRenderableWidget(checkbox));
        }
        var back = addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(page - 1))
            .bounds(width / 2 - 145, top + 194, 35, 20).build()); back.active = page > 0;
        var next = addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(page + 1))
            .bounds(width / 2 + 110, top + 194, 35, 20).build()); next.active = (page + 1) * PAGE_SIZE < visible.length;
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> {
            capture();
            for (int i = 0; i < options.length; i++) if (!serverOption(i)) options[i].set(selected[i]);
            var server = minecraft.getSingleplayerServer();
            if (server != null && ServerConfig.SPEC.isLoaded()) {
                boolean fireResistance = selected[15], gatePassage = selected[16], colonyMap=selected[13];
                server.execute(() -> {
                    ServerConfig.MINE_GUARD_FIRE_RESISTANCE.set(fireResistance);
                    ServerConfig.HERDER_GATE_PASSAGE.set(gatePassage);
                    ServerConfig.COLONY_MAP_TELEPORT.set(colonyMap);
                    ServerConfig.SPEC.save();
                });
            }
            ClientConfig.SPEC.save(); onClose();
        }).bounds(width / 2 - 100, top + 194, 200, 20).build());
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font,title,width / 2,Math.max(8,height / 2 - 114),0xFFFFFF);
        graphics.drawCenteredString(font,"Page " + (page + 1) + " / " + ((visible.length + PAGE_SIZE - 1) / PAGE_SIZE),
            width / 2,Math.max(24,height / 2 - 96) + 182,0xAAAAAA);
        super.render(graphics,mouseX,mouseY,partialTick);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
}




