package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Mini-boss in a hulking power-armour shell. Charges through walls. */
public class Juggernaut extends DOZombie {
    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    public Juggernaut(EntityType<? extends Juggernaut> type, Level level) { super(type, level); xpReward = 60; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.ARMOR, 14).add(Attributes.ARMOR_TOUGHNESS, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override public String variantName() { return "juggernaut"; }
    @Override public boolean canBreakBlocks() { return true; }

    @Override
    protected void addCombatGoals() {
        goalSelector.addGoal(1, new ChargeGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
    }

    private class ChargeGoal extends Goal {
        private int cooldown = 100, ticks;
        private Vec3 dir = Vec3.ZERO;
        ChargeGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            if (cooldown > 0) { cooldown--; return false; }
            if (t == null) return false;
            double d = distanceToSqr(t);
            return d > 25 && d < 500 && hasLineOfSight(t);
        }

        @Override public boolean canContinueToUse() { return ticks > 0; }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void start() {
            LivingEntity t = getTarget();
            dir = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            ticks = 40;
            triggerAnim("main", "ability");
            playSound(ModSounds.ENTITY_JUGGERNAUT_ABILITY.get(), 3f, 0.8f);
        }

        @Override public void stop() { cooldown = isEvolved() ? 80 : 140; ticks = 0; }

        @Override
        public void tick() {
            ticks--;
            setYRot((float) (Math.atan2(dir.z, dir.x) * 180 / Math.PI) - 90);
            yBodyRot = getYRot();
            setDeltaMovement(dir.x * 0.65, getDeltaMovement().y, dir.z * 0.65);
            smash();
            LivingEntity t = getTarget();
            if (t != null && getBoundingBox().inflate(0.6).intersects(t.getBoundingBox())) {
                doHurtTarget(t);
                t.hurt(damageSources().mobAttack(Juggernaut.this), 6);
                t.knockback(2.5, -dir.x, -dir.z);
                ticks = 0;
            }
        }

        private void smash() {
            if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
            BlockPos front = BlockPos.containing(position().add(dir.scale(1.6)));
            boolean broke = false;
            for (int dy = 0; dy < 3; dy++) for (int side = -1; side <= 1; side++) {
                BlockPos p = front.offset((int) Math.round(-dir.z * side), dy, (int) Math.round(dir.x * side));
                BlockState s = level().getBlockState(p);
                float h = s.getDestroySpeed(level(), p);
                if (!s.isAir() && h >= 0 && h < 50) { level().destroyBlock(p, true, Juggernaut.this); broke = true; }
            }
            if (broke) playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.5f, 0.6f);
        }
    }
}
