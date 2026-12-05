package com.cursedculling.api;

import com.cursedculling.energy.CursedEnergyData;
import com.cursedculling.energy.CursedEnergyLogic;
import com.cursedculling.energy.SorcererGrade;
import com.cursedculling.registry.ModDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Public entry point for other mods (Create: Cursed). Everything outside this package
 * may change between versions; this class is meant to stay stable.
 *
 * Read methods work on both sides (the client copy is synced every few ticks).
 * Methods that change state should only be called on the server.
 */
public final class CursedEnergyAPI {
    private CursedEnergyAPI() {}

    /** Damage types in this tag hurt curses at full strength. Add yours via a datapack tag. */
    public static final TagKey<DamageType> EXORCISING_DAMAGE = ModDamageTypes.EXORCISING;

    /** Melee weapons in this item tag hurt curses at full strength. */
    public static final TagKey<Item> CURSED_TOOLS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("cursedculling", "cursed_tools"));

    public static float getEnergy(Player player) { return data(player).getEnergy(); }
    public static float getMaxEnergy(Player player) { return data(player).getMaxEnergy(); }
    public static int getLevel(Player player) { return data(player).getLevel(); }
    public static SorcererGrade getGrade(Player player) { return data(player).getGrade(); }
    public static int getRctLevel(Player player) { return data(player).getRctLevel(); }
    public static boolean isReinforced(Player player) { return data(player).isReinforced(); }
    public static boolean isChanneling(Player player) { return data(player).isChanneling(); }

    /**
     * Spends cursed energy if the player has enough. Counts toward mastery XP like any other use.
     * @return true if the energy was spent
     */
    public static boolean tryConsume(ServerPlayer player, float amount) {
        return CursedEnergyLogic.spend(player, data(player), amount);
    }

    /** Adds (or with a negative amount, removes) energy without granting XP. */
    public static void addEnergy(ServerPlayer player, float amount) {
        data(player).addEnergy(amount);
    }

    public static void addMasteryXp(ServerPlayer player, float xp) {
        CursedEnergyLogic.addMasteryXp(player, xp);
    }

    /** A damage source that counts as cursed energy (hurts curses fully). */
    public static DamageSource cursedEnergyDamage(Level level, @Nullable Entity attacker) {
        return ModDamageTypes.source(level, ModDamageTypes.CURSED_ENERGY, attacker);
    }

    /** True if this damage would hurt a curse at full strength. */
    public static boolean isExorcising(DamageSource source) {
        if (source.is(EXORCISING_DAMAGE)) return true;
        // Melee hits carry cursed energy when the sorcerer is reinforced or swings a cursed tool.
        return source.getDirectEntity() instanceof Player player
                && source.getEntity() == player
                && (data(player).isReinforced() || player.getMainHandItem().is(CURSED_TOOLS));
    }

    private static CursedEnergyData data(Player player) {
        return CursedEnergyLogic.get(player);
    }
}
