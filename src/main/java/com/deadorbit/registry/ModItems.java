package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DeadOrbit.MODID);

    // Stage 2 materials (zombie drops)
    public static final DeferredItem<Item> NANITE_DUST = ITEMS.registerSimpleItem("nanite_dust");
    public static final DeferredItem<Item> SCRAP_METAL = ITEMS.registerSimpleItem("scrap_metal");
    public static final DeferredItem<Item> ACID_GLOB = ITEMS.registerSimpleItem("acid_glob");
    public static final DeferredItem<Item> DRONE_CORE = ITEMS.registerSimpleItem("drone_core");
    public static final DeferredItem<Item> JUGGERNAUT_CORE = ITEMS.registerSimpleItem("juggernaut_core", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> HIVE_TISSUE = ITEMS.registerSimpleItem("hive_tissue");
    public static final DeferredItem<Item> CAMO_FIBER = ITEMS.registerSimpleItem("camo_fiber");
    public static final DeferredItem<Item> OVERCLOCK_GLAND = ITEMS.registerSimpleItem("overclock_gland");

    // Spawn eggs
    public static final DeferredItem<DeferredSpawnEggItem> KEEPER_EGG = egg("keeper", ModEntities.KEEPER, 0x3b4046, 0x2ff3e0);
    public static final DeferredItem<DeferredSpawnEggItem> BURNOUT_EGG = egg("burnout", ModEntities.BURNOUT, 0x5a2a22, 0xe0313b);
    public static final DeferredItem<DeferredSpawnEggItem> PLATED_EGG = egg("plated", ModEntities.PLATED, 0x6b4a2e, 0x8a9098);
    public static final DeferredItem<DeferredSpawnEggItem> SPITTER_EGG = egg("spitter", ModEntities.SPITTER, 0x40483a, 0x9cff3a);
    public static final DeferredItem<DeferredSpawnEggItem> SHRIEKER_EGG = egg("shrieker", ModEntities.SHRIEKER, 0x2a2e36, 0xe0313b);
    public static final DeferredItem<DeferredSpawnEggItem> LEAPER_EGG = egg("leaper", ModEntities.LEAPER, 0x33302c, 0x2ff3e0);
    public static final DeferredItem<DeferredSpawnEggItem> GHOST_EGG = egg("ghost", ModEntities.GHOST, 0x9aa4ad, 0x2ff3e0);
    public static final DeferredItem<DeferredSpawnEggItem> DRONE_HOST_EGG = egg("drone_host", ModEntities.DRONE_HOST, 0x3b4046, 0xe0313b);
    public static final DeferredItem<DeferredSpawnEggItem> SECURITY_DRONE_EGG = egg("security_drone", ModEntities.SECURITY_DRONE, 0x8a9098, 0xe0313b);
    public static final DeferredItem<DeferredSpawnEggItem> CRAWLER_EGG = egg("crawler", ModEntities.CRAWLER, 0x2a2e36, 0x2ff3e0);
    public static final DeferredItem<DeferredSpawnEggItem> JUGGERNAUT_EGG = egg("juggernaut", ModEntities.JUGGERNAUT, 0x4a4f57, 0xe0313b);
    public static final DeferredItem<DeferredSpawnEggItem> HIVE_NODE_EGG = egg("hive_node", ModEntities.HIVE_NODE, 0x1e3a38, 0x2ff3e0);

    private static DeferredItem<DeferredSpawnEggItem> egg(String name, Supplier<? extends EntityType<? extends Mob>> type, int bg, int fg) {
        return ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, bg, fg, new Item.Properties()));
    }

    private ModItems() {}
}
