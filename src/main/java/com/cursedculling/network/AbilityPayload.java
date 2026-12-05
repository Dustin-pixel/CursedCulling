package com.cursedculling.network;

import com.cursedculling.CursedCulling;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: a key was pressed or released. */
public record AbilityPayload(int action, boolean pressed) implements CustomPacketPayload {
    public static final Type<AbilityPayload> TYPE = new Type<>(CursedCulling.id("ability"));

    public static final StreamCodec<ByteBuf, AbilityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AbilityPayload::action,
            ByteBufCodecs.BOOL, AbilityPayload::pressed,
            AbilityPayload::new);

    public AbilityPayload(AbilityAction action, boolean pressed) {
        this(action.ordinal(), pressed);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
