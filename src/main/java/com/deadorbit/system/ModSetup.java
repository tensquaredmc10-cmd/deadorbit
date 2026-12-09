package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.zombie.*;
import com.deadorbit.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class ModSetup {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.KEEPER.get(), Keeper.attributes().build());
        e.put(ModEntities.BURNOUT.get(), Burnout.attributes().build());
        e.put(ModEntities.PLATED.get(), Plated.attributes().build());
        e.put(ModEntities.SPITTER.get(), Spitter.attributes().build());
        e.put(ModEntities.SHRIEKER.get(), Shrieker.attributes().build());
        e.put(ModEntities.LEAPER.get(), Leaper.attributes().build());
        e.put(ModEntities.GHOST.get(), Ghost.attributes().build());
        e.put(ModEntities.DRONE_HOST.get(), DroneHost.attributes().build());
        e.put(ModEntities.SECURITY_DRONE.get(), SecurityDrone.attributes().build());
        e.put(ModEntities.CRAWLER.get(), Crawler.attributes().build());
        e.put(ModEntities.JUGGERNAUT.get(), Juggernaut.attributes().build());
        e.put(ModEntities.HIVE_NODE.get(), HiveNode.attributes().build());
        e.put(ModEntities.SURVIVOR.get(), com.deadorbit.entity.Survivor.attributes().build());
        e.put(ModEntities.KEEPER_OF_ALL.get(), com.deadorbit.boss.KeeperOfAll.attributes().build());
        e.put(ModEntities.HOVER_BIKE.get(), com.deadorbit.entity.HoverBike.attributes().build());
        e.put(ModEntities.LATTICE_CONDUIT.get(), com.deadorbit.boss.LatticeConduit.attributes().build());
    }

    @SubscribeEvent
    public static void spawns(RegisterSpawnPlacementsEvent e) {
        for (EntityType<? extends Monster> t : new EntityType[]{ModEntities.KEEPER.get(), ModEntities.BURNOUT.get(), ModEntities.PLATED.get(),
                ModEntities.SPITTER.get(), ModEntities.SHRIEKER.get(), ModEntities.LEAPER.get(), ModEntities.GHOST.get(),
                ModEntities.DRONE_HOST.get(), ModEntities.CRAWLER.get()}) {
            e.register(t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private ModSetup() {}
}
