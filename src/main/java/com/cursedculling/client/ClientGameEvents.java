package com.cursedculling.client;

import com.cursedculling.CursedCulling;
import com.cursedculling.network.AbilityAction;
import com.cursedculling.network.AbilityPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Turns key presses into ability packets. Held keys send a press and a release. */
@EventBusSubscriber(modid = CursedCulling.MODID, value = Dist.CLIENT)
public final class ClientGameEvents {
    private ClientGameEvents() {}

    private static boolean wasChanneling = false;
    private static boolean wasUsingRct = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            wasChanneling = false;
            wasUsingRct = false;
            return;
        }

        boolean channeling = ModKeys.CHANNEL.isDown() && mc.screen == null;
        if (channeling != wasChanneling) {
            send(AbilityAction.CHANNEL, channeling);
            wasChanneling = channeling;
        }

        boolean usingRct = ModKeys.RCT.isDown() && mc.screen == null;
        if (usingRct != wasUsingRct) {
            send(AbilityAction.RCT, usingRct);
            wasUsingRct = usingRct;
        }

        while (ModKeys.REINFORCE.consumeClick()) send(AbilityAction.REINFORCE, true);
        while (ModKeys.OUTPUT.consumeClick()) send(AbilityAction.OUTPUT, true);
        while (ModKeys.RCT_OUTPUT.consumeClick()) send(AbilityAction.RCT_OUTPUT, true);
    }

    private static void send(AbilityAction action, boolean pressed) {
        PacketDistributor.sendToServer(new AbilityPayload(action, pressed));
    }
}
