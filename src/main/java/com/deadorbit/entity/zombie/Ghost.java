package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Optical-camo stalker: invisible while still, revealed when it moves or gets hit. */
public class Ghost extends DOZombie {
    private int reveal;

    public Ghost(EntityType<? extends Ghost> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override public String variantName() { return "ghost"; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        boolean moving = getDeltaMovement().horizontalDistanceSqr() > 0.0012;
        if (reveal > 0) reveal--;
        setInvisible(!(moving || reveal > 0));
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        reveal = isEvolved() ? 30 : 80;
        return super.hurt(src, amount);
    }
}
