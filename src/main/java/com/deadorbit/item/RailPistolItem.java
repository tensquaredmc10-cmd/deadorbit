package com.deadorbit.item;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.registry.ModItems;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Hitscan rail pistol. Uses Rail Slugs. Loud: every shot is gunfire noise. */
public class RailPistolItem extends Item {
    public RailPistolItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (!player.getAbilities().instabuild && !Ammo.consume(player, ModItems.RAIL_SLUG.get())) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("No Rail Slugs").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(gun);
        }
        player.getCooldowns().addCooldown(this, 16);
        if (level instanceof ServerLevel sl) {
            fire(sl, player, 64, 9f);
            gun.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            sl.playSound(null, player.blockPosition(), ModSounds.ITEM_RAIL_PISTOL_FIRE.get(), SoundSource.PLAYERS, 1.2f, 1f);
            NoiseSystem.emit(sl, player.blockPosition(), DeadOrbitConfig.NOISE_GUNFIRE_RADIUS.get());
        }
        return InteractionResultHolder.sidedSuccess(gun, level.isClientSide);
    }

    public static void fire(ServerLevel level, Player player, double range, float damage) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(range));
        var block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        end = block.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
        if (hit != null) {
            end = hit.getLocation();
            Entity e = hit.getEntity();
            double rel = (end.y - e.getY()) / Math.max(0.1, e.getBbHeight());
            float dmg = damage;
            if (rel >= 0.78) {
                dmg *= DeadOrbitConfig.HEADSHOT_MULTIPLIER.get().floatValue();
                player.displayClientMessage(Component.literal("HEADSHOT").withStyle(ChatFormatting.RED), true);
            }
            e.hurt(level.damageSources().mobProjectile(player, player), dmg);
        }
        DustParticleOptions teal = new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 0.8f);
        Vec3 step = end.subtract(start).normalize().scale(0.5);
        Vec3 p = start.add(step.scale(2));
        for (int i = 0; i < start.distanceTo(end) * 2 && i < 160; i++, p = p.add(step))
            level.sendParticles(teal, p.x, p.y - 0.1, p.z, 1, 0, 0, 0, 0);
    }
}
