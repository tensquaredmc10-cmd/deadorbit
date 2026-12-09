package com.deadorbit.block;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModBlockEntities;
import com.deadorbit.registry.ModSounds;
import com.deadorbit.system.NoiseSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Comparator;

public class AutoTurretBlockEntity extends BlockEntity {
    public static final int MAX_AMMO = 128, RANGE = 16;
    private static final DustParticleOptions TEAL = new DustParticleOptions(new Vector3f(0.18f, 0.95f, 0.88f), 0.7f);
    private int ammo, cooldown;

    public AutoTurretBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.AUTO_TURRET.get(), pos, state); }

    public int ammo() { return ammo; }
    public void addAmmo(int n) { ammo = Math.min(MAX_AMMO, ammo + n); setChanged(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoTurretBlockEntity t) {
        if (--t.cooldown > 0 || t.ammo <= 0) return;
        Vec3 muzzle = Vec3.atCenterOf(pos).add(0, 0.6, 0); // above the turret's own shape, or the ray hits itself
        DOZombie target = level.getEntitiesOfClass(DOZombie.class, new AABB(pos).inflate(RANGE), LivingEntity::isAlive).stream()
                .filter(z -> level.clip(new ClipContext(muzzle, z.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, z)).getType() == HitResult.Type.MISS)
                .min(Comparator.comparingDouble(z -> z.distanceToSqr(muzzle))).orElse(null);
        if (target == null) { t.cooldown = 10; return; }
        t.cooldown = 18;
        t.ammo--;
        t.setChanged();
        target.hurt(level.damageSources().generic(), 7f);
        if (level instanceof ServerLevel sl) {
            Vec3 to = target.getEyePosition(), step = to.subtract(muzzle).normalize().scale(0.5);
            Vec3 q = muzzle;
            for (int i = 0; i < 40 && q.distanceToSqr(muzzle) < to.distanceToSqr(muzzle); i++, q = q.add(step)) sl.sendParticles(TEAL, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            sl.playSound(null, pos, ModSounds.ITEM_RAIL_PISTOL_FIRE.get(), SoundSource.BLOCKS, 0.8f, 1.3f);
            NoiseSystem.emit(sl, pos, 20);
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) { super.saveAdditional(tag, reg); tag.putInt("ammo", ammo); }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) { super.loadAdditional(tag, reg); ammo = tag.getInt("ammo"); }
}
