package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Overclocked sprinter. Fragile, fast, screams the moment it sees you. */
public class Burnout extends DOZombie {
    public Burnout(EntityType<? extends Burnout> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override public String variantName() { return "burnout"; }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        boolean spotted = getTarget() == null && target instanceof Player;
        super.setTarget(target);
        if (spotted && !level().isClientSide) {
            playSound(ModSounds.ENTITY_BURNOUT_SCREAM.get(), 2.5f, 0.9f + random.nextFloat() * 0.2f);
            triggerAnim("main", "ability");
            NoiseSystem.emit(level(), blockPosition(), 20);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && isEvolved() && target instanceof LivingEntity le) le.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        return hit;
    }
}
