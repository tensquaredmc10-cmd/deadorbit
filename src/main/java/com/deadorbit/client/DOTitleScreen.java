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

    private int quitPresses;
    private Button quit;

    private static boolean meta() { return com.deadorbit.config.DeadOrbitConfig.META_HORROR.get(); }
    private static int metaAct() { return meta() ? com.deadorbit.client.meta.MetaState.maxAct() : 0; }
    private static String metaEnding() { return meta() ? com.deadorbit.client.meta.MetaState.ending() : ""; }

    @Override
    protected void init() {
        int bw = 150, x = 24, y = height / 2 - 10;
        String sp = metaEnding().equals("assimilate") ? "> COME HOME" : "> SINGLEPLAYER";
        addRenderableWidget(Button.builder(Component.literal(sp), b -> minecraft.setScreen(new SelectWorldScreen(this))).bounds(x, y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> MULTIPLAYER"), b -> minecraft.setScreen(new JoinMultiplayerScreen(this))).bounds(x, y + 24, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> MODS"), b -> minecraft.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this))).bounds(x, y + 48, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("> OPTIONS"), b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))).bounds(x, y + 72, bw, 20).build());
        quit = addRenderableWidget(Button.builder(Component.literal("> QUIT"), b -> pressQuit()).bounds(x, y + 96, bw, 20).build());
    }

    /** From Act 3 on, the menu asks once before letting you go. The second press always quits. */
    private void pressQuit() {
        boolean ask = metaAct() >= 3 && !metaEnding().equals("purge") && quitPresses == 0;
        if (!ask) { minecraft.stop(); return; }
        quitPresses++;
        quit.setMessage(Component.literal("> are you sure, " + com.deadorbit.client.meta.MetaHorror.name() + "?"));
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks == 2 && meta() && com.deadorbit.client.meta.MetaState.chosenName().isEmpty()) {
            minecraft.setScreen(new com.deadorbit.client.meta.NameScreen(this)); return;
        }
        if (metaAct() >= 3 && ticks % 600 == 300)
            com.deadorbit.client.meta.MetaHorror.flashTitle("DEAD ORBIT - " + com.deadorbit.client.meta.MetaHorror.name() + " came back", 40);
    }

    private Component subtitle(boolean blink) {
        String n = com.deadorbit.client.meta.MetaHorror.name().toUpperCase();
        String cur = blink ? "_" : "";
        switch (metaEnding()) {
            case "purge": return Component.literal("POD 07 // EMPTY" + cur);
            case "assimilate": return Component.literal("POD 07 // WELCOME HOME, " + n + cur);
            case "": break;
            default: return Component.literal("POD 07 // " + n + " WOKE THEM UP" + cur);
        }
        int act = metaAct();
        if (act >= 4) return Component.literal("POD 07 // " + n + " IS STILL INSIDE" + cur);
        if (act >= 3) return Component.literal("POD 07 // CRYO CYCLE ").append(com.deadorbit.client.meta.MetaHorror.corrupt("COMPLETE", 0.4f)).append(cur);
        if (act >= 2 && ticks % 240 < 4) return Component.literal("POD 07 // " + n);
        return Component.literal("POD 07 // CRYO CYCLE COMPLETE" + cur);
    }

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
        g.drawString(font, subtitle(blink), 24, height / 2 - 30, metaEnding().equals("assimilate") ? 0xFFE0313B : 0xFF2FF3E0, false);
        g.drawString(font, "DEAD ORBIT " + net.neoforged.fml.ModList.get().getModFileById(DeadOrbit.MODID).versionString(), 4, height - 10, 0xFF6A7078, false);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
