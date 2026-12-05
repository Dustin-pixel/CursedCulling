package com.cursedculling.energy;

import com.cursedculling.Balance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Per-player cursed energy state, stored as a NeoForge data attachment.
 * Saved fields persist through death; "transient" fields are input/runtime state only.
 */
public class CursedEnergyData implements INBTSerializable<CompoundTag> {
    // Saved
    private float energy = Balance.maxEnergyForLevel(1);
    private int level = 1;
    private float masteryXp = 0;
    private int rctLevel = 0;
    private float rctXp = 0;
    private boolean reinforced = false;

    // Transient
    private boolean channeling = false;
    private boolean usingRct = false;
    private int outputCooldown = 0;
    private int rctOutputCooldown = 0;
    /** Level the reinforcement attribute modifiers were applied at, or -1 if none. */
    private int appliedReinforcementLevel = -1;

    // ---- Derived ----
    public float getMaxEnergy() { return Balance.maxEnergyForLevel(level); }
    public SorcererGrade getGrade() { return SorcererGrade.forLevel(level); }
    public boolean canBeam() { return getMaxEnergy() >= Balance.BEAM_UNLOCK_MAX_CE; }
    public boolean canRctOutput() { return rctLevel >= Balance.RCT_MAX_LEVEL; }

    // ---- Energy ----
    public float getEnergy() { return energy; }
    public void setEnergy(float value) { energy = Math.max(0, Math.min(value, getMaxEnergy())); }
    public void addEnergy(float amount) { setEnergy(energy + amount); }

    /** Removes CE if there is enough. Mastery XP is granted by the caller (it needs the player). */
    public boolean consume(float amount) {
        if (energy < amount) return false;
        energy -= amount;
        return true;
    }

    // ---- Levels ----
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, level); setEnergy(energy); }
    public float getMasteryXp() { return masteryXp; }
    public void setMasteryXp(float xp) { masteryXp = Math.max(0, xp); }

    public int getRctLevel() { return rctLevel; }
    public void setRctLevel(int level) { rctLevel = Math.max(0, Math.min(level, Balance.RCT_MAX_LEVEL)); }
    public float getRctXp() { return rctXp; }
    public void setRctXp(float xp) { rctXp = Math.max(0, xp); }

    // ---- States ----
    public boolean isReinforced() { return reinforced; }
    public void setReinforced(boolean value) { reinforced = value; }
    public boolean isChanneling() { return channeling; }
    public void setChanneling(boolean value) { channeling = value; }
    public boolean isUsingRct() { return usingRct; }
    public void setUsingRct(boolean value) { usingRct = value; }

    public int getOutputCooldown() { return outputCooldown; }
    public void setOutputCooldown(int ticks) { outputCooldown = ticks; }
    public int getRctOutputCooldown() { return rctOutputCooldown; }
    public void setRctOutputCooldown(int ticks) { rctOutputCooldown = ticks; }
    public void tickCooldowns() {
        if (outputCooldown > 0) outputCooldown--;
        if (rctOutputCooldown > 0) rctOutputCooldown--;
    }

    public int getAppliedReinforcementLevel() { return appliedReinforcementLevel; }
    public void setAppliedReinforcementLevel(int level) { appliedReinforcementLevel = level; }

    // ---- Persistence ----
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Energy", energy);
        tag.putInt("Level", level);
        tag.putFloat("MasteryXp", masteryXp);
        tag.putInt("RctLevel", rctLevel);
        tag.putFloat("RctXp", rctXp);
        tag.putBoolean("Reinforced", reinforced);
        return tag;
    }

    public void load(CompoundTag tag) {
        level = Math.max(1, tag.getInt("Level"));
        masteryXp = tag.getFloat("MasteryXp");
        rctLevel = tag.getInt("RctLevel");
        rctXp = tag.getFloat("RctXp");
        reinforced = tag.getBoolean("Reinforced");
        setEnergy(tag.getFloat("Energy"));
    }

    /** Saved fields plus the states the HUD shows. Sent server -> client. */
    public CompoundTag writeSyncTag() {
        CompoundTag tag = save();
        tag.putBoolean("Channeling", channeling);
        tag.putBoolean("UsingRct", usingRct);
        return tag;
    }

    public void readSyncTag(CompoundTag tag) {
        load(tag);
        channeling = tag.getBoolean("Channeling");
        usingRct = tag.getBoolean("UsingRct");
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return save();
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        load(tag);
    }
}
