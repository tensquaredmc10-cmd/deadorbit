package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Per-player data. Infection survives death so a turned player keeps their meter for the Keeper body. */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DeadOrbit.MODID);

    public static final Supplier<AttachmentType<Float>> INFECTION = ATTACHMENTS.register("infection",
            () -> AttachmentType.builder(() -> 0f).serialize(Codec.FLOAT).build());

    public static final Supplier<AttachmentType<Float>> STAMINA = ATTACHMENTS.register("stamina",
            () -> AttachmentType.builder(() -> 100f).serialize(Codec.FLOAT).build());

    public static final Supplier<AttachmentType<Float>> ENERGY = ATTACHMENTS.register("energy",
            () -> AttachmentType.builder(() -> 100f).serialize(Codec.FLOAT).build());

    public static final Supplier<AttachmentType<Float>> SHIELD = ATTACHMENTS.register("shield",
            () -> AttachmentType.builder(() -> 0f).serialize(Codec.FLOAT).build());

    private ModAttachments() {}
}
