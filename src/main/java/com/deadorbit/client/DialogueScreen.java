package com.deadorbit.client;

import com.deadorbit.network.DialogueChoicePayload;
import com.deadorbit.network.DialoguePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Dialogue with choices. Text types itself out; click (or press 1-4) to answer. */
public class DialogueScreen extends Screen {
    private static final int TEAL = 0xFF2FF3E0, RED = 0xFFE0313B, TEXT = 0xFFD8E2E6, DIM = 0xFF6A7078, HI = 0xFF1F2A30;
    private final DialoguePayload d;
    private List<FormattedCharSequence> lines = List.of();
    private int ticks;
    private static final int W = 320;

    public DialogueScreen(DialoguePayload d) { super(Component.literal(d.speaker())); this.d = d; }

    /** the line with your real username swapped for the name you gave WARDEN (until the Lattice stops pretending) */
    private String text() {
        if (!com.deadorbit.config.DeadOrbitConfig.META_HORROR.get() || minecraft == null || minecraft.getUser() == null) return d.text();
        return d.text().replace(minecraft.getUser().getName(), com.deadorbit.client.meta.MetaHorror.name());
    }

    @Override protected void init() { lines = font.split(FormattedText.of(text()), W - 20); }
    @Override public void tick() { ticks++; }
    private boolean typing() { return ticks * 4 < text().length(); }

    private int top() { return height - 70 - d.choices().size() * 16 - lines.size() * 10; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        int x = (width - W) / 2, y = top();
        int h = 26 + lines.size() * 10 + d.choices().size() * 16 + 8;
        g.fill(x - 2, y - 2, x + W + 2, y + h + 2, d.speaker().equals("WARDEN") ? 0xFF0E3A38 : 0xFF3A2E1A);
        g.fill(x, y, x + W, y + h, 0xF2060809);
        g.drawString(font, d.speaker(), x + 10, y + 7, d.speaker().equals("WARDEN") ? TEAL : 0xFFE8C070, false);
        int budget = typing() ? ticks * 4 : Integer.MAX_VALUE, used = 0;
        for (int i = 0; i < lines.size(); i++) {
            int len = font.width(lines.get(i)) / 5 + 1;
            if (used > budget) break;
            g.drawString(font, lines.get(i), x + 10, y + 22 + i * 10, TEXT, false);
            used += len * 4;
        }
        if (typing()) return;
        int cy = y + 26 + lines.size() * 10;
        for (int i = 0; i < d.choices().size(); i++) {
            int ry = cy + i * 16;
            boolean over = mx >= x + 6 && mx < x + W - 6 && my >= ry && my < ry + 14;
            if (over) g.fill(x + 6, ry - 2, x + W - 6, ry + 12, HI);
            g.drawString(font, (i + 1) + ".  " + d.choices().get(i), x + 12, ry + 1, over ? TEAL : TEXT, false);
        }
    }

    private void pick(int i) {
        if (i < 0 || i >= d.choices().size()) return;
        onClose();
        PacketDistributor.sendToServer(new DialogueChoicePayload(d.node(), i));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (typing()) { ticks = 10000; return true; }
        int x = (width - W) / 2, cy = top() + 26 + lines.size() * 10;
        for (int i = 0; i < d.choices().size(); i++) {
            int ry = cy + i * 16;
            if (mx >= x + 6 && mx < x + W - 6 && my >= ry - 2 && my < ry + 12) { pick(i); return true; }
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key >= 49 && key <= 57) { if (typing()) ticks = 10000; else pick(key - 49); return true; }
        if (key == 256) return true; // ESC does not skip story choices
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
}
