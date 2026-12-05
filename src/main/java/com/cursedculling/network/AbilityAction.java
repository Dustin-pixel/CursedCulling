package com.cursedculling.network;

public enum AbilityAction {
    /** Held: fast CE regeneration, you're slowed while focusing. */
    CHANNEL,
    /** Toggle: CE flows through the body for strength, armor, speed and jump. */
    REINFORCE,
    /** Press: burst, or a beam once max CE is high enough. */
    OUTPUT,
    /** Held: Reverse Cursed Technique healing. */
    RCT,
    /** Press: positive energy output (RCT level 5). */
    RCT_OUTPUT;

    private static final AbilityAction[] VALUES = values();

    public static AbilityAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : CHANNEL;
    }
}
