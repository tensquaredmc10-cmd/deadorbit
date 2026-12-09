package com.deadorbit.system;

import com.deadorbit.entity.DOZombie;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Loud actions pull idle zombies toward the source. */
public final class NoiseSystem {
    public static void emit(Level level, BlockPos pos, int radius) {
        if (level.isClientSide || radius <= 0) return;
        for (DOZombie z : level.getEntitiesOfClass(DOZombie.class, new AABB(pos).inflate(radius))) {
            if (z.getTarget() != null) continue;
            z.noiseTarget = pos;
            z.noiseTicks = 400;
        }
    }

    private NoiseSystem() {}
}
