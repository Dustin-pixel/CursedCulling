package com.createcursed.registry;

import com.createcursed.CreateCursed;
import com.createcursed.item.CursedHarnessItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateCursed.MODID);

    public static final DeferredItem<BucketItem> CURSED_ENERGY_BUCKET = ITEMS.register("cursed_energy_bucket",
            () -> new BucketItem(ModFluids.CURSED_ENERGY.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredItem<BlockItem> CURSED_MOTOR = ITEMS.register("cursed_motor",
            () -> new BlockItem(ModBlocks.CURSED_MOTOR.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> CURSED_LINK = ITEMS.register("cursed_link",
            () -> new BlockItem(ModBlocks.CURSED_LINK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> CURSE_WARD = ITEMS.register("curse_ward",
            () -> new BlockItem(ModBlocks.CURSE_WARD.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> CURSED_THRUSTER = ITEMS.register("cursed_thruster",
            () -> new BlockItem(ModBlocks.CURSED_THRUSTER.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> CURSED_FLOATER = ITEMS.register("cursed_floater",
            () -> new BlockItem(ModBlocks.CURSED_FLOATER.get(), new Item.Properties()));

    /** Worn in the chest slot (or a Curios back slot); links you to a Cursed Link's storage. */
    public static final DeferredItem<CursedHarnessItem> CURSED_HARNESS = ITEMS.register("cursed_harness",
            () -> new CursedHarnessItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    /** An iron sword steeped in liquid cursed energy. In #cursedculling:cursed_tools, so it hurts curses fully. */
    public static final DeferredItem<SwordItem> CURSED_BLADE = ITEMS.register("cursed_blade",
            () -> new SwordItem(Tiers.DIAMOND, new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4f))));
}
