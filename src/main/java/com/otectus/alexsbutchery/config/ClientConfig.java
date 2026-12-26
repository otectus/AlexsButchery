package com.otectus.alexsbutchery.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Presentation only; never read on a server. */
public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue CARCASS_RENDER_DISTANCE;
    public static final ModConfigSpec.BooleanValue FLOOR_HINTS;
    public static final ModConfigSpec.DoubleValue GROUND_ITEM_MAX_SPAN;
    public static final ModConfigSpec.BooleanValue CARRY_ON_PRESENTATION;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        CARCASS_RENDER_DISTANCE = b.comment("Distance in blocks beyond which carcasses, heads and trophies are not drawn.")
                .defineInRange("carcassRenderDistance", 96, 16, 256);
        FLOOR_HINTS = b.comment("Show the tool hint when looking at a floor carcass (Butchery shows its own hints for hung carcasses).")
                .define("floorHints", true);
        GROUND_ITEM_MAX_SPAN = b.comment("Optional visual cap in blocks for dropped carcass items. 0 keeps placed anatomy size; no gameplay effect.")
                .defineInRange("groundItemMaxSpan", 0D, 0D, 128D);
        CARRY_ON_PRESENTATION = b.comment("Use the built-in Carry On carcass grip and appearance adapter when no replacement render override is active.")
                .define("carryOnPresentation", true);
        SPEC = b.build();
    }

    private ClientConfig() {}
}
