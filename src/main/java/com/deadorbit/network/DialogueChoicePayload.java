package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: picked choice #index on node. */
public record DialogueChoicePayload(String node, int index) implements CustomPacketPayload {
    public static final Type<DialogueChoicePayload> TYPE = new Type<>(DeadOrbit.id("dialogue_choice"));
    public static final StreamCodec<ByteBuf, DialogueChoicePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DialogueChoicePayload::node, ByteBufCodecs.VAR_INT, DialogueChoicePayload::index, DialogueChoicePayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
