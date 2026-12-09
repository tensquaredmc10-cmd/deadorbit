package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.network.AbilityPayload;
import com.deadorbit.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.List;

/**
 * Prototype Jump-Jet Armor: double jump, half fall damage.
 * Orbital Aegis Armor: energy-powered full flight, shield, palm repulsor, chest core beam, micro-missile swarm,
 * sonic shockwave, nano blade, ground slam, emergency overdrive, tactical scan. Everything it does is loud.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class TechSuits {
    public static final float MAX_ENERGY = 100f, MAX_SHIELD = 20f;
    public static final float COST_REPULSOR = 8, COST_BEAM = 60, COST_MISSILES = 50, COST_SHOCKWAVE = 40, COST_SLAM = 20, BLADE_DRAIN = 0.12f, FLIGHT_DRAIN = 0.25f;
    private static final String P = "deadorbit_";
    private static final net.minecraft.resources.ResourceLocation BLADE_DMG = DeadOrbit.id("nano_blade_damage"), BLADE_SPD = DeadOrbit.id("nano_blade_speed");
    private static final DustParticleOptions TEAL = new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 1.2f);
    private static final DustParticleOptions WHITE = new DustParticleOptions(new Vector3f(0.9f, 0.95f, 1f), 1.5f);

    public static boolean orbital(Player p) { return "orbital".equals(ArmorSets.fullSet(p)); }
    public static boolean prototype(Player p) { return "prototype".equals(ArmorSets.fullSet(p)); }

    private static CompoundTag d(Player p) { return p.getPersistentData(); }
    private static float energy(ServerPlayer p) { return p.getData(ModAttachments.ENERGY); }

    private static boolean spend(ServerPlayer p, float amt) {
        float e = energy(p);
        if (e < amt) {
            p.displayClientMessage(Component.literal("INSUFFICIENT ENERGY").withStyle(ChatFormatting.RED), true);
            return false;
        }
        p.setData(ModAttachments.ENERGY, e - amt);
        return true;
    }

    private static boolean ready(ServerPlayer p, String key, int cooldown) {
        long now = p.level().getGameTime();
        if (d(p).getLong(P + key) > now) return false;
        d(p).putLong(P + key, now + cooldown);
        return true;
    }

    private static List<DOZombie> zombies(ServerLevel sl, Vec3 c, double r) {
        return sl.getEntitiesOfClass(DOZombie.class, new AABB(c, c).inflate(r), LivingEntity::isAlive);
    }

    public static void handle(ServerPlayer p, int action) {
        ServerLevel sl = p.serverLevel();
        if (action == AbilityPayload.JUMP_JET) { jumpJet(p, sl); return; }
        if (!orbital(p)) return;
        switch (action) {
            case AbilityPayload.REPULSOR -> repulsor(p, sl);
            case AbilityPayload.MEGA_BEAM -> {
                if (d(p).getLong(P + "beam_fire") > sl.getGameTime() || !ready(p, "beam_cd", 200) || !spend(p, COST_BEAM)) return;
                d(p).putLong(P + "beam_fire", sl.getGameTime() + 40);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, false));
                sl.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.5f, 0.6f);
                p.displayClientMessage(Component.literal("CORE BEAM CHARGING").withStyle(ChatFormatting.AQUA), true);
            }
            case AbilityPayload.MISSILES -> { if (ready(p, "missile_cd", 160) && spend(p, COST_MISSILES)) missiles(p, sl); }
            case AbilityPayload.SHOCKWAVE -> { if (ready(p, "shock_cd", 120) && spend(p, COST_SHOCKWAVE)) shockwave(p, sl); }
            case AbilityPayload.BLADE -> setBlade(p, !d(p).getBoolean(P + "blade"));
            case AbilityPayload.SLAM -> {
                if (p.onGround() || d(p).getBoolean(P + "slam") || !spend(p, COST_SLAM)) return;
                d(p).putBoolean(P + "slam", true);
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
            default -> {}
        }
    }

    // ---------------- powers ----------------
    private static void jumpJet(ServerPlayer p, ServerLevel sl) {
        if (!prototype(p) || d(p).getBoolean(P + "jet_used")) return;
        d(p).putBoolean(P + "jet_used", true);
        p.fallDistance = 0;
        sl.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY(), p.getZ(), 12, 0.2, 0, 0.2, 0.02);
        sl.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6f, 1.6f);
        NoiseSystem.emit(sl, p.blockPosition(), 16);
    }

    private static void repulsor(ServerPlayer p, ServerLevel sl) {
        if (!ready(p, "repulsor_cd", 8) || !spend(p, COST_REPULSOR)) return;
        Vec3 start = p.getEyePosition(), look = p.getLookAngle();
        Vec3 end = sl.clip(new ClipContext(start, start.add(look.scale(32)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(sl, p, start, end,
                p.getBoundingBox().expandTowards(end.subtract(start)).inflate(1), e -> e instanceof LivingEntity && e.isAlive() && e != p);
        if (hit != null) {
            end = hit.getLocation();
            LivingEntity t = (LivingEntity) hit.getEntity();
            t.hurt(sl.damageSources().mobProjectile(p, p), 9f);
            t.knockback(1.6, -look.x, -look.z);
        }
        sl.sendParticles(ParticleTypes.EXPLOSION, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        trail(sl, start, end, WHITE, 0.6);
        sl.playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.2f, 1.5f);
        NoiseSystem.emit(sl, p.blockPosition(), 40);
    }

    private static void fireBeam(ServerPlayer p, ServerLevel sl) {
        Vec3 start = p.getEyePosition().add(0, -0.5, 0), look = p.getLookAngle(), end = start.add(look.scale(48));
        AABB box = new AABB(start, end).inflate(2);
        int hits = 0;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != p && e.isAlive() && !(e instanceof Player))) {
            Vec3 c = e.position().add(0, e.getBbHeight() / 2, 0);
            double t = c.subtract(start).dot(look);
            if (t < 0 || t > 48) continue;
            if (c.distanceTo(start.add(look.scale(t))) > 1.6 + e.getBbWidth() / 2) continue;
            e.hurt(sl.damageSources().mobProjectile(p, p), e instanceof DOZombie z && (z instanceof com.deadorbit.entity.zombie.Juggernaut) ? 45f : 30f);
            e.igniteForSeconds(4);
            hits++;
        }
        for (double s = 1; s < 48; s += 0.5) {
            Vec3 q = start.add(look.scale(s));
            sl.sendParticles(TEAL, q.x, q.y, q.z, 2, 0.15, 0.15, 0.15, 0);
            if (((int) (s * 2)) % 6 == 0) sl.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0.1, 0.1, 0.1, 0.02);
        }
        sl.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2f, 1.4f);
        p.displayClientMessage(Component.literal("CORE BEAM: " + hits + " hit").withStyle(ChatFormatting.AQUA), true);
        NoiseSystem.emit(sl, p.blockPosition(), 64);
    }

    private static void missiles(ServerPlayer p, ServerLevel sl) {
        List<DOZombie> targets = zombies(sl, p.position(), 32).stream().filter(p::hasLineOfSight)
                .sorted(Comparator.comparingDouble(p::distanceToSqr)).limit(8).toList();
        if (targets.isEmpty()) { p.displayClientMessage(Component.literal("NO TARGETS LOCKED").withStyle(ChatFormatting.GRAY), true); return; }
        Vec3 pod = p.position().add(0, 2.2, 0);
        for (DOZombie z : targets) {
            Vec3 tgt = z.position().add(0, z.getBbHeight() / 2, 0);
            Vec3 mid = pod.add(tgt).scale(0.5).add(0, 4 + sl.random.nextDouble() * 3, 0); // arcing path
            Vec3 prev = pod;
            for (int i = 1; i <= 16; i++) {
                double t = i / 16.0;
                Vec3 q = pod.scale((1 - t) * (1 - t)).add(mid.scale(2 * (1 - t) * t)).add(tgt.scale(t * t));
                trail(sl, prev, q, null, 0.7);
                prev = q;
            }
            sl.sendParticles(ParticleTypes.EXPLOSION, tgt.x, tgt.y, tgt.z, 1, 0, 0, 0, 0);
            z.hurt(sl.damageSources().explosion(p, p), 12f);
        }
        sl.playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 2f, 0.8f);
        sl.playSound(null, targets.get(0).blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.5f, 1.2f);
        p.displayClientMessage(Component.literal("MISSILE SWARM: " + targets.size() + " locked").withStyle(ChatFormatting.AQUA), true);
        NoiseSystem.emit(sl, p.blockPosition(), 64);
    }

    private static void shockwave(ServerPlayer p, ServerLevel sl) {
        for (DOZombie z : zombies(sl, p.position(), 8)) {
            z.hurt(sl.damageSources().sonicBoom(p), 6f);
            Vec3 away = z.position().subtract(p.position()).normalize();
            z.setDeltaMovement(away.x * 2.0, 0.9, away.z * 2.0);
            z.hurtMarked = true;
            z.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5));
            z.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2));
            z.setTarget(null);
        }
        for (int r = 1; r <= 8; r++)
            for (int a = 0; a < 24; a++) {
                double ang = a * Math.PI / 12;
                sl.sendParticles(ParticleTypes.SONIC_BOOM, p.getX() + Math.cos(ang) * r, p.getY() + 0.5, p.getZ() + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                if (r < 8) a += 5;
            }
        sl.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.5f, 0.7f);
        NoiseSystem.emit(sl, p.blockPosition(), 56);
    }

    private static void setBlade(ServerPlayer p, boolean on) {
        var dmg = p.getAttribute(Attributes.ATTACK_DAMAGE);
        var spd = p.getAttribute(Attributes.ATTACK_SPEED);
        if (on && energy(p) < 5) return;
        d(p).putBoolean(P + "blade", on);
        if (on) {
            dmg.addOrReplacePermanentModifier(new AttributeModifier(BLADE_DMG, 12, AttributeModifier.Operation.ADD_VALUE));
            spd.addOrReplacePermanentModifier(new AttributeModifier(BLADE_SPD, 1.0, AttributeModifier.Operation.ADD_VALUE));
            p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1f, 2f);
            p.displayClientMessage(Component.literal("NANO BLADE FORMED").withStyle(ChatFormatting.AQUA), true);
        } else {
            dmg.removeModifier(BLADE_DMG);
            spd.removeModifier(BLADE_SPD);
            p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1f, 2f);
        }
    }

    private static void trail(ServerLevel sl, Vec3 a, Vec3 b, DustParticleOptions dust, double step) {
        Vec3 dir = b.subtract(a);
        double len = dir.length();
        if (len < 0.01) return;
        dir = dir.scale(step / len);
        Vec3 q = a;
        for (double s = 0; s < len && s < 64; s += step, q = q.add(dir)) {
            if (dust != null) sl.sendParticles(dust, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            else sl.sendParticles(ParticleTypes.SMOKE, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
    }

    // ---------------- per-tick ----------------
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ServerLevel sl = p.serverLevel();
        long now = sl.getGameTime();
        var data = d(p);
        if (p.onGround()) data.putBoolean(P + "jet_used", false);
        boolean orb = orbital(p);
        float en = energy(p);

        // Full flight (granted only by the suit, never touches creative/spectator)
        boolean survival = !p.isCreative() && !p.isSpectator();
        if (survival) {
            boolean granted = data.getBoolean(P + "flight_granted");
            boolean canFly = orb && en > 1 && !data.getBoolean(P + "slam");
            if (canFly && !granted) { p.getAbilities().mayfly = true; data.putBoolean(P + "flight_granted", true); p.onUpdateAbilities(); }
            else if (!canFly && granted) {
                p.getAbilities().mayfly = false; p.getAbilities().flying = false;
                data.putBoolean(P + "flight_granted", false); p.onUpdateAbilities();
            }
            if (orb && p.getAbilities().flying) {
                en -= FLIGHT_DRAIN;
                p.fallDistance = 0;
                if (p.tickCount % 3 == 0) sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.6, p.getZ(), 3, 0.15, 0.05, 0.15, 0.01);
                if (p.tickCount % 20 == 0) {
                    NoiseSystem.emit(sl, p.blockPosition(), 28);
                    sl.playSound(null, p.blockPosition(), SoundEvents.BLAZE_BURN, SoundSource.PLAYERS, 0.5f, 1.8f);
                }
            } else en += p.onGround() ? 0.5f : 0.1f;
        }

        // Nano blade drains energy
        if (data.getBoolean(P + "blade")) {
            en -= BLADE_DRAIN;
            if (!orb || en <= 0) setBlade(p, false);
            else if (p.tickCount % 4 == 0) {
                Vec3 hand = p.position().add(0, 1.1, 0).add(p.getLookAngle().scale(0.6)).add(p.getLookAngle().cross(new Vec3(0, 1, 0)).normalize().scale(0.4));
                sl.sendParticles(TEAL, hand.x, hand.y, hand.z, 2, 0.05, 0.25, 0.05, 0);
            }
        }

        // Core beam fires after charge
        if (data.getLong(P + "beam_fire") == now && orb) fireBeam(p, sl);

        // Ground slam on landing
        if (data.getBoolean(P + "slam") && (p.onGround() || p.isInWater())) {
            data.putBoolean(P + "slam", false);
            if (orb) {
                for (DOZombie z : zombies(sl, p.position(), 5)) {
                    z.hurt(sl.damageSources().playerAttack(p), 16f);
                    Vec3 away = z.position().subtract(p.position()).normalize();
                    z.setDeltaMovement(away.x * 1.2, 1.0, away.z * 1.2);
                    z.hurtMarked = true;
                }
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY(), p.getZ(), 1, 0, 0, 0, 0);
                sl.sendParticles(WHITE, p.getX(), p.getY() + 0.2, p.getZ(), 60, 3, 0.2, 3, 0);
                sl.playSound(null, p.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 2f, 0.7f);
                NoiseSystem.emit(sl, p.blockPosition(), 48);
            }
        }
        p.setData(ModAttachments.ENERGY, Math.max(0, Math.min(MAX_ENERGY, en)));

        // Shield regen
        float sh = p.getData(ModAttachments.SHIELD);
        if (!orb) sh = 0;
        else if (p.tickCount % 20 == 0 && now - data.getLong(P + "last_hit") > 100) sh = Math.min(MAX_SHIELD, sh + 2);
        p.setData(ModAttachments.SHIELD, sh);

        // Tactical scan
        if (orb && p.tickCount % 40 == 0)
            for (DOZombie z : zombies(sl, p.position(), 32))
                z.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, false));
    }

    // ---------------- defence ----------------
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void shield(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !orbital(p) || e.isCanceled()) return;
        d(p).putLong(P + "last_hit", p.level().getGameTime());
        float sh = p.getData(ModAttachments.SHIELD);
        if (sh <= 0) return;
        float absorbed = Math.min(sh, e.getAmount());
        p.setData(ModAttachments.SHIELD, sh - absorbed);
        e.setAmount(e.getAmount() - absorbed);
        p.level().playSound(null, p.blockPosition(), sh - absorbed <= 0 ? SoundEvents.SHIELD_BREAK : SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1f, 1.4f);
        NoiseSystem.emit(p.level(), p.blockPosition(), 16);
        if (e.getAmount() <= 0) e.setCanceled(true);
    }

    /** Emergency overdrive: drop below 30% health -> 4s invulnerability, speed, strength, full shield. 3 min cooldown. */
    @SubscribeEvent
    public static void overdrive(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !orbital(p) || !p.isAlive()) return;
        if (p.getHealth() > p.getMaxHealth() * 0.3f || !ready(p, "overdrive_cd", 3600)) return;
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 4));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 2));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 1));
        p.setData(ModAttachments.SHIELD, MAX_SHIELD);
        p.displayClientMessage(Component.literal("!! EMERGENCY OVERDRIVE !!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
        p.level().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 1.5f);
        NoiseSystem.emit(p.level(), p.blockPosition(), 32);
    }

    @SubscribeEvent
    public static void bladeHit(AttackEntityEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && d(p).getBoolean(P + "blade") && p.level() instanceof ServerLevel sl) {
            var t = e.getTarget();
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY(0.6), t.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(TEAL, t.getX(), t.getY(0.6), t.getZ(), 10, 0.3, 0.3, 0.3, 0);
            t.igniteForSeconds(2);
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (orbital(p)) e.setCanceled(true);
        else if (prototype(p)) e.setDamageMultiplier(e.getDamageMultiplier() * 0.5f);
    }

    private TechSuits() {}
}
