package com.deadorbit.entity.zombie;

import com.deadorbit.entity.AcidGlob;
import com.deadorbit.entity.DOZombie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;

/** Lobs nanite acid that eats armour durability. Evolved Spitters fire a spread of three. */
public class Spitter extends DOZombie implements RangedAttackMob {
    public Spitter(EntityType<? extends Spitter> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override public String variantName() { return "spitter"; }

    @Override
    protected void addCombatGoals() {
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 50, 15f));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        triggerAnim("main", "ability");
        int shots = isEvolved() ? 3 : 1;
        for (int i = 0; i < shots; i++) {
            AcidGlob glob = new AcidGlob(level(), this, isEvolved());
            double dx = target.getX() - getX(), dz = target.getZ() - getZ();
            double dy = target.getY(0.33) - glob.getY();
            double dist = Math.sqrt(dx * dx + dz * dz);
            glob.shoot(dx, dy + dist * 0.2, dz, 1.1f, 4f + i * 6f);
            level().addFreshEntity(glob);
        }
        playSound(SoundEvents.LLAMA_SPIT, 1f, 0.6f);
    }
}
