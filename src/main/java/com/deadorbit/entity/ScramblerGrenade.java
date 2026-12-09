package com.deadorbit.entity;

import com.deadorbit.entity.zombie.SecurityDrone;
import com.deadorbit.registry.ModEntities;
import com.deadorbit.registry.ModItems;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/** Nanite scrambler: EMP burst. Hurts and confuses Lattice creatures, kills drones, reveals Ghosts. */
public class ScramblerGrenade extends ThrowableItemProjectile {
    public ScramblerGrenade(EntityType<? extends ScramblerGrenade> type, Level level) { super(type, level); }
    public ScramblerGrenade(Level level, LivingEntity owner) { super(ModEntities.SCRAMBLER_GRENADE.get(), owner, level); }

    @Override protected Item getDefaultItem() { return ModItems.SCRAMBLER_GRENADE.get(); }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel sl)) return;
        sl.playSound(null, blockPosition(), ModSounds.ITEM_SCRAMBLER_EXPLODE.get(), SoundSource.PLAYERS, 2f, 1f);
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 2f), getX(), getY(), getZ(), 80, 3, 1.5, 3, 0);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 60, 2.5, 1, 2.5, 0.4);
        for (DOZombie z : sl.getEntitiesOfClass(DOZombie.class, getBoundingBox().inflate(6))) {
            if (z instanceof SecurityDrone) { z.hurt(damageSources().thrown(this, getOwner()), 100); continue; }
            z.hurt(damageSources().thrown(this, getOwner()), z.isEvolved() ? 8 : 12);
            z.setTarget(null);
            z.noiseTarget = null;
            z.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
            z.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 2));
            z.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
        }
        NoiseSystem.emit(sl, blockPosition(), 24);
        discard();
    }
}
