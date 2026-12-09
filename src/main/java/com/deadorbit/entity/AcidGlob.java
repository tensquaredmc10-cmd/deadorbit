package com.deadorbit.entity;

import com.deadorbit.registry.ModEntities;
import com.deadorbit.registry.ModItems;
import com.deadorbit.system.Infection;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Nanite acid glob: light damage, heavy armour corrosion, a little infection. */
public class AcidGlob extends ThrowableItemProjectile {
    private boolean evolved;

    public AcidGlob(EntityType<? extends AcidGlob> type, Level level) { super(type, level); }

    public AcidGlob(Level level, LivingEntity shooter, boolean evolved) {
        super(ModEntities.ACID_GLOB.get(), shooter, level);
        this.evolved = evolved;
    }

    @Override protected Item getDefaultItem() { return ModItems.ACID_GLOB.get(); }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof LivingEntity le) {
            le.hurt(damageSources().thrown(this, getOwner()), evolved ? 4 : 3);
            int wear = evolved ? 18 : 10;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
                ItemStack s = le.getItemBySlot(slot);
                if (!s.isEmpty() && s.isDamageableItem()) s.hurtAndBreak(wear, le, slot);
            }
            if (le instanceof ServerPlayer p) Infection.add(p, 2f);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 12, 0.2, 0.2, 0.2, 0.05);
            discard();
        }
    }
}
