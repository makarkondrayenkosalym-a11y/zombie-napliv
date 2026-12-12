package com.makarkondrayenkosalym.zombienapliv.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class HordeConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue BASE_HORDE_SIZE;
    public static final ForgeConfigSpec.IntValue GROWTH_PER_NIGHT;
    public static final ForgeConfigSpec.IntValue MAX_HORDE_SIZE;
    public static final ForgeConfigSpec.IntValue MIN_SPAWN_RADIUS;
    public static final ForgeConfigSpec.IntValue MAX_SPAWN_RADIUS;
    public static final ForgeConfigSpec.BooleanValue ALLOW_BLOCK_BREAKING;
    public static final ForgeConfigSpec.BooleanValue ALLOW_STONE_BREACH;
    public static final ForgeConfigSpec.BooleanValue ALLOW_BLOCK_BUILDING;
    public static final ForgeConfigSpec.BooleanValue REACT_TO_NOISE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("horde");

        ENABLED = builder
                .comment("Automatically send a horde every night.")
                .define("enabled", true);

        BASE_HORDE_SIZE = builder
                .comment("Starting number of zombies in one horde.")
                .defineInRange("baseHordeSize", 10, 1, 100);

        GROWTH_PER_NIGHT = builder
                .comment("Additional zombies for each night after the first.")
                .defineInRange("growthPerNight", 3, 0, 10);

        MAX_HORDE_SIZE = builder
                .comment("Maximum automatically calculated horde size.")
                .defineInRange("maxHordeSize", 60, 1, 100);

        MIN_SPAWN_RADIUS = builder
                .comment("Minimum distance from the village/player spawn center.")
                .defineInRange("minSpawnRadius", 24, 8, 96);

        MAX_SPAWN_RADIUS = builder
                .comment("Maximum distance from the village/player spawn center.")
                .defineInRange("maxSpawnRadius", 36, 12, 128);

        ALLOW_BLOCK_BREAKING = builder
                .comment("Allow horde zombies to break the small safe block whitelist.")
                .define("allowBlockBreaking", true);

        ALLOW_STONE_BREACH = builder
                .comment("Allow very slow, rare stone/cobblestone breaching from night 15.")
                .define("allowStoneBreach", true);

        ALLOW_BLOCK_BUILDING = builder
                .comment("Allow horde zombies to place a limited number of dirt blocks beneath themselves while climbing.")
                .define("allowBlockBuilding", true);

        REACT_TO_NOISE = builder
                .comment("Allow horde zombies to investigate sprinting, player damage, and player-owned projectiles.")
                .define("reactToNoise", true);

        builder.pop();
        SPEC = builder.build();
    }

    private HordeConfig() {
    }
}
