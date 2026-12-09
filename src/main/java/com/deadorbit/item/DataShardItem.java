package com.deadorbit.item;

import com.deadorbit.lore.LoreLog;
import com.deadorbit.registry.ModComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Data Shards and Audio Logs: right-click to read. Kept after reading so you can reread. */
public class DataShardItem extends Item {
    public DataShardItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) LoreLog.open(sp, s.getOrDefault(ModComponents.LORE_ENTRY, "corrupted"));
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
