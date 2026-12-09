package com.deadorbit.story;

import com.deadorbit.DeadOrbit;
import com.deadorbit.boss.KeeperOfAll;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.entity.Survivor;
import com.deadorbit.entity.zombie.Keeper;
import com.deadorbit.network.EndingPayload;
import com.deadorbit.network.Net;
import com.deadorbit.registry.ModEntities;
import com.deadorbit.world.WorldState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The spire, the boss encounter, the three endings and the permanent world changes they cause. */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class Finale {
    public static final ResourceKey<Level> SPIRE = ResourceKey.create(Registries.DIMENSION, DeadOrbit.id("spire"));
    /** Must match tools/gen_spire.py */
    public static final BlockPos ARENA_ORIGIN = new BlockPos(-24, 64, -24), ARRIVAL = new BlockPos(0, 65, 19), CORE = new BlockPos(0, 66, 0);
    /** "", "purge", "assimilate", "true" - cached for cheap checks in hot paths. */
    public static volatile String ending = "";

    // ---------------- travel ----------------
    public static void ascend(ServerPlayer p) {
        ServerLevel spire = p.server.getLevel(SPIRE);
        if (spire == null) { DeadOrbit.LOG.error("DEAD ORBIT: spire dimension missing"); return; }
        WorldState ws = WorldState.get(spire);
        if (!ws.story.getBoolean("arenaPlaced")) {
            spire.getStructureManager().get(DeadOrbit.id("spire_arena")).ifPresent(t ->
                    t.placeInWorld(spire, ARENA_ORIGIN, ARENA_ORIGIN, new StructurePlaceSettings(), spire.random, 2));
            ws.story.putBoolean("arenaPlaced", true);
            ws.setDirty();
        }
        p.teleportTo(spire, ARRIVAL.getX() + 0.5, ARRIVAL.getY(), ARRIVAL.getZ() + 0.5, 180f, 0f);
        p.setRespawnPosition(SPIRE, ARRIVAL, 180f, true, false);
        StoryData sd = StoryData.get(spire);
        if (!sd.flag("ascended")) {
            sd.setFlag("ascended");
            Quests.check(spire);
        }
        if (!ending.isEmpty()) return;
        if (!ws.story.getBoolean("bossSpawned")) {
            KeeperOfAll boss = ModEntities.KEEPER_OF_ALL.get().create(spire);
            if (boss != null) {
                boss.moveTo(CORE.getX() + 0.5, CORE.getY(), CORE.getZ() + 0.5, 0, 0);
                boss.setHome(Vec3.atBottomCenterOf(CORE));
                spire.addFreshEntity(boss);
                ws.story.putBoolean("bossSpawned", true);
                ws.setDirty();
            }
        }
        DialogueManager.open(p, sd.trust() >= 5 ? "w_finale_arrive_trusted" : "w_finale_arrive");
    }

    public static void returnHome(ServerPlayer p) {
        ServerLevel ow = p.server.overworld();
        BlockPos hub = StoryData.get(ow).hub();
        BlockPos to = hub != null ? hub.above() : ow.getSharedSpawnPos();
        p.teleportTo(ow, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, p.getYRot(), 0);
        p.setRespawnPosition(Level.OVERWORLD, to, 0f, true, false);
    }

    // ---------------- boss hooks ----------------
    public static void onPhase(ServerLevel sl, int phase) {
        String node = phase == 2 ? "f_phase2" : "f_phase3";
        var n = StoryJson.nodes().get(node);
        if (n == null) return;
        for (ServerPlayer p : sl.players()) p.sendSystemMessage(Component.literal(n.speaker() + ": " + n.text()).withStyle(ChatFormatting.AQUA));
    }

    public static void onBossSubdued(ServerLevel sl, KeeperOfAll boss) {
        for (ServerPlayer p : sl.players()) DialogueManager.open(p, "f_choice");
    }

    // ---------------- endings ----------------
    private static JsonObject endingsJson() {
        var in = DeadOrbit.class.getResourceAsStream("/data/deadorbit/story/endings.json");
        return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    public static boolean trueEndingAvailable(StoryData sd) { return sd.fragmentCount() >= 7 && sd.trust() >= 5; }

    /** Builds the epilogue text for an ending from what the players actually did. */
    public static List<String> buildText(MinecraftServer server, String kind) {
        StoryData sd = StoryData.get(server.overworld());
        JsonObject root = endingsJson(), e = root.getAsJsonObject(kind);
        List<String> saved = names(sd.survivorsWith("saved")), left = names(sd.survivorsWith("abandoned")), dead = names(sd.survivorsWith("dead"));
        String first = server.getPlayerList().getPlayers().stream().map(p -> com.deadorbit.lore.LoreLog.firstRead(p)).filter(s -> !s.isEmpty()).findFirst().orElse("pod07_first");
        String firstTitle = root.getAsJsonObject("titles").has(first) ? root.getAsJsonObject("titles").get(first).getAsString() : "a log";
        int hives = sd.counter("hives");
        boolean trusted = sd.trust() >= 5 || sd.flag("kept_warden");
        List<String> out = new ArrayList<>();
        for (var seg : e.getAsJsonArray("segments")) {
            JsonObject s = seg.getAsJsonObject();
            String cond = s.has("if") ? s.get("if").getAsString() : "";
            boolean ok = switch (cond) {
                case "" -> true;
                case "saved" -> !saved.isEmpty();
                case "nosaved" -> saved.isEmpty();
                case "abandoned" -> !left.isEmpty();
                case "dead" -> !dead.isEmpty();
                case "trusted" -> trusted;
                case "untrusted" -> !trusted;
                case "cleared" -> hives >= 3;
                case "notcleared" -> hives < 3;
                case "together" -> sd.flag("opened_together");
                case "forced" -> sd.flag("forced_door") && !sd.flag("opened_together");
                case "first_pod" -> first.equals("pod07_first");
                case "first_other" -> !first.equals("pod07_first");
                default -> false;
            };
            if (!ok) continue;
            out.add(s.get("text").getAsString().replace("{saved}", String.join(", ", saved)).replace("{abandoned}", String.join(", ", left))
                    .replace("{dead}", String.join(", ", dead)).replace("{hives}", String.valueOf(hives)).replace("{first}", firstTitle)
                    .replace("{saved_count}", String.valueOf(saved.size())));
        }
        return out;
    }

    private static List<String> names(List<String> keys) {
        List<String> out = new ArrayList<>();
        for (String k : keys) out.add(switch (k) { case "sato" -> "Dr. Sato"; default -> Character.toUpperCase(k.charAt(0)) + k.substring(1); });
        return out;
    }

    public static void execute(ServerPlayer chooser, String kind) {
        MinecraftServer server = chooser.server;
        ServerLevel ow = server.overworld();
        StoryData sd = StoryData.get(ow);
        if (!ending.isEmpty() || sd.flag("ending_done")) return;
        if (kind.equals("true") && !trueEndingAvailable(sd)) kind = "assimilate";
        sd.setFlag("ending_done");
        sd.setFlag("ending_" + kind);
        ending = kind;
        String title = endingsJson().getAsJsonObject(kind).get("title").getAsString();
        List<String> text = buildText(server, kind);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) Net.send(p, new EndingPayload(kind, title, text));

        // Immediate world changes
        ServerLevel spire = server.getLevel(SPIRE);
        if (spire != null) for (KeeperOfAll b : spire.getEntitiesOfClass(KeeperOfAll.class, new AABB(CORE).inflate(80))) b.discard();
        for (ServerLevel l : server.getAllLevels()) {
            List<DOZombie> all = new ArrayList<>();
            l.getAllEntities().forEach(en -> { if (en instanceof DOZombie z) all.add(z); });
            switch (kind) {
                case "purge" -> all.forEach(z -> z.hurt(l.damageSources().genericKill(), Float.MAX_VALUE));
                case "assimilate" -> {
                    all.forEach(z -> z.setTarget(null));
                    l.getAllEntities().forEach(en -> { if (en instanceof Survivor s && sd.survivor(s.survivorName()).equals("saved")) convert(l, s); });
                }
                default -> {}
            }
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (kind.equals("assimilate")) com.deadorbit.system.Infection.set(p, 0);
            if (p.level().dimension() == SPIRE) returnHome(p);
            p.level().playSound(null, p.blockPosition(), kind.equals("purge") ? SoundEvents.BEACON_DEACTIVATE : SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1f, 0.6f);
        }
        Quests.sync(ow);
    }

    /** Dark ending: saved survivors are preserved too. */
    public static void convert(ServerLevel l, Survivor s) {
        Keeper k = ModEntities.KEEPER.get().create(l);
        if (k == null) return;
        k.moveTo(s.getX(), s.getY(), s.getZ(), s.getYRot(), 0);
        k.setCustomName(Component.literal(s.displayName()));
        k.setPersistenceRequired();
        l.addFreshEntity(k);
        s.discard();
    }

    /** True ending: a Keeper wakes up and becomes a person again. */
    public static void awaken(ServerLevel l, Keeper k) {
        Survivor s = ModEntities.SURVIVOR.get().create(l);
        if (s == null) return;
        s.moveTo(k.getX(), k.getY(), k.getZ(), k.getYRot(), 0);
        s.setAwakened();
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, k.getX(), k.getY() + 1, k.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        l.addFreshEntity(s);
        k.discard();
    }

    // ---------------- permanent effects ----------------
    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        StoryData sd = StoryData.get(e.getServer().overworld());
        ending = sd.flag("ending_purge") ? "purge" : sd.flag("ending_assimilate") ? "assimilate" : sd.flag("ending_true") ? "true" : "";
    }

    @SubscribeEvent
    public static void spawn(FinalizeSpawnEvent e) {
        if (!(e.getEntity() instanceof DOZombie) || e.getEntity() instanceof com.deadorbit.boss.LatticeConduit) return;
        boolean natural = e.getSpawnType() == MobSpawnType.NATURAL || e.getSpawnType() == MobSpawnType.EVENT || e.getSpawnType() == MobSpawnType.CHUNK_GENERATION;
        if (ending.equals("purge") && e.getSpawnType() != MobSpawnType.SPAWN_EGG && e.getSpawnType() != MobSpawnType.COMMAND) e.setSpawnCancelled(true);
        if (ending.equals("true") && natural && e.getLevel().getRandom().nextFloat() < 0.9f) e.setSpawnCancelled(true);
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent e) {
        if (ending.equals("assimilate") && e.getEntity() instanceof DOZombie && e.getNewAboutToBeSetTarget() instanceof Player) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || ending.isEmpty() || l.getGameTime() % 100 != 0) return;
        if (ending.equals("purge")) {
            for (ServerPlayer p : l.players())
                for (DOZombie z : l.getEntitiesOfClass(DOZombie.class, p.getBoundingBox().inflate(64))) z.discard();
        } else if (ending.equals("true")) {
            for (ServerPlayer p : l.players())
                for (Keeper k : l.getEntitiesOfClass(Keeper.class, p.getBoundingBox().inflate(48)))
                    if (l.random.nextFloat() < 0.15f) awaken(l, k);
        }
    }

    private Finale() {}
}
