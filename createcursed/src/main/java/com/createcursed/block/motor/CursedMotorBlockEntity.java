package com.createcursed.block.motor;

import com.createcursed.Balance;
import com.createcursed.registry.ModFluids;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.List;

public class CursedMotorBlockEntity extends GeneratingKineticBlockEntity {

    protected ScrollValueBehaviour targetSpeed;
    private boolean running;
    private float fuelDebt;
    private boolean tankDirty;

    private final FluidTank tank = new FluidTank(Balance.MOTOR_TANK_CAPACITY, ModFluids::isCursedEnergy) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            tankDirty = true;
        }
    };

    public CursedMotorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IFluidHandler getTank() {
        return tank;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        int max = Balance.MOTOR_MAX_SPEED;
        targetSpeed = new KineticScrollValueBehaviour(
                Component.translatable("createcursed.cursed_motor.rotation_speed"), this, new MotorValueBox());
        targetSpeed.between(-max, max);
        targetSpeed.value = Balance.MOTOR_DEFAULT_SPEED;
        targetSpeed.withCallback(i -> this.updateGeneratedRotation());
        behaviours.add(targetSpeed);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed()) {
            updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!running || !(getBlockState().getBlock() instanceof CursedMotorBlock)) return 0;
        return convertToDirection(targetSpeed.getValue(), getBlockState().getValue(CursedMotorBlock.FACING));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        int speed = Math.abs(targetSpeed.getValue());
        boolean canRun = speed > 0 && tank.getFluidAmount() > 0;
        if (canRun) {
            fuelDebt += speed * Balance.MOTOR_MB_PER_RPM_TICK;
            int whole = (int) fuelDebt;
            if (whole > 0) {
                tank.drain(whole, IFluidHandler.FluidAction.EXECUTE);
                fuelDebt -= whole;
            }
        }

        if (canRun != running) {
            running = canRun;
            updateGeneratedRotation();
            sendData();
        } else if (tankDirty && level.getGameTime() % 10 == 0) {
            tankDirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putBoolean("Running", running);
        compound.putFloat("FuelDebt", fuelDebt);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        running = compound.getBoolean("Running");
        fuelDebt = compound.getFloat("FuelDebt");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("createcursed.goggles.cursed_energy"))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB")
                .withStyle(tank.getFluidAmount() > 0 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_GRAY));
        if (!running) {
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("createcursed.goggles.no_fuel"))
                    .withStyle(ChatFormatting.DARK_RED));
        }
        return true;
    }

    /** Puts the speed selector on the motor's sides, like Create's creative motor. */
    static class MotorValueBox extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 12.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            Direction facing = state.getValue(CursedMotorBlock.FACING);
            if (facing.getAxis() != Direction.Axis.Y && direction == Direction.DOWN) return false;
            return direction.getAxis() != facing.getAxis();
        }
    }
}
