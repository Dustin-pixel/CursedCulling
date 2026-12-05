package com.cursedculling;

import com.cursedculling.registry.ModAttachments;
import com.cursedculling.registry.ModEntities;
import com.cursedculling.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(CursedCulling.MODID)
public class CursedCulling {
    public static final String MODID = "cursedculling";

    public CursedCulling(IEventBus modBus, ModContainer container) {
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModItems.ITEMS.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
