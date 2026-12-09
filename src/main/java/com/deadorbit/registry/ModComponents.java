package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(DeadOrbit.MODID);

    /** Which log a Data Shard / Audio Log carries. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> LORE_ENTRY = COMPONENTS.registerComponentType("lore_entry",
            b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    private ModComponents() {}
}
