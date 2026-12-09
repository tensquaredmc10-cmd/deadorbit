package com.deadorbit.item;

import com.deadorbit.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/** Quiet melee weapon. Each hit stuns (heavy slow + weakness). Makes almost no noise. */
public class ShockBatonItem extends SwordItem {
    public ShockBatonItem(Tier tier, Properties p) { super(tier, p); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
        if (target.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 14, 0.3, 0.4, 0.3, 0.2);
            sl.playSound(null, target.blockPosition(), ModSounds.ITEM_SHOCK_BATON_HIT.get(), SoundSource.PLAYERS, 0.8f, 1.2f);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
