package com.deadorbit.client.meta;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** A voice speaking outside the normal dialogue system: lines appear one by one, click or Esc to move on. */
public class MetaTextScreen extends Screen {
    private final String speaker;
    private final List<String> lines;
    private int shown = 1, ticks;

    public MetaTextScreen(String speaker, List<String> lines) { super(Component.literal(speaker)); this.speaker = speaker; this.lines = lines; }

    @Override public void tick() { ticks++; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0xE0000000); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int y = height / 2 - shown * 7 - 10;
        g.drawCenteredString(font, speaker, width / 2, y - 18, 0xFF2FF3E0);
        for (int i = 0; i < shown && i < lines.size(); i++) {
            List<FormattedCharSequence> wrapped = font.split(FormattedText.of(lines.get(i)), Math.min(320, width - 40));
            for (FormattedCharSequence s : wrapped) {
                g.drawCenteredString(font, s, width / 2, y, i == shown - 1 ? 0xFFD8E2E6 : 0xFF6A7078);
                y += 11;
            }
            y += 4;
        }
        if ((ticks / 10) % 2 == 0) g.drawCenteredString(font, "▼", width / 2, height - 30, 0xFF6A7078);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) { advance(); return true; }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 || key == 257 || key == 32) { advance(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private void advance() { if (shown < lines.size()) shown++; else onClose(); }

    @Override public boolean isPauseScreen() { return true; }
}
