package com.sjz.sjzsearch;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_FOOTPRINTS;
    public static final ForgeConfigSpec.IntValue MAX_FOOTPRINT_WIDTH;
    public static final ForgeConfigSpec.IntValue MAX_FOOTPRINT_HEIGHT;
    public static final ForgeConfigSpec.BooleanValue RARITY_SCALING;
    public static final ForgeConfigSpec.IntValue REBALANCE_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue SEARCH_ENABLED;
    public static final ForgeConfigSpec.IntValue SCAN_STAGGER_MS;
    public static final ForgeConfigSpec.IntValue SCAN_BASE_MS;
    public static final ForgeConfigSpec.IntValue SCAN_PER_RARITY_MS;
    public static final ForgeConfigSpec.BooleanValue DEBUG_LOGGING;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Multi-slot item footprints (Petite Inventory style).").push("footprints");
        ENABLE_FOOTPRINTS = builder
                .comment("Enable multi-slot footprints in the player main inventory and container grids. Hotbar slots always stay 1x1.")
                .define("enabled", true);
        MAX_FOOTPRINT_WIDTH = builder
                .comment("Maximum footprint width in slots.")
                .defineInRange("maxWidth", 4, 1, 9);
        MAX_FOOTPRINT_HEIGHT = builder
                .comment("Maximum footprint height in slots.")
                .defineInRange("maxHeight", 3, 1, 6);
        RARITY_SCALING = builder
                .comment("Make non-stackable items larger as their RarityCore rarity increases.")
                .define("rarityScaling", true);
        REBALANCE_INTERVAL_TICKS = builder
                .comment("How often (in ticks) footprint reservations are recalculated.")
                .defineInRange("rebalanceIntervalTicks", 10, 1, 200);
        builder.pop();

        builder.comment("Delta Force style container searching.").push("search");
        SEARCH_ENABLED = builder
                .comment("Hide container items and require a scan before they can be taken.")
                .define("enabled", true);
        SCAN_STAGGER_MS = builder
                .comment("Delay between the start of consecutive item scans, in milliseconds. The top-left item starts first.")
                .defineInRange("staggerMs", 120, 0, 5000);
        SCAN_BASE_MS = builder
                .comment("Base scan duration in milliseconds.")
                .defineInRange("baseMs", 350, 0, 20000);
        SCAN_PER_RARITY_MS = builder
                .comment("Extra scan duration per rarity level, in milliseconds.")
                .defineInRange("perRarityMs", 220, 0, 20000);
        builder.pop();

        DEBUG_LOGGING = builder.comment("Verbose logging for development.").define("debugLogging", false);

        SPEC = builder.build();
    }

    private Config() {
    }

    public static int scanDurationMs(int rarity) {
        return Math.max(0, SCAN_BASE_MS.get() + Math.max(0, rarity) * SCAN_PER_RARITY_MS.get());
    }
}
