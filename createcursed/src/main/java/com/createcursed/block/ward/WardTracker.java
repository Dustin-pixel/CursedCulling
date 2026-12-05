package com.createcursed.block.ward;

import com.cursedculling.api.CurseSpawnEvent;
import com.createcursed.CreateCursed;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Keeps track of loaded wards so curse spawns inside a veil can be cancelled cheaply. */
@EventBusSubscriber(modid = CreateCursed.MODID)
public final class WardTracker {
    private WardTracker() {}

    private static final Set<CurseWardBlockEntity> WARDS = Collections.newSetFromMap(new WeakHashMap<>());

    static void add(CurseWardBlockEntity ward) {
        WARDS.add(ward);
    }

    static void remove(CurseWardBlockEntity ward) {
        WARDS.remove(ward);
    }

    @SubscribeEvent
    public static void onCurseSpawn(CurseSpawnEvent event) {
        for (CurseWardBlockEntity ward : WARDS) {
            if (ward.isRemoved() || ward.getLevel() != event.getLevel() || !ward.isActive()) continue;
            double radius = ward.getRadius();
            if (ward.getBlockPos().distSqr(event.getPos()) <= radius * radius) {
                event.setCanceled(true);
                return;
            }
        }
    }
}
