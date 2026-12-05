package com.cursedculling.energy;

import com.cursedculling.Balance;
import com.cursedculling.CursedCulling;
import com.cursedculling.network.AbilityAction;
import com.cursedculling.network.SyncEnergyPayload;
import com.cursedculling.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.List;

/** Server-side rules for cursed energy: regeneration, channeling, reinforcement, RCT and leveling. */
public final class CursedEnergyLogic {
    private CursedEnergyLogic() {}

    private static final ResourceLocation REINFORCE_ATTACK = CursedCulling.id("reinforcement_attack");
    private static final ResourceLocation REINFORCE_ARMOR = CursedCulling.id("reinforcement_armor");
    private static final ResourceLocation REINFORCE_SPEED = CursedCulling.id("reinforcement_speed");
    private static final ResourceLocation REINFORCE_JUMP = CursedCulling.id("reinforcement_jump");
    private static final ResourceLocation REINFORCE_FALL = CursedCulling.id("reinforcement_fall");
    private static final ResourceLocation CHANNEL_SLOW = CursedCulling.id("channeling_slow");

    static final DustParticleOptions CE_DUST = new DustParticleOptions(new Vector3f(0.30f, 0.45f, 1.0f), 1.2f);
    static final DustParticleOptions RCT_DUST = new DustParticleOptions(new Vector3f(1.0f, 0.95f, 0.75f), 1.2f);

    public static CursedEnergyData get(Player player) {
        return player.getData(ModAttachments.CURSED_ENERGY);
    }

    // ------------------------------------------------------------------ tick

    public static void tick(ServerPlayer player) {
        CursedEnergyData data = get(player);
        data.tickCooldowns();

        if (!player.isAlive() || player.isSpectator()) {
            data.setChanneling(false);
            data.setUsingRct(false);
        }

        // Regeneration (boosted while channeling)
        float regen = data.getMaxEnergy() * Balance.REGEN_FRACTION_PER_TICK;
        if (data.isChanneling()) {
            regen *= Balance.CHANNEL_REGEN_MULTIPLIER;
            if (data.getEnergy() < data.getMaxEnergy()) {
                addMasteryXp(player, Balance.CHANNEL_XP_PER_TICK);
            }
            if (player.tickCount % 3 == 0) {
                player.serverLevel().sendParticles(CE_DUST, player.getX(), player.getY() + 1.0, player.getZ(),
                        3, 0.4, 0.6, 0.4, 0.0);
            }
        }
        data.addEnergy(regen);

        // Reinforcement drain
        if (data.isReinforced()) {
            if (!spend(player, data, Balance.reinforcementDrainPerTick(data.getLevel()))) {
                data.setReinforced(false);
                player.displayClientMessage(Component.literal("Your cursed energy runs dry.")
                        .withStyle(ChatFormatting.DARK_PURPLE), true);
            } else if (player.tickCount % 10 == 0) {
                player.serverLevel().sendParticles(CE_DUST, player.getX(), player.getY() + 0.9, player.getZ(),
                        2, 0.3, 0.5, 0.3, 0.0);
            }
        }

        updateModifiers(player, data);

        if (data.isUsingRct()) {
            tickRct(player, data);
        }

        if (player.tickCount % 4 == 0) {
            sync(player);
        }
    }

    // ---------------------------------------------------------------- input

    public static void handleAction(ServerPlayer player, AbilityAction action, boolean pressed) {
        CursedEnergyData data = get(player);
        if (!player.isAlive() || player.isSpectator()) return;

        switch (action) {
            case CHANNEL -> data.setChanneling(pressed);
            case REINFORCE -> {
                if (!pressed) break;
                if (!data.isReinforced() && data.getEnergy() < 5f) {
                    actionBar(player, "Not enough cursed energy to reinforce.");
                    break;
                }
                data.setReinforced(!data.isReinforced());
                actionBar(player, data.isReinforced() ? "Reinforcement: ON" : "Reinforcement: OFF");
            }
            case OUTPUT -> {
                if (pressed) CursedTechniques.output(player, data);
            }
            case RCT -> {
                if (pressed && data.getRctLevel() <= 0) {
                    actionBar(player, "You haven't grasped Reverse Cursed Technique yet ("
                            + (int) Balance.RCT_UNLOCK_MAX_CE + " max CE).");
                }
                data.setUsingRct(pressed && data.getRctLevel() > 0);
            }
            case RCT_OUTPUT -> {
                if (pressed) CursedTechniques.rctOutput(player, data);
            }
        }
        sync(player);
    }

    // ---------------------------------------------------------------- RCT

    private static void tickRct(ServerPlayer player, CursedEnergyData data) {
        int lvl = data.getRctLevel();
        if (lvl <= 0) return;
        boolean active = false;

        if (player.getHealth() < player.getMaxHealth()) {
            float heal = Math.min(Balance.RCT_HEAL_PER_TICK[lvl], player.getMaxHealth() - player.getHealth());
            if (spend(player, data, heal * Balance.RCT_CE_PER_HP[lvl])) {
                player.heal(heal);
                addRctXp(player, data, heal * Balance.RCT_XP_PER_HP);
                active = true;
            } else if (player.tickCount % 20 == 0) {
                actionBar(player, "Not enough cursed energy for RCT.");
            }
        }

        if (lvl >= Balance.RCT_CLEANSE_LEVEL && player.tickCount % 20 == 0) {
            List<Holder<MobEffect>> harmful = player.getActiveEffects().stream()
                    .map(MobEffectInstance::getEffect)
                    .filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL)
                    .toList();
            for (Holder<MobEffect> effect : harmful) {
                if (spend(player, data, 10f)) {
                    player.removeEffect(effect);
                    active = true;
                }
            }
        }

