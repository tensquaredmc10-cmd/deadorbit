package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: the meta horror asks the world to change something small. */
public record MetaActPayload(int action) implements CustomPacketPayload {
    public static final int RENAME_ITEM = 0, LEAVE_NOTE = 1;
    public static final Type<MetaActPayload> TYPE = new Type<>(DeadOrbit.id("meta_act"));
    public static final StreamCodec<ByteBuf, MetaActPayload> CODEC = ByteBufCodecs.VAR_INT.map(MetaActPayload::new, MetaActPayload::action);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
