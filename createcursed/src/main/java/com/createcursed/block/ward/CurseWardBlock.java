package com.createcursed.block.ward;

import com.createcursed.registry.ModBlockEntities;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A shaft-driven veil: while spinning it exorcises nearby curses and stops new ones forming. */
public class CurseWardBlock extends RotatedPillarKineticBlock implements IBE<CurseWardBlockEntity> {

    public CurseWardBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Class<CurseWardBlockEntity> getBlockEntityClass() {
        return CurseWardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CurseWardBlockEntity> getBlockEntityType() {
        return ModBlockEntities.CURSE_WARD.get();
    }
}
