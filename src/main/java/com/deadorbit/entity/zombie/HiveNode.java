package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Stationary spawner organism. Destroy it to clear the zone. */
public class HiveNode extends DOZombie {
    private int timer = 100;

    public HiveNode(EntityType<? extends HiveNode> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 30;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 80).add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override public String variantName() { return "hive_node"; }
    @Override protected void registerGoals() {}
    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double s, double x, double z) {}
    @Override public void setDeltaMovement(Vec3 v) { super.setDeltaMovement(new Vec3(0, Math.min(0, v.y), 0)); }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel sl) || --timer > 0) return;
        timer = isEvolved() ? 200 : 300;
        Player near = sl.getNearestPlayer(this, 32);
        if (near == null || near.isCreative() || near.isSpectator()) return;
        if (sl.getEntitiesOfClass(DOZombie.class, getBoundingBox().inflate(16)).size() >= 9) return;
        triggerAnim("main", "ability");
        int n = 1 + random.nextInt(isEvolved() ? 3 : 2);
        for (int i = 0; i < n; i++) {
            DOZombie z = random.nextFloat() < 0.6f ? ModEntities.CRAWLER.get().create(sl) : ModEntities.KEEPER.get().create(sl);
            if (z == null) continue;
            z.moveTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360, 0);
            z.finalizeSpawn(sl, sl.getCurrentDifficultyAt(blockPosition()), MobSpawnType.SPAWNER, null);
            z.setTarget(near);
            sl.addFreshEntity(z);
        }
    }
}
