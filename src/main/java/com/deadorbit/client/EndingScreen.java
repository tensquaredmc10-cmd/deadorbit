package com.deadorbit.client;

import com.deadorbit.network.EndingPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Full-screen ending cinematic: paragraphs fade in one by one. Click to advance, ESC at the end to return to the world. */
public class EndingScreen extends Screen {
    private final EndingPayload d;
    private final List<List<FormattedCharSequence>> paras = new ArrayList<>();
    private int shown = 0, ticks;

    public EndingScreen(EndingPayload d) { super(Component.literal(d.title())); this.d = d; }

    @Override
    protected void init() {
        paras.clear();
        for (String l : d.lines()) paras.add(font.split(FormattedText.of(l), Math.min(360, width - 60)));
    }

    @Override public void tick() { if (++ticks % 90 == 0 && shown < paras.size()) shown++; }

    private int accent() { return switch (d.kind()) { case "purge" -> 0xFFE0E0E0; case "assimilate" -> 0xFFE0313B; default -> 0xFF2FF3E0; }; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xFF000000);
        int fade = Math.min(255, ticks * 4);
        g.drawCenteredString(font, d.title(), width / 2, 24, (fade << 24) | (accent() & 0xFFFFFF));
        int y = 52;
        int start = Math.max(0, shown - 6);
        for (int i = start; i < shown && i < paras.size(); i++) {
            for (FormattedCharSequence line : paras.get(i)) {
                g.drawCenteredString(font, line, width / 2, y, i == shown - 1 ? 0xFFE8EEF0 : 0xFF8A949A);
                y += 11;
            }
            y += 8;
        }
        if (shown >= paras.size()) g.drawCenteredString(font, "ESC - return to the world", width / 2, height - 20, 0xFF6A7078);
        else g.drawCenteredString(font, "click to continue", width / 2, height - 20, 0xFF3A4046);
    }

    @Override public boolean mouseClicked(double x, double y, int b) { if (shown < paras.size()) { shown++; ticks = ticks / 90 * 90; } return true; }
    @Override public boolean shouldCloseOnEsc() { return shown >= paras.size(); }
    @Override public boolean isPauseScreen() { return false; }
}
