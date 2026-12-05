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

    // Cursed Thruster (Sable force units: pN; Sable gravity is 11 m/s², a default block masses 1)
    public static final int THRUSTER_TANK_CAPACITY = 4000;
    /** Thrust at full redstone signal. Create Propulsion's thruster gives 600, its creative one 10,000. */
    public static final double THRUSTER_MAX_THRUST = 1200.0;
    /** mB per tick at full throttle (scales with signal): 3 mB/t = 60 mB/s. */
    public static final float THRUSTER_MB_PER_TICK = 3f;

    // Cursed Floater
    public static final int FLOATER_TANK_CAPACITY = 2000;
    /** Most lift one floater gives: holds up ~36 default-mass blocks against 11 m/s² gravity. */
    public static final double FLOATER_MAX_LIFT = 400.0;
    public static final float FLOATER_MB_PER_TICK = 0.25f;
    /** Hover controller gains (per-second units). */
    public static final double FLOATER_KP = 3.0;
    public static final double FLOATER_KD = 2.5;
    public static final double FLOATER_KI = 0.6;
    public static final double FLOATER_INTEGRAL_LIMIT = 20.0;
    /** Blocks the hover altitude moves per right-click. */
    public static final double FLOATER_ALTITUDE_STEP = 2.0;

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
