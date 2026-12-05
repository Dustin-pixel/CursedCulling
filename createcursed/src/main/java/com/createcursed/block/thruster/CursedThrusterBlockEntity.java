package com.createcursed.block.thruster;

import com.createcursed.Balance;
import com.createcursed.physics.CursedPropulsionBlockEntity;
import com.createcursed.physics.SablePhysics;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3f;

/**
 * Burns liquid cursed energy into thrust. The nozzle points along FACING; the ship is pushed
 * the other way. Throttle is the redstone signal strength (0–15).
 */
public class CursedThrusterBlockEntity extends CursedPropulsionBlockEntity {
    private static final DustParticleOptions PLUME = new DustParticleOptions(new Vector3f(0.55f, 0.2f, 1.0f), 1.6f);

    private volatile int throttle;

    public CursedThrusterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, Balance.THRUSTER_TANK_CAPACITY);
    }

    public int getThrottle() {
        return throttle;
    }

    private Direction nozzle() {
        return getBlockState().getValue(CursedThrusterBlock.FACING);
    }

    @Override
    public void serverTick() {
        if (level != null) {
            int signal = level.getBestNeighborSignal(worldPosition);
            if (signal != throttle) {
                throttle = signal;
                setChanged();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
        super.serverTick();
    }

    @Override
    protected boolean wantsToRun() {
        return throttle > 0;
    }

    @Override
    protected float fuelPerTick() {
        return Balance.THRUSTER_MB_PER_TICK * throttle / 15f;
    }

    @Override
    protected void applyForce(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        Direction push = nozzle().getOpposite();
        double impulse = Balance.THRUSTER_MAX_THRUST * (throttle / 15.0) * timeStep;
        Vector3d localImpulse = new Vector3d(push.getStepX(), push.getStepY(), push.getStepZ()).mul(impulse);
        SablePhysics.applyLocalImpulseAtPoint(subLevel, handle, SablePhysics.plotCenter(worldPosition), localImpulse);
    }

    @Override
    protected Vec3 localParticleDirection() {
        Direction nozzle = nozzle();
        return new Vec3(nozzle.getStepX(), nozzle.getStepY(), nozzle.getStepZ());
    }

    @Override
    protected void spawnParticles(Vec3 center, Vec3 dir) {
        if (level == null) return;
        double speed = 0.25 + 0.35 * throttle / 15.0;
        Vec3 mouth = center.add(dir.scale(0.6));
        for (int i = 0; i < 2; i++) {
            double jitter = 0.08;
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    mouth.x + (level.random.nextDouble() - 0.5) * jitter,
                    mouth.y + (level.random.nextDouble() - 0.5) * jitter,
                    mouth.z + (level.random.nextDouble() - 0.5) * jitter,
                    dir.x * speed, dir.y * speed, dir.z * speed);
        }
        level.addParticle(PLUME, mouth.x, mouth.y, mouth.z, dir.x * speed, dir.y * speed, dir.z * speed);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Throttle", throttle);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        throttle = tag.getInt("Throttle");
    }
}
