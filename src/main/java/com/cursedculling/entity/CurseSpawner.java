package com.cursedculling.entity;

import com.cursedculling.Balance;
import com.cursedculling.api.CurseSpawnEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.cursedculling.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Spawns curses around players who are near a village (beds, bells and workstations count,
 * the same check raids use). More likely at night. Runs every {@link Balance#SPAWN_INTERVAL_TICKS}.
 */
public final class CurseSpawner {
    private CurseSpawner() {}

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % Balance.SPAWN_INTERVAL_TICKS != 0) return;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;

        RandomSource random = level.getRandom();
        float chance = level.isNight() ? Balance.SPAWN_CHANCE_NIGHT : Balance.SPAWN_CHANCE_DAY;

        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            if (!level.isCloseToVillage(player.blockPosition(), Balance.VILLAGE_SECTION_RADIUS)) continue;
            if (random.nextFloat() > chance) continue;

            int nearby = level.getEntitiesOfClass(CurseEntity.class, player.getBoundingBox().inflate(64)).size();
            if (nearby >= Balance.MAX_CURSES_NEAR_PLAYER) continue;

            trySpawnNear(level, player, random);
        }
    }

    private static void trySpawnNear(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 16 + random.nextDouble() * 24;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);

            // Curses gather in shadow during the day.
            if (level.isDay() && level.getBrightness(LightLayer.SKY, pos) > 10 && random.nextFloat() < 0.7f) continue;
            if (!level.getBlockState(pos.below()).isSolid()) continue;
            if (!level.noCollision(ModEntities.CURSE.get().getSpawnAABB(x + 0.5, y, z + 0.5))) continue;
            if (level.getNearestPlayer(x + 0.5, y, z + 0.5, 12.0, false) != null) continue;

            CurseGrade grade = CurseGrade.random(random);
            if (NeoForge.EVENT_BUS.post(new CurseSpawnEvent(level, pos, grade)).isCanceled()) return;

            CurseEntity curse = ModEntities.CURSE.get().create(level);
            if (curse == null) return;
            curse.moveTo(x + 0.5, y, z + 0.5, random.nextFloat() * 360f, 0f);
            curse.setGrade(grade);
            level.addFreshEntity(curse);
            return;
        }
    }
}
