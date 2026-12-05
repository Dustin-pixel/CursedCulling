package com.createcursed.registry;

import com.createcursed.CreateCursed;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {
    private ModTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateCursed.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.createcursed"))
                    .icon(() -> new ItemStack(ModItems.CURSED_MOTOR.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.CURSED_MOTOR.get());
                        output.accept(ModItems.CURSED_LINK.get());
                        output.accept(ModItems.CURSE_WARD.get());
                        output.accept(ModItems.CURSED_THRUSTER.get());
                        output.accept(ModItems.CURSED_FLOATER.get());
                        output.accept(ModItems.CURSED_HARNESS.get());
                        output.accept(ModItems.CURSED_BLADE.get());
                        output.accept(ModItems.CURSED_ENERGY_BUCKET.get());
                    })
                    .build());
}
