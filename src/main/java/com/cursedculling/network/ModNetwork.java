package com.cursedculling.network;

import com.cursedculling.CursedCulling;
import com.cursedculling.energy.CursedEnergyLogic;
import com.cursedculling.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CursedCulling.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {
    private ModNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(AbilityPayload.TYPE, AbilityPayload.STREAM_CODEC, ModNetwork::handleAbility);
        registrar.playToClient(SyncEnergyPayload.TYPE, SyncEnergyPayload.STREAM_CODEC, ModNetwork::handleSync);
    }

    private static void handleAbility(AbilityPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                CursedEnergyLogic.handleAction(player, AbilityAction.byId(payload.action()), payload.pressed());
            }
        });
    }

    // context.player() is the local player on the client, so no client-only classes are needed here.
    private static void handleSync(SyncEnergyPayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
                context.player().getData(ModAttachments.CURSED_ENERGY).readSyncTag(payload.data()));
    }
}
