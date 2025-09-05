package com.leclowndu93150.worldfarviewfixes.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

public class Config {
    private static final Builder BUILDER = new Builder();

    // Original configs from WorldFarView
    public static final IntValue LOD0_START_SIZE;
    public static final IntValue NUM_LODS;
    public static final IntValue RESOLUTION;

    // New configs for your fixes
    public static final BooleanValue DISABLE_VANILLA_FOG;
    public static final DoubleValue CUSTOM_FOG_START;
    public static final DoubleValue CUSTOM_FOG_END;
    public static final IntValue MESH_START_DISTANCE;
    public static final BooleanValue AUTO_FIT_RENDER_DISTANCE;
    public static final BooleanValue ENABLE_CROSSFADE;
    public static final DoubleValue CROSSFADE_DISTANCE;

    public static ForgeConfigSpec SPEC;

    static {
        BUILDER.push("WorldFarView Settings");

        // Original settings
        LOD0_START_SIZE = BUILDER
                .comment("The starting size for LOD0 (default: 1024)")
                .defineInRange("lod0StartSize", 1024, 128, 8192);

        NUM_LODS = BUILDER
                .comment("Number of LOD levels (default: 3)")
                .defineInRange("numLods", 3, 1, 30);

        RESOLUTION = BUILDER
                .comment("Resolution parameter (default: 20)")
                .defineInRange("resolution", 20, 1, 500);

        BUILDER.pop();
        BUILDER.push("Fog Settings");

        DISABLE_VANILLA_FOG = BUILDER
                .comment("Disable vanilla fog rendering")
                .define("disableVanillaFog", true);

        CUSTOM_FOG_START = BUILDER
                .comment("Custom fog start multiplier for LOD terrain (default: 0.8)")
                .defineInRange("customFogStart", 0.8, 0.1, 2.0);

        CUSTOM_FOG_END = BUILDER
                .comment("Custom fog end multiplier for LOD terrain (default: 1.5)")
                .defineInRange("customFogEnd", 1.5, 1.0, 10.0);

        BUILDER.pop();
        BUILDER.push("Mesh Settings");

        MESH_START_DISTANCE = BUILDER
                .comment("Distance in blocks where LOD mesh starts (0 = auto-fit to render distance)")
                .defineInRange("meshStartDistance", 0, 0, 2048);

        AUTO_FIT_RENDER_DISTANCE = BUILDER
                .comment("Automatically fit LOD mesh to render distance")
                .define("autoFitRenderDistance", true);

        ENABLE_CROSSFADE = BUILDER
                .comment("Enable crossfade between real chunks and LOD mesh")
                .define("enableCrossfade", true);

        CROSSFADE_DISTANCE = BUILDER
                .comment("Distance in blocks for crossfade transition")
                .defineInRange("crossfadeDistance", 32.0, 8.0, 128.0);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}