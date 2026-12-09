package com.deadorbit.item;

import com.deadorbit.entity.ScramblerGrenade;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ScramblerGrenadeItem extends Item {
    public ScramblerGrenadeItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 0.6f);
        if (!level.isClientSide) {
            ScramblerGrenade g = new ScramblerGrenade(level, player);
            g.setItem(s);
            g.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 1.1f, 1f);
            level.addFreshEntity(g);
        }
        player.getCooldowns().addCooldown(this, 30);
        s.consume(1, player);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
