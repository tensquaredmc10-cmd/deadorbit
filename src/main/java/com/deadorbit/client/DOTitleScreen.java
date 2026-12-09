package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** DEAD ORBIT main menu: key art background + terminal-style buttons. */
public class DOTitleScreen extends Screen {
    private static final ResourceLocation ART = DeadOrbit.id("textures/gui/title.png");
    private static final int ART_W = 1024, ART_H = 576;
    private int ticks;

    public DOTitleScreen() { super(Component.literal("DEAD ORBIT")); }

    @Override
    protected void init() {
        int bw = 150, x = 24, y = height / 2 - 10;
        addRenderableWidget(Button.builder(Component.literal("> SINGLEPLAYER"), b -> minecraft.setScreen(new SelectWorldScreen(this))).bounds(x, y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> MULTIPLAYER"), b -> minecraft.setScreen(new JoinMultiplayerScreen(this))).bounds(x, y + 24, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> MODS"), b -> minecraft.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this))).bounds(x, y + 48, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> OPTIONS"), b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))).bounds(x, y + 72, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> QUIT"), b -> minecraft.stop()).bounds(x, y + 96, bw, 20).build());
    }

    @Override public void tick() { ticks++; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        // cover-fit the 16:9 key art
        float scale = Math.max(width / (float) ART_W, height / (float) ART_H);
        int w = (int) (ART_W * scale), h = (int) (ART_H * scale);
        g.blit(ART, (width - w) / 2, (height - h) / 2, w, h, 0, 0, ART_W, ART_H, ART_W, ART_H);
        g.fill(0, 0, 200, height, 0x99000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        boolean blink = (ticks / 10) % 2 == 0;
        g.drawString(font, "POD 07 // CRYO CYCLE COMPLETE" + (blink ? "_" : ""), 24, height / 2 - 30, 0xFF2FF3E0, false);
        g.drawString(font, "DEAD ORBIT " + net.neoforged.fml.ModList.get().getModFileById(DeadOrbit.MODID).versionString(), 4, height - 10, 0xFF6A7078, false);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
