package com.deadorbit.client.meta;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.network.ClientStats;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.List;

/**
 * DEAD ORBIT meta horror. Client only; every co-op player gets their own.
 * Slow burn: tiny doubts in Act 1, open fourth-wall breaks by the finale.
 * Everything can be turned off in deadorbit-common.toml [meta_horror]. Files are only ever written inside
 * &lt;minecraft folder&gt;/deadorbit/. Fake crashes never close the game and always give control back.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID, value = Dist.CLIENT)
public final class MetaHorror {
    private static final RandomSource RNG = RandomSource.create();
    private static int sessionTicks, cooldown = 2400, glitchTicks, whisperTicks, whisperMax, titleTicks, coreCheck;
    private static Component whisper = Component.empty();
    private static boolean coreWritten, inWorld;

    // ------------------------------------------------------------------ helpers
    static boolean on() { return DeadOrbitConfig.META_HORROR.get(); }

    public static String name() {
        Minecraft mc = Minecraft.getInstance();
        return DeadOrbitConfig.META_USE_NAME.get() && mc.getUser() != null ? mc.getUser().getName() : "SUBJECT 07";
    }

    /** the name with a few letters scrambled (obfuscated glyphs) */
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

    static int act() { return ClientStats.quest != null ? Math.max(1, ClientStats.quest.act()) : 1; }

    static boolean bossNear() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null && !mc.level.getEntitiesOfClass(com.deadorbit.boss.KeeperOfAll.class,
                mc.player.getBoundingBox().inflate(96), b -> !b.subdued()).isEmpty();
    }

    static boolean safe() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null && !bossNear() && mc.player.getHealth() > 8
                && mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(20)).isEmpty();
    }

    static void sound(SoundEvent s, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
    }

    public static void whisper(Component text, int ticks) { whisper = text; whisperTicks = whisperMax = ticks; }
    public static void glitch(int ticks) { glitchTicks = Math.max(glitchTicks, ticks); }

    private static boolean once(String id) {
        String w = world();
        if (MetaState.seen(w, id)) return false;
        MetaState.markSeen(w, id);
        return true;
    }

    // ------------------------------------------------------------------ lifecycle
    @SubscribeEvent
    public static void join(ClientPlayerNetworkEvent.LoggingIn e) {
        sessionTicks = 0; cooldown = 3600 + RNG.nextInt(2400); inWorld = true; coreWritten = false;
    }

    @SubscribeEvent
    public static void leave(ClientPlayerNetworkEvent.LoggingOut e) {
        inWorld = false; glitchTicks = whisperTicks = 0; restoreTitle();
    }

    /** Called when an ending cinematic opens. */
    public static void onEnding(String kind) {
        MetaState.setEnding(kind);
        MetaState.reachAct(5);
        Lines.endingFile(kind);
    }

    // ------------------------------------------------------------------ the slow burn
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (glitchTicks > 0) glitchTicks--;
        if (whisperTicks > 0) whisperTicks--;
        if (titleTicks > 0 && --titleTicks == 0) restoreTitle();
        if (!on() || mc.player == null || mc.level == null || mc.isPaused()) return;
        Lines.tickScheduled();
        sessionTicks++;
        int act = act();
        MetaState.reachAct(act);

        // WARDEN's core file: written once you have been awake a little while; it notices if you delete it
        if (++coreCheck % 200 == 0) Lines.checkCore(sessionTicks, coreWritten);
        if (!coreWritten && sessionTicks > 1200) { Lines.writeCore(); coreWritten = true; }

        boolean boss = bossNear();
        if (boss) { Lines.bossTick(sessionTicks); return; }

        if (--cooldown > 0) return;
        // frequency grows act by act
        cooldown = switch (act) { case 1 -> 9000; case 2 -> 6000; case 3 -> 4200; default -> 3000; } + RNG.nextInt(3000);
        Lines.fire(act, sessionTicks);
    }

    // ------------------------------------------------------------------ rendering
    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (!on()) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        Font font = mc.font;
        if (glitchTicks > 0) drawGlitch(g, w, h);
        if (whisperTicks > 0) {
            float life = whisperTicks / (float) whisperMax;
            float a = Math.min(1f, Math.min(life * 4f, (1f - life) * 6f + 0.05f)) * 0.85f;
            int alpha = Math.max(8, (int) (a * 255)) << 24;
            int tw = font.width(whisper);
            g.drawString(font, whisper, (w - tw) / 2, (int) (h * 0.62f), alpha | 0xB8C4C8, false);
        }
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
        // faint scanlines
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x0A000000);
    }

    // ------------------------------------------------------------------ window title
    public static void flashTitle(String text, int ticks) {
        Minecraft.getInstance().getWindow().setTitle(text);
        titleTicks = ticks;
    }

    static void restoreTitle() { Minecraft.getInstance().updateTitle(); }

    // ------------------------------------------------------------------ chat tricks
    static void fakeChat(Component c) { Minecraft.getInstance().gui.getChat().addMessage(c); }
    static void fakeLeft() { fakeChat(Component.translatable("multiplayer.player.left", name()).withStyle(ChatFormatting.YELLOW)); }
    static void fakeJoined() { fakeChat(Component.translatable("multiplayer.player.joined", name()).withStyle(ChatFormatting.YELLOW)); }

    static RandomSource rng() { return RNG; }
    static boolean doOnce(String id) { return once(id); }
    static List<String> splitLines(String s) { return List.of(s.split("\n")); }

    private MetaHorror() {}
}
