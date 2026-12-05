package com.createcursed.physics;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts running floaters per ship, so each one lifts its share of the ship's weight
 * instead of every floater trying to hold up the whole ship.
 */
public final class FloaterCounter {
    private FloaterCounter() {}

    private static final class Entry {
        long tick = Long.MIN_VALUE;
        int counting;
        int lastCount;
    }

    private static final Map<UUID, Entry> COUNTS = new ConcurrentHashMap<>();

    /** Call once per game tick from every running floater. */
    public static void register(UUID ship, long gameTime) {
        Entry entry = COUNTS.computeIfAbsent(ship, id -> new Entry());
        synchronized (entry) {
            if (entry.tick != gameTime) {
                entry.lastCount = entry.counting;
                entry.counting = 0;
                entry.tick = gameTime;
            }
            entry.counting++;
        }
    }

    public static int count(UUID ship) {
        Entry entry = COUNTS.get(ship);
        if (entry == null) return 1;
        synchronized (entry) {
            return Math.max(1, Math.max(entry.lastCount, entry.counting));
        }
    }
}
