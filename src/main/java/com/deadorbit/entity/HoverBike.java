package com.deadorbit.entity;

import com.deadorbit.registry.ModItems;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Hover-bike. Right-click to ride, WASD to steer, it floats a block above the ground and climbs small ledges.
 * Runs on fuel: sneak-right-click with a Plasma Cell to refuel. Sneak-punch to pick it back up. Loud while moving.
 */
public class HoverBike extends PathfinderMob implements GeoEntity {
    public static final int MAX_FUEL = 6000, CELL_FUEL = 1800;
    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(HoverBike.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public double debugTarget = Double.NaN, debugDy = Double.NaN;

    public HoverBike(EntityType<? extends HoverBike> type, Level level) { super(type, level); setPersistenceRequired(); setNoGravity(true); }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.STEP_HEIGHT, 1.6)
                .add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(FUEL, 1200); }
    public int fuel() { return entityData.get(FUEL); }
    @Override protected void registerGoals() {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }

    @Nullable @Override
    public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }

    @Override
    protected void tickRidden(Player player, Vec3 input) {
        super.tickRidden(player, input);
        setYRot(player.getYRot());
        yRotO = getYRot();
        setXRot(0);
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        if (fuel() <= 0) return Vec3.ZERO;
        float strafe = player.xxa * 0.4f, fwd = player.zza;
        if (fwd < 0) fwd *= 0.35f;
        return new Vec3(strafe, 0, fwd);
    }

    @Override protected float getRiddenSpeed(Player player) { return fuel() > 0 ? 0.42f : 0f; }

    @Override
    public void tick() {
        super.tick();
        // Hover one block above whatever is below
        Vec3 pos = position();
        var hit = level().clip(new ClipContext(pos.add(0, 0.5, 0), pos.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        double target = hit.getType() == HitResult.Type.MISS ? pos.y - 1 : hit.getLocation().y + 1.0;
        Vec3 v = getDeltaMovement();
        double dy = Math.max(-0.5, Math.min(0.4, (target - pos.y) * 0.35));
        debugTarget = target; debugDy = dy;
        if (!isVehicle() && !level().isClientSide) {
            // parked: settle directly onto the hover cushion
            setPos(pos.x, pos.y + dy, pos.z);
            setDeltaMovement(v.x * 0.6, 0, v.z * 0.6);
        } else {
            setDeltaMovement(v.x, dy, v.z);
        }
        boolean moving = v.horizontalDistanceSqr() > 0.002 && isVehicle();
        if (level().isClientSide) {
            if (tickCount % 2 == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.1, getZ(), 0, -0.05, 0);
        } else if (moving) {
            entityData.set(FUEL, Math.max(0, fuel() - 1));
            if (tickCount % 20 == 0) NoiseSystem.emit(level(), blockPosition(), 20);
            if (fuel() == 0 && getControllingPassenger() instanceof Player p)
                p.displayClientMessage(Component.literal("Hover-bike out of fuel - sneak + Plasma Cell to refuel").withStyle(ChatFormatting.RED), true);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && s.is(ModItems.PLASMA_CELL.get())) {
            if (!level().isClientSide) {
                entityData.set(FUEL, Math.min(MAX_FUEL, fuel() + CELL_FUEL));
                s.consume(1, player);
                playSound(SoundEvents.BEACON_POWER_SELECT, 1f, 1.6f);
                player.displayClientMessage(Component.literal("Fuel: " + fuel() * 100 / MAX_FUEL + "%").withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!isVehicle() && !player.isShiftKeyDown()) {
            if (!level().isClientSide) player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (src.getEntity() instanceof Player p && p.isShiftKeyDown() && !isVehicle()) {
            if (level() instanceof ServerLevel) {
                ItemStack drop = new ItemStack(ModItems.HOVER_BIKE.get());
                spawnAtLocation(drop);
                discard();
            }
            return true;
        }
        return super.hurt(src, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource src, boolean hit) {
        spawnAtLocation(new ItemStack(ModItems.SCRAP_METAL.get(), 6));
        spawnAtLocation(new ItemStack(ModItems.ION_THRUSTER.get(), 1));
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("Fuel", fuel()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); entityData.set(FUEL, t.getInt("Fuel")); }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        RawAnimation idle = RawAnimation.begin().thenLoop("animation.hover_bike.idle"), move = RawAnimation.begin().thenLoop("animation.hover_bike.move");
        c.add(new AnimationController<>(this, "main", 5, s -> s.setAndContinue(s.isMoving() ? move : idle)));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
