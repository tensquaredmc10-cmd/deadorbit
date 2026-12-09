package com.deadorbit.block;

import com.deadorbit.entity.DOZombie;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Scrap spikes: Lattice creatures that push into it are slowed and shredded. Players walk over it carefully. */
public class SpikedBarricadeBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    public SpikedBarricadeBlock(Properties p) { super(p); }

    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Block.box(0, 0, 0, 16, 2, 16); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (level.isClientSide || !(e instanceof DOZombie z)) return;
        z.makeStuckInBlock(state, new net.minecraft.world.phys.Vec3(0.4, 0.75, 0.4));
        if (z.tickCount % 10 == 0) {
            z.hurt(level.damageSources().cactus(), 3f);
            z.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
        }
    }
}
