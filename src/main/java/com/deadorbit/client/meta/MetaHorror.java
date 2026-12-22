package com.deadorbit.client.meta;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.network.ClientStats;
import com.deadorbit.network.MetaActPayload;
import com.deadorbit.registry.ModEntities;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Supplier;

/**
 * DEAD ORBIT meta horror. Client only; every co-op player gets their own.
 * Slow burn: tiny doubts in Act 1, open fourth-wall breaks by the finale, meaner on a second playthrough.
 * Everything can be turned off in deadorbit-common.toml [meta_horror]. Files are only ever written inside
 * &lt;minecraft folder&gt;/deadorbit/. Fake crashes never close the game and always give control back.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID, value = Dist.CLIENT)
public final class MetaHorror {
    private static final RandomSource RNG = RandomSource.create();
    private static final ResourceLocation FACE = DeadOrbit.id("textures/gui/meta/vale_face.png");
    private static int sessionTicks, cooldown = 2400, glitchTicks, whisperTicks, whisperMax, titleTicks, coreCheck;
    private static int silenceTicks, faceTicks, faceMax, echoTicks, watcherTicks, watcherSeen, heartClock;
    private static double lastWalk, echoNext;
    private static Component whisper = Component.empty();
    private static boolean coreWritten;
    private static Entity watcher;
    private static Runnable afterSilence;

    // ================================================================== helpers
    static boolean on() { return DeadOrbitConfig.META_HORROR.get(); }

    /** your real Minecraft username (or SUBJECT 07 if the game may not use it) */
    public static String realName() {
        Minecraft mc = Minecraft.getInstance();
        return DeadOrbitConfig.META_USE_NAME.get() && mc.getUser() != null ? mc.getUser().getName() : "SUBJECT 07";
    }

    /** the name the game calls you: the one you gave WARDEN... until it decides to stop pretending */
    public static String name() {
        String chosen = MetaState.chosenName();
        if (chosen.isEmpty() || unmasked()) return realName();
        return chosen;
    }

    /** from Act 4, or on a second playthrough, the Lattice uses your real name instead of the one you typed */
    static boolean unmasked() {
        return DeadOrbitConfig.META_USE_NAME.get() && (MetaState.flag("unmasked") || replay());
    }

    /** the text with some letters scrambled (obfuscated glyphs) */
    public static MutableComponent corrupt(String s, float amount) {
        MutableComponent out = Component.empty();
        for (char c : s.toCharArray()) {
            MutableComponent ch = Component.literal(String.valueOf(c));
            if (RNG.nextFloat() < amount) ch.withStyle(ChatFormatting.OBFUSCATED);
            out.append(ch);
        }
        return out;
    }

    static String world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) return "sp_" + mc.getSingleplayerServer().getWorldData().getLevelName().replaceAll("[^A-Za-z0-9_-]", "_");
        return mc.getCurrentServer() != null ? "mp_" + mc.getCurrentServer().ip.replaceAll("[^A-Za-z0-9_-]", "_") : "unknown";
    }

    /** story act, pushed two acts darker once you have finished the game before */
    static int act() {
        int a = ClientStats.quest != null ? Math.max(1, ClientStats.quest.act()) : 1;
        if (replay()) return Math.min(5, a + 2);
        return MetaState.flag("lattice_name") ? Math.min(5, a + 1) : a;
    }
    static boolean replay() { return !MetaState.ending().isEmpty(); }

    static com.deadorbit.boss.KeeperOfAll boss() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return null;
        var l = mc.level.getEntitiesOfClass(com.deadorbit.boss.KeeperOfAll.class, mc.player.getBoundingBox().inflate(96), b -> !b.subdued());
        return l.isEmpty() ? null : l.get(0);
    }

    /** nothing hostile close, healthy, not in a menu, not fighting the boss */
    static boolean safe() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null && boss() == null && mc.player.getHealth() > 8
                && mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(20)).isEmpty();
    }

    static void sound(SoundEvent s, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
    }
    static void sound(Supplier<SoundEvent> s, float pitch, float vol) { sound(s.get(), pitch, vol); }

    /** a sound placed in the world, so it comes from a direction */
    static void soundAt(Supplier<SoundEvent> s, Vec3 pos, float vol, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.level.playLocalSound(pos.x, pos.y, pos.z, s.get(), SoundSource.HOSTILE, vol, pitch, false);
    }

    /** a point behind the player at the given distance */
    static Vec3 behind(double dist) {
        var p = Minecraft.getInstance().player;
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        return p.position().subtract(look.scale(dist)).add(0, 1, 0);
    }

    public static void whisper(Component text, int ticks) { whisper = text; whisperTicks = whisperMax = ticks; }
    public static void glitch(int ticks) { glitchTicks = Math.max(glitchTicks, ticks); }

    /** cut the music and ambience to nothing, then (optionally) do something into the silence */
    static void silence(int ticks, Runnable then) {
        Minecraft mc = Minecraft.getInstance();
        silenceTicks = Math.max(silenceTicks, ticks);
        afterSilence = then;
        mc.getMusicManager().stopPlaying();
        mc.getSoundManager().stop(null, SoundSource.MUSIC);
        mc.getSoundManager().stop(null, SoundSource.AMBIENT);
        mc.getSoundManager().stop(null, SoundSource.RECORDS);
    }

    /** the face. Rare: a handful of frames, a sting, then gone. */
    static void face(int ticks) {
        if (!DeadOrbitConfig.META_JUMPSCARES.get()) { glitch(12); return; }
        faceTicks = faceMax = DeadOrbitConfig.META_REDUCE_GLITCH_EFFECTS.get() ? ticks * 2 : ticks;
        sound(com.deadorbit.registry.ModSounds.META_STING, 1f, 1f);
        glitch(ticks + 6);
    }

    static void echo(int ticks) { echoTicks = ticks; lastWalk = -1; }

    static void act(int action) { PacketDistributor.sendToServer(new MetaActPayload(action)); }

    private static boolean once(String id) {
        String w = world();
        if (MetaState.seen(w, id)) return false;
        MetaState.markSeen(w, id);
        return true;
    }

    // ================================================================== lifecycle
    @SubscribeEvent
    public static void join(ClientPlayerNetworkEvent.LoggingIn e) {
        sessionTicks = 0; cooldown = 3600 + RNG.nextInt(2400); coreWritten = false;
        if (on()) FileHorror.onJoin();
    }

    @SubscribeEvent
    public static void leave(ClientPlayerNetworkEvent.LoggingOut e) {
        FileHorror.onLeave();
        glitchTicks = whisperTicks = silenceTicks = faceTicks = echoTicks = 0; afterSilence = null;
        removeWatcher();
        restoreTitle();
    }

    /** Called when an ending cinematic opens. */
    public static void onEnding(String kind) {
        MetaState.setEnding(kind);
        MetaState.reachAct(5);
        Lines.endingFile(kind);
        FileHorror.ending(kind);
    }

    // ================================================================== music gate
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void music(SelectMusicEvent e) {
        if (silenceTicks > 0 && on()) e.setMusic(null);
    }

    // ================================================================== the slow burn
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (glitchTicks > 0) glitchTicks--;
        if (whisperTicks > 0) whisperTicks--;
        if (faceTicks > 0) faceTicks--;
        if (titleTicks > 0 && --titleTicks == 0) restoreTitle();
        if (!on() || mc.player == null || mc.level == null || mc.isPaused()) return;
        if (silenceTicks > 0) {
            mc.getSoundManager().stop(null, SoundSource.MUSIC);
            if (--silenceTicks == 0 && afterSilence != null) { Runnable r = afterSilence; afterSilence = null; r.run(); }
        }
        Lines.tickScheduled();
        tickWatcher(mc);
        tickEcho(mc);
        sessionTicks++;
        int act = act();
        FileHorror.tick(sessionTicks, act);
        MetaState.reachAct(Math.min(act, ClientStats.quest != null ? ClientStats.quest.act() : 1));

        // WARDEN's core file: written once you have been awake a little while; it notices if you delete it
        if (++coreCheck % 200 == 0) Lines.checkCore(sessionTicks, coreWritten);
        if (!coreWritten && sessionTicks > 1200) { Lines.writeCore(); coreWritten = true; }
        if (sessionTicks == 400 && replay() && once("replay_hello")) Lines.replayHello();

        if (act >= 4 && !MetaState.flag("unmasked") && !MetaState.chosenName().isEmpty() && boss() == null && mc.screen == null) Lines.unmask();

        var boss = boss();
        if (boss != null) { Lines.bossTick(boss); return; }

        if (--cooldown > 0) return;
        // frequency grows act by act
        cooldown = switch (act) { case 1 -> 9000; case 2 -> 6000; case 3 -> 4200; default -> 3000; } + RNG.nextInt(3000);
        Lines.fire(act, sessionTicks);
    }

    // ================================================================== the watcher: a Keeper at the edge of your vision
    /** spawn a client-only Keeper 22-34 blocks away, just outside the centre of the view; it is gone when you look at it */
    static boolean spawnWatcher() {
        Minecraft mc = Minecraft.getInstance();
        if (watcher != null || mc.player == null) return false;
        var p = mc.player;
        for (int attempt = 0; attempt < 8; attempt++) {
            float side = RNG.nextBoolean() ? 1 : -1;
            float yaw = p.getYRot() + side * (55 + RNG.nextFloat() * 25);
            double d = 22 + RNG.nextDouble() * 12;
            Vec3 dir = Vec3.directionFromRotation(0, yaw);
            int x = Mth.floor(p.getX() + dir.x * d), z = Mth.floor(p.getZ() + dir.z * d);
            int y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - p.getY()) > 8) continue;
            BlockState below = mc.level.getBlockState(new BlockPos(x, y - 1, z));
            if (!below.isSolid()) continue;
            Mob k = ModEntities.KEEPER.get().create(mc.level);
            if (k == null) return false;
            k.setNoAi(true);
            k.setSilent(true);
            k.setId(-7000 - RNG.nextInt(1000));
            k.moveTo(x + 0.5, y, z + 0.5, 0, 0);
            double dx = p.getX() - k.getX(), dz = p.getZ() - k.getZ();
            float face = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            k.setYRot(face); k.setYHeadRot(face); k.yBodyRot = face; k.yHeadRotO = face; k.yBodyRotO = face;
            mc.level.addEntity(k);
            watcher = k; watcherTicks = 0; watcherSeen = 0;
            return true;
        }
        return false;
    }

    static void removeWatcher() {
        Minecraft mc = Minecraft.getInstance();
        if (watcher != null && mc.level != null) mc.level.removeEntity(watcher.getId(), Entity.RemovalReason.DISCARDED);
        watcher = null;
    }

    private static void tickWatcher(Minecraft mc) {
        if (watcher == null) return;
        var p = mc.player;
        watcherTicks++;
        // keep staring at you
        double dx = p.getX() - watcher.getX(), dz = p.getZ() - watcher.getZ();
        float face = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        watcher.setYRot(face); watcher.setYHeadRot(face);
        // heartbeat while it is out there
        if (++heartClock % 26 == 0) sound(com.deadorbit.registry.ModSounds.META_HEARTBEAT, 1f, Math.min(0.9f, 0.3f + watcherTicks / 400f));
        Vec3 look = p.getViewVector(1f);
        Vec3 to = watcher.position().add(0, 1.6, 0).subtract(p.getEyePosition()).normalize();
        double dot = look.dot(to);
        double dist = p.distanceTo(watcher);
        if (dot > 0.93) watcherSeen++;
        if (watcherSeen > 2 || dist < 10 || watcherTicks > 900) {
            boolean looked = watcherSeen > 2;
            FileHorror.watcherSeen(looked);
            Vec3 where = watcher.position();
            removeWatcher();
            if (looked) { glitch(4); soundAt(com.deadorbit.registry.ModSounds.META_BREATH, behind(2.5), 0.8f, 1f); }
            else soundAt(com.deadorbit.registry.ModSounds.META_KNOCK, where, 1f, 0.9f);
        }
    }

    // ================================================================== echo: footsteps a beat behind yours
    private static void tickEcho(Minecraft mc) {
        if (echoTicks <= 0) return;
        echoTicks--;
        var p = mc.player;
        if (!p.onGround() || p.isInWater()) return;
        double walked = p.walkDist;
        if (lastWalk < 0) { lastWalk = walked; echoNext = walked + 1.6; return; }
        lastWalk = walked;
        if (walked >= echoNext) {
            echoNext = walked + (p.isSprinting() ? 2.2 : 1.6);
            Vec3 at = behind(3.5);
            BlockPos under = BlockPos.containing(at.x, p.getY() - 0.2, at.z);
            var st = mc.level.getBlockState(under).getSoundType();
            Lines.later(5, () -> {
                if (mc.level != null) mc.level.playLocalSound(at.x, p.getY(), at.z, st.getStepSound(), SoundSource.HOSTILE, st.getVolume() * 0.3f, st.getPitch() * 0.92f, false);
            });
        }
    }

    // ================================================================== rendering
    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (!on()) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        Font font = mc.font;
        if (faceTicks > 0) drawFace(g, w, h);
        if (glitchTicks > 0) drawGlitch(g, w, h);
        if (whisperTicks > 0) {
            float life = whisperTicks / (float) whisperMax;
            float a = Math.min(1f, Math.min(life * 4f, (1f - life) * 6f + 0.05f)) * 0.85f;
            int alpha = Math.max(8, (int) (a * 255)) << 24;
            int tw = font.width(whisper);
            g.drawString(font, whisper, (w - tw) / 2, (int) (h * 0.62f), alpha | 0xB8C4C8, false);
        }
        if (silenceTicks > 0) g.fill(0, 0, w, h, (Math.min(60, silenceTicks) << 24)); // the world dims slightly in the silence
    }

    private static void drawFace(GuiGraphics g, int w, int h) {
        float life = faceTicks / (float) faceMax;
        boolean soft = DeadOrbitConfig.META_REDUCE_GLITCH_EFFECTS.get();
        float a = soft ? Math.min(1f, Math.min(life, 1 - life) * 3f) * 0.8f : (faceTicks % 3 == 0 ? 0.75f : 1f);
        int size = Math.max(w, h);
        int jitter = soft ? 0 : RNG.nextInt(9) - 4;
        g.fill(0, 0, w, h, ((int) (a * 230) << 24));
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, a);
        g.blit(FACE, (w - size) / 2 + jitter, (h - size) / 2, size, size, 0f, 0f, 256, 256, 256, 256);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    private static void drawGlitch(GuiGraphics g, int w, int h) {
        boolean soft = DeadOrbitConfig.META_REDUCE_GLITCH_EFFECTS.get();
        long seed = soft ? glitchTicks / 6 : glitchTicks / 2;
        RandomSource r = RandomSource.create(seed * 7919L);
        int bands = soft ? 2 : 3 + r.nextInt(4);
        for (int i = 0; i < bands; i++) {
            int y = r.nextInt(Math.max(1, h)), bh = 1 + r.nextInt(soft ? 3 : 9), shift = r.nextInt(30) - 15;
            int col = r.nextBoolean() ? 0x2FF3E0 : 0xE0313B;
            int alpha = soft ? 0x22 : 0x44 + r.nextInt(0x30);
            g.fill(Math.max(0, shift), y, Math.min(w, w + shift), y + bh, (alpha << 24) | col);
            g.fill(0, y + bh, w, y + bh + 1, (alpha / 2 << 24));
        }
        if (!soft && r.nextInt(3) == 0) {
            String n = name().toUpperCase();
            g.drawString(Minecraft.getInstance().font, n, r.nextInt(Math.max(1, w - 60)), r.nextInt(Math.max(1, h - 10)), 0x552FF3E0, false);
        }
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x0A000000);
    }

    // ================================================================== window title
    public static void flashTitle(String text, int ticks) {
        Minecraft.getInstance().getWindow().setTitle(text);
        titleTicks = ticks;
    }

    static void restoreTitle() { Minecraft.getInstance().updateTitle(); }

    // ================================================================== chat tricks
    static void fakeChat(Component c) { Minecraft.getInstance().gui.getChat().addMessage(c); }
    static void fakeLeft() { fakeChat(Component.translatable("multiplayer.player.left", realName()).withStyle(ChatFormatting.YELLOW)); }
    static void fakeJoined() { fakeChat(Component.translatable("multiplayer.player.joined", realName()).withStyle(ChatFormatting.YELLOW)); }

    static RandomSource rng() { return RNG; }
    static boolean doOnce(String id) { return once(id); }
    static boolean hasWatcher() { return watcher != null; }
    static void turnAround() { var p = Minecraft.getInstance().player; if (p != null) { p.setYRot(p.getYRot() + 180f); p.yRotO = p.getYRot(); } }

    private MetaHorror() {}
}
