package com.deadorbit.client;

import com.deadorbit.network.ClientStats;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Bottom-left vitals: infection (red) and stamina (teal). */
public final class Hud {
    private static final int TEAL = 0xFF2FF3E0, RED = 0xFFE0313B, BG = 0xAA0B0D10, FRAME = 0xFF3A3F46;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isCreative() || mc.player.isSpectator()) return;
        int x = 8, y = g.guiHeight() - 34, w = 90;
        bar(g, x, y, w, ClientStats.infection / 100f, RED, "INFECTION " + Math.round(ClientStats.infection) + "%");
        bar(g, x, y + 14, w, ClientStats.stamina / Math.max(1f, ClientStats.maxStamina), TEAL, "STAMINA");
    }

    private static void bar(GuiGraphics g, int x, int y, int w, float pct, int color, String label) {
        pct = Math.max(0, Math.min(1, pct));
        g.fill(x - 1, y - 1, x + w + 1, y + 5, FRAME);
        g.fill(x, y, x + w, y + 4, BG);
        g.fill(x, y, x + Math.round(w * pct), y + 4, color);
        g.drawString(Minecraft.getInstance().font, label, x + w + 4, y - 2, color, true);
    }

    private Hud() {}
}
