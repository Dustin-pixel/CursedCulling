package com.createcursed.event;

import com.createcursed.Balance;
import com.createcursed.CreateCursed;
import com.createcursed.block.link.CursedLinkBlockEntity;
import com.createcursed.compat.CuriosCompat;
import com.createcursed.registry.ModComponents;
import com.createcursed.registry.ModFluids;
import com.createcursed.registry.ModItems;
import com.cursedculling.api.CursedEnergyAPI;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Runs the Cursed Harness link: refills the wearer's CE from storage, and banks overflow
 * while they channel at full CE. Also lets players soak CE from pools of liquid cursed energy.
 */
@EventBusSubscriber(modid = CreateCursed.MODID)
public final class HarnessHandler {
    private HarnessHandler() {}

    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % Balance.HARNESS_INTERVAL_TICKS != 0 || !player.isAlive()) return;

        if (player.isInFluidType(ModFluids.CURSED_ENERGY_TYPE.get())) {
            CursedEnergyAPI.addEnergy(player, Balance.FLUID_REGEN_PER_INTERVAL);
        }

        ItemStack harness = findHarness(player);
        if (harness.isEmpty()) return;
        GlobalPos linkPos = harness.get(ModComponents.LINK_POS.get());
        if (linkPos == null) return;

        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(linkPos.dimension()) || !level.isLoaded(linkPos.pos())) return;
        if (!(level.getBlockEntity(linkPos.pos()) instanceof CursedLinkBlockEntity link)) return;

        float energy = CursedEnergyAPI.getEnergy(player);
        float max = CursedEnergyAPI.getMaxEnergy(player);

        if (CursedEnergyAPI.isChanneling(player)) {
            // Bank the overflow: channeling at full CE fills the reservoir.
            if (energy >= max - 1f) {
                int stored = link.insertEnergy(Balance.HARNESS_TRANSFER);
                if (stored > 0) CursedEnergyAPI.addEnergy(player, -stored);
            }
        } else {
            int wanted = Math.min(Balance.HARNESS_TRANSFER, (int) (max - energy));
            if (wanted > 0) {
                int taken = link.extractEnergy(wanted);
                if (taken > 0) CursedEnergyAPI.addEnergy(player, taken);
            }
        }
    }

    private static ItemStack findHarness(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(ModItems.CURSED_HARNESS.get())) return chest;
        if (CURIOS) return CuriosCompat.findCurio(player, ModItems.CURSED_HARNESS.get());
        return ItemStack.EMPTY;
    }
}
