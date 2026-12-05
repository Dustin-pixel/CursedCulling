package com.createcursed.physics;

import com.createcursed.registry.ModFluids;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Shared base for blocks that burn liquid cursed energy to push a Sable ship (Aeronautics).
 *
 * Forces go in through {@link #sable$physicsTick}, once per physics substep. Sable only calls
 * that for blocks on its actor list, which may not include blocks loaded from disk that haven't
 * changed since, so the normal tick applies the same force as a per-tick impulse whenever the
 * physics tick hasn't reached this block.
 */
public abstract class CursedPropulsionBlockEntity extends BlockEntity implements BlockEntitySubLevelActor {

    protected final FluidTank tank;
    protected volatile boolean active;
    private volatile long lastPhysicsTick = Long.MIN_VALUE;
    private float fuelDebt;

    protected CursedPropulsionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state);
        this.tank = new FluidTank(capacity, ModFluids::isCursedEnergy) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
    }

    public IFluidHandler getTank() {
        return tank;
    }

    public int getFuel() {
        return tank.getFluidAmount();
    }

    public boolean isActive() {
        return active;
    }

    /** Whether the block wants to run this tick (redstone etc.), ignoring fuel. */
    protected abstract boolean wantsToRun();

    /** mB of liquid cursed energy burned per game tick while running. */
    protected abstract float fuelPerTick();

    /** Applies this block's force for a step of {@code timeStep} seconds. */
    protected abstract void applyForce(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep);

    /** Client-side effects while running; {@code worldPos}/{@code worldDir} are already projected off the ship. */
    protected abstract void spawnParticles(Vec3 worldPos, Vec3 worldDir);

    /** The world-space unit direction particles should travel, in this block's local frame. */
    protected abstract Vec3 localParticleDirection();

    /** Called when the block stops running (e.g. to reset a hover target). */
    protected void onStopped() {}

    // ---------------------------------------------------------------- ticking

    public void serverTick() {
        if (level == null) return;
        boolean wasActive = active;
        boolean running = wantsToRun() && tank.getFluidAmount() > 0;

        if (running) {
            fuelDebt += fuelPerTick();
            int whole = (int) fuelDebt;
            if (whole > 0) {
                tank.drain(whole, IFluidHandler.FluidAction.EXECUTE);
                fuelDebt -= whole;
            }
        }
        active = running;
        if (!running && wasActive) onStopped();

        if (running && level.getGameTime() - lastPhysicsTick > 1) {
            SubLevelAccess access = SableCompanion.INSTANCE.getContaining(this);
            if (access instanceof ServerSubLevel subLevel && !subLevel.isRemoved()) {
                RigidBodyHandle handle = RigidBodyHandle.of(subLevel);
                if (handle != null && handle.isValid()) {
                    applyForce(subLevel, handle, 1.0 / 20.0);
                }
            }
        }

        if (wasActive != running) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void clientTick() {
        if (level == null || !active || level.random.nextFloat() > 0.6f) return;
        Vec3 pos = Vec3.atCenterOf(worldPosition);
        Vec3 dir = localParticleDirection();
        SubLevelAccess access = SableCompanion.INSTANCE.getContaining(this);
        if (access != null) {
            pos = access.logicalPose().transformPosition(pos);
            dir = access.logicalPose().transformNormal(dir);
        }
        spawnParticles(pos, dir);
    }

    @Override
    public void sable$physicsTick(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        if (level != null) lastPhysicsTick = level.getGameTime();
        if (active) applyForce(subLevel, handle, timeStep);
    }

    // ------------------------------------------------------------------- data

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("Active", active);
        tag.putFloat("FuelDebt", fuelDebt);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        active = tag.getBoolean("Active");
        fuelDebt = tag.getFloat("FuelDebt");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
