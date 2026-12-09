package com.deadorbit.boss;

import com.deadorbit.entity.AcidGlob;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import com.deadorbit.story.Finale;
import com.deadorbit.system.Infection;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * THE KEEPER OF ALL - final boss, 3 phases.
 * P1 (100-66%): sweeps, nanite beam, Keeper summons.
 * P2 (66-33%): rises and hovers; invulnerable while Lattice Conduits stand; acid rain, drone swarm, beam.
 * P3 (33-0%): descends; shockwaves, leap slams, Burnout summons; sings the hum.
 * At 5% it is subdued and the ending choice opens. It cannot simply be killed.
 */
public class KeeperOfAll extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(KeeperOfAll.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SUBDUED = SynchedEntityData.defineId(KeeperOfAll.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions TEAL = new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 1.6f);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("THE KEEPER OF ALL"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_20);
    private int attackTimer = 60, singTimer = 200;
    private Vec3 home = Vec3.ZERO;

    public KeeperOfAll(EntityType<? extends KeeperOfAll> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 500;
        bar.setDarkenScreen(true).setCreateWorldFog(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 900).add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PHASE, 1); b.define(SUBDUED, false); }
    public int phase() { return entityData.get(PHASE); }
    public boolean subdued() { return entityData.get(SUBDUED); }
    public void setHome(Vec3 v) { home = v; }

    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return com.deadorbit.registry.ModSounds.ENTITY_KEEPER_OF_ALL_IDLE.get(); }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s) { return com.deadorbit.registry.ModSounds.ENTITY_KEEPER_OF_ALL_HURT.get(); }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return com.deadorbit.registry.ModSounds.ENTITY_KEEPER_OF_ALL_DEATH.get(); }
    @Override public int getAmbientSoundInterval() { return 160; }
    @Override protected float getSoundVolume() { return 3f; }

    @Override protected void registerGoals() { targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false)); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    private List<LatticeConduit> conduits() {
        return level().getEntitiesOfClass(LatticeConduit.class, new AABB(home, home).inflate(40), LivingEntity::isAlive);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (subdued() || src.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) return false;
        if (phase() == 2 && !conduits().isEmpty()) {
            if (src.getEntity() instanceof ServerPlayer p) p.displayClientMessage(Component.literal("The core is shielded. Destroy the Lattice Conduits.").withStyle(ChatFormatting.AQUA), true);
            playSound(SoundEvents.AMETHYST_BLOCK_HIT, 2f, 0.5f);
            return false;
        }
        boolean r = super.hurt(src, Math.min(amount, 40f)); // no one-shots
        if (getHealth() <= getMaxHealth() * 0.05f && !subdued()) subdue();
        return r;
    }

    @Override
    public void die(DamageSource src) { if (!subdued()) subdue(); setHealth(1f); }

    private void subdue() {
        entityData.set(SUBDUED, true);
        setHealth(Math.max(1f, getMaxHealth() * 0.05f));
        setNoGravity(false);
        setTarget(null);
        triggerAnim("main", "subdue");
        if (level() instanceof ServerLevel sl) Finale.onBossSubdued(sl, this);
    }

    private void say(String text) {
        if (level() instanceof ServerLevel sl)
            for (ServerPlayer p : sl.players()) p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel sl = (ServerLevel) level();
        bar.setProgress(getHealth() / getMaxHealth());
        if (subdued()) { setDeltaMovement(0, getDeltaMovement().y, 0); bar.setColor(BossEvent.BossBarColor.WHITE); return; }
        float hp = getHealth() / getMaxHealth();
        int ph = hp > 0.66f ? 1 : hp > 0.33f ? 2 : 3;
        if (ph != phase()) enterPhase(sl, ph);
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive()) return;
        getLookControl().setLookAt(t, 30, 30);

        // Movement per phase
        if (ph == 2) {
            setNoGravity(true);
            double ang = tickCount * 0.02;
            Vec3 want = home.add(Math.cos(ang) * 10, 7 + Math.sin(tickCount * 0.05), Math.sin(ang) * 10);
            setDeltaMovement(want.subtract(position()).scale(0.08));
        } else {
            setNoGravity(false);
            if (distanceToSqr(t) > 9) getNavigation().moveTo(t, ph == 3 ? 1.3 : 1.0);
        }

        if (--singTimer <= 0 && ph == 3) {
            singTimer = 300;
            triggerAnim("main", "sing");
            for (int i = 0; i < 7; i++) sl.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, 3f,
                    com.deadorbit.item.SignalRecorderItem.PITCH[i]);
            say("The Keeper of All hums seven notes. Your Signal Recorder answers.");
        }

        if (--attackTimer > 0) return;
        int roll = random.nextInt(3);
        switch (ph) {
            case 1 -> { if (roll == 0) sweep(sl, 5, 12f); else if (roll == 1) beam(sl, t, 10f); else summon(sl, ModEntities.KEEPER.get(), 3); attackTimer = 70; }
            case 2 -> { if (roll == 0) acidRain(sl); else if (roll == 1) summon(sl, ModEntities.SECURITY_DRONE.get(), 3); else beam(sl, t, 12f); attackTimer = 60; }
            default -> { if (roll == 0) shockwave(sl); else if (roll == 1) leap(t); else summon(sl, ModEntities.BURNOUT.get(), 3); attackTimer = 50; }
        }
    }

    private void enterPhase(ServerLevel sl, int ph) {
        entityData.set(PHASE, ph);
        triggerAnim("main", "ability");
        sl.playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3f, 0.6f);
        Finale.onPhase(sl, ph);
        if (ph == 2) {
            bar.setColor(BossEvent.BossBarColor.PURPLE);
            for (int i = 0; i < 4; i++) {
                LatticeConduit c = ModEntities.LATTICE_CONDUIT.get().create(sl);
                if (c == null) continue;
                double a = i * Math.PI / 2;
                c.moveTo(home.x + Math.cos(a) * 14, home.y + 1, home.z + Math.sin(a) * 14, 0, 0);
                sl.addFreshEntity(c);
            }
        } else if (ph == 3) {
            bar.setColor(BossEvent.BossBarColor.RED);
            setNoGravity(false);
        }
    }

    private void sweep(ServerLevel sl, double r, float dmg) {
        triggerAnim("main", "attack");
        for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(r))) {
            p.hurt(damageSources().mobAttack(this), dmg);
            Vec3 away = p.position().subtract(position()).normalize();
            p.knockback(1.5, -away.x, -away.z);
            if (p instanceof ServerPlayer sp) Infection.add(sp, 3f);
        }
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY(1), getZ(), 12, r / 2, 0.5, r / 2, 0);
        sl.playSound(null, blockPosition(), com.deadorbit.registry.ModSounds.ENTITY_KEEPER_OF_ALL_ATTACK.get(), SoundSource.HOSTILE, 3f, 1f);
    }

    private void beam(ServerLevel sl, LivingEntity t, float dmg) {
        triggerAnim("main", "ability");
        Vec3 from = position().add(0, getBbHeight() * 0.6, 0), to = t.getEyePosition();
        Vec3 step = to.subtract(from).normalize().scale(0.5);
        Vec3 q = from;
        for (int i = 0; i < 120 && q.distanceToSqr(from) < to.distanceToSqr(from); i++, q = q.add(step)) sl.sendParticles(TEAL, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        if (hasLineOfSight(t)) {
            t.hurt(damageSources().indirectMagic(this, this), dmg);
            if (t instanceof ServerPlayer sp) Infection.add(sp, 5f);
        }
        sl.playSound(null, blockPosition(), com.deadorbit.registry.ModSounds.ENTITY_KEEPER_OF_ALL_ABILITY.get(), SoundSource.HOSTILE, 3f, 1f);
    }

    private void summon(ServerLevel sl, EntityType<? extends DOZombie> type, int n) {
        triggerAnim("main", "ability");
        for (int i = 0; i < n + sl.players().size() - 1; i++) {
            DOZombie z = type.create(sl);
            if (z == null) continue;
            double a = random.nextDouble() * Math.PI * 2;
            z.moveTo(home.x + Math.cos(a) * 9, home.y + 1, home.z + Math.sin(a) * 9, 0, 0);
            z.finalizeSpawn(sl, sl.getCurrentDifficultyAt(BlockPos.containing(home)), MobSpawnType.MOB_SUMMONED, null);
            z.setTarget(getTarget());
            sl.addFreshEntity(z);
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, z.getX(), z.getY() + 1, z.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
        }
    }

    private void acidRain(ServerLevel sl) {
        triggerAnim("main", "ability");
        for (ServerPlayer p : sl.players()) {
            for (int i = 0; i < 6; i++) {
                AcidGlob g = new AcidGlob(sl, this, true);
                g.setPos(p.getX() + random.nextGaussian() * 3, p.getY() + 14, p.getZ() + random.nextGaussian() * 3);
                g.setDeltaMovement(0, -0.6, 0);
                sl.addFreshEntity(g);
            }
        }
    }

    private void shockwave(ServerLevel sl) {
        triggerAnim("main", "attack");
        for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(9))) {
            p.hurt(damageSources().mobAttack(this), 10f);
            Vec3 away = p.position().subtract(position()).normalize();
            p.setDeltaMovement(away.x * 1.5, 0.9, away.z * 1.5);
            p.hurtMarked = true;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        }
        sl.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 0.5, getZ(), 10, 4, 0.2, 4, 0);
        sl.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3f, 0.6f);
    }

    private void leap(LivingEntity t) {
        triggerAnim("main", "attack");
        Vec3 d = t.position().subtract(position());
        setDeltaMovement(d.x * 0.18, 1.1, d.z * 0.18);
        hurtMarked = true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean r = super.doHurtTarget(target);
        if (r && target instanceof ServerPlayer sp) Infection.add(sp, 4f);
        return r;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", phase()); tag.putBoolean("Subdued", subdued());
        tag.putDouble("HomeX", home.x); tag.putDouble("HomeY", home.y); tag.putDouble("HomeZ", home.z);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PHASE, Math.max(1, tag.getInt("Phase"))); entityData.set(SUBDUED, tag.getBoolean("Subdued"));
        home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        RawAnimation idle = RawAnimation.begin().thenLoop("animation.keeper_of_all.idle"), walk = RawAnimation.begin().thenLoop("animation.keeper_of_all.walk"),
                hover = RawAnimation.begin().thenLoop("animation.keeper_of_all.hover"), down = RawAnimation.begin().thenLoop("animation.keeper_of_all.subdued");
        c.add(new AnimationController<>(this, "main", 6, s -> {
            if (subdued()) return s.setAndContinue(down);
            if (phase() == 2) return s.setAndContinue(hover);
            return s.setAndContinue(s.isMoving() ? walk : idle);
        }).triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.keeper_of_all.attack"))
          .triggerableAnim("ability", RawAnimation.begin().thenPlay("animation.keeper_of_all.ability"))
          .triggerableAnim("sing", RawAnimation.begin().thenPlay("animation.keeper_of_all.sing"))
          .triggerableAnim("subdue", RawAnimation.begin().thenPlay("animation.keeper_of_all.subdue")));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
