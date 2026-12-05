package com.createcursed.block.floater;

import com.createcursed.Balance;
import com.createcursed.physics.CursedPropulsionBlockEntity;
import com.createcursed.physics.FloaterCounter;
import com.createcursed.physics.SablePhysics;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/**
 * Holds a ship at a set altitude with cursed energy. When it starts running it locks onto
 * its current height; right-click to raise the target, sneak-right-click to lower it.
 * A redstone signal switches it off so the ship can land.
 *
 * The lift is a small PID controller on world height: gravity feed-forward plus proportional,
 * damping and integral terms, scaled by the ship's mass and shared between all running floaters.
 */
public class CursedFloaterBlockEntity extends CursedPropulsionBlockEntity {

    private volatile double targetY = Double.NaN;
    private double integral;

    public CursedFloaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Balance.FLOATER_TANK_CAPACITY);
    }

    public double getTargetY() {
        return targetY;
    }

    /** Moves the hover altitude by {@code delta} blocks (no effect until it's running). */
    public void nudgeTarget(double delta) {
        if (!Double.isNaN(targetY)) {
            targetY += delta;
            setChanged();
        }
    }

    @Override
    public void serverTick() {
        super.serverTick();
        if (level == null || !active) return;
        SubLevelAccess access = SableCompanion.INSTANCE.getContaining(this);
        if (access instanceof ServerSubLevel subLevel) {
            FloaterCounter.register(subLevel.getUniqueId(), level.getGameTime());
            if (Double.isNaN(targetY)) {
                targetY = worldY(subLevel);
                integral = 0;
            }
        }
    }

    private double worldY(ServerSubLevel subLevel) {
        return subLevel.logicalPose().transformPosition(SablePhysics.plotCenter(worldPosition)).y;
    }

    @Override
    protected boolean wantsToRun() {
        return level != null && !level.hasNeighborSignal(worldPosition);
    }

    @Override
    protected float fuelPerTick() {
        return Balance.FLOATER_MB_PER_TICK;
    }

    @Override
    protected void onStopped() {
        targetY = Double.NaN;
        integral = 0;
    }

    @Override
    protected void applyForce(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        double target = targetY;
        if (Double.isNaN(target)) return;

        double error = target - worldY(subLevel);
        double verticalVelocity = handle.getLinearVelocity(new Vector3d()).y;
        integral = Math.max(-Balance.FLOATER_INTEGRAL_LIMIT,
                Math.min(Balance.FLOATER_INTEGRAL_LIMIT, integral + error * timeStep));

        double acceleration = SablePhysics.GRAVITY
                + Balance.FLOATER_KP * error
                - Balance.FLOATER_KD * verticalVelocity
                + Balance.FLOATER_KI * integral;
        double share = SablePhysics.mass(subLevel) / FloaterCounter.count(subLevel.getUniqueId());
        double lift = Math.max(0, Math.min(Balance.FLOATER_MAX_LIFT, share * acceleration));

        Vector3d localImpulse = SablePhysics.worldToLocal(subLevel, new Vector3d(0, lift * timeStep, 0));
        SablePhysics.applyLocalImpulseAtPoint(subLevel, handle, SablePhysics.plotCenter(worldPosition), localImpulse);
    }

    @Override
    protected Vec3 localParticleDirection() {
        return new Vec3(0, -1, 0);
    }

    @Override
    protected void spawnParticles(Vec3 center, Vec3 down) {
        if (level == null || level.random.nextFloat() > 0.35f) return;
        level.addParticle(ParticleTypes.REVERSE_PORTAL,
                center.x + (level.random.nextDouble() - 0.5) * 0.8,
                center.y - 0.5,
                center.z + (level.random.nextDouble() - 0.5) * 0.8,
                down.x * 0.05, down.y * 0.05, down.z * 0.05);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!Double.isNaN(targetY)) tag.putDouble("TargetY", targetY);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        targetY = tag.contains("TargetY") ? tag.getDouble("TargetY") : Double.NaN;
    }
}
