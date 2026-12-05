package com.cursedculling.registry;

import com.cursedculling.CursedCulling;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ModDamageTypes {
    private ModDamageTypes() {}

    public static final ResourceKey<DamageType> CURSED_ENERGY =
            ResourceKey.create(Registries.DAMAGE_TYPE, CursedCulling.id("cursed_energy"));
    public static final ResourceKey<DamageType> POSITIVE_ENERGY =
            ResourceKey.create(Registries.DAMAGE_TYPE, CursedCulling.id("positive_energy"));

    /**
     * Damage types in this tag hurt curses at full strength.
     * Other mods (Create: Cursed) can add their own damage types to
     * data/cursedculling/tags/damage_type/exorcising.json.
     */
    public static final TagKey<DamageType> EXORCISING =
            TagKey.create(Registries.DAMAGE_TYPE, CursedCulling.id("exorcising"));

    public static DamageSource source(Level level, ResourceKey<DamageType> key, @Nullable Entity attacker) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key),
                attacker);
    }
}
