package com.cursedculling.registry;

import com.cursedculling.CursedCulling;
import com.cursedculling.energy.CursedEnergyData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private ModAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CursedCulling.MODID);

    /** Levels and progress survive death (copyOnDeath). */
    public static final Supplier<AttachmentType<CursedEnergyData>> CURSED_ENERGY = ATTACHMENT_TYPES.register(
            "cursed_energy",
            () -> AttachmentType.serializable(CursedEnergyData::new).copyOnDeath().build());
}
