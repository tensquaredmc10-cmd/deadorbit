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

    // Stage 4: story & structure blocks
    public static final DeferredBlock<com.deadorbit.block.TerminalBlock> TERMINAL = BLOCKS.register("terminal", () -> new com.deadorbit.block.TerminalBlock(
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).sound(SoundType.METAL).lightLevel(s -> 7).noOcclusion()));
    public static final DeferredBlock<com.deadorbit.block.SignalEmitterBlock> SIGNAL_EMITTER = BLOCKS.register("signal_emitter", () -> new com.deadorbit.block.SignalEmitterBlock(
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).sound(SoundType.AMETHYST).lightLevel(s -> 10)));
    public static final DeferredBlock<com.deadorbit.block.SealedDoorBlock> SEALED_BLAST_DOOR = BLOCKS.register("sealed_blast_door", () -> new com.deadorbit.block.SealedDoorBlock(
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).sound(SoundType.NETHERITE_BLOCK)));
    public static final DeferredBlock<com.deadorbit.block.UplinkGateBlock> UPLINK_GATE = BLOCKS.register("uplink_gate", () -> new com.deadorbit.block.UplinkGateBlock(
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 12)));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> ARCOLOGY_PLATING = BLOCKS.registerSimpleBlock("arcology_plating",
            BlockBehaviour.Properties.of().strength(4f, 8f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> RUSTED_PLATING = BLOCKS.registerSimpleBlock("rusted_plating",
            BlockBehaviour.Properties.of().strength(3f, 6f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredBlock<net.minecraft.world.level.block.TransparentBlock> CRACKED_GLASS = BLOCKS.register("cracked_glass",
            () -> new net.minecraft.world.level.block.TransparentBlock(BlockBehaviour.Properties.of().strength(0.4f).sound(SoundType.GLASS).noOcclusion()
                    .isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false)));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> EMERGENCY_LIGHT = BLOCKS.registerSimpleBlock("emergency_light",
            BlockBehaviour.Properties.of().strength(1f).sound(SoundType.GLASS).lightLevel(s -> 12));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> NANITE_CRUST = BLOCKS.registerSimpleBlock("nanite_crust",
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.SCULK).lightLevel(s -> 6));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> CRYO_POD = BLOCKS.register("cryo_pod", () -> new net.minecraft.world.level.block.TransparentBlock(
            BlockBehaviour.Properties.of().strength(3f, 6f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 5)
                    .isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false)));

    public static final DeferredBlock<com.deadorbit.block.SettlementBeaconBlock> SETTLEMENT_BEACON = BLOCKS.register("settlement_beacon", () -> new com.deadorbit.block.SettlementBeaconBlock(
            BlockBehaviour.Properties.of().strength(3f, 12f).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s -> 15)));

    // Stage 7: base defence
    public static final DeferredBlock<net.minecraft.world.level.block.Block> SCRAP_BARRICADE = BLOCKS.registerSimpleBlock("scrap_barricade",
            BlockBehaviour.Properties.of().strength(6f, 30f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredBlock<com.deadorbit.block.SpikedBarricadeBlock> SPIKED_BARRICADE = BLOCKS.register("spiked_barricade", () -> new com.deadorbit.block.SpikedBarricadeBlock(
            BlockBehaviour.Properties.of().strength(3f, 10f).requiresCorrectToolForDrops().sound(SoundType.CHAIN).noOcclusion()));
    public static final DeferredBlock<com.deadorbit.block.AutoTurretBlock> AUTO_TURRET = BLOCKS.register("auto_turret", () -> new com.deadorbit.block.AutoTurretBlock(
            BlockBehaviour.Properties.of().strength(5f, 20f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(s -> 4)));

    private ModBlocks() {}
}
