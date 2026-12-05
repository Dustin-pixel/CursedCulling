package com.createcursed.block.floater;

import com.createcursed.Balance;
import com.createcursed.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CursedFloaterBlock extends BaseEntityBlock {
    public static final MapCodec<CursedFloaterBlock> CODEC = simpleCodec(CursedFloaterBlock::new);

    public CursedFloaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.CURSED_FLOATER.get().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.CURSED_FLOATER.get(), level.isClientSide
                ? (lvl, pos, st, be) -> be.clientTick()
                : (lvl, pos, st, be) -> be.serverTick());
    }

    /** Right-click: raise hover altitude. Sneak-right-click: lower it. Shows status either way. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CursedFloaterBlockEntity floater) {
            if (!floater.isActive()) {
                player.displayClientMessage(Component.translatable("createcursed.cursed_floater.inactive",
                        floater.getFuel()).withStyle(ChatFormatting.GRAY), true);
            } else {
                floater.nudgeTarget(player.isShiftKeyDown() ? -Balance.FLOATER_ALTITUDE_STEP : Balance.FLOATER_ALTITUDE_STEP);
                player.displayClientMessage(Component.translatable("createcursed.cursed_floater.target",
                        (int) Math.round(floater.getTargetY()), floater.getFuel()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
