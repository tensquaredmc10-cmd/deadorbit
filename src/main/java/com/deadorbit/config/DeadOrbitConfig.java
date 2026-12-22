package com.deadorbit.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Every hard-mode number lives here (config/deadorbit-common.toml). */
public final class DeadOrbitConfig {
    public static final ModConfigSpec SPEC;

    // Infection
    public static final ModConfigSpec.DoubleValue INFECTION_PER_HIT;
    public static final ModConfigSpec.DoubleValue INFECTION_DECAY_PER_MINUTE;
    public static final ModConfigSpec.BooleanValue TURN_INTO_KEEPER;
    // Noise
    public static final ModConfigSpec.IntValue NOISE_SPRINT_RADIUS;
    public static final ModConfigSpec.IntValue NOISE_GUNFIRE_RADIUS;
    public static final ModConfigSpec.IntValue NOISE_BLOCK_BREAK_RADIUS;
    // Signal storms & hordes
    public static final ModConfigSpec.IntValue SIGNAL_STORM_INTERVAL_DAYS;
    public static final ModConfigSpec.DoubleValue SIGNAL_STORM_SPAWN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue HORDE_SCALE_PER_DAY;
    public static final ModConfigSpec.IntValue EVOLVED_START_DAY;
    public static final ModConfigSpec.BooleanValue ZOMBIES_BURN_IN_DAYLIGHT;
    public static final ModConfigSpec.BooleanValue EVOLVED_BREAK_BLOCKS;
    // Scarcity
    public static final ModConfigSpec.DoubleValue LOOT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue FOOD_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ARMOR_WEAR_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue DISABLE_NATURAL_REGEN;
    // Death
    public static final ModConfigSpec.BooleanValue FORCE_HARDCORE;
    // Combat
    public static final ModConfigSpec.DoubleValue HEADSHOT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue MAX_STAMINA;
    public static final ModConfigSpec.DoubleValue DODGE_STAMINA_COST;
    public static final ModConfigSpec.BooleanValue LIMB_DAMAGE;
    // Compat
    public static final ModConfigSpec.BooleanValue TACZ_INTEGRATION;
    public static final ModConfigSpec.BooleanValue CUSTOM_TITLE_SCREEN;
    // Meta horror (client)
    public static final ModConfigSpec.BooleanValue META_HORROR;
    public static final ModConfigSpec.BooleanValue META_USE_NAME;
    public static final ModConfigSpec.BooleanValue META_WRITE_FILES;
    public static final ModConfigSpec.BooleanValue META_FAKE_CRASHES;
    public static final ModConfigSpec.BooleanValue META_REDUCE_GLITCH_EFFECTS;
    public static final ModConfigSpec.BooleanValue META_JUMPSCARES;
    public static final ModConfigSpec.BooleanValue META_WORLD_EFFECTS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("infection");
        INFECTION_PER_HIT = b.comment("Infection % added per zombie hit").defineInRange("infectionPerHit", 4.0, 0.0, 100.0);
        INFECTION_DECAY_PER_MINUTE = b.comment("Natural infection decay per minute (0 = never goes down on its own)").defineInRange("decayPerMinute", 0.0, 0.0, 100.0);
        TURN_INTO_KEEPER = b.comment("At 100% the player dies and rises as a Keeper holding their loot").define("turnIntoKeeper", true);
        b.pop();

        b.push("noise");
        NOISE_SPRINT_RADIUS = b.defineInRange("sprintRadius", 12, 0, 128);
        NOISE_GUNFIRE_RADIUS = b.defineInRange("gunfireRadius", 48, 0, 256);
        NOISE_BLOCK_BREAK_RADIUS = b.defineInRange("blockBreakRadius", 16, 0, 128);
        b.pop();

        b.push("hordes");
        SIGNAL_STORM_INTERVAL_DAYS = b.comment("Every Nth night is a Signal Storm").defineInRange("signalStormIntervalDays", 7, 1, 100);
        SIGNAL_STORM_SPAWN_MULTIPLIER = b.defineInRange("signalStormSpawnMultiplier", 2.0, 1.0, 10.0);
        HORDE_SCALE_PER_DAY = b.comment("Extra spawn weight per world day").defineInRange("hordeScalePerDay", 0.03, 0.0, 1.0);
        EVOLVED_START_DAY = b.defineInRange("evolvedStartDay", 10, 0, 1000);
        ZOMBIES_BURN_IN_DAYLIGHT = b.define("zombiesBurnInDaylight", false);
        EVOLVED_BREAK_BLOCKS = b.comment("Only Juggernauts and Evolved variants break blocks").define("evolvedBreakBlocks", true);
        b.pop();

        b.push("scarcity");
        LOOT_MULTIPLIER = b.defineInRange("lootMultiplier", 0.5, 0.0, 5.0);
        FOOD_MULTIPLIER = b.comment("Multiplier on hunger restored by food").defineInRange("foodMultiplier", 0.6, 0.0, 5.0);
        ARMOR_WEAR_MULTIPLIER = b.defineInRange("armorWearMultiplier", 2.0, 0.1, 10.0);
        DISABLE_NATURAL_REGEN = b.comment("No natural regen; heal with Med-Gel").define("disableNaturalRegen", true);
        b.pop();

        b.push("death");
        FORCE_HARDCORE = b.comment("Death ends the run (spectator mode), even in non-hardcore worlds").define("forceHardcore", true);
        b.pop();

        b.push("combat");
        HEADSHOT_MULTIPLIER = b.defineInRange("headshotMultiplier", 2.0, 1.0, 10.0);
        MAX_STAMINA = b.defineInRange("maxStamina", 100.0, 10.0, 1000.0);
        DODGE_STAMINA_COST = b.defineInRange("dodgeStaminaCost", 30.0, 0.0, 1000.0);
        LIMB_DAMAGE = b.comment("Projectile hits to the legs slow the target").define("limbDamage", true);
        b.pop();

        b.push("compat");
        TACZ_INTEGRATION = b.comment("TaCZ gunfire counts as noise and can headshot when TaCZ is installed").define("taczIntegration", true);
        b.pop();

        b.push("client");
        CUSTOM_TITLE_SCREEN = b.comment("Replace the vanilla title screen with the DEAD ORBIT menu").define("customTitleScreen", true);
        b.pop();

        b.push("meta_horror");
        META_HORROR = b.comment("Fourth-wall horror: the game notices you. Turn off for a normal experience.").define("enabled", true);
        META_USE_NAME = b.comment("Let the game use your Minecraft username").define("useName", true);
        META_WRITE_FILES = b.comment("Let the game leave files inside <minecraft folder>/deadorbit/ (never anywhere else)").define("writeFiles", true);
        META_FAKE_CRASHES = b.comment("Allow fake crash screens (they never close the game and always let you go back)").define("fakeCrashes", true);
        META_REDUCE_GLITCH_EFFECTS = b.comment("Softer, slower screen glitches (no rapid flicker)").define("reduceGlitchEffects", false);
        META_JUMPSCARES = b.comment("Allow the rare full-screen face frame and its sting").define("jumpScares", true);
        META_WORLD_EFFECTS = b.comment("Allow small harmless changes to your stuff (a renamed item, a note in your inventory)").define("worldEffects", true);
        b.pop();

        SPEC = b.build();
    }

    private DeadOrbitConfig() {}
}
