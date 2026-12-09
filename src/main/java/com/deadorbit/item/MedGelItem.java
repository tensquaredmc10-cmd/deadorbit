package com.deadorbit.item;

import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.Infection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Healing and infection items. heal = instant HP, regenSeconds = Regeneration II time,
 * infection = change to infection (negative cures).
 */
public class MedGelItem extends Item {
    private final float heal;
    private final int regenSeconds;
    private final float infection;
    private final int useTicks;

    public MedGelItem(Properties p, float heal, int regenSeconds, float infection, int useTicks) {
        super(p);
        this.heal = heal; this.regenSeconds = regenSeconds; this.infection = infection; this.useTicks = useTicks;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return useTicks; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide) {
            if (heal > 0) user.heal(heal);
            if (regenSeconds > 0) user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenSeconds * 20, 1));
            if (infection != 0 && user instanceof ServerPlayer p) Infection.set(p, Infection.get(p) + infection);
            level.playSound(null, user.blockPosition(), ModSounds.ITEM_MED_GEL_USE.get(), SoundSource.PLAYERS, 1f, 1f);
        }
        if (!(user instanceof Player p && p.getAbilities().instabuild)) stack.shrink(1);
        return stack;
    }
}
