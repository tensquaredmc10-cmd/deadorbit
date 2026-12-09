package com.deadorbit.entity.ai;

import com.deadorbit.entity.DOZombie;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Walks toward the last loud thing it heard (sprinting, gunfire, block breaking). */
public class InvestigateNoiseGoal extends Goal {
    private final DOZombie mob;
    private final double speed;

    public InvestigateNoiseGoal(DOZombie mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override public boolean canUse() { return mob.getTarget() == null && mob.noiseTarget != null && mob.noiseTicks > 0; }
    @Override public boolean canContinueToUse() { return canUse() && !mob.getNavigation().isDone(); }

    @Override
    public void start() {
        var p = mob.noiseTarget;
        mob.getNavigation().moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, speed);
    }

    @Override
    public void tick() {
        if (--mob.noiseTicks <= 0 || mob.noiseTarget.closerToCenterThan(mob.position(), 2.0)) {
            mob.noiseTarget = null;
            mob.noiseTicks = 0;
        }
    }
}
