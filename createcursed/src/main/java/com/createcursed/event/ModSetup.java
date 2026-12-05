package com.createcursed.event;

import com.createcursed.Balance;
import com.createcursed.CreateCursed;
import com.createcursed.registry.ModBlockEntities;
import com.createcursed.registry.ModBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = CreateCursed.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModSetup {
    private ModSetup() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.CAPACITIES.register(ModBlocks.CURSED_MOTOR.get(), () -> Balance.MOTOR_STRESS_CAPACITY);
            BlockStressValues.RPM.register(ModBlocks.CURSED_MOTOR.get(),
                    new BlockStressValues.GeneratedRpm(Balance.MOTOR_MAX_SPEED, true));
            BlockStressValues.IMPACTS.register(ModBlocks.CURSE_WARD.get(), () -> Balance.WARD_STRESS_IMPACT);
        });
    }

    /** Pipes, spouts and tanks can fill the motor and the link's buffer. */
    @SubscribeEvent
    public static void onCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CURSED_MOTOR.get(),
                (be, side) -> be.getTank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CURSED_LINK.get(),
                (be, side) -> be.getBuffer());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CURSED_THRUSTER.get(),
                (be, side) -> be.getTank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.CURSED_FLOATER.get(),
                (be, side) -> be.getTank());
    }
}
