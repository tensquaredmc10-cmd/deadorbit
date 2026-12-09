package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server suit actions. */
public record AbilityPayload(int action) implements CustomPacketPayload {
    public static final int JUMP_JET = 0, REPULSOR = 3, MEGA_BEAM = 5, MISSILES = 6, SHOCKWAVE = 7, BLADE = 8, SLAM = 9;
    /** Heavy powers in Z-cycle order. */
    public static final int[] HEAVY = {MEGA_BEAM, MISSILES, SHOCKWAVE, BLADE};
    public static final String[] HEAVY_NAMES = {"CORE BEAM", "MISSILE SWARM", "SONIC SHOCKWAVE", "NANO BLADE"};

    public static final Type<AbilityPayload> TYPE = new Type<>(DeadOrbit.id("ability"));
    public static final StreamCodec<ByteBuf, AbilityPayload> CODEC = ByteBufCodecs.VAR_INT.map(AbilityPayload::new, AbilityPayload::action);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
