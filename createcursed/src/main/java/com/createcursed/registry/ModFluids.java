package com.createcursed.registry;

import com.createcursed.CreateCursed;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    private ModFluids() {}

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, CreateCursed.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, CreateCursed.MODID);

    public static final DeferredHolder<FluidType, FluidType> CURSED_ENERGY_TYPE = FLUID_TYPES.register(
            "cursed_energy",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid.createcursed.cursed_energy")
                    .lightLevel(10)
                    .density(800)
                    .viscosity(1500)
                    .temperature(250)
                    .canSwim(true)
                    .canDrown(true)
                    .fallDistanceModifier(0f)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

    private static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(
            CURSED_ENERGY_TYPE, ModFluids::source, ModFluids::flowing)
            .bucket(ModItems.CURSED_ENERGY_BUCKET)
            .block(ModBlocks.CURSED_ENERGY)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2);

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> CURSED_ENERGY =
            FLUIDS.register("cursed_energy", () -> new BaseFlowingFluid.Source(PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_CURSED_ENERGY =
            FLUIDS.register("flowing_cursed_energy", () -> new BaseFlowingFluid.Flowing(PROPERTIES));

    private static Fluid source() { return CURSED_ENERGY.get(); }
    private static Fluid flowing() { return FLOWING_CURSED_ENERGY.get(); }

    public static boolean isCursedEnergy(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid().isSame(CURSED_ENERGY.get());
    }

    public static boolean isCursedEnergy(FluidState state) {
        return state.getType().isSame(CURSED_ENERGY.get());
    }

    public static FluidStack stack(int amount) {
        return new FluidStack(CURSED_ENERGY.get(), amount);
    }
}
