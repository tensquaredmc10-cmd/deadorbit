package com.deadorbit.entity.ai;

import com.deadorbit.entity.DOZombie;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

/** Evolved variants chew through weak blocks between them and their target. */
public class BreakBlockGoal extends Goal {
    private final DOZombie mob;
    private BlockPos pos;
    private int progress;

    public BreakBlockGoal(DOZombie mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!mob.canBreakBlocks() || mob.getTarget() == null || !mob.horizontalCollision) return false;
        if (!mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
        Direction dir = Direction.fromYRot(mob.getYRot());
        BlockPos base = mob.blockPosition().relative(dir);
        for (BlockPos p : new BlockPos[]{base.above(), base}) {
            if (breakable(mob.level().getBlockState(p), p)) { pos = p; return true; }
        }
        return false;
    }

    private boolean breakable(BlockState s, BlockPos p) {
        if (s.isAir()) return false;
        float h = s.getDestroySpeed(mob.level(), p);
        return h >= 0 && h <= 5.0f;
    }

    @Override public boolean canContinueToUse() { return pos != null && breakable(mob.level().getBlockState(pos), pos) && mob.distanceToSqr(pos.getCenter()) < 9; }
    @Override public void start() { progress = 0; }

    @Override
    public void stop() {
        if (pos != null) mob.level().destroyBlockProgress(mob.getId(), pos, -1);
        pos = null;
    }

    @Override
    public void tick() {
        mob.getLookControl().setLookAt(pos.getCenter());
        if (++progress % 10 == 0) mob.triggerAnim("main", "attack");
        mob.level().destroyBlockProgress(mob.getId(), pos, progress * 10 / 60);
        if (progress >= 60) {
            mob.level().destroyBlock(pos, true, mob);
            pos = null;
        }
    }
}
