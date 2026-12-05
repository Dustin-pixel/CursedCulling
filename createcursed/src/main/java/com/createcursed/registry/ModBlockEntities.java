package com.createcursed.registry;

import com.createcursed.CreateCursed;
import com.createcursed.block.link.CursedLinkBlockEntity;
import com.createcursed.block.motor.CursedMotorBlockEntity;
import com.createcursed.block.floater.CursedFloaterBlockEntity;
import com.createcursed.block.thruster.CursedThrusterBlockEntity;
import com.createcursed.block.ward.CurseWardBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateCursed.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedMotorBlockEntity>> CURSED_MOTOR =
            BLOCK_ENTITY_TYPES.register("cursed_motor", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CursedMotorBlockEntity(ModBlockEntities.CURSED_MOTOR.get(), pos, state),
                    ModBlocks.CURSED_MOTOR.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedLinkBlockEntity>> CURSED_LINK =
            BLOCK_ENTITY_TYPES.register("cursed_link", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CursedLinkBlockEntity(ModBlockEntities.CURSED_LINK.get(), pos, state),
                    ModBlocks.CURSED_LINK.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CurseWardBlockEntity>> CURSE_WARD =
            BLOCK_ENTITY_TYPES.register("curse_ward", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CurseWardBlockEntity(ModBlockEntities.CURSE_WARD.get(), pos, state),
                    ModBlocks.CURSE_WARD.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedThrusterBlockEntity>> CURSED_THRUSTER =
            BLOCK_ENTITY_TYPES.register("cursed_thruster", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CursedThrusterBlockEntity(ModBlockEntities.CURSED_THRUSTER.get(), pos, state),
                    ModBlocks.CURSED_THRUSTER.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedFloaterBlockEntity>> CURSED_FLOATER =
            BLOCK_ENTITY_TYPES.register("cursed_floater", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CursedFloaterBlockEntity(ModBlockEntities.CURSED_FLOATER.get(), pos, state),
                    ModBlocks.CURSED_FLOATER.get()).build(null));
}
