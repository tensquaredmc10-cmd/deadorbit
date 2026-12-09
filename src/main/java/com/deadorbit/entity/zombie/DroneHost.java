package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import com.deadorbit.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** A Keeper with a fused security drone that detaches and hunts you. Evolved hosts regrow it. */
public class DroneHost extends DOZombie {
    private static final EntityDataAccessor<Boolean> HAS_DRONE = SynchedEntityData.defineId(DroneHost.class, EntityDataSerializers.BOOLEAN);
    private int regrow;

    public DroneHost(EntityType<? extends DroneHost> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.ARMOR, 2).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override public String variantName() { return "drone_host"; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(HAS_DRONE, true);
    }

    public boolean hasDrone() { return entityData.get(HAS_DRONE); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        LivingEntity t = getTarget();
        if (hasDrone() && t != null && distanceTo(t) < 18 && hasLineOfSight(t)) {
            SecurityDrone d = ModEntities.SECURITY_DRONE.get().create(sl);
            if (d != null) {
                d.moveTo(getX(), getEyeY() + 0.6, getZ(), getYRot(), 0);
                d.finalizeSpawn(sl, sl.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                if (isEvolved()) d.setEvolved(true);
                d.setTarget(t);
                sl.addFreshEntity(d);
                entityData.set(HAS_DRONE, false);
                regrow = 600;
                triggerAnim("main", "ability");
                playSound(ModSounds.ENTITY_DRONE_DETACH.get(), 1.5f, 1f);
            }
        } else if (!hasDrone() && isEvolved() && --regrow <= 0) {
            entityData.set(HAS_DRONE, true);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("HasDrone", hasDrone()); }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HasDrone")) entityData.set(HAS_DRONE, tag.getBoolean("HasDrone"));
    }
}
