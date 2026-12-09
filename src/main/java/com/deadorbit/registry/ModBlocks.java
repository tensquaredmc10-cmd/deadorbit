package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.deadorbit.block.StationBlock;
import com.deadorbit.crafting.Station;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DeadOrbit.MODID);

    public static final DeferredBlock<StationBlock> FABRICATOR = BLOCKS.register("fabricator", () -> new StationBlock(Station.FABRICATOR,
            BlockBehaviour.Properties.of().strength(3.5f, 6f).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 6)));
    public static final DeferredBlock<StationBlock> PURIFIER = BLOCKS.register("purifier", () -> new StationBlock(Station.PURIFIER,
            BlockBehaviour.Properties.of().strength(3.5f, 6f).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 8)));

    private ModBlocks() {}
}
