package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import com.deadorbit.item.*;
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

    // Stage 3 materials
    public static final DeferredItem<Item> REFINED_ALLOY = ITEMS.registerSimpleItem("refined_alloy");
    public static final DeferredItem<Item> CIRCUIT_BOARD = ITEMS.registerSimpleItem("circuit_board");
    public static final DeferredItem<Item> POWER_CELL = ITEMS.registerSimpleItem("power_cell");
    public static final DeferredItem<Item> PURIFIED_NANITES = ITEMS.registerSimpleItem("purified_nanites");
    public static final DeferredItem<Item> LATTICE_THREAD = ITEMS.registerSimpleItem("lattice_thread");
    public static final DeferredItem<Item> FILTERED_WATER = ITEMS.registerSimpleItem("filtered_water", new Item.Properties().stacksTo(16).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible().build()));

    // Medical
    public static final DeferredItem<MedGelItem> MED_GEL = ITEMS.registerItem("med_gel", p -> new MedGelItem(p, 4, 5, 0, 32), new Item.Properties().stacksTo(8));
    public static final DeferredItem<MedGelItem> TRAUMA_KIT = ITEMS.registerItem("trauma_kit", p -> new MedGelItem(p, 12, 8, 0, 60), new Item.Properties().stacksTo(4));
    public static final DeferredItem<MedGelItem> SUPPRESSANT_SHOT = ITEMS.registerItem("suppressant_shot", p -> new MedGelItem(p, 0, 0, -15, 20), new Item.Properties().stacksTo(4));
    public static final DeferredItem<MedGelItem> LATTICE_ANTIGEN = ITEMS.registerItem("lattice_antigen", p -> new MedGelItem(p, 0, 0, -50, 40), new Item.Properties().stacksTo(2).rarity(net.minecraft.world.item.Rarity.RARE));
    public static final DeferredItem<MedGelItem> PURGE_SERUM = ITEMS.registerItem("purge_serum", p -> new MedGelItem(p, 6, 10, -100, 60), new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));

    // Weapons & ammo
    public static final net.minecraft.world.item.Tier BATON_TIER = new net.neoforged.neoforge.common.SimpleTier(
            net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 6f, 2f, 10, () -> net.minecraft.world.item.crafting.Ingredient.of(REFINED_ALLOY.get()));
    public static final DeferredItem<ShockBatonItem> SHOCK_BATON = ITEMS.registerItem("shock_baton",
            p -> new ShockBatonItem(BATON_TIER, p.attributes(net.minecraft.world.item.SwordItem.createAttributes(BATON_TIER, 4, -2.2f))));
    public static final DeferredItem<RailPistolItem> RAIL_PISTOL = ITEMS.registerItem("rail_pistol", RailPistolItem::new, new Item.Properties().durability(600));
    public static final DeferredItem<PlasmaCutterItem> PLASMA_CUTTER = ITEMS.registerItem("plasma_cutter", PlasmaCutterItem::new, new Item.Properties().durability(120));
    public static final DeferredItem<ScramblerGrenadeItem> SCRAMBLER_GRENADE = ITEMS.registerItem("scrambler_grenade", ScramblerGrenadeItem::new, new Item.Properties().stacksTo(8));
    public static final DeferredItem<Item> RAIL_SLUG = ITEMS.registerSimpleItem("rail_slug");
    public static final DeferredItem<Item> PLASMA_CELL = ITEMS.registerSimpleItem("plasma_cell", new Item.Properties().stacksTo(16));

    // Armour (GeckoLib 3D)
    public static final DeferredItem<DOArmorItem> SCAVENGER_HELMET = armor("scavenger", ArmorItem.Type.HELMET, ModArmorMaterials.SCAVENGER, 12);
    public static final DeferredItem<DOArmorItem> SCAVENGER_CHESTPLATE = armor("scavenger", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.SCAVENGER, 12);
    public static final DeferredItem<DOArmorItem> SCAVENGER_LEGGINGS = armor("scavenger", ArmorItem.Type.LEGGINGS, ModArmorMaterials.SCAVENGER, 12);
    public static final DeferredItem<DOArmorItem> SCAVENGER_BOOTS = armor("scavenger", ArmorItem.Type.BOOTS, ModArmorMaterials.SCAVENGER, 12);
    public static final DeferredItem<DOArmorItem> ENFORCER_HELMET = armor("enforcer", ArmorItem.Type.HELMET, ModArmorMaterials.ENFORCER, 20);
    public static final DeferredItem<DOArmorItem> ENFORCER_CHESTPLATE = armor("enforcer", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.ENFORCER, 20);
    public static final DeferredItem<DOArmorItem> ENFORCER_LEGGINGS = armor("enforcer", ArmorItem.Type.LEGGINGS, ModArmorMaterials.ENFORCER, 20);
    public static final DeferredItem<DOArmorItem> ENFORCER_BOOTS = armor("enforcer", ArmorItem.Type.BOOTS, ModArmorMaterials.ENFORCER, 20);
    public static final DeferredItem<DOArmorItem> VANGUARD_HELMET = armor("vanguard", ArmorItem.Type.HELMET, ModArmorMaterials.VANGUARD, 30);
    public static final DeferredItem<DOArmorItem> VANGUARD_CHESTPLATE = armor("vanguard", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.VANGUARD, 30);
    public static final DeferredItem<DOArmorItem> VANGUARD_LEGGINGS = armor("vanguard", ArmorItem.Type.LEGGINGS, ModArmorMaterials.VANGUARD, 30);
    public static final DeferredItem<DOArmorItem> VANGUARD_BOOTS = armor("vanguard", ArmorItem.Type.BOOTS, ModArmorMaterials.VANGUARD, 30);
    public static final DeferredItem<DOArmorItem> LATTICE_HELMET = armor("lattice", ArmorItem.Type.HELMET, ModArmorMaterials.LATTICE, 37);
    public static final DeferredItem<DOArmorItem> LATTICE_CHESTPLATE = armor("lattice", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.LATTICE, 37);
    public static final DeferredItem<DOArmorItem> LATTICE_LEGGINGS = armor("lattice", ArmorItem.Type.LEGGINGS, ModArmorMaterials.LATTICE, 37);
    public static final DeferredItem<DOArmorItem> LATTICE_BOOTS = armor("lattice", ArmorItem.Type.BOOTS, ModArmorMaterials.LATTICE, 37);

    public static final DeferredItem<DOArmorItem> PROTOTYPE_HELMET = armor("prototype", ArmorItem.Type.HELMET, ModArmorMaterials.PROTOTYPE, 40);
    public static final DeferredItem<DOArmorItem> PROTOTYPE_CHESTPLATE = armor("prototype", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.PROTOTYPE, 40);
    public static final DeferredItem<DOArmorItem> PROTOTYPE_LEGGINGS = armor("prototype", ArmorItem.Type.LEGGINGS, ModArmorMaterials.PROTOTYPE, 40);
    public static final DeferredItem<DOArmorItem> PROTOTYPE_BOOTS = armor("prototype", ArmorItem.Type.BOOTS, ModArmorMaterials.PROTOTYPE, 40);
    public static final DeferredItem<DOArmorItem> ORBITAL_HELMET = armor("orbital", ArmorItem.Type.HELMET, ModArmorMaterials.ORBITAL, 50);
    public static final DeferredItem<DOArmorItem> ORBITAL_CHESTPLATE = armor("orbital", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.ORBITAL, 50);
    public static final DeferredItem<DOArmorItem> ORBITAL_LEGGINGS = armor("orbital", ArmorItem.Type.LEGGINGS, ModArmorMaterials.ORBITAL, 50);
    public static final DeferredItem<DOArmorItem> ORBITAL_BOOTS = armor("orbital", ArmorItem.Type.BOOTS, ModArmorMaterials.ORBITAL, 50);

    // Endgame tech materials (schematics are found in late structures - Stage 4)
    public static final DeferredItem<SchematicItem> PROTOTYPE_SCHEMATIC = ITEMS.registerItem("prototype_schematic", SchematicItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
    public static final DeferredItem<SchematicItem> ORBITAL_SCHEMATIC = ITEMS.registerItem("orbital_schematic", SchematicItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));
    public static final DeferredItem<Item> ION_THRUSTER = ITEMS.registerSimpleItem("ion_thruster");
    public static final DeferredItem<Item> ORBITAL_PLATING = ITEMS.registerSimpleItem("orbital_plating");
    public static final DeferredItem<Item> AEGIS_CORE = ITEMS.registerSimpleItem("aegis_core", new Item.Properties().stacksTo(4).rarity(net.minecraft.world.item.Rarity.EPIC));

    // Stations
    public static final DeferredItem<net.minecraft.world.item.BlockItem> FABRICATOR = ITEMS.registerSimpleBlockItem(ModBlocks.FABRICATOR);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PURIFIER = ITEMS.registerSimpleBlockItem(ModBlocks.PURIFIER);

    // Stage 4: lore + structure blocks
    public static final DeferredItem<DataShardItem> DATA_SHARD = ITEMS.registerItem("data_shard", DataShardItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<DataShardItem> AUDIO_LOG = ITEMS.registerItem("audio_log", DataShardItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> ARCOLOGY_PLATING = ITEMS.registerSimpleBlockItem(ModBlocks.ARCOLOGY_PLATING);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> RUSTED_PLATING = ITEMS.registerSimpleBlockItem(ModBlocks.RUSTED_PLATING);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> CRACKED_GLASS = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_GLASS);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> EMERGENCY_LIGHT = ITEMS.registerSimpleBlockItem(ModBlocks.EMERGENCY_LIGHT);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> NANITE_CRUST = ITEMS.registerSimpleBlockItem(ModBlocks.NANITE_CRUST);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> CRYO_POD = ITEMS.registerSimpleBlockItem(ModBlocks.CRYO_POD);

    // Stage 5: story items
    public static final DeferredItem<CommLinkItem> COMM_LINK = ITEMS.registerItem("comm_link", CommLinkItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<SignalRecorderItem> SIGNAL_RECORDER = ITEMS.registerItem("signal_recorder", SignalRecorderItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final DeferredItem<Item> UPLINK_KEY = ITEMS.registerSimpleItem("uplink_key", new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SETTLEMENT_BEACON = ITEMS.registerSimpleBlockItem(ModBlocks.SETTLEMENT_BEACON);
    public static final DeferredItem<DeferredSpawnEggItem> SURVIVOR_EGG = ITEMS.register("survivor_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SURVIVOR, 0x6b5a40, 0x9aa4ad, new Item.Properties()));

    // Stage 7: extras
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SCRAP_BARRICADE = ITEMS.registerSimpleBlockItem(ModBlocks.SCRAP_BARRICADE);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SPIKED_BARRICADE = ITEMS.registerSimpleBlockItem(ModBlocks.SPIKED_BARRICADE);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> AUTO_TURRET = ITEMS.registerSimpleBlockItem(ModBlocks.AUTO_TURRET);
    public static final DeferredItem<BioScannerItem> BIO_SCANNER = ITEMS.registerItem("bio_scanner", BioScannerItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<HoverBikeItem> HOVER_BIKE = ITEMS.registerItem("hover_bike", HoverBikeItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));

    private static DeferredItem<DOArmorItem> armor(String set, ArmorItem.Type type, net.minecraft.core.Holder<net.minecraft.world.item.ArmorMaterial> mat, int dur) {
        return ITEMS.register(set + "_" + type.getName(), () -> new DOArmorItem(mat, type, new Item.Properties().durability(type.getDurability(dur)), set));
    }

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
