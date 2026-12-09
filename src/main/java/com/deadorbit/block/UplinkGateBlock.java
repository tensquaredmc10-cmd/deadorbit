package com.deadorbit.block;

import com.deadorbit.registry.ModItems;
import com.deadorbit.story.Finale;
import com.deadorbit.story.StoryData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Orbital relay gate. With an Uplink Key (or once someone has ascended) it carries you to the spire; in the spire it brings you home after the end. */
public class UplinkGateBlock extends Block {
    public UplinkGateBlock(Properties p) { super(p); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.UPLINK_KEY.get())) { use(level, player); return ItemInteractionResult.sidedSuccess(level.isClientSide); }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer sp) {
            StoryData sd = StoryData.get(sp.serverLevel());
            if (level.dimension() == Finale.SPIRE) {
                if (!Finale.ending.isEmpty()) Finale.returnHome(sp);
                else sp.displayClientMessage(Component.literal("The gate will not let you leave while it still stands.").withStyle(ChatFormatting.RED), true);
            } else if (sd.flag("ascended")) Finale.ascend(sp);
            else sp.displayClientMessage(Component.literal("UPLINK GATE: override signature required (Uplink Key).").withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void use(Level level, Player player) {
        if (!(player instanceof ServerPlayer sp)) return;
        if (level.dimension() == Finale.SPIRE) { if (!Finale.ending.isEmpty()) Finale.returnHome(sp); return; }
        Finale.ascend(sp);
    }
}
