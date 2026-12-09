package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server -> client: play the ending cinematic. */
public record EndingPayload(String kind, String title, List<String> lines) implements CustomPacketPayload {
    public static final Type<EndingPayload> TYPE = new Type<>(DeadOrbit.id("ending"));
    public static final StreamCodec<ByteBuf, EndingPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, EndingPayload::kind, ByteBufCodecs.STRING_UTF8, EndingPayload::title,
            ByteBufCodecs.stringUtf8(4096).apply(ByteBufCodecs.list()), EndingPayload::lines, EndingPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
