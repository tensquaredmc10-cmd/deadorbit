package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.AcidGlob;
import com.deadorbit.entity.zombie.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, DeadOrbit.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Keeper>> KEEPER = mob("keeper", Keeper::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Burnout>> BURNOUT = mob("burnout", Burnout::new, 0.6f, 1.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<Plated>> PLATED = mob("plated", Plated::new, 0.75f, 2.0f);
    public static final DeferredHolder<EntityType<?>, EntityType<Spitter>> SPITTER = mob("spitter", Spitter::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Shrieker>> SHRIEKER = mob("shrieker", Shrieker::new, 0.6f, 2.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<Leaper>> LEAPER = mob("leaper", Leaper::new, 0.8f, 1.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Ghost>> GHOST = mob("ghost", Ghost::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<DroneHost>> DRONE_HOST = mob("drone_host", DroneHost::new, 0.6f, 2.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<SecurityDrone>> SECURITY_DRONE = mob("security_drone", SecurityDrone::new, 0.6f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Crawler>> CRAWLER = mob("crawler", Crawler::new, 0.6f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Juggernaut>> JUGGERNAUT = mob("juggernaut", Juggernaut::new, 1.4f, 3.0f);
    public static final DeferredHolder<EntityType<?>, EntityType<HiveNode>> HIVE_NODE = mob("hive_node", HiveNode::new, 1.6f, 1.8f);

    public static final DeferredHolder<EntityType<?>, EntityType<com.deadorbit.entity.Survivor>> SURVIVOR = ENTITIES.register("survivor",
            () -> EntityType.Builder.of(com.deadorbit.entity.Survivor::new, MobCategory.CREATURE).sized(0.6f, 1.8f).clientTrackingRange(10).build("survivor"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.deadorbit.boss.KeeperOfAll>> KEEPER_OF_ALL = ENTITIES.register("keeper_of_all",
            () -> EntityType.Builder.of(com.deadorbit.boss.KeeperOfAll::new, MobCategory.MONSTER).sized(2.4f, 6.0f).clientTrackingRange(16).fireImmune().build("keeper_of_all"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.deadorbit.boss.LatticeConduit>> LATTICE_CONDUIT = mob("lattice_conduit", com.deadorbit.boss.LatticeConduit::new, 1.0f, 3.0f);

    public static final DeferredHolder<EntityType<?>, EntityType<com.deadorbit.entity.HoverBike>> HOVER_BIKE = ENTITIES.register("hover_bike",
            () -> EntityType.Builder.of(com.deadorbit.entity.HoverBike::new, MobCategory.MISC).sized(1.3f, 1.0f).clientTrackingRange(10).build("hover_bike"));

    public static final DeferredHolder<EntityType<?>, EntityType<AcidGlob>> ACID_GLOB = ENTITIES.register("acid_glob",
            () -> EntityType.Builder.<AcidGlob>of(AcidGlob::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(4).updateInterval(10).build("acid_glob"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.deadorbit.entity.ScramblerGrenade>> SCRAMBLER_GRENADE = ENTITIES.register("scrambler_grenade",
            () -> EntityType.Builder.<com.deadorbit.entity.ScramblerGrenade>of(com.deadorbit.entity.ScramblerGrenade::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("scrambler_grenade"));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> mob(String name, EntityType.EntityFactory<T> f, float w, float h) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MONSTER).sized(w, h).clientTrackingRange(10).build(name));
    }

    private ModEntities() {}
}
