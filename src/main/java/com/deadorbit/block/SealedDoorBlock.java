package com.deadorbit.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Unbreakable sealed blast door. The story decides when it opens (Stage 5). */
public class SealedDoorBlock extends Block {
    public SealedDoorBlock(Properties p) { super(p); }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                                                   net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof com.deadorbit.item.SignalRecorderItem) return net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            var sd = com.deadorbit.story.StoryData.get(sp.serverLevel());
            int asks = sd.counter("door_asks");
            sd.addCounter("door_asks", 1);
            sd.setFlag("door_refused");
            com.deadorbit.story.DialogueManager.open(sp, "w_door_refuse_" + Math.min(asks, 3), -1, pos);
            com.deadorbit.story.Quests.check(sp.serverLevel());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
