package com.createcursed.block.ward;

import com.createcursed.Balance;
import com.cursedculling.api.CursedEnergyAPI;
import com.cursedculling.entity.CurseEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CurseWardBlockEntity extends KineticBlockEntity {

    public CurseWardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isActive() {
        return getSpeed() != 0 && isSpeedRequirementFulfilled() && !isOverStressed();
    }

    public double getRadius() {
        return Balance.wardRadius(getSpeed());
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide) WardTracker.add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        WardTracker.remove(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (level.getGameTime() % Balance.WARD_PULSE_TICKS != 0 || !isActive()) return;

        double radius = getRadius();
        Vec3 center = Vec3.atCenterOf(worldPosition);
        List<CurseEntity> curses = serverLevel.getEntitiesOfClass(CurseEntity.class,
                new AABB(worldPosition).inflate(radius),
                curse -> curse.distanceToSqr(center) <= radius * radius);
        float damage = Balance.wardDamage(getSpeed());
        for (CurseEntity curse : curses) {
            curse.hurt(CursedEnergyAPI.cursedEnergyDamage(serverLevel, null), damage);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, curse.getX(), curse.getY() + 1, curse.getZ(),
                    6, 0.3, 0.5, 0.3, 0.02);
        }

        // A faint ring at the edge of the veil.
        for (int i = 0; i < 12; i++) {
            double angle = (level.getGameTime() / 20.0 + i) * (Math.PI * 2 / 12);
            serverLevel.sendParticles(ParticleTypes.SOUL, center.x + Math.cos(angle) * radius, center.y,
                    center.z + Math.sin(angle) * radius, 1, 0, 0.2, 0, 0.0);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ")
                .append(isActive()
                        ? Component.translatable("createcursed.goggles.ward_active", (int) getRadius())
                        : Component.translatable("createcursed.goggles.ward_inactive"))
                .withStyle(isActive() ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        return true;
    }
}
