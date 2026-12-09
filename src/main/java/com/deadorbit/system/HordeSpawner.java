package com.deadorbit.system;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/** Day-scaled hordes around every survivor, doubled during Signal Storms. Works day or night. */
public final class HordeSpawner {
    private record Entry(EntityType<? extends DOZombie> type, int weight) {}

    public static void tick(ServerLevel level) {
        if (!com.deadorbit.story.Finale.ending.isEmpty()) return;
        boolean storm = HordeRules.isSignalStorm(level);
        int interval = storm ? 100 : (HordeRules.isNight(level) ? 200 : 400);
        if (level.getGameTime() % interval != 0) return;
        if (!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;

        long day = HordeRules.day(level);
        double mult = storm ? DeadOrbitConfig.SIGNAL_STORM_SPAWN_MULTIPLIER.get() : 1.0;
        double scale = 1.0 + day * DeadOrbitConfig.HORDE_SCALE_PER_DAY.get();

        for (ServerPlayer p : level.players()) {
            if (p.isCreative() || p.isSpectator()) continue;
            int near = level.getEntitiesOfClass(DOZombie.class, p.getBoundingBox().inflate(48)).size();
            int cap = (int) Math.min(60, 8 * scale * mult);
            if (near >= cap) continue;
            int group = (int) Math.min(10, Math.max(1, Math.round((1 + day / 5.0) * mult)));
            List<Entry> table = table(day, storm);
            for (int i = 0; i < group; i++) {
                BlockPos pos = findSpot(level, p, level.random);
                if (pos == null) continue;
                pick(table, level.random).spawn(level, pos, MobSpawnType.EVENT);
            }
        }
    }

    private static List<Entry> table(long day, boolean storm) {
        List<Entry> t = new ArrayList<>();
        t.add(new Entry(ModEntities.KEEPER.get(), 40));
        t.add(new Entry(ModEntities.CRAWLER.get(), 10));
        if (day >= 2) t.add(new Entry(ModEntities.BURNOUT.get(), 14));
        if (day >= 3) t.add(new Entry(ModEntities.SPITTER.get(), 8));
        if (day >= 4) t.add(new Entry(ModEntities.PLATED.get(), 8));
        if (day >= 5) t.add(new Entry(ModEntities.LEAPER.get(), 7));
        if (day >= 6) t.add(new Entry(ModEntities.SHRIEKER.get(), storm ? 8 : 4));
        if (day >= 8) t.add(new Entry(ModEntities.GHOST.get(), 5));
        if (day >= 8) t.add(new Entry(ModEntities.DRONE_HOST.get(), 5));
        if (day >= 12) t.add(new Entry(ModEntities.JUGGERNAUT.get(), storm ? 3 : 1));
        return t;
    }

    private static EntityType<? extends DOZombie> pick(List<Entry> t, RandomSource r) {
        int total = t.stream().mapToInt(Entry::weight).sum();
        int roll = r.nextInt(total);
        for (Entry e : t) if ((roll -= e.weight) < 0) return e.type;
        return t.get(0).type;
    }

    private static BlockPos findSpot(ServerLevel level, ServerPlayer p, RandomSource r) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = r.nextDouble() * Math.PI * 2;
            double dist = 24 + r.nextDouble() * 16;
            int x = (int) (p.getX() + Math.cos(ang) * dist), z = (int) (p.getZ() + Math.sin(ang) * dist);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (Math.abs(top.getY() - p.getY()) > 24) continue;
            if (!level.getBlockState(top.below()).isFaceSturdy(level, top.below(), net.minecraft.core.Direction.UP)) continue;
            if (!level.getBlockState(top).isAir() || !level.getBlockState(top.above()).isAir()) continue;
            return top;
        }
        return null;
    }

    private HordeSpawner() {}
}
