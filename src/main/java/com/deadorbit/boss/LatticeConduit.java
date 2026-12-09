package com.deadorbit.boss;

import com.deadorbit.entity.DOZombie;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shield pylon in the final arena. While any stand, the core cannot be harmed in phase 2. */
public class LatticeConduit extends DOZombie {
    public LatticeConduit(EntityType<? extends LatticeConduit> type, Level level) { super(type, level); setPersistenceRequired(); xpReward = 10; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 45).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.ARMOR, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override public String variantName() { return "lattice_conduit"; }
    @Override protected boolean canEvolve() { return false; }
    @Override protected void registerGoals() {}
    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double s, double x, double z) {}
    @Override public void setDeltaMovement(Vec3 v) { super.setDeltaMovement(new Vec3(0, Math.min(0, v.y), 0)); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
}
