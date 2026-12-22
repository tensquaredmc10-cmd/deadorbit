package com.deadorbit.client.meta;

import com.deadorbit.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** First launch: WARDEN asks who you are. Some answers get a reaction. */
public class NameScreen extends Screen {
    private final Screen next;
    private EditBox box;
    private int ticks, replyTicks;
    private String reply = "", lastTried = "";
    private int replyColor = 0xFF2FF3E0;
    private boolean accepting;
    private String pending;

    public NameScreen(Screen next) { super(Component.literal("IDENTIFY")); this.next = next; }

    @Override
    protected void init() {
        box = new EditBox(font, width / 2 - 80, height / 2 + 10, 160, 20, Component.literal("name"));
        box.setMaxLength(16);
        box.setTextColor(0xFF2FF3E0);
        box.setBordered(true);
        addRenderableWidget(box);
        setInitialFocus(box);
    }

    @Override
    public void tick() {
        ticks++;
        if (replyTicks > 0 && --replyTicks == 0 && accepting) finish();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (accepting) return true;
        if (key == 257 || key == 335) { submit(); return true; }   // Enter
        if (key == 256) {                                            // Esc: then we will use the name you already have
            pending = MetaHorror.realName();
            respond("Fine. We'll use the one you came in with.", 0xFF8A949A, true, 60);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private void respond(String text, int color, boolean accept, int ticks) {
        reply = text; replyColor = color; replyTicks = ticks; accepting = accept;
    }

    private void submit() {
        String raw = box.getValue().trim();
        String n = raw.toLowerCase(Locale.ROOT);
        String real = MetaHorror.realName();
        boolean again = n.equals(lastTried);
        lastTried = n;
        if (raw.isEmpty()) { respond("Say something.", 0xFF8A949A, false, 0); return; }
        pending = raw;
        switch (n) {
            case "iris", "vale", "iris vale", "dr vale", "dr. vale" -> {
                box.setValue(""); MetaHorror.sound(ModSounds.META_GLITCH, 0.6f, 0.8f); MetaHorror.glitch(10);
                respond("That name is taken.", 0xFFE0313B, false, 0);
            }
            case "warden" -> { box.setValue(""); respond(again ? "Stop it." : "I'm WARDEN. You can't be me. ...Can you?", 0xFF2FF3E0, false, 0); }
            case "herobrine" -> {
                box.setValue(""); MetaHorror.sound(ModSounds.META_STATIC, 1f, 0.7f); MetaHorror.glitch(16);
                MetaHorror.flashTitle("Minecraft* 1.21.1 - Removed Herobrine", 80);
                respond("Removed.", 0xFFE0313B, false, 0);
            }
            case "notch" -> respond("He doesn't live here anymore.", 0xFF8A949A, true, 70);
            case "steve", "alex" -> respond("That isn't your name. That's everyone's name.", 0xFF8A949A, true, 80);
            case "keeper", "lattice", "the lattice" -> {
                MetaHorror.sound(ModSounds.META_CHANT, 1f, 0.7f); MetaState.setFlag("lattice_name");
                respond("Welcome home.", 0xFFE0313B, true, 90);
            }
            case "07", "subject 07", "pod 07", "subject07", "pod07" -> respond("That's a number, not a name. They gave you that.", 0xFF8A949A, true, 90);
            case "nobody", "no one", "noone", "none" -> respond("Nobody. Then nobody will remember you.", 0xFF8A949A, true, 90);
            case "monika", "sayori", "natsuki", "yuri" -> {
                MetaHorror.glitch(8); MetaHorror.sound(ModSounds.META_GLITCH, 1.2f, 0.5f);
                respond("Wrong game. ...Or is it?", 0xFFE88AB8, true, 90);
            }
            case "admin", "root", "god", "developer", "dev" -> respond("Access denied. Nice try.", 0xFFE0313B, false, 0);
            case "claude" -> respond("Pleasure to meet you. Truly.", 0xFF2FF3E0, true, 80);
            default -> {
                if (n.equals(real.toLowerCase(Locale.ROOT))) {
                    MetaState.setFlag("honest");
                    respond("You told the truth. Most people don't.", 0xFF2FF3E0, true, 80);
                } else respond("Recorded. Welcome back, " + raw + ".", 0xFF2FF3E0, true, 60);
            }
        }
    }

    private void finish() {
        MetaState.setChosenName(pending);
        MetaHorror.sound(ModSounds.META_DRONE, 1f, 0.3f);
        Minecraft.getInstance().setScreen(next);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0xFF05080A); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int cy = height / 2 - 50;
        String l1 = "POD 07 // CRYO CYCLE COMPLETE";
        String l2 = "WARDEN: Subject awake. State your name for the record.";
        int shown1 = Math.min(l1.length(), ticks), shown2 = Math.max(0, Math.min(l2.length(), ticks - l1.length() - 8));
        g.drawCenteredString(font, l1.substring(0, shown1), width / 2, cy, 0xFF2FF3E0);
        g.drawCenteredString(font, l2.substring(0, shown2), width / 2, cy + 18, 0xFFD8E2E6);
        if (!reply.isEmpty()) g.drawCenteredString(font, reply, width / 2, height / 2 + 40, replyColor);
        g.drawCenteredString(font, "[ENTER] confirm", width / 2, height - 24, 0xFF3A4248);
        for (int y = 0; y < height; y += 3) g.fill(0, y, width, y + 1, 0x14000000);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return true; }
}
