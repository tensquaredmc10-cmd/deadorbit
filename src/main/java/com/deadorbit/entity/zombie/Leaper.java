package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Climbs walls, pounces, and pins you in place. */
public class Leaper extends DOZombie {
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(Leaper.class, EntityDataSerializers.BOOLEAN);

    public Leaper(EntityType<? extends Leaper> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override public String variantName() { return "leaper"; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CLIMBING, false);
    }

    @Override protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }
    @Override public boolean onClimbable() { return entityData.get(CLIMBING); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) entityData.set(CLIMBING, horizontalCollision);
    }

    @Override
    protected void addCombatGoals() {
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.55f));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof Player p && !onGround()) {
            int t = isEvolved() ? 60 : 35;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 6));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, t, 250)); // negative jump: pinned
            triggerAnim("main", "ability");
        }
        return hit;
    }

    @Override public boolean causeFallDamage(float dist, float mult, DamageSource src) { return false; }
}
