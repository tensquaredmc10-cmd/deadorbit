package com.deadorbit.block;

import com.deadorbit.story.Quests;
import com.deadorbit.story.StoryData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Marks your settlement hub. Escorted survivors who reach it are saved and live here. */
public class SettlementBeaconBlock extends Block {
    public SettlementBeaconBlock(Properties p) { super(p); }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (level instanceof ServerLevel sl && sl.dimension() == Level.OVERWORLD) {
            StoryData.get(sl).setHub(pos);
            sl.getServer().getPlayerList().broadcastSystemMessage(Component.literal("Settlement hub established at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                    .withStyle(ChatFormatting.GREEN), false);
            Quests.check(sl);
        }
    }
}
