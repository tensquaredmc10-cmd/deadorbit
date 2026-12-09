package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server -> client: show a dialogue node with choices. */
public record DialoguePayload(String node, String speaker, String text, List<String> choices) implements CustomPacketPayload {
    public static final Type<DialoguePayload> TYPE = new Type<>(DeadOrbit.id("dialogue"));
    public static final StreamCodec<ByteBuf, DialoguePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DialoguePayload::node, ByteBufCodecs.STRING_UTF8, DialoguePayload::speaker,
            ByteBufCodecs.stringUtf8(8192), DialoguePayload::text, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), DialoguePayload::choices,
            DialoguePayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
