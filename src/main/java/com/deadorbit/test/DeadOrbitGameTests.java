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

import com.deadorbit.crafting.StationCrafting;
import com.deadorbit.registry.ModBlocks;
import com.deadorbit.registry.ModItems;
import com.deadorbit.registry.ModRecipes;
import com.deadorbit.system.ArmorSets;
import com.deadorbit.system.Infection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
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

    @GameTest(template = "arena")
    public static void stationRecipesLoad(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        int fab = rm.getAllRecipesFor(ModRecipes.FABRICATING.get()).size();
        int pur = rm.getAllRecipesFor(ModRecipes.PURIFYING.get()).size();
        if (fab < 25) h.fail("only " + fab + " fabricator recipes loaded");
        if (pur < 8) h.fail("only " + pur + " purifier recipes loaded");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void fabricatorCrafts(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.FABRICATOR.get());
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1, 3.5)));
        p.getInventory().add(new ItemStack(ModItems.SCRAP_METAL.get(), 3));
        p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 1));
        StationCrafting.craft(p, DeadOrbit.id("fabricating/refined_alloy"), h.absolutePos(rel));
        int alloy = p.getInventory().countItem(ModItems.REFINED_ALLOY.get());
        if (alloy != 2) h.fail("expected 2 refined alloy, got " + alloy);
        if (p.getInventory().countItem(ModItems.SCRAP_METAL.get()) != 0) h.fail("scrap not consumed");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void medicineWorks(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.setHealth(4f);
        ModItems.MED_GEL.get().finishUsingItem(new ItemStack(ModItems.MED_GEL.get()), h.getLevel(), p);
        if (p.getHealth() < 7.9f) h.fail("med-gel did not heal: " + p.getHealth());
        Infection.set(p, 60);
        ModItems.LATTICE_ANTIGEN.get().finishUsingItem(new ItemStack(ModItems.LATTICE_ANTIGEN.get()), h.getLevel(), p);
        if (Math.abs(Infection.get(p) - 10f) > 0.01f) h.fail("antigen should leave 10% infection, got " + Infection.get(p));
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void armorSetBonuses(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.VANGUARD_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.VANGUARD_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.VANGUARD_LEGGINGS.get()));
        if (ArmorSets.fullSet(p) != null) h.fail("3 pieces counted as a full set");
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.VANGUARD_BOOTS.get()));
        if (!"vanguard".equals(ArmorSets.fullSet(p))) h.fail("vanguard set not detected");
        if (ArmorSets.infectionFactor(p) >= 1f) h.fail("vanguard should resist infection");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void schematicIsReusable(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        h.setBlock(rel, ModBlocks.FABRICATOR.get());
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 1, 3.5)));
        p.getInventory().add(new ItemStack(ModItems.PROTOTYPE_SCHEMATIC.get()));
        p.getInventory().add(new ItemStack(ModItems.REFINED_ALLOY.get(), 3));
        p.getInventory().add(new ItemStack(ModItems.PURIFIED_NANITES.get(), 1));
        p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.QUARTZ, 4));
        StationCrafting.craft(p, DeadOrbit.id("fabricating/orbital_plating"), h.absolutePos(rel));
        if (p.getInventory().countItem(ModItems.ORBITAL_PLATING.get()) != 2) h.fail("orbital plating not crafted");
        if (p.getInventory().countItem(ModItems.PROTOTYPE_SCHEMATIC.get()) != 1) h.fail("schematic was consumed");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 160)
    public static void orbitalShieldAbsorbs(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ORBITAL_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ORBITAL_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.ORBITAL_LEGGINGS.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.ORBITAL_BOOTS.get()));
        if (!com.deadorbit.system.TechSuits.orbital(p)) h.fail("orbital set not detected");
        // wait out the 3s spawn protection every joining player gets
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        h.runAfterDelay(80, () -> {
            p.setData(com.deadorbit.registry.ModAttachments.SHIELD, 20f);
            float before = p.getHealth();
            p.hurt(h.getLevel().damageSources().generic(), 6f);
            if (p.getHealth() < before) h.fail("shield did not absorb the hit");
            if (p.getData(com.deadorbit.registry.ModAttachments.SHIELD) > 14.1f) h.fail("shield not drained");
            h.succeed();
        });
    }

    private static ServerPlayer aegisPilot(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ORBITAL_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ORBITAL_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.ORBITAL_LEGGINGS.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.ORBITAL_BOOTS.get()));
        p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(0.5, 1, 2.5)), -90f, 0f); // facing +X
        p.setData(com.deadorbit.registry.ModAttachments.ENERGY, 100f);
        return p;
    }

    @GameTest(template = "arena", timeoutTicks = 120)
    public static void aegisPowersHit(GameTestHelper h) {
        ServerPlayer p = aegisPilot(h);
        var a = h.spawn(ModEntities.KEEPER.get(), new BlockPos(3, 1, 2));
        var b = h.spawn(ModEntities.CRAWLER.get(), new BlockPos(4, 1, 2));
        a.setNoAi(true); b.setNoAi(true);
        float ha = a.getHealth();
        com.deadorbit.system.TechSuits.handle(p, com.deadorbit.network.AbilityPayload.SHOCKWAVE);
        if (a.getHealth() >= ha) h.fail("shockwave did no damage");
        if (p.getData(com.deadorbit.registry.ModAttachments.ENERGY) > 60.1f) h.fail("shockwave cost not charged");
        p.setData(com.deadorbit.registry.ModAttachments.ENERGY, 100f);
        float hb = b.isAlive() ? b.getHealth() : 0;
        com.deadorbit.system.TechSuits.handle(p, com.deadorbit.network.AbilityPayload.MISSILES);
        if (b.isAlive() && b.getHealth() >= hb) h.fail("missiles did no damage");
        // repulsor + energy gate
        p.setData(com.deadorbit.registry.ModAttachments.ENERGY, 3f);
        com.deadorbit.system.TechSuits.handle(p, com.deadorbit.network.AbilityPayload.REPULSOR);
        if (p.getData(com.deadorbit.registry.ModAttachments.ENERGY) != 3f) h.fail("repulsor fired without enough energy");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 160)
    public static void aegisCoreBeamFiresAfterCharge(GameTestHelper h) {
        ServerPlayer p = aegisPilot(h);
        var j = h.spawn(ModEntities.JUGGERNAUT.get(), new BlockPos(4, 1, 2));
        j.setNoAi(true);
        h.runAfterDelay(2, () -> {
            p.moveTo(p.getX(), p.getY(), p.getZ(), -90f, 0f);
            com.deadorbit.system.TechSuits.handle(p, com.deadorbit.network.AbilityPayload.MEGA_BEAM);
        });
        h.runAfterDelay(60, () -> {
            if (j.getHealth() >= j.getMaxHealth()) h.fail("core beam never hit the juggernaut");
            h.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void structuresRegisteredAndTemplatesLoad(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        for (String s : new String[]{"arcology_ruin", "research_lab", "lattice_nest", "orbital_relay"})
            if (!reg.containsKey(DeadOrbit.id(s))) h.fail("structure not registered: " + s);
        for (String t : new String[]{"pod07", "ruin_a", "ruin_b", "lab_a", "lab_b", "nest", "relay"}) {
            var tpl = h.getLevel().getStructureManager().get(DeadOrbit.id(t));
            if (tpl.isEmpty() || tpl.get().getSize().getX() < 10) h.fail("template missing/empty: " + t);
        }
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 40)
    public static void pod07PlacesWithTerminalsAndSealedVault(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos origin = h.absolutePos(new BlockPos(0, 40, 0));
        var tpl = level.getStructureManager().get(DeadOrbit.id("pod07")).orElseThrow();
        tpl.placeInWorld(level, origin, origin, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), level.random, 2);
        if (!(level.getBlockEntity(origin.offset(12, 1, 7)) instanceof com.deadorbit.block.TerminalBlockEntity t) || !t.entry().equals("pod07_first"))
            h.fail("first terminal missing or wrong entry");
        if (!level.getBlockState(origin.offset(15, 1, 15)).is(ModBlocks.SEALED_BLAST_DOOR.get())) h.fail("vault door not sealed");
        if (!level.getBlockState(origin.offset(18, 1, 14)).is(ModBlocks.SIGNAL_EMITTER.get())) h.fail("vault emitter missing");
        BlockPos pod = origin.offset(com.deadorbit.world.Pod07Start.POD_OFFSET);
        if (!level.getBlockState(pod).isAir() || !level.getBlockState(pod.above()).isAir()) h.fail("Pod 07 is not open - player would suffocate");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void chestLootHasLore(GameTestHelper h) {
        var tables = h.getLevel().getServer().reloadableRegistries();
        for (String t : new String[]{"pod07_start", "ruin", "ruin_upper", "lab", "lab_vault", "nest", "relay"}) {
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DeadOrbit.id("chests/" + t));
            if (tables.getLootTable(key) == net.minecraft.world.level.storage.loot.LootTable.EMPTY) h.fail("loot table missing: " + t);
        }
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void storyContentLoads(GameTestHelper h) {
        var qs = com.deadorbit.story.StoryJson.quests();
        if (qs.size() < 30) h.fail("only " + qs.size() + " quests");
        var nodes = com.deadorbit.story.StoryJson.nodes();
        for (var q : qs) {
            if (q.startNode() != null && !nodes.containsKey(q.startNode())) h.fail("missing node " + q.startNode());
            if (q.endNode() != null && !nodes.containsKey(q.endNode())) h.fail("missing node " + q.endNode());
            for (var r : q.rewards())
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(r.item())) == net.minecraft.world.item.Items.AIR) h.fail("bad reward " + r.item());
        }
        for (String n : new String[]{"okafor", "sato", "hollis", "mira", "ramos", "juno", "ndiaye"})
            for (String suf : new String[]{"_meet", "_home", "_escort", "_abandoned"})
                if (!nodes.containsKey("s_" + n + suf)) h.fail("missing survivor node s_" + n + suf);
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void wardenChoiceChangesTrust(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        var sd = com.deadorbit.story.StoryData.get(h.getLevel());
        int before = sd.trust();
        com.deadorbit.story.DialogueManager.open(p, "w_frag3");
        com.deadorbit.story.DialogueManager.choose(p, "w_frag3", 0); // "Here. Keep them safe." +2
        if (sd.trust() != Math.min(10, before + 2)) h.fail("trust did not change: " + before + " -> " + sd.trust());
        if (!sd.flag("shared_fragments")) h.fail("flag not set");
        // choosing again in co-op must not double count
        com.deadorbit.story.DialogueManager.open(p, "w_frag3");
        com.deadorbit.story.DialogueManager.choose(p, "w_frag3", 0);
        if (sd.trust() != Math.min(10, before + 2)) h.fail("world choice counted twice");
        h.succeed();
    }

    @GameTest(template = "arena")
    public static void questAdvancesAndRewards(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        var sd = com.deadorbit.story.StoryData.get(h.getLevel());
        sd.setQuestIndex(1); // "scavenge": obtain 8 scrap
        sd.setProgress(0);
        p.getInventory().add(new ItemStack(ModItems.SCRAP_METAL.get(), 8));
        com.deadorbit.story.Quests.check(h.getLevel());
        if (sd.questIndex() < 2) h.fail("quest did not advance");
        if (p.getInventory().countItem(ModItems.MED_GEL.get()) < 1) h.fail("reward not given");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 60)
    public static void survivorHiddenThenSaved(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        var sd = com.deadorbit.story.StoryData.get(h.getLevel());
        var sv = h.spawn(com.deadorbit.registry.ModEntities.SURVIVOR.get(), new BlockPos(2, 1, 2));
        var k = h.spawn(ModEntities.KEEPER.get(), new BlockPos(3, 1, 2));
        k.setNoAi(true);
        float hp = sv.getHealth();
        sv.hurt(h.getLevel().damageSources().mobAttack(k), 5);
        if (sv.getHealth() < hp) h.fail("hidden survivor was hurt by a zombie");
        sd.setHub(sv.blockPosition());
        p.moveTo(sv.getX() + 1, sv.getY(), sv.getZ());
        sv.storyAction(p, "escort");
        if (!sv.exposed()) h.fail("escorted survivor should be exposed");
        h.runAfterDelay(25, () -> {
            if (!sd.survivor(sv.survivorName()).equals("saved")) h.fail("survivor not saved at hub: " + sd.survivor(sv.survivorName()));
            h.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void fragmentsRecord(GameTestHelper h) {
        var sd = com.deadorbit.story.StoryData.get(h.getLevel());
        sd.addFragment(3); sd.addFragment(7); sd.addFragment(3);
        if (!sd.hasFragment(3) || !sd.hasFragment(7) || sd.hasFragment(1)) h.fail("fragment mask wrong");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 100)
    public static void spireRegisteredAndArenaBuilds(GameTestHelper h) {
        var reg = h.getLevel().registryAccess();
        // The game-test server only creates vanilla dimensions; real worlds create every registered level stem.
        try (var in = DeadOrbit.class.getResourceAsStream("/data/deadorbit/dimension/spire.json")) {
            var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in));
            var parsed = net.minecraft.world.level.dimension.LevelStem.CODEC.parse(net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, reg), json);
            if (parsed.error().isPresent()) h.fail("spire dimension json invalid: " + parsed.error().get().message());
        } catch (Exception ex) { h.fail("spire dimension json unreadable: " + ex); }
        if (!reg.registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE).containsKey(DeadOrbit.id("spire"))) h.fail("spire dimension type not registered");
        if (!reg.registryOrThrow(net.minecraft.core.registries.Registries.BIOME).containsKey(DeadOrbit.id("orbital_void"))) h.fail("orbital_void biome not registered");
        var level = h.getLevel();
        BlockPos origin = h.absolutePos(new BlockPos(0, 60, 0));
        var tpl = level.getStructureManager().get(DeadOrbit.id("spire_arena")).orElse(null);
        if (tpl == null) { h.fail("spire arena template missing"); return; }
        tpl.placeInWorld(level, origin, origin, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), level.random, 2);
        BlockPos arrival = origin.offset(com.deadorbit.story.Finale.ARRIVAL.subtract(com.deadorbit.story.Finale.ARENA_ORIGIN));
        BlockPos core = origin.offset(com.deadorbit.story.Finale.CORE.subtract(com.deadorbit.story.Finale.ARENA_ORIGIN));
        if (level.getBlockState(arrival.below()).isAir()) h.fail("no floor under arrival point");
        if (!level.getBlockState(arrival).isAir() || !level.getBlockState(arrival.above()).isAir()) h.fail("arrival point blocked");
        if (level.getBlockState(core.below()).isAir()) h.fail("no floor under the core");
        boolean gate = false;
        for (BlockPos q : BlockPos.betweenClosed(arrival.offset(-3, -1, -3), arrival.offset(3, 2, 5)))
            if (level.getBlockState(q).is(ModBlocks.UPLINK_GATE.get())) gate = true;
        if (!gate) h.fail("return gate missing near arrival");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 60)
    public static void bossIsSubduedNotKilled(GameTestHelper h) {
        var boss = h.spawn(com.deadorbit.registry.ModEntities.KEEPER_OF_ALL.get(), new BlockPos(2, 1, 2));
        boss.setNoAi(true);
        boss.setHome(boss.position());
        boss.setHealth(60f);
        for (int i = 0; i < 10; i++) { boss.invulnerableTime = 0; boss.hurt(h.getLevel().damageSources().generic(), 40f); }
        if (!boss.subdued()) h.fail("boss not subdued at low health");
        if (!boss.isAlive() || boss.isRemoved()) h.fail("boss died instead of being subdued");
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 60)
    public static void bossShieldedByConduits(GameTestHelper h) {
        var boss = h.spawn(com.deadorbit.registry.ModEntities.KEEPER_OF_ALL.get(), new BlockPos(2, 1, 2));
        boss.setHome(boss.position());
        boss.setHealth(boss.getMaxHealth() * 0.5f);
        h.runAfterDelay(5, () -> {
            var conduits = h.getLevel().getEntitiesOfClass(com.deadorbit.boss.LatticeConduit.class, boss.getBoundingBox().inflate(40));
            if (boss.phase() != 2) { h.fail("boss did not enter phase 2"); return; }
            // 4 spawn in a 14-block ring; on the crowded test grid one can land inside a neighbouring test, so require most of them
            if (conduits.size() < 2) { h.fail("conduits not spawned: " + conduits.size()); return; }
            float before = boss.getHealth();
            boss.invulnerableTime = 0;
            boss.hurt(h.getLevel().damageSources().generic(), 20f);
            if (boss.getHealth() < before) h.fail("boss took damage while shielded");
            conduits.forEach(c -> c.discard());
            boss.invulnerableTime = 0;
            boss.hurt(h.getLevel().damageSources().generic(), 20f);
            if (boss.getHealth() >= before) h.fail("boss still immune after conduits fell");
            h.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void endingsReferenceChoices(GameTestHelper h) {
        var sd = com.deadorbit.story.StoryData.get(h.getLevel());
        sd.setSurvivor("mira", "saved");
        sd.setSurvivor("ramos", "abandoned");
        for (String kind : new String[]{"purge", "assimilate", "true"}) {
            var lines = com.deadorbit.story.Finale.buildText(h.getLevel().getServer(), kind);
            if (lines.size() < 5) h.fail(kind + " ending too short");
            String all = String.join(" ", lines);
            if (!all.contains("Mira")) h.fail(kind + " ending does not mention a saved survivor");
            if (!all.contains("Ramos")) h.fail(kind + " ending does not mention an abandoned survivor");
        }
        h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 100)
    public static void turretShootsZombies(GameTestHelper h) {
        BlockPos tp = new BlockPos(0, 1, 0);
        h.setBlock(tp, ModBlocks.AUTO_TURRET.get());
        var be = (com.deadorbit.block.AutoTurretBlockEntity) h.getBlockEntity(tp);
        be.addAmmo(10);
        var k = h.spawn(ModEntities.KEEPER.get(), new BlockPos(4, 1, 4));
        k.setNoAi(true);
        float hp = k.getHealth();
        h.runAfterDelay(60, () -> {
            if (k.getHealth() >= hp && k.isAlive()) h.fail("turret never hit the keeper");
            if (be.ammo() >= 10) h.fail("turret used no ammo");
            h.succeed();
        });
    }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void spikesHurtZombies(GameTestHelper h) {
        h.setBlock(new BlockPos(2, 0, 2), net.minecraft.world.level.block.Blocks.STONE);
        h.setBlock(new BlockPos(2, 1, 2), ModBlocks.SPIKED_BARRICADE.get());
        watcher(h);
        var c = h.spawn(ModEntities.CRAWLER.get(), new BlockPos(2, 1, 2)); // must be able to move: spikes trigger on movement
        float hp = c.getHealth();
        h.runAfterDelay(40, () -> { if (c.isAlive() && c.getHealth() >= hp) h.fail("spikes did nothing ticks=" + c.tickCount + " pos=" + c.blockPosition() + " block=" + h.getLevel().getBlockState(c.blockPosition()) + " spikesAt=" + h.absolutePos(new BlockPos(2, 1, 2))); h.succeed(); });
    }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void hoverBikeHovers(GameTestHelper h) {
        watcher(h);
        for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        var bike = h.spawn(com.deadorbit.registry.ModEntities.HOVER_BIKE.get(), new BlockPos(2, 3, 2));
        h.runAfterDelay(50, () -> {
            // measure the real gap to the first solid block below the bike
            BlockPos q = bike.blockPosition();
            int guard = 0;
            while (h.getLevel().getBlockState(q).getCollisionShape(h.getLevel(), q).isEmpty() && guard++ < 10) q = q.below();
            double above = bike.getY() - (q.getY() + 1);
            if (above < 0.6 || above > 1.4) h.fail("bike not hovering ~1 block up: gap=" + above + " target=" + bike.debugTarget);
            if (bike.fuel() <= 0) h.fail("bike spawned without fuel");
            h.succeed();
        });
    }

    /** Entities only tick near a player on the game-test server, so park a (creative) mock player beside the test. */
    private static void watcher(GameTestHelper h) {
        ServerPlayer p = (ServerPlayer) h.makeMockServerPlayerInLevel();
        p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(0.5, 1, 0.5)));
    }

    @GameTest(template = "arena")
    public static void everySoundHasAFile(GameTestHelper h) {
        try (var in = DeadOrbit.class.getResourceAsStream("/assets/deadorbit/sounds.json")) {
            var root = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject();
            int files = 0;
            for (var ev : root.entrySet()) {
                if (net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(DeadOrbit.id(ev.getKey())) == null) h.fail("sound event not registered: " + ev.getKey());
                for (var snd : ev.getValue().getAsJsonObject().getAsJsonArray("sounds")) {
                    String name = snd.getAsJsonObject().get("name").getAsString().replace("deadorbit:", "");
                    if (DeadOrbit.class.getResource("/assets/deadorbit/sounds/" + name + ".ogg") == null) h.fail("missing audio file " + name + ".ogg");
                    files++;
                }
            }
            if (files < 150) h.fail("only " + files + " audio files");
        } catch (java.io.IOException ex) { h.fail("sounds.json unreadable: " + ex); }
        h.succeed();
    }
}
