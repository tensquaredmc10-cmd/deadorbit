package com.deadorbit.item;

import com.deadorbit.story.DialogueManager;
import com.deadorbit.story.Quests;
import com.deadorbit.story.StoryJson;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Talk to WARDEN about your current objective. */
public class CommLinkItem extends Item {
    public CommLinkItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            var q = Quests.current(p.serverLevel());
            String node = q != null && StoryJson.nodes().containsKey("w_hint_" + q.id()) ? "w_hint_" + q.id() : "w_idle";
            DialogueManager.open(p, node);
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
