package com.createcursed.registry;

import com.createcursed.CreateCursed;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    private ModComponents() {}

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateCursed.MODID);

    /** Where a Cursed Harness is linked to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINK_POS =
            COMPONENTS.register("link_pos", () -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC)
                    .build());
}
