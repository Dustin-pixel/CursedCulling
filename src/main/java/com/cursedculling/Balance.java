package com.cursedculling;

/**
 * Every gameplay number in one place, so balancing doesn't mean hunting through logic classes.
 */
public final class Balance {
    private Balance() {}

    // ---- Cursed energy & mastery levels ----
    public static float maxEnergyForLevel(int level) {
        return 100f + 30f * (level - 1);
    }

    /** Mastery XP needed to go from {@code level} to {@code level + 1}. */
    public static float xpToNextLevel(int level) {
        return (float) (50.0 * Math.pow(level, 1.4));
    }

    /** Fraction of max CE regenerated per tick (1/600 = full bar in 30 s). */
    public static final float REGEN_FRACTION_PER_TICK = 1f / 600f;
    public static final float CHANNEL_REGEN_MULTIPLIER = 5f;
    public static final float CHANNEL_XP_PER_TICK = 0.05f;
    /** Mastery XP gained per point of CE spent. */
    public static final float XP_PER_CE_SPENT = 0.2f;

    // ---- Reinforcement ----
    public static float reinforcementDrainPerTick(int level) {
        return 0.25f + 0.01f * level;
    }
    public static double reinforcementAttack(int level) { return 1.0 + 0.2 * level; }
    public static double reinforcementArmor(int level) { return 2.0 + 0.15 * level; }
    public static double reinforcementSpeed(int level) { return 0.10 + 0.004 * level; }   // multiplied base
    public static double reinforcementJump(int level) { return 0.05 + 0.002 * level; }
    public static double reinforcementSafeFall(int level) { return 3.0 + 0.1 * level; }

    // ---- Output ----
    public static final float BURST_COST = 20f;
    public static final int BURST_COOLDOWN = 20;
    public static final double BURST_RANGE = 5.0;
    public static float burstDamage(int level) { return 4f + 0.4f * level; }

    /** Max CE needed before output becomes a beam. Level 10 reaches 370. */
    public static final float BEAM_UNLOCK_MAX_CE = 350f;
    public static final float BEAM_COST = 60f;
    public static final int BEAM_COOLDOWN = 40;
    public static final double BEAM_RANGE = 32.0;
    public static float beamDamage(int level) { return 8f + 0.6f * level; }

    // ---- Reverse Cursed Technique ----
    /** Max CE needed to awaken RCT. Level 15 reaches 520. */
    public static final float RCT_UNLOCK_MAX_CE = 500f;
    public static final int RCT_MAX_LEVEL = 5;
    /** Index = RCT level. */
    public static final float[] RCT_HEAL_PER_TICK = {0f, 0.05f, 0.10f, 0.20f, 0.30f, 0.40f};
    public static final float[] RCT_CE_PER_HP = {0f, 12f, 9f, 6f, 4.5f, 3f};
    /** XP to go from level i to i + 1. */
    public static final float[] RCT_XP_TO_NEXT = {0f, 150f, 400f, 900f, 1800f, 0f};
    public static final float RCT_XP_PER_HP = 4f;
    /** RCT level that starts purging harmful effects. */
    public static final int RCT_CLEANSE_LEVEL = 3;

    public static final float RCT_OUTPUT_COST = 80f;
    public static final int RCT_OUTPUT_COOLDOWN = 60;
    public static final double RCT_OUTPUT_RANGE = 24.0;
    public static final float RCT_OUTPUT_HEAL = 8f;
    public static final float RCT_OUTPUT_CURSE_DAMAGE = 30f;

    // ---- Curses ----
    /** Damage multiplier for curses hit by anything that isn't cursed energy. */
    public static final float MUNDANE_DAMAGE_MULTIPLIER = 0.2f;
    public static final int SPAWN_INTERVAL_TICKS = 100;
    public static final int VILLAGE_SECTION_RADIUS = 4;   // ~64 blocks
    public static final float SPAWN_CHANCE_DAY = 0.08f;
    public static final float SPAWN_CHANCE_NIGHT = 0.35f;
    public static final int MAX_CURSES_NEAR_PLAYER = 6;
}
