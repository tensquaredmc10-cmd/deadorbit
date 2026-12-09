package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Fused scrap armour on the front: projectiles bounce, melee is dulled. Flank it. */
public class Plated extends DOZombie {
    public Plated(EntityType<? extends Plated> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ARMOR, 10).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override public String variantName() { return "plated"; }

    private boolean fromFront(DamageSource src) {
        Vec3 from = src.getSourcePosition();
        if (from == null) return false;
        Vec3 facing = Vec3.directionFromRotation(0, yBodyRot);
        Vec3 to = from.subtract(position()).multiply(1, 0, 1).normalize();
        return facing.dot(to) > 0.35;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!src.is(DamageTypeTags.BYPASSES_ARMOR) && fromFront(src)) {
            if (src.is(DamageTypeTags.IS_PROJECTILE)) {
                playSound(SoundEvents.SHIELD_BLOCK, 1f, 0.7f);
                return false;
            }
            amount *= isEvolved() ? 0.25f : 0.4f;
        }
        return super.hurt(src, amount);
    }
}
