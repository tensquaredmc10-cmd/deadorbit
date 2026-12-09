package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server suit actions: 0 jump jet, 1 thrust on, 2 thrust off, 3 wrist laser, 4 shoulder rocket. */
public record AbilityPayload(int action) implements CustomPacketPayload {
    public static final int JUMP_JET = 0, THRUST_ON = 1, THRUST_OFF = 2, LASER = 3, ROCKET = 4;
    public static final Type<AbilityPayload> TYPE = new Type<>(DeadOrbit.id("ability"));
    public static final StreamCodec<ByteBuf, AbilityPayload> CODEC = ByteBufCodecs.VAR_INT.map(AbilityPayload::new, AbilityPayload::action);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
