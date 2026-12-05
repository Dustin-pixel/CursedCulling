package com.cursedculling.registry;

import com.cursedculling.CursedCulling;
import com.cursedculling.entity.CurseEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CursedCulling.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<CurseEntity>> CURSE = ENTITY_TYPES.register(
            "curse",
            () -> EntityType.Builder.of(CurseEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.95f)
                    .clientTrackingRange(8)
                    .build("curse"));
}
