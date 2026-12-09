package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: current objective for the HUD tracker. */
public record QuestPayload(int act, String title, String desc, int progress, int goal) implements CustomPacketPayload {
    public static final Type<QuestPayload> TYPE = new Type<>(DeadOrbit.id("quest"));
    public static final StreamCodec<ByteBuf, QuestPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, QuestPayload::act, ByteBufCodecs.STRING_UTF8, QuestPayload::title, ByteBufCodecs.STRING_UTF8, QuestPayload::desc,
            ByteBufCodecs.VAR_INT, QuestPayload::progress, ByteBufCodecs.VAR_INT, QuestPayload::goal, QuestPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
