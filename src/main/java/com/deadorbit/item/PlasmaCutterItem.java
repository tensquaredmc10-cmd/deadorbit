package com.deadorbit.item;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.registry.ModItems;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Hold to fire a short plasma beam: burns targets and slices through weak blocks. Charge = durability; refills from Plasma Cells. */
public class PlasmaCutterItem extends Item {
    public PlasmaCutterItem(Properties p) { super(p); }

    @Override public int getUseDuration(ItemStack stack, LivingEntity e) { return 72000; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (s.getDamageValue() >= s.getMaxDamage() - 1) {
            if (player.getAbilities().instabuild || Ammo.consume(player, ModItems.PLASMA_CELL.get())) s.setDamageValue(0);
            else {
                if (!level.isClientSide) player.displayClientMessage(Component.literal("Plasma Cutter empty - needs a Plasma Cell").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(s);
            }
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel sl) || remaining % 4 != 0) return;
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) { user.stopUsingItem(); return; }
        stack.setDamageValue(stack.getDamageValue() + 1);
        Vec3 start = user.getEyePosition(), end = start.add(user.getLookAngle().scale(8));
        BlockHitResult bh = sl.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
        if (bh.getType() == HitResult.Type.BLOCK) {
            end = bh.getLocation();
            BlockPos pos = bh.getBlockPos();
            BlockState st = sl.getBlockState(pos);
            float h = st.getDestroySpeed(sl, pos);
            if (h >= 0 && h <= 1.5f && remaining % 12 == 0) sl.destroyBlock(pos, true, user);
        }
        var hit = ProjectileUtil.getEntityHitResult(sl, user, start, end, user.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                e -> e instanceof LivingEntity && e != user && e.isAlive());
        if (hit != null) {
            end = hit.getLocation();
            hit.getEntity().hurt(sl.damageSources().mobProjectile(user, user), 3f);
            hit.getEntity().igniteForSeconds(3);
        }
        Vec3 step = end.subtract(start).normalize().scale(0.4);
        Vec3 p = start.add(step.scale(2));
        for (int i = 0; i < 20 && p.distanceToSqr(start) < end.distanceToSqr(start); i++, p = p.add(step))
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y - 0.15, p.z, 1, 0, 0, 0, 0);
        if (remaining % 16 == 0) {
            sl.playSound(null, user.blockPosition(), ModSounds.ITEM_PLASMA_CUTTER_FIRE.get(), SoundSource.PLAYERS, 0.7f, 1f);
            NoiseSystem.emit(sl, user.blockPosition(), DeadOrbitConfig.NOISE_GUNFIRE_RADIUS.get() / 2);
        }
    }
}
