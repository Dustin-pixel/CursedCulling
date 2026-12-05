package com.cursedculling.event;

import com.cursedculling.CursedCulling;
import com.cursedculling.energy.CursedEnergyLogic;
import com.cursedculling.entity.CurseEntity;
import com.cursedculling.entity.CurseSpawner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = CursedCulling.MODID)
public final class GameEvents {
    private GameEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CursedEnergyLogic.tick(player);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            CurseSpawner.tick(level);
        }
    }

    /** Exorcising a curse is the fastest way to grow your cursed energy. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof CurseEntity curse
                && event.getSource().getEntity() instanceof ServerPlayer player) {
            CursedEnergyLogic.addMasteryXp(player, curse.getGrade().masteryXp);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }
}