        if (active && player.tickCount % 5 == 0) {
            player.serverLevel().sendParticles(RCT_DUST, player.getX(), player.getY() + 1.0, player.getZ(),
                    4, 0.35, 0.6, 0.35, 0.0);
        }
    }

    public static void addRctXp(ServerPlayer player, CursedEnergyData data, float xp) {
        int lvl = data.getRctLevel();
        if (lvl <= 0 || lvl >= Balance.RCT_MAX_LEVEL) return;
        data.setRctXp(data.getRctXp() + xp);
        while (lvl < Balance.RCT_MAX_LEVEL && data.getRctXp() >= Balance.RCT_XP_TO_NEXT[lvl]) {
            data.setRctXp(data.getRctXp() - Balance.RCT_XP_TO_NEXT[lvl]);
            lvl++;
            data.setRctLevel(lvl);
            announce(player, "Reverse Cursed Technique reached level " + lvl + ".", ChatFormatting.GOLD);
            if (lvl == Balance.RCT_CLEANSE_LEVEL) {
                announce(player, "Your RCT now purges harmful effects.", ChatFormatting.YELLOW);
            }
            if (lvl == Balance.RCT_MAX_LEVEL) {
                data.setRctXp(0);
                announce(player, "You can now output Reverse Cursed Technique: heal others, destroy curses.",
                        ChatFormatting.YELLOW);
            }
        }
    }

    // ------------------------------------------------------------- leveling

    /** Spends CE and grants mastery XP for it. */
    public static boolean spend(ServerPlayer player, CursedEnergyData data, float amount) {
        if (!data.consume(amount)) return false;
        addMasteryXp(player, amount * Balance.XP_PER_CE_SPENT);
        return true;
    }

    public static void addMasteryXp(ServerPlayer player, float xp) {
        CursedEnergyData data = get(player);
        data.setMasteryXp(data.getMasteryXp() + xp);
        while (data.getMasteryXp() >= Balance.xpToNextLevel(data.getLevel())) {
            data.setMasteryXp(data.getMasteryXp() - Balance.xpToNextLevel(data.getLevel()));
            SorcererGrade oldGrade = data.getGrade();
            boolean couldBeam = data.canBeam();
            data.setLevel(data.getLevel() + 1);

            announce(player, "Your cursed energy grows: level " + data.getLevel()
                    + " (" + (int) data.getMaxEnergy() + " max CE).", ChatFormatting.AQUA);
            if (data.getGrade() != oldGrade) {
                announce(player, "You are now a " + data.getGrade().displayName() + " sorcerer.",
                        ChatFormatting.LIGHT_PURPLE);
            }
            if (!couldBeam && data.canBeam()) {
                announce(player, "Your output now fires as a beam (sneak for a burst).", ChatFormatting.BLUE);
            }
        }
        checkRctAwakening(player, data);
    }

    public static void checkRctAwakening(ServerPlayer player, CursedEnergyData data) {
        if (data.getRctLevel() == 0 && data.getMaxEnergy() >= Balance.RCT_UNLOCK_MAX_CE) {
            data.setRctLevel(1);
            data.setRctXp(0);
            announce(player, "You have grasped Reverse Cursed Technique. Hold the RCT key to heal.",
                    ChatFormatting.GOLD);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 1.0f, 1.2f);
        }
    }

    // ------------------------------------------------------------ attributes

    private static void updateModifiers(ServerPlayer player, CursedEnergyData data) {
        int target = data.isReinforced() ? data.getLevel() : -1;
        if (target != data.getAppliedReinforcementLevel()) {
            if (target < 0) {
                removeModifier(player, Attributes.ATTACK_DAMAGE, REINFORCE_ATTACK);
                removeModifier(player, Attributes.ARMOR, REINFORCE_ARMOR);
                removeModifier(player, Attributes.MOVEMENT_SPEED, REINFORCE_SPEED);
                removeModifier(player, Attributes.JUMP_STRENGTH, REINFORCE_JUMP);
                removeModifier(player, Attributes.SAFE_FALL_DISTANCE, REINFORCE_FALL);
            } else {
                setModifier(player, Attributes.ATTACK_DAMAGE, REINFORCE_ATTACK,
                        Balance.reinforcementAttack(target), AttributeModifier.Operation.ADD_VALUE);
                setModifier(player, Attributes.ARMOR, REINFORCE_ARMOR,
                        Balance.reinforcementArmor(target), AttributeModifier.Operation.ADD_VALUE);
                setModifier(player, Attributes.MOVEMENT_SPEED, REINFORCE_SPEED,
                        Balance.reinforcementSpeed(target), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                setModifier(player, Attributes.JUMP_STRENGTH, REINFORCE_JUMP,
                        Balance.reinforcementJump(target), AttributeModifier.Operation.ADD_VALUE);
                setModifier(player, Attributes.SAFE_FALL_DISTANCE, REINFORCE_FALL,
                        Balance.reinforcementSafeFall(target), AttributeModifier.Operation.ADD_VALUE);
            }
            data.setAppliedReinforcementLevel(target);
        }

        // Channeling slows you while you focus.
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && data.isChanneling() != speed.hasModifier(CHANNEL_SLOW)) {
            if (data.isChanneling()) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(CHANNEL_SLOW, -0.6,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else {
                speed.removeModifier(CHANNEL_SLOW);
            }
        }
    }

    private static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id,
                                    double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    private static void removeModifier(Player player, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }

    // ---------------------------------------------------------------- misc

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SyncEnergyPayload(get(player).writeSyncTag()));
    }

    static void actionBar(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.DARK_AQUA), true);
    }

    private static void announce(ServerPlayer player, String message, ChatFormatting color) {
        player.sendSystemMessage(Component.literal(message).withStyle(color));
    }
}
