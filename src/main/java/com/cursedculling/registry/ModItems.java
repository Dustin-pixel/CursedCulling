package com.cursedculling.registry;

import com.cursedculling.CursedCulling;
import com.cursedculling.item.CursedRemnantItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CursedCulling.MODID);

    /** Dropped by curses. Absorb it for mastery XP; also a crafting resource for Create: Cursed. */
    public static final DeferredItem<Item> CURSED_REMNANT = ITEMS.register("cursed_remnant",
            () -> new CursedRemnantItem(new Item.Properties()));

    public static final DeferredItem<Item> CURSE_SPAWN_EGG = ITEMS.register("curse_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CURSE, 0x1E0B2B, 0x9B30FF, new Item.Properties()));
}
