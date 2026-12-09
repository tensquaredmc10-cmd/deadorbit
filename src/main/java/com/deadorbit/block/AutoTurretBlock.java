package com.deadorbit.block;

import com.deadorbit.registry.ModBlockEntities;
import com.deadorbit.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Base-defence rail turret. Load it with Rail Slugs; it shoots Lattice creatures within 16 blocks. Loud. */
public class AutoTurretBlock extends BaseEntityBlock {
    public static final MapCodec<AutoTurretBlock> CODEC = simpleCodec(AutoTurretBlock::new);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 15, 14);
    public AutoTurretBlock(Properties p) { super(p); }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AutoTurretBlockEntity(pos, state); }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.AUTO_TURRET.get(), AutoTurretBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.RAIL_SLUG.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AutoTurretBlockEntity t) {
            int add = Math.min(stack.getCount(), AutoTurretBlockEntity.MAX_AMMO - t.ammo());
            t.addAmmo(add);
            stack.shrink(add);
            player.displayClientMessage(Component.literal("Turret ammo: " + t.ammo() + "/" + AutoTurretBlockEntity.MAX_AMMO).withStyle(ChatFormatting.AQUA), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AutoTurretBlockEntity t)
            player.displayClientMessage(Component.literal("Turret ammo: " + t.ammo() + "/" + AutoTurretBlockEntity.MAX_AMMO + "  (load with Rail Slugs)").withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
