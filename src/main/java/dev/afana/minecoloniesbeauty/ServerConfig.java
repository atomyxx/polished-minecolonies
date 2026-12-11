package dev.afana.minecoloniesbeauty;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue RECIPE_REORDER;
    public static final ForgeConfigSpec.BooleanValue STUDENT_PROGRESS;
    public static final ForgeConfigSpec.BooleanValue TAVERN_GUEST_SYNC;
    public static final ForgeConfigSpec.BooleanValue HERDER_GATE_PASSAGE;
    public static final ForgeConfigSpec.BooleanValue MINE_GUARD_FIRE_RESISTANCE;
    public static final ForgeConfigSpec.BooleanValue COLONY_MAP_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue DEATH_LOCATIONS;
    public static final ForgeConfigSpec.BooleanValue CITIZEN_HISTORY;
    public static final ForgeConfigSpec.BooleanValue TOWNHALL_OPTIMIZER;
    public static final ForgeConfigSpec.BooleanValue COMPOSTER_STOCK;
    public static final ForgeConfigSpec.BooleanValue CRUSHER_PROCESSING;
    public static final ForgeConfigSpec.BooleanValue WAREHOUSE_INVENTORY;
    static {
        var builder = new ForgeConfigSpec.Builder();
        RECIPE_REORDER = builder.comment("Allow addon recipe reordering. Disabling preserves existing recipe order and native recipe controls.",
            "Server setting independent of the client recipeReorder switch. Edit while the server/world is stopped.")
            .define("blocks.recipeReorder", true);
        STUDENT_PROGRESS = builder.comment("Allow student progress and return-to-work controls. Disabling does not stop training or native hiring/firing.",
            "Server setting independent of client students. Edit while the server/world is stopped.")
            .define("blocks.studentProgress", true);
        TAVERN_GUEST_SYNC = builder.comment("synchronize visitor removal and empty guest lists. Server setting, independent of each client's Tavern UI.",
            "Disable to use native MineColonies visitor synchronization. Reopen the guest list after changing this setting.")
            .define("blocks.tavernGuestSync", true);
        HERDER_GATE_PASSAGE = builder.comment("animal herders pass through fence gates inside their own workplace without opening or closing them.")
            .define("blocks.herderGatePassage", true);
        MINE_GUARD_FIRE_RESISTANCE = builder.comment("extend the miner fire-resistance research to guards assigned to an existing mine in Mine patrol mode.")
            .define("blocks.mineGuardFireResistance", true);
        COLONY_MAP_TELEPORT = builder.comment("Enable Colony Map 2 for this world. When disabled, loaded maps become ordinary Colony Maps.",
            "Applies to every player. Re-enabling does not upgrade converted maps.").define("blocks.colonyMapTeleport", false);
        DEATH_LOCATIONS = builder.comment("include coordinates in citizen death messages and event descriptions.").define("blocks.deathLocations", true);
        CITIZEN_HISTORY = builder.comment("Record citizen careers, homes and illness in separate addon saved data. Disabling preserves existing history and marks a recording gap.").define("blocks.citizenHistory", true);
        COMPOSTER_STOCK = builder.comment("per-item warehouse reserves for composters. Server authoritative.",
            "Disabling keeps saved overrides. Existing marked requests use their general-reserve fallback; new requests use MineColonies' general setting.",
            "For live changes use /polishedminecolonies stockconfig composterStock true|false. Edit this file while stopped otherwise.")
            .define("blocks.composterStock", true);
        CRUSHER_PROCESSING = builder.comment("automatic crusher processing with allowed recipes and warehouse reserves.",
            "Colony orders keep their original rules. Disabling restores the original mode and daily limit.",
            "For live changes use /polishedminecolonies stockconfig crusherProcessing true|false. Edit this file while stopped otherwise.")
            .define("blocks.crusherProcessing", true);
        WAREHOUSE_INVENTORY = builder.comment("allow native SSN access to warehouse racks.").define("blocks.warehouseInventory", true);
        TOWNHALL_OPTIMIZER = builder.comment("allow authorized players to optimize citizen homes and jobs.").define("blocks.townHallOptimizer", true);
        SPEC = builder.build();
    }
    private ServerConfig() { }
}





