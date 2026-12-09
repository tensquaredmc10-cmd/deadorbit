package com.deadorbit.test;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Run by CI (runGameTestServer): proves every creature spawns, evolves and ticks on a real server. */
@GameTestHolder(DeadOrbit.MODID)
@PrefixGameTestTemplate(false)
public final class DeadOrbitGameTests {

    @SuppressWarnings("unchecked")
    private static List<Supplier<? extends EntityType<? extends DOZombie>>> all() {
        return List.of(ModEntities.KEEPER, ModEntities.BURNOUT, ModEntities.PLATED, ModEntities.SPITTER, ModEntities.SHRIEKER,
                ModEntities.LEAPER, ModEntities.GHOST, ModEntities.DRONE_HOST, ModEntities.SECURITY_DRONE, ModEntities.CRAWLER,
                ModEntities.JUGGERNAUT, ModEntities.HIVE_NODE);
    }

    @GameTest(template = "arena", timeoutTicks = 200)
    public static void everyVariantSpawnsAndTicks(GameTestHelper h) {
        List<DOZombie> spawned = new ArrayList<>();
        for (var t : all()) {
            DOZombie z = h.spawn(t.get(), new BlockPos(2, 1, 2));
            z.setEvolved(true);
            spawned.add(z);
        }
        h.runAfterDelay(60, () -> {
            for (DOZombie z : spawned) {
                if (!z.isEvolved()) h.fail(z.variantName() + " lost evolved flag");
                if (z.getMaxHealth() <= 0) h.fail(z.variantName() + " has no health");
            }
            h.succeed();
        });
    }
}
