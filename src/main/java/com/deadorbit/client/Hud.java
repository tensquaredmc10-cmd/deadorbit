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
        if (mc.player == null || mc.options.hideGui) return;
        questTracker(g, mc);
        if (mc.player.isCreative() || mc.player.isSpectator()) return;
        int x = 8, y = g.guiHeight() - 34, w = 90;
        bar(g, x, y, w, ClientStats.infection / 100f, RED, "INFECTION " + Math.round(ClientStats.infection) + "%");
        bar(g, x, y + 14, w, ClientStats.stamina / Math.max(1f, ClientStats.maxStamina), TEAL, "STAMINA");
        if (com.deadorbit.item.BioScannerItem.active(mc.player) && !com.deadorbit.system.TechSuits.orbital(mc.player)) tactical(g, mc);
        if (com.deadorbit.system.TechSuits.orbital(mc.player)) {
            bar(g, x, y - 14, w, ClientStats.energy / com.deadorbit.system.TechSuits.MAX_ENERGY, 0xFFE8F4FF, "ENERGY");
            bar(g, x, y - 28, w, ClientStats.shield / com.deadorbit.system.TechSuits.MAX_SHIELD, 0xFF7FB8FF, "SHIELD");
            tactical(g, mc);
        }
    }

    /** Orbital Aegis tactical readout: threat count, Evolved count, nearest heavy. */
    private static void tactical(GuiGraphics g, Minecraft mc) {
        var list = mc.level.getEntitiesOfClass(com.deadorbit.entity.DOZombie.class, mc.player.getBoundingBox().inflate(32));
        int evolved = 0;
        com.deadorbit.entity.DOZombie heavy = null;
        for (var z : list) {
            if (z.isEvolved()) evolved++;
            boolean big = z instanceof com.deadorbit.entity.zombie.Juggernaut || z instanceof com.deadorbit.entity.zombie.HiveNode;
            if (big && (heavy == null || z.distanceTo(mc.player) < heavy.distanceTo(mc.player))) heavy = z;
        }
        int rx = g.guiWidth() - 150, ry = 8;
        g.fill(rx - 4, ry - 4, rx + 146, ry + (heavy != null ? 34 : 24), 0x880B0D10);
        boolean aegis = com.deadorbit.system.TechSuits.orbital(mc.player);
        g.drawString(mc.font, aegis ? "AEGIS TACTICAL" : "BIO-SCANNER", rx, ry, 0xFFE8F4FF, false);
        if (aegis) aegisPowers(g, mc);
        g.drawString(mc.font, "Threats: " + list.size() + "   Evolved: " + evolved, rx, ry + 10, evolved > 0 ? RED : TEAL, false);
        if (heavy != null) {
            double dx = heavy.getX() - mc.player.getX(), dz = heavy.getZ() - mc.player.getZ();
            String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            int idx = (int) Math.round((Math.toDegrees(Math.atan2(-dx, dz)) + 360) % 360 / 45) % 8;
            g.drawString(mc.font, "HEAVY: " + heavy.getName().getString() + " " + Math.round(heavy.distanceTo(mc.player)) + "m " + dirs[idx], rx, ry + 20, RED, false);
        }
    }

    private static void aegisPowers(GuiGraphics g, Minecraft mc) {
        int[] costs = {60, 50, 40, 0};
        int hi = ClientEvents.heavyIndex;
        String power = com.deadorbit.network.AbilityPayload.HEAVY_NAMES[hi] + (costs[hi] > 0 ? " [" + costs[hi] + "]" : " [drain]");
        g.drawString(mc.font, "[Z] " + power, 8, g.guiHeight() - 90, ClientStats.energy >= costs[hi] ? 0xFF7FB8FF : 0xFF6A7078, true);
        g.drawString(mc.font, "[G] REPULSOR [8]  [H] USE", 8, g.guiHeight() - 80, 0xFFE8F4FF, true);
    }

    private static void questTracker(GuiGraphics g, Minecraft mc) {
        var q = com.deadorbit.network.ClientStats.quest;
        if (q == null || q.title().isEmpty() || mc.screen != null) return;
        int x = 6, y = 6, w = 170;
        var lines = mc.font.split(net.minecraft.network.chat.FormattedText.of(q.desc()), w);
        int h = 24 + Math.min(3, lines.size()) * 9;
        g.fill(x - 3, y - 3, x + w + 3, y + h, 0x880B0D10);
        g.fill(x - 3, y - 3, x - 2, y + h, TEAL);
        g.drawString(mc.font, "ACT " + q.act() + "  -  " + q.title(), x, y, TEAL, false);
        for (int i = 0; i < Math.min(3, lines.size()); i++) g.drawString(mc.font, lines.get(i), x, y + 11 + i * 9, 0xFFB8C4CA, false);
        if (q.goal() > 1) g.drawString(mc.font, q.progress() + " / " + q.goal(), x, y + 12 + Math.min(3, lines.size()) * 9, 0xFFE8F4FF, false);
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
