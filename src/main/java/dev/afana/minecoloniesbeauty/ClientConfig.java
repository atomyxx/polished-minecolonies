package dev.afana.minecoloniesbeauty;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue MINIMUM_STOCK;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> MINIMUM_STOCK_ORDER;
    public static final ModConfigSpec.BooleanValue BUILDING_SCROLL;
    public static final ModConfigSpec.BooleanValue COLONY_MAP_TELEPORT;
    public static final ModConfigSpec.BooleanValue DEATH_LOCATIONS;
    public static final ModConfigSpec.BooleanValue CITIZEN_HISTORY;
    public static final ModConfigSpec.BooleanValue STUDENTS;
    public static final ModConfigSpec.BooleanValue TAVERN_GUESTS;
    public static final ModConfigSpec.BooleanValue DINING_MENU;
    public static final ModConfigSpec.BooleanValue TOWNHALL_OPTIMIZER;
    public static final ModConfigSpec.BooleanValue CITIZEN_MENU;
    public static final ModConfigSpec.BooleanValue RESOURCE_SCROLL;
    public static final ModConfigSpec.BooleanValue RECIPE_CHAINS;
    public static final ModConfigSpec.BooleanValue RECIPE_TEACHING;
    public static final ModConfigSpec.BooleanValue RECIPE_REORDER;
    public static final ModConfigSpec.BooleanValue COMPOSTER_MENU;
    public static final ModConfigSpec.BooleanValue CRUSHER_MENU;
    public static final ModConfigSpec.BooleanValue RESEARCH_MENU;
    public static final ModConfigSpec.BooleanValue WAREHOUSE_INVENTORY;
    public static final ModConfigSpec.ConfigValue<String> WAREHOUSE_SORT;
    public static final ModConfigSpec.BooleanValue WAREHOUSE_DOWNWARDS;
    public static final ModConfigSpec.BooleanValue WAREHOUSE_JEI_SYNC;
    public static final ModConfigSpec.BooleanValue WAREHOUSE_AUTO_FOCUS;
    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("blocks");
        MINIMUM_STOCK = builder.comment("editable minimum stock in stacks, item totals and personal row ordering.").define("minimumStock", true);
        BUILDING_SCROLL = builder.comment("Buildings info in the Build Tool, recipes, research and blueprint estimates.").define("buildingScroll", true);
        COLONY_MAP_TELEPORT = builder.comment("Legacy preference, no longer used. Colony Map 2 is controlled by the world/server setting.").define("colonyMapTeleport", false);
        DEATH_LOCATIONS = builder.comment("show grave coordinates before distance in the graveyard.").define("deathLocations", true);
        CITIZEN_HISTORY = builder.comment("show citizen history. Recording requires the server addon.").define("citizenHistory", true);
        STUDENTS = builder.comment("live student skill progress in Library, Archery and Combat Academy.").define("students", true);
        TAVERN_GUESTS = builder.comment("Tavern guest list and native visitor interaction menus.").define("tavernGuests", true);
        DINING_MENU = builder.comment("Dining Hall recipe previews and kitchen/bakery menu shortcuts.").define("diningMenu", true);
        TOWNHALL_OPTIMIZER = builder.comment("Town Hall citizen optimization page. Requires the addon on the server.").define("townHallOptimizer", true);
        CITIZEN_MENU = builder.comment("skill profession tooltips and profession before the citizen name.",
                "Client only. Changes apply immediately; no server installation required.")
            .define("citizenMenu", true);
        RESOURCE_SCROLL = builder.comment("resource scroll search and a persistent client-side resource panel.")
            .define("resourceScroll", true);
        RECIPE_TEACHING = builder.comment("drag a JEI output into a teaching result slot to fill the recipe.",
                "Requires JEI. Multiple recipes open a selection; Done still confirms teaching.")
            .define("recipeTeaching", true);
        RECIPE_CHAINS = builder.comment("Review missing crafting and brewing steps before teaching.").define("recipeChains", true);
        RECIPE_REORDER = builder.comment("Drag learned recipes to change their order. Requires the server addon.")
            .define("recipeReorder", true);
        COMPOSTER_MENU = builder.comment("show per-item composter reserves. Requires the addon on the server.",
            "Hiding this UI does not disable server-side reserves.")
            .define("composterMenu", true);
        CRUSHER_MENU = builder.comment("crusher automatic processing controls. Requires the addon on the server.",
            "Hiding this UI does not disable server-side processing rules.").define("crusherMenu", true);
        RESEARCH_MENU = builder.comment("full-screen university research with branch tabs, search, zoom and panning.",
            "Client only. Research rules, costs and server permissions remain unchanged.").define("researchMenu", true);
        WAREHOUSE_INVENTORY = builder.comment("native SSN warehouse inventory tab.").define("warehouseInventory", true);
        builder.pop();
        MINIMUM_STOCK_ORDER = builder.comment("Personal minimum-stock display order by world, building and module. Does not change supply priorities.")
            .defineList("minimumStockDisplayOrder", java.util.List.of(), value -> value instanceof String s && s.length() <= 270000);
        builder.push("warehouseInventoryPreferences");
        WAREHOUSE_SORT = builder.comment("Personal SSN sorting mode, shared by warehouse inventory tabs.")
            .defineInList("sort", "NAME", java.util.Arrays.asList("NAME", "AMOUNT", "MOD"));
        WAREHOUSE_DOWNWARDS = builder.define("downwards", false);
        WAREHOUSE_JEI_SYNC = builder.define("syncJeiSearch", false);
        WAREHOUSE_AUTO_FOCUS = builder.define("autoFocusSearch", true);
        builder.pop();
        SPEC = builder.build();
    }
    private ClientConfig() { }
}








