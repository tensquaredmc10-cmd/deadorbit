package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.item.RailPistolItem;
import com.deadorbit.network.AbilityPayload;
import com.deadorbit.registry.ModAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Prototype Jump-Jet Armor: double jump, half fall damage.
 * Orbital Aegis Armor: energy bar, hover flight, energy shield, wrist laser, shoulder rocket,
 * tactical threat scan. Drawback: everything it does is loud.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class TechSuits {
    public static final float MAX_ENERGY = 100f, MAX_SHIELD = 20f;
    private static final String THRUST = "deadorbit_thrusting", JET_USED = "deadorbit_jet_used",
            LAST_HIT = "deadorbit_last_hit", LASER_CD = "deadorbit_laser_cd", ROCKET_CD = "deadorbit_rocket_cd";

    public static boolean orbital(Player p) { return "orbital".equals(ArmorSets.fullSet(p)); }
    public static boolean prototype(Player p) { return "prototype".equals(ArmorSets.fullSet(p)); }

    private static float energy(ServerPlayer p) { return p.getData(ModAttachments.ENERGY); }
    private static boolean spend(ServerPlayer p, float amt) {
        float e = energy(p);
        if (e < amt) return false;
        p.setData(ModAttachments.ENERGY, e - amt);
        return true;
    }

    public static void handle(ServerPlayer p, int action) {
        ServerLevel sl = p.serverLevel();
        long now = sl.getGameTime();
        var data = p.getPersistentData();
        switch (action) {
            case AbilityPayload.JUMP_JET -> {
                if (!prototype(p) && !orbital(p)) return;
                if (data.getBoolean(JET_USED)) return;
                data.putBoolean(JET_USED, true);
                p.fallDistance = 0;
                sl.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY(), p.getZ(), 12, 0.2, 0, 0.2, 0.02);
                sl.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6f, 1.6f);
                NoiseSystem.emit(sl, p.blockPosition(), 16);
            }
            case AbilityPayload.THRUST_ON -> data.putBoolean(THRUST, orbital(p) && energy(p) > 1);
            case AbilityPayload.THRUST_OFF -> data.putBoolean(THRUST, false);
            case AbilityPayload.LASER -> {
                if (!orbital(p) || data.getLong(LASER_CD) > now || !spend(p, 12)) return;
                data.putLong(LASER_CD, now + 10);
                RailPistolItem.fire(sl, p, 48, 12f);
                sl.playSound(null, p.blockPosition(), com.deadorbit.registry.ModSounds.ITEM_RAIL_PISTOL_FIRE.get(), SoundSource.PLAYERS, 1f, 1.5f);
                NoiseSystem.emit(sl, p.blockPosition(), 40);
            }
            case AbilityPayload.ROCKET -> {
                if (!orbital(p) || data.getLong(ROCKET_CD) > now || !spend(p, 35)) return;
                data.putLong(ROCKET_CD, now + 60);
                Vec3 start = p.getEyePosition(), end = start.add(p.getLookAngle().scale(40));
                Vec3 hit = sl.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                var eh = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(sl, p, start, hit,
                        p.getBoundingBox().expandTowards(hit.subtract(start)).inflate(1), e -> e instanceof DOZombie);
                if (eh != null) hit = eh.getLocation();
                Vec3 step = hit.subtract(start).normalize().scale(0.8);
                Vec3 q = start;
                for (int i = 0; i < 50 && q.distanceToSqr(start) < hit.distanceToSqr(start); i++, q = q.add(step))
                    sl.sendParticles(ParticleTypes.SMOKE, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                sl.explode(p, hit.x, hit.y, hit.z, 2.8f, Level.ExplosionInteraction.NONE);
                for (DOZombie z : sl.getEntitiesOfClass(DOZombie.class, new net.minecraft.world.phys.AABB(hit, hit).inflate(4)))
                    z.hurt(sl.damageSources().explosion(p, p), 14f);
                NoiseSystem.emit(sl, p.blockPosition(), 64);
            }
            default -> {}
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        if (p.onGround()) data.putBoolean(JET_USED, false);
        boolean orb = orbital(p);
        float en = energy(p);
        if (orb && data.getBoolean(THRUST) && !p.onGround()) {
            en -= 0.9f;
            p.fallDistance = 0;
            if (p.tickCount % 3 == 0) p.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.6, p.getZ(), 3, 0.15, 0.05, 0.15, 0.01);
            if (p.tickCount % 20 == 0) {
                NoiseSystem.emit(p.level(), p.blockPosition(), 28);
                p.level().playSound(null, p.blockPosition(), SoundEvents.BLAZE_BURN, SoundSource.PLAYERS, 0.5f, 1.8f);
            }
            if (en <= 0) data.putBoolean(THRUST, false);
        } else {
            en += p.onGround() ? 0.6f : 0.15f;
        }
        p.setData(ModAttachments.ENERGY, Math.max(0, Math.min(MAX_ENERGY, en)));

        // Shield recharges 1/sec after 5s without damage
        float sh = p.getData(ModAttachments.SHIELD);
        if (!orb) sh = 0;
        else if (p.tickCount % 20 == 0 && p.level().getGameTime() - data.getLong(LAST_HIT) > 100) sh = Math.min(MAX_SHIELD, sh + 2);
        p.setData(ModAttachments.SHIELD, sh);

        // Tactical scan: highlight Lattice creatures within 32 blocks every 2s (visible to the whole squad)
        if (orb && p.tickCount % 40 == 0)
            for (DOZombie z : p.level().getEntitiesOfClass(DOZombie.class, p.getBoundingBox().inflate(32)))
                z.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, false));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void shield(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !orbital(p) || e.isCanceled()) return;
        p.getPersistentData().putLong(LAST_HIT, p.level().getGameTime());
        float sh = p.getData(ModAttachments.SHIELD);
        if (sh <= 0) return;
        float absorbed = Math.min(sh, e.getAmount());
        p.setData(ModAttachments.SHIELD, sh - absorbed);
        e.setAmount(e.getAmount() - absorbed);
        p.level().playSound(null, p.blockPosition(), sh - absorbed <= 0 ? SoundEvents.SHIELD_BREAK : SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1f, 1.4f);
        NoiseSystem.emit(p.level(), p.blockPosition(), 16);
        if (e.getAmount() <= 0) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (orbital(p)) e.setCanceled(true);
        else if (prototype(p)) e.setDamageMultiplier(e.getDamageMultiplier() * 0.5f);
    }

    private TechSuits() {}
}
