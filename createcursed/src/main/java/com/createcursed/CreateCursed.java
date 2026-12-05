package com.createcursed;

import com.createcursed.registry.ModBlockEntities;
import com.createcursed.registry.ModBlocks;
import com.createcursed.registry.ModComponents;
import com.createcursed.registry.ModFluids;
import com.createcursed.registry.ModItems;
import com.createcursed.registry.ModTabs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(CreateCursed.MODID)
public class CreateCursed {
    public static final String MODID = "createcursed";

    public CreateCursed(IEventBus modBus, ModContainer container) {
        ModFluids.FLUID_TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(modBus);
        ModComponents.COMPONENTS.register(modBus);
        ModTabs.TABS.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
