package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: player performed a dodge roll. */
public record DodgePayload() implements CustomPacketPayload {
    public static final DodgePayload INSTANCE = new DodgePayload();
    public static final Type<DodgePayload> TYPE = new Type<>(DeadOrbit.id("dodge"));
    public static final StreamCodec<ByteBuf, DodgePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
