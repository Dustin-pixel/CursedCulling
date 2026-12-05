package com.cursedculling.entity;

import com.cursedculling.Balance;
import com.cursedculling.api.CursedEnergyAPI;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A cursed spirit. Born from the fear of villagers, so it lingers near villages and hunts them.
 * Mundane weapons barely hurt it; cursed energy does.
 */
public class CurseEntity extends Monster {
    private static final EntityDataAccessor<Integer> GRADE =
            SynchedEntityData.defineId(CurseEntity.class, EntityDataSerializers.INT);

    public CurseEntity(EntityType<? extends CurseEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, CurseGrade.GRADE_4.health)
                .add(Attributes.ATTACK_DAMAGE, CurseGrade.GRADE_4.damage)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GRADE, CurseGrade.GRADE_4.grade);
    }

    public CurseGrade getGrade() {
        return CurseGrade.of(this.entityData.get(GRADE));
    }

    /** Sets the grade and its stats. Call before adding the entity to the world. */
    public void setGrade(CurseGrade grade) {
        this.entityData.set(GRADE, grade.grade);
        setBase(Attributes.MAX_HEALTH, grade.health);
        setBase(Attributes.ATTACK_DAMAGE, grade.damage);
        setBase(Attributes.SCALE, grade.scale);
        this.setHealth(grade.health);
        this.xpReward = 3 + (5 - grade.grade) * 4;
    }

    private void setBase(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!CursedEnergyAPI.isExorcising(source) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= Balance.MUNDANE_DAMAGE_MULTIPLIER;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Grade", getGrade().grade);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Grade")) {
            // Attribute base values are saved by vanilla, so only the synced grade needs restoring.
            this.entityData.set(GRADE, tag.getInt("Grade"));
        }
    }

    @Override
    public float getVoicePitch() {
        return 0.55f + this.random.nextFloat() * 0.15f;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }
}
