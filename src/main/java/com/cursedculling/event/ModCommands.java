package com.cursedculling.event;

import com.cursedculling.Balance;
import com.cursedculling.energy.CursedEnergyData;
import com.cursedculling.energy.CursedEnergyLogic;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Testing commands (op level 2):
 * /cursedculling level <n>   set mastery level
 * /cursedculling rct <n>     set RCT level (0-5)
 * /cursedculling fill        refill cursed energy
 */
public final class ModCommands {
    private ModCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cursedculling")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("level")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 200))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    CursedEnergyData data = CursedEnergyLogic.get(player);
                                    data.setLevel(IntegerArgumentType.getInteger(ctx, "value"));
                                    data.setMasteryXp(0);
                                    CursedEnergyLogic.checkRctAwakening(player, data);
                                    return feedback(ctx.getSource(), player, data);
                                })))
                .then(Commands.literal("rct")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0, Balance.RCT_MAX_LEVEL))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    CursedEnergyData data = CursedEnergyLogic.get(player);
                                    data.setRctLevel(IntegerArgumentType.getInteger(ctx, "value"));
                                    data.setRctXp(0);
                                    return feedback(ctx.getSource(), player, data);
                                })))
                .then(Commands.literal("fill")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            CursedEnergyData data = CursedEnergyLogic.get(player);
                            data.setEnergy(data.getMaxEnergy());
                            return feedback(ctx.getSource(), player, data);
                        })));
    }

    private static int feedback(CommandSourceStack source, ServerPlayer player, CursedEnergyData data) {
        CursedEnergyLogic.sync(player);
        source.sendSuccess(() -> Component.literal("Level " + data.getLevel() + " ("
                + data.getGrade().displayName() + "), " + (int) data.getEnergy() + "/" + (int) data.getMaxEnergy()
                + " CE, RCT " + data.getRctLevel()), false);
        return 1;
    }
}
