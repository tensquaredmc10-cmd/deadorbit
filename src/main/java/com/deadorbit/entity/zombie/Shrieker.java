package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Emits a signal pulse: pulls the horde onto its target and speeds them up. Kill it first. */
public class Shrieker extends DOZombie {
    private int cooldown = 40;

    public Shrieker(EntityType<? extends Shrieker> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override public String variantName() { return "shrieker"; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        LivingEntity target = getTarget();
        if (--cooldown <= 0 && target != null && target.isAlive()) {
            cooldown = isEvolved() ? 120 : 200;
            triggerAnim("main", "ability");
            playSound(ModSounds.ENTITY_SHRIEKER_PULSE.get(), 4f, 1f);
            for (DOZombie z : level().getEntitiesOfClass(DOZombie.class, getBoundingBox().inflate(32))) {
                if (z == this) continue;
                z.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, isEvolved() ? 2 : 1));
                if (z.getTarget() == null) z.setTarget(target);
            }
            NoiseSystem.emit(level(), blockPosition(), 48);
        }
    }
}
