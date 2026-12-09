package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: show this log. */
public record OpenLorePayload(String entry, boolean isNew) implements CustomPacketPayload {
    public static final Type<OpenLorePayload> TYPE = new Type<>(DeadOrbit.id("open_lore"));
    public static final StreamCodec<ByteBuf, OpenLorePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, OpenLorePayload::entry, ByteBufCodecs.BOOL, OpenLorePayload::isNew, OpenLorePayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
