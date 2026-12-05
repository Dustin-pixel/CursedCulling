package com.createcursed;

/** Gameplay numbers for Create: Cursed. 1 mB of liquid cursed energy = 1 CE. */
public final class Balance {
    private Balance() {}

    // Cursed Motor
    public static final int MOTOR_TANK_CAPACITY = 4000;
    public static final int MOTOR_MAX_SPEED = 256;
    public static final int MOTOR_DEFAULT_SPEED = 32;
    /** mB burned per tick per RPM: 256 RPM burns 2 mB/t (40 mB/s). */
    public static final float MOTOR_MB_PER_RPM_TICK = 1f / 128f;
    /** Stress units per RPM (Create multiplies by speed). 256 RPM = 8192 SU. */
    public static final double MOTOR_STRESS_CAPACITY = 32.0;

    // Cursed Link + Harness
    public static final int LINK_TANK_CAPACITY = 4000;
    public static final int HARNESS_INTERVAL_TICKS = 5;
    /** CE moved per transfer (every 5 ticks), i.e. 100 CE per second. */
    public static final int HARNESS_TRANSFER = 25;

    // Liquid cursed energy
    public static final float FLUID_REGEN_PER_INTERVAL = 6f;

    // Curse Ward
    public static final double WARD_STRESS_IMPACT = 8.0;
    public static final int WARD_PULSE_TICKS = 20;
    public static double wardRadius(float speed) {
        return 8.0 + Math.min(16.0, Math.abs(speed) / 16.0);
    }
    public static float wardDamage(float speed) {
        return 2f + Math.abs(speed) / 32f;
    }
}
