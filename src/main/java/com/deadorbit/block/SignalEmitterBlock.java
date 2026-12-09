package com.deadorbit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.joml.Vector3f;

/** Resonance emitter that carries one of the 7 Tone Fragments. Recorded with the Signal Recorder (Stage 5). */
public class SignalEmitterBlock extends Block {
    public static final IntegerProperty FRAGMENT = IntegerProperty.create("fragment", 1, 7);

    public SignalEmitterBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FRAGMENT, 1));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FRAGMENT); }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        level.addParticle(new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 0.7f),
                pos.getX() + 0.5 + r.nextGaussian() * 0.3, pos.getY() + 1.1 + r.nextDouble() * 0.5, pos.getZ() + 0.5 + r.nextGaussian() * 0.3, 0, 0.02, 0);
        if (r.nextInt(40) == 0)
            level.playLocalSound(pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.6f, 0.5f + state.getValue(FRAGMENT) * 0.1f, false);
    }
}
