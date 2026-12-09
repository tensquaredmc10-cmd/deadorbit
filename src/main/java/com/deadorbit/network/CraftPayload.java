package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: craft this station recipe at this station. */
public record CraftPayload(ResourceLocation recipe, BlockPos pos) implements CustomPacketPayload {
    public static final Type<CraftPayload> TYPE = new Type<>(DeadOrbit.id("craft"));
    public static final StreamCodec<ByteBuf, CraftPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, CraftPayload::recipe, BlockPos.STREAM_CODEC, CraftPayload::pos, CraftPayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
