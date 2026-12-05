package com.createcursed.registry;

import com.createcursed.CreateCursed;
import com.createcursed.block.link.CursedLinkBlock;
import com.createcursed.block.motor.CursedMotorBlock;
import com.createcursed.block.floater.CursedFloaterBlock;
import com.createcursed.block.thruster.CursedThrusterBlock;
import com.createcursed.block.ward.CurseWardBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateCursed.MODID);

    public static final DeferredBlock<LiquidBlock> CURSED_ENERGY = BLOCKS.register("cursed_energy",
            () -> new LiquidBlock(ModFluids.CURSED_ENERGY.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_PURPLE)
                            .lightLevel(state -> 10)));

    public static final DeferredBlock<CursedMotorBlock> CURSED_MOTOR = BLOCKS.register("cursed_motor",
            () -> new CursedMotorBlock(machine(MapColor.COLOR_PURPLE).noOcclusion()));

    public static final DeferredBlock<CursedLinkBlock> CURSED_LINK = BLOCKS.register("cursed_link",
            () -> new CursedLinkBlock(machine(MapColor.COLOR_PURPLE).lightLevel(state -> 6)));

    public static final DeferredBlock<CurseWardBlock> CURSE_WARD = BLOCKS.register("curse_ward",
            () -> new CurseWardBlock(machine(MapColor.TERRACOTTA_PURPLE)));

    public static final DeferredBlock<CursedThrusterBlock> CURSED_THRUSTER = BLOCKS.register("cursed_thruster",
            () -> new CursedThrusterBlock(machine(MapColor.COLOR_PURPLE).noOcclusion().lightLevel(state -> 4)));

    public static final DeferredBlock<CursedFloaterBlock> CURSED_FLOATER = BLOCKS.register("cursed_floater",
            () -> new CursedFloaterBlock(machine(MapColor.COLOR_MAGENTA).lightLevel(state -> 8)));

    private static BlockBehaviour.Properties machine(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(2.5f, 6f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK);
    }
}
