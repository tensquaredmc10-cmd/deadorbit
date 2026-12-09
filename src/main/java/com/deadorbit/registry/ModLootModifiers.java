package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.deadorbit.loot.ScarcityLootModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, DeadOrbit.MODID);

    public static final Supplier<MapCodec<ScarcityLootModifier>> SCARCITY = MODIFIERS.register("scarcity", () -> ScarcityLootModifier.CODEC);

    private ModLootModifiers() {}
}
