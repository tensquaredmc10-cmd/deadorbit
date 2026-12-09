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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) player.displayClientMessage(Component.literal("SEALED. Authorization required.").withStyle(ChatFormatting.RED), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
