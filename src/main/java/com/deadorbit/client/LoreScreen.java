package com.deadorbit.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Terminal-style reader for logs. Text comes from lang keys lore.deadorbit.<entry>.(title|type|body). */
public class LoreScreen extends Screen {
    private static final int TEAL = 0xFF2FF3E0, RED = 0xFFE0313B, TEXT = 0xFFD8E2E6, DIM = 0xFF6A7078;
    private final String entry;
    private final boolean isNew;
    private List<FormattedCharSequence> lines = List.of();
    private int scroll, shown;
    private static final int W = 280, H = 190;

    public LoreScreen(String entry, boolean isNew) {
        super(Component.translatable("lore.deadorbit." + entry + ".title"));
        this.entry = entry;
        this.isNew = isNew;
    }

    private String key(String part) {
        String k = "lore.deadorbit." + entry + "." + part;
        return Language.getInstance().has(k) ? Language.getInstance().getOrDefault(k) : (part.equals("body") ? "[DATA CORRUPTED]" : "");
    }

    @Override
    protected void init() {
        lines = font.split(FormattedText.of(key("body").replace("\\n", "\n")), W - 16);
    }

    @Override
    public void tick() { if (shown < 100000) shown += 6; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = (width - W) / 2, y = (height - H) / 2;
        g.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFF1A2228);
        g.fill(x, y, x + W, y + H, 0xF0070A0C);
        String type = key("type");
        g.drawString(font, (type.isEmpty() ? "LOG" : type) + (isNew ? "  [NEW]" : ""), x + 8, y + 6, isNew ? RED : DIM, false);
        g.drawString(font, title, x + 8, y + 17, TEAL, false);
        g.fill(x + 8, y + 28, x + W - 8, y + 29, 0xFF1F3A3A);
        int visible = (H - 44) / 10, chars = 0;
        for (int i = 0; i < visible && scroll + i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(scroll + i);
            int len = font.width(line);
            if (chars > shown) break;
            g.drawString(font, line, x + 8, y + 34 + i * 10, TEXT, false);
            chars += len / 3;
        }
        if (lines.size() > visible) g.drawString(font, "scroll  " + (scroll + 1) + "/" + (lines.size() - visible + 1), x + W - 80, y + H - 11, DIM, false);
        g.drawString(font, "ESC to close", x + 8, y + H - 11, DIM, false);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        int visible = (H - 44) / 10;
        scroll = Math.max(0, Math.min(Math.max(0, lines.size() - visible), scroll - (int) Math.signum(dy)));
        shown = 100000;
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
