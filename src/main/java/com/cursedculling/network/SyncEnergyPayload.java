package com.cursedculling.network;

import com.cursedculling.CursedCulling;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: the player's cursed energy state, for the HUD. */
public record SyncEnergyPayload(CompoundTag data) implements CustomPacketPayload {
    public static final Type<SyncEnergyPayload> TYPE = new Type<>(CursedCulling.id("sync_energy"));

    public static final StreamCodec<ByteBuf, SyncEnergyPayload> STREAM_CODEC =
            ByteBufCodecs.COMPOUND_TAG.map(SyncEnergyPayload::new, SyncEnergyPayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
