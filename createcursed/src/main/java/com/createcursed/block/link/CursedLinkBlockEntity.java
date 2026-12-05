package com.createcursed.block.link;

import com.createcursed.Balance;
import com.createcursed.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.ArrayList;
import java.util.List;

/**
 * The anchor a Cursed Harness draws from. Storage is its own small buffer plus any fluid
 * container touching it: put it against a Create Fluid Tank to give your harness a huge reservoir.
 */
public class CursedLinkBlockEntity extends BlockEntity {

    private final FluidTank buffer = new FluidTank(Balance.LINK_TANK_CAPACITY, ModFluids::isCursedEnergy) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public CursedLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IFluidHandler getBuffer() {
        return buffer;
    }

    /** Fluid handlers touching the link, excluding other links (no ping-pong between them). */
    private List<IFluidHandler> neighbours() {
        List<IFluidHandler> result = new ArrayList<>();
        if (level == null) return result;
        for (Direction direction : Direction.values()) {
            BlockPos other = worldPosition.relative(direction);
            if (level.getBlockEntity(other) instanceof CursedLinkBlockEntity) continue;
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, other, direction.getOpposite());
            if (handler != null) result.add(handler);
        }
        return result;
    }

    /** Takes up to {@code amount} CE out of storage. Returns what was taken. */
    public int extractEnergy(int amount) {
        int remaining = amount;
        for (IFluidHandler handler : neighbours()) {
            if (remaining <= 0) break;
            remaining -= handler.drain(ModFluids.stack(remaining), IFluidHandler.FluidAction.EXECUTE).getAmount();
        }
        if (remaining > 0) {
            remaining -= buffer.drain(remaining, IFluidHandler.FluidAction.EXECUTE).getAmount();
        }
        return amount - remaining;
    }

    /** Puts up to {@code amount} CE into storage. Returns what was stored. */
    public int insertEnergy(int amount) {
        int remaining = amount;
        for (IFluidHandler handler : neighbours()) {
            if (remaining <= 0) break;
            remaining -= handler.fill(ModFluids.stack(remaining), IFluidHandler.FluidAction.EXECUTE);
        }
        if (remaining > 0) {
            remaining -= buffer.fill(ModFluids.stack(remaining), IFluidHandler.FluidAction.EXECUTE);
        }
        return amount - remaining;
    }

    /** Total liquid cursed energy reachable through this link. */
    public int storedEnergy() {
        int total = buffer.getFluidAmount();
        for (IFluidHandler handler : neighbours()) {
            for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack stack = handler.getFluidInTank(i);
                if (ModFluids.isCursedEnergy(stack)) total += stack.getAmount();
            }
        }
        return total;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Buffer", buffer.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        buffer.readFromNBT(registries, tag.getCompound("Buffer"));
    }
}
