package com.deadorbit.entity;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.ai.BreakBlockGoal;
import com.deadorbit.entity.ai.InvestigateNoiseGoal;
import com.deadorbit.system.HordeRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Shared base for every Lattice-converted creature. Daylight never burns them (Monster has no sun logic). */
public abstract class DOZombie extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Boolean> EVOLVED = SynchedEntityData.defineId(DOZombie.class, EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Nullable public BlockPos noiseTarget;
    public int noiseTicks;

    protected DOZombie(EntityType<? extends DOZombie> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    /** Asset/sound key, e.g. "keeper". */
    public abstract String variantName();

    // ---------- Evolved tier ----------
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(EVOLVED, false);
    }

    public boolean isEvolved() { return entityData.get(EVOLVED); }

    public void setEvolved(boolean evolved) {
        entityData.set(EVOLVED, evolved);
        if (evolved) {
            boost(Attributes.MAX_HEALTH, 0.5);
            boost(Attributes.ATTACK_DAMAGE, 0.3);
            boost(Attributes.MOVEMENT_SPEED, 0.1);
            setHealth(getMaxHealth());
        }
    }

    private void boost(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, double pct) {
        AttributeInstance inst = getAttribute(attr);
        if (inst != null) inst.addOrReplacePermanentModifier(new AttributeModifier(DeadOrbit.id("evolved"), pct, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    /** Only Juggernauts and Evolved variants dig through walls (config). */
    public boolean canBreakBlocks() {
        return isEvolved() && com.deadorbit.config.DeadOrbitConfig.EVOLVED_BREAK_BLOCKS.get();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, @Nullable SpawnGroupData data) {
        SpawnGroupData d = super.finalizeSpawn(level, diff, reason, data);
        if (canEvolve() && random.nextFloat() < HordeRules.evolvedChance(level.getLevel())) setEvolved(true);
        return d;
    }

    protected boolean canEvolve() { return true; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Evolved", isEvolved());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Evolved")) entityData.set(EVOLVED, true); // modifiers are saved with attributes
    }

    // ---------- AI ----------
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        addCombatGoals();
        goalSelector.addGoal(3, new BreakBlockGoal(this));
        goalSelector.addGoal(4, new InvestigateNoiseGoal(this, 1.0));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, DOZombie.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, com.deadorbit.entity.Survivor.class, 10, true, false, s -> ((com.deadorbit.entity.Survivor) s).exposed()));
    }

    protected void addCombatGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) triggerAnim("main", "attack");
        return hit;
    }

    // ---------- Sounds ----------
    protected SoundEvent sound(String key, SoundEvent fallback) {
        ResourceLocation id = DeadOrbit.id("entity." + variantName() + "." + key);
        SoundEvent s = BuiltInRegistries.SOUND_EVENT.get(id);
        return s != null ? s : fallback;
    }

    @Override protected SoundEvent getAmbientSound() { return sound("idle", SoundEvents.ZOMBIE_AMBIENT); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return sound("hurt", SoundEvents.ZOMBIE_HURT); }
    @Override protected SoundEvent getDeathSound() { return sound("death", SoundEvents.ZOMBIE_DEATH); }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource src, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, src, recentlyHit);
        if (isEvolved() && random.nextFloat() < 0.5f) spawnAtLocation(new net.minecraft.world.item.ItemStack(com.deadorbit.registry.ModItems.NANITE_DUST.get(), 1 + random.nextInt(2)));
    }

    // ---------- GeckoLib ----------
    protected RawAnimation anim(String name, boolean loop) {
        String full = "animation." + variantName() + "." + name;
        return loop ? RawAnimation.begin().thenLoop(full) : RawAnimation.begin().thenPlay(full);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = anim("idle", true), walk = anim("walk", true);
        controllers.add(new AnimationController<>(this, "main", 4,
                state -> state.setAndContinue(state.isMoving() ? walk : idle))
                .triggerableAnim("attack", anim("attack", false))
                .triggerableAnim("ability", anim("ability", false)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
