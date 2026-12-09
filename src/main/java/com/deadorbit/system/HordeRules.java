package com.deadorbit.system;

import com.deadorbit.config.DeadOrbitConfig;
import net.minecraft.world.level.Level;

/** World-day maths shared by spawning, evolution and Signal Storms (safe on both sides). */
public final class HordeRules {
    public static long day(Level level) { return level.getDayTime() / 24000L + 1; }

    public static boolean isNight(Level level) {
        long t = level.getDayTime() % 24000L;
        return t >= 13000 && t < 23000;
    }

    public static boolean isSignalStorm(Level level) {
        int every = DeadOrbitConfig.SIGNAL_STORM_INTERVAL_DAYS.get();
        return isNight(level) && day(level) % every == 0;
    }

    public static float evolvedChance(Level level) {
        long d = day(level);
        int start = DeadOrbitConfig.EVOLVED_START_DAY.get();
        float c = d < start ? 0f : Math.min(0.6f, 0.05f + (d - start) * 0.02f);
        if (isSignalStorm(level)) c = Math.max(c, 0.25f) + 0.25f;
        return Math.min(c, 0.85f);
    }

    private HordeRules() {}
}
