package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: infection and stamina for the HUD. */
public record StatsPayload(float infection, float stamina, float maxStamina, float energy, float shield) implements CustomPacketPayload {
    public static final Type<StatsPayload> TYPE = new Type<>(DeadOrbit.id("stats"));
    public static final StreamCodec<ByteBuf, StatsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, StatsPayload::infection,
            ByteBufCodecs.FLOAT, StatsPayload::stamina,
            ByteBufCodecs.FLOAT, StatsPayload::maxStamina,
            ByteBufCodecs.FLOAT, StatsPayload::energy,
            ByteBufCodecs.FLOAT, StatsPayload::shield,
            StatsPayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
