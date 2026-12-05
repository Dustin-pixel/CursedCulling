package com.cursedculling.energy;

import com.cursedculling.Balance;
import com.cursedculling.entity.CurseEntity;
import com.cursedculling.registry.ModDamageTypes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** Active abilities: cursed energy output (burst / beam) and RCT output. */
public final class CursedTechniques {
    private CursedTechniques() {}

    // ------------------------------------------------------------ CE output

    public static void output(ServerPlayer player, CursedEnergyData data) {
        if (data.getOutputCooldown() > 0) return;

        boolean beam = data.canBeam() && !player.isShiftKeyDown();
        float cost = beam ? Balance.BEAM_COST : Balance.BURST_COST;
        if (!CursedEnergyLogic.spend(player, data, cost)) {
            CursedEnergyLogic.actionBar(player, "Not enough cursed energy.");
            return;
        }

        if (beam) {
            float damage = Balance.beamDamage(data.getLevel());
            traceBeam(player, Balance.BEAM_RANGE, CursedEnergyLogic.CE_DUST, target ->
                    target.hurt(ModDamageTypes.source(player.level(), ModDamageTypes.CURSED_ENERGY, player), damage));
            player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                    SoundSource.PLAYERS, 0.8f, 1.5f);
            data.setOutputCooldown(Balance.BEAM_COOLDOWN);
        } else {
            burst(player, data);
            data.setOutputCooldown(Balance.BURST_COOLDOWN);
        }
    }

    /** Short-range cone of raw cursed energy with knockback. */
    private static void burst(ServerPlayer player, CursedEnergyData data) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        float damage = Balance.burstDamage(data.getLevel());
        AABB area = player.getBoundingBox().inflate(Balance.BURST_RANGE);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !isOwnedBy(e, player))) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eye);
            double distance = toTarget.length();
            if (distance > Balance.BURST_RANGE + target.getBbWidth()) continue;
            if (distance > 0.5 && toTarget.normalize().dot(look) < 0.55) continue;

            target.hurt(ModDamageTypes.source(level, ModDamageTypes.CURSED_ENERGY, player), damage);
            target.knockback(0.9, -look.x, -look.z);
        }

        for (int i = 1; i <= 16; i++) {
            Vec3 point = eye.add(look.scale(i * 0.3));
            double spread = i * 0.04;
            level.sendParticles(CursedEnergyLogic.CE_DUST, point.x, point.y - 0.2, point.z,
                    4, spread, spread, spread, 0.0);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0f, 0.6f);
    }

    // ------------------------------------------------------------ RCT output

    public static void rctOutput(ServerPlayer player, CursedEnergyData data) {
        if (!data.canRctOutput()) {
            CursedEnergyLogic.actionBar(player, "RCT output needs RCT level " + Balance.RCT_MAX_LEVEL + ".");
            return;
        }
        if (data.getRctOutputCooldown() > 0) return;
        if (!CursedEnergyLogic.spend(player, data, Balance.RCT_OUTPUT_COST)) {
            CursedEnergyLogic.actionBar(player, "Not enough cursed energy.");
            return;
        }

        traceBeam(player, Balance.RCT_OUTPUT_RANGE, CursedEnergyLogic.RCT_DUST, target -> {
            // Positive energy annihilates curses and harms the undead; everyone else is healed.
            if (target instanceof CurseEntity || target.isInvertedHealAndHarm()) {
                target.hurt(ModDamageTypes.source(player.level(), ModDamageTypes.POSITIVE_ENERGY, player),
                        Balance.RCT_OUTPUT_CURSE_DAMAGE);
            } else {
                target.heal(Balance.RCT_OUTPUT_HEAL);
            }
        });
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 1.5f, 0.8f);
        data.setRctOutputCooldown(Balance.RCT_OUTPUT_COOLDOWN);
    }

    // ---------------------------------------------------------------- helpers

    /** Fires a straight line from the eyes, stopping at blocks, and calls {@code onHit} for each entity on it. */
    private static void traceBeam(ServerPlayer player, double range, DustParticleOptions dust,
                                  Consumer<LivingEntity> onHit) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        BlockHitResult blockHit = level.clip(new ClipContext(start, start.add(look.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getLocation();

        AABB sweep = new AABB(start, end).inflate(1.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sweep,
                e -> e != player && e.isAlive())) {
            AABB box = target.getBoundingBox().inflate(0.4);
            if (box.contains(start) || box.clip(start, end).isPresent()) {
                onHit.accept(target);
            }
        }

        double length = start.distanceTo(end);
        for (double s = 1.0; s < length; s += 0.4) {
            Vec3 point = start.add(look.scale(s));
            level.sendParticles(dust, point.x, point.y - 0.15, point.z, 2, 0.06, 0.06, 0.06, 0.0);
        }
    }

    private static boolean isOwnedBy(LivingEntity entity, ServerPlayer player) {
        return entity instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID());
    }
}
