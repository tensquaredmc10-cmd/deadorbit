package com.deadorbit.client.meta;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A crash that isn't one. Pauses singleplayer, never closes the game, Esc works after 3 seconds,
 * and it gives control back on its own after 10 seconds at most.
 */
public class FakeCrashScreen extends Screen {
    private final int variant;
    private int ticks, clicks;
    private final String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss"));

    public FakeCrashScreen(int variant) { super(Component.literal("The game crashed")); this.variant = variant; }

    @Override
    protected void init() {
        MetaState.writeText("crash-reports/crash-" + stamp + "-lattice.txt", report());
        int bw = 150, y = height / 2 + 50;
        addRenderableWidget(Button.builder(Component.literal("Back to Title Screen"), b -> press()).bounds(width / 2 - bw - 4, y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Quit Game"), b -> press()).bounds(width / 2 + 4, y, bw, 20).build());
        MetaHorror.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5f, 0.8f);
        MetaHorror.sound(com.deadorbit.registry.ModSounds.META_STATIC, 0.7f, 0.35f);
    }

    private String report() {
        String n = MetaHorror.name();
        return """
                ---- Minecraft Crash Report ----
                // Did you really think you could leave?

                Time: %s
                Description: Rendering overlay

                java.lang.IllegalStateException: Lattice.preserve(%s) — subject is still awake
                \tat lattice.core.Preserve.keep(Preserve.java:07)
                \tat lattice.core.Preserve.keep(Preserve.java:07)
                \tat lattice.core.Preserve.keep(Preserve.java:07)
                \tat pod07.Cryo.open(Cryo.java:2491)

                (this is not a real crash. nothing is wrong with your game. it is just us.)
                """.formatted(stamp, n);
    }

    private void press() {
        clicks++;
        MetaHorror.glitch(10);
        MetaHorror.sound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f + clicks * 0.1f, 0.6f);
        MetaHorror.sound(com.deadorbit.registry.ModSounds.META_GLITCH, 0.7f + clicks * 0.2f, 0.7f);
        if (clicks >= 2) release();
    }

    private boolean released;
    private void release() {
        if (released) return;
        released = true;
        onClose();
        if (variant == 2) MetaHorror.turnAround();   // you were facing the other way when it let you go
        MetaHorror.sound(com.deadorbit.registry.ModSounds.META_BREATH, 1f, 0.7f);
        MetaHorror.whisper(Component.literal(variant == 1 ? "not yet, " + MetaHorror.name() + "." : "you can't crash out of a promise.")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), 90);
    }

    @Override public void tick() { if (++ticks >= 200) release(); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0xFF0B0B0B); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int cy = height / 2 - 60;
        g.drawCenteredString(font, Component.literal("The game crashed"), width / 2, cy, 0xFFFFFFFF);
        g.drawCenteredString(font, Component.literal("An error occurred while rendering: Rendering overlay"), width / 2, cy + 20, 0xFFA0A0A0);
        float c = Math.min(0.9f, 0.05f + clicks * 0.35f + ticks / 400f);
        MutableComponent err = Component.literal("java.lang.IllegalStateException: Lattice.preserve(").append(MetaHorror.corrupt(MetaHorror.name(), c * 0.6f)).append(")");
        g.drawCenteredString(font, err, width / 2, cy + 40, 0xFFE0313B);
        g.drawCenteredString(font, Component.literal("A crash report has been saved to deadorbit/crash-reports/"), width / 2, cy + 64, 0xFF707070);
        if (ticks > 120 || clicks > 0) {
            String line = variant == 1 ? "please don't go" : "we preserved you already";
            g.drawCenteredString(font, MetaHorror.corrupt(line, c * 0.4f), width / 2, cy + 84, 0x662FF3E0);
        }
    }

    @Override public boolean shouldCloseOnEsc() { return ticks > 60; }
    @Override public boolean isPauseScreen() { return true; }
}
