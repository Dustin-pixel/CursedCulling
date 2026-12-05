package com.createcursed.item;

import com.createcursed.block.link.CursedLinkBlockEntity;
import com.createcursed.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Sneak-right-click a Cursed Link to bind, then wear it (chest slot, or a Curios back slot).
 * While worn it tops up your cursed energy from the link's storage, and channeling
 * at full CE pushes the overflow back into storage.
 */
public class CursedHarnessItem extends Item implements Equipable {

    public CursedHarnessItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof CursedLinkBlockEntity)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack stack = context.getItemInHand();
            stack.set(ModComponents.LINK_POS.get(), GlobalPos.of(level.dimension(), context.getClickedPos()));
            level.playSound(null, context.getClickedPos(), SoundEvents.RESPAWN_ANCHOR_CHARGE,
                    SoundSource.BLOCKS, 0.8f, 1.3f);
            Player player = context.getPlayer();
            if (player != null) {
                player.displayClientMessage(Component.translatable("createcursed.cursed_harness.bound")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return this.swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos link = stack.get(ModComponents.LINK_POS.get());
        if (link == null) {
            tooltip.add(Component.translatable("createcursed.cursed_harness.unbound").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("createcursed.cursed_harness.linked",
                    link.pos().getX(), link.pos().getY(), link.pos().getZ(),
                    link.dimension().location().toString()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.add(Component.translatable("createcursed.cursed_harness.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
