package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Small, fast swarm unit that bursts out of broken Keepers. */
public class Crawler extends DOZombie {
    public Crawler(EntityType<? extends Crawler> type, Level level) { super(type, level); xpReward = 3; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 6).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override public String variantName() { return "crawler"; }
}
