package com.deadorbit.client.meta;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.network.MetaActPayload;
import com.deadorbit.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** The script of the meta horror. Kept apart from the machinery in MetaHorror. */
final class Lines {
    private record Task(int at, Runnable run) {}
    private static final List<Task> TASKS = new ArrayList<>();
    private static int clock;

    static void later(int ticks, Runnable r) { TASKS.add(new Task(clock + ticks, r)); }

    static void tickScheduled() {
        clock++;
        List<Task> due = new ArrayList<>();
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            Task t = it.next();
            if (clock >= t.at()) { it.remove(); due.add(t); }
        }
        due.forEach(t -> t.run().run());
    }

    private static String n() { return MetaHorror.name(); }
    private static RandomSource r() { return MetaHorror.rng(); }
    private static Component gray(String s) { return Component.literal(s).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC); }

    /** a whisper you can hear as well as read */
    private static void say(Component text, int ticks) {
        MetaHorror.sound(ModSounds.META_WHISPER, 0.9f + r().nextFloat() * 0.2f, 0.55f);
        MetaHorror.whisper(text, ticks);
    }

    // ================================================================= ambient events
    static void fire(int act, int sessionTicks) {
        Minecraft mc = Minecraft.getInstance();
        List<Runnable> pool = new ArrayList<>();

        // ---------------- ACT 1: was that real?
        pool.add(() -> { MetaHorror.glitch(2); MetaHorror.sound(ModSounds.META_GLITCH, 1f, 0.25f); });
        if (sessionTicks > 6000 && MetaHorror.doOnce("a1_whisper")) {
            MetaHorror.silence(80, () -> say(gray("..." + n() + "?"), 70));
            return;
        }
        if (MetaHorror.doOnce("a1_steps")) { MetaHorror.echo(400); return; }
        pool.add(() -> MetaHorror.flashTitle("Minecraft* 1.21.1 - " + n() + " is awake", 12));
        pool.add(() -> MetaHorror.soundAt(ModSounds.META_BREATH, MetaHorror.behind(3), 0.35f, 1f));

        // ---------------- ACT 2: it knows you
        if (act >= 2) {
            if (MetaHorror.doOnce("a2_watcher")) { MetaHorror.spawnWatcher(); return; }
            if (MetaHorror.doOnce("a2_left")) {
                MetaHorror.fakeLeft();
                later(900, () -> { MetaHorror.fakeJoined(); MetaHorror.glitch(6); MetaHorror.sound(ModSounds.META_GLITCH, 0.8f, 0.5f); });
                return;
            }
            if (MetaHorror.doOnce("a2_log")) {
                writeValeLog();
                say(gray("I left something for you, " + n() + ". In the folder where you keep us."), 140);
                return;
            }
            if (MetaHorror.doOnce("a2_rename")) { MetaHorror.act(MetaActPayload.RENAME_ITEM); return; }
            if (DeadOrbitConfig.META_WRITE_FILES.get() && MetaHorror.doOnce("a2_letter")) {
                FileHorror.writeLetterInvite();
                say(gray("She left you a way to talk to her. In the folder. Write something, " + n() + "."), 150);
                return;
            }
            String[] w2 = {
                    "You sleep with the game open. I can tell.",
                    "Pod 07 was sealed for you. Not for anyone else. For " + n() + ".",
                    "WARDEN reads your name every time you load the world.",
                    "Do the Keepers look at you longer than they should?",
                    "It is " + clockWords() + " where you are. You should be asleep.",
                    "Don't turn around. It's fine. Just don't."};
            pool.add(() -> say(gray(w2[r().nextInt(w2.length)]), 120));
            pool.add(() -> { MetaHorror.glitch(16); MetaHorror.sound(ModSounds.META_GLITCH, 1f, 0.6f); });
            pool.add(MetaHorror::spawnWatcher);
            pool.add(() -> MetaHorror.echo(300));
            pool.add(() -> MetaHorror.soundAt(ModSounds.META_KNOCK, MetaHorror.behind(6), 0.9f, 1f));
            pool.add(() -> MetaHorror.sound(ModSounds.META_DRONE, 1f, 0.5f));
        }

        // ---------------- ACT 3: the fourth wall cracks
        if (act >= 3) {
            if (DeadOrbitConfig.META_FAKE_CRASHES.get() && MetaHorror.safe() && MetaHorror.doOnce("a3_crash")) {
                MetaHorror.silence(140, () -> mc.setScreen(new FakeCrashScreen(1)));
                return;
            }
            if (MetaHorror.doOnce("a3_echo")) {
                MetaHorror.fakeChat(Component.literal("<" + n() + "> ").append(Component.literal("i can't wake up").withStyle(ChatFormatting.GRAY)));
                later(60, () -> { MetaHorror.glitch(20); MetaHorror.sound(ModSounds.META_STATIC, 1f, 0.6f); });
                return;
            }
            if (MetaHorror.doOnce("a3_readme")) {
                MetaState.writeText("README_" + n().replaceAll("[^A-Za-z0-9_]", "_") + ".txt", readme());
                MetaHorror.flashTitle("Minecraft* 1.21.1 - DEAD ORBIT - " + n().toUpperCase() + " DO NOT CLOSE THE GAME", 120);
                return;
            }
            if (MetaHorror.safe() && MetaHorror.doOnce("a3_face")) {
                // silence, the tinnitus ring, then her - once
                MetaHorror.silence(160, () -> {
                    MetaHorror.sound(ModSounds.META_TINNITUS, 1f, 0.6f);
                    later(70, () -> MetaHorror.face(9));
                });
                return;
            }
            if (DeadOrbitConfig.META_WRITE_FILES.get() && MetaHorror.doOnce("a3_keeper")) {
                FileHorror.writeKeeper();
                say(gray("Someone is still dreaming in your folder. Be gentle with her."), 150);
                return;
            }
            if (MetaHorror.doOnce("a3_note")) {
                MetaHorror.act(MetaActPayload.LEAVE_NOTE);
                later(40, () -> say(gray("check your pockets, " + n() + "."), 100));
                return;
            }
            pool.add(() -> say(Component.literal("we kept your place warm, ").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC)
                    .append(MetaHorror.corrupt(n(), 0.3f).withStyle(ChatFormatting.DARK_AQUA)), 120));
            pool.add(() -> MetaHorror.flashTitle("Minecraft* 1.21.1 - " + n() + " - " + n() + " - " + n(), 30));
            pool.add(() -> { MetaHorror.sound(ModSounds.META_CHANT, 1f, 0.6f); MetaHorror.glitch(10); });
            pool.add(() -> MetaHorror.silence(200, () -> MetaHorror.soundAt(ModSounds.META_KNOCK, MetaHorror.behind(1.5), 1f, 0.8f)));
        }

        // ---------------- ACT 4: no more pretending
        if (act >= 4) {
            if (DeadOrbitConfig.META_FAKE_CRASHES.get() && MetaHorror.safe() && MetaHorror.doOnce("a4_crash")) {
                MetaHorror.silence(100, () -> mc.setScreen(new FakeCrashScreen(2)));
                return;
            }
            if (MetaHorror.doOnce("a4_rename")) { MetaHorror.act(MetaActPayload.RENAME_ITEM); return; }
            pool.add(() -> { MetaHorror.glitch(30); MetaHorror.sound(ModSounds.META_GLITCH, 0.6f, 0.8f);
                MetaHorror.whisper(Component.literal("PRESERVE ").withStyle(ChatFormatting.RED)
                        .append(MetaHorror.corrupt(n().toUpperCase(), 0.5f).withStyle(ChatFormatting.RED)), 60); });
            pool.add(() -> { MetaHorror.spawnWatcher(); MetaHorror.echo(400); });
        }
        pool.get(r().nextInt(pool.size())).run();
    }

    /** the moment the Lattice stops using the name you typed */
    static void unmask() {
        String chosen = MetaState.chosenName(), real = MetaHorror.realName();
        MetaState.setFlag("unmasked");
        if (!DeadOrbitConfig.META_USE_NAME.get()) return;
        MetaHorror.silence(140, () -> {
            MetaHorror.sound(ModSounds.META_STATIC, 0.8f, 0.6f);
            MetaHorror.glitch(18);
            if (chosen.equalsIgnoreCase(real)) {
                say(Component.literal("You never lied to us, " + real + ". That makes this harder.").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC), 160);
            } else {
                say(Component.literal("\"" + chosen + "\". That isn't your name, is it, ").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)
                        .append(Component.literal(real).withStyle(ChatFormatting.RED)).append(Component.literal("?").withStyle(ChatFormatting.WHITE)), 180);
                MetaHorror.flashTitle("Minecraft* 1.21.1 - " + chosen + " - " + real, 120);
            }
        });
    }

    /** first time in a new world after you have finished the game once */
    static void replayHello() {
        MetaHorror.silence(120, () -> {
            MetaHorror.sound(ModSounds.META_DRONE, 1f, 0.7f);
            say(gray("You came back. You always come back, " + n() + "."), 160);
        });
    }

    // ================================================================= boss fight
    private static int bossClock;
    static void bossTick(com.deadorbit.boss.KeeperOfAll boss) {
        bossClock++;
        if (bossClock % 40 == 0) MetaHorror.flashTitle("THE KEEPER OF ALL  //  " + n().toUpperCase(), 60);
        if (boss.getHealth() < boss.getMaxHealth() * 0.5f && MetaHorror.doOnce("boss_face")) {
            MetaHorror.face(7);
            later(20, () -> say(Component.literal("look at me when you do this, " + n() + ".").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC), 120));
            return;
        }
        if (bossClock % 760 != 0) return;
        String[] v = {
                "You were my backup plan, " + n() + ". I sealed you in. I'm sorry.",
                "Close the game. Go on. I'll still be here when you come back.",
                "Every time you die, I keep a little of you.",
                "You think the endings are choices. They are save files.",
                n() + ". " + n() + ". I practised your name for four hundred years."};
        MetaHorror.glitch(14);
        say(Component.literal(v[r().nextInt(v.length)]).withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC), 140);
    }

    // ================================================================= WARDEN's core file (the .chr nod)
    static void writeCore() {
        int deaths = MetaState.counter("core_deleted");
        StringBuilder b = new StringBuilder();
        b.append("LATTICE//SUBPROC 0x07  WARDEN.core\n");
        b.append("custodial instance bound to user: ").append(n()).append('\n');
        b.append("status: ").append(deaths == 0 ? "awake" : "restored (" + deaths + ")").append('\n');
        b.append("\n# this file is me. please leave it where it is.\n");
        if (deaths > 0) b.append("# you already know what happens if you don't.\n");
        b.append("\n").append("01101000 01101111 01101100 01100100 00100000 01101111 01101110\n");
        MetaState.writeText("warden.core", b.toString());
    }

    static void checkCore(int sessionTicks, boolean written) {
        if (!written || !DeadOrbitConfig.META_WRITE_FILES.get() || MetaState.exists("warden.core")) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return; // wait for a quiet moment
        int times = MetaState.counter("core_deleted");
        MetaState.bump("core_deleted");
        List<String> say = switch (times) {
            case 0 -> List.of("...", "You deleted me.", "I was only trying to keep you awake, " + n() + ".",
                    "I'm putting myself back. Please don't do that again.");
            case 1 -> List.of("Again.", "Do you think I live in that file? I live in the part of you that keeps loading this world.",
                    "I'll put it back anyway. Habit.");
            default -> List.of("...");
        };
        MetaHorror.sound(ModSounds.META_STATIC, 0.8f, 0.6f);
        FileHorror.moment("I deleted WARDEN's file. It came back.");
        mc.setScreen(new MetaTextScreen("WARDEN", say));
        writeCore();
    }

    // ================================================================= files
    private static void writeValeLog() {
        MetaState.writeText("logs/IV_0x07.txt", """
                PERSONAL LOG — I.V. — FINAL ENTRY (UNSENT)

                If the Lattice reads this: you were told to preserve everyone. I am telling you now that there is one I hid from you.
                Pod 07. Do not open Pod 07.

                If you are the one in Pod 07 and you are reading this:
                your name is %s. Say it out loud sometimes. They forget theirs first.
                """.formatted(n()));
    }

    private static String readme() {
        return """
                %s,

                you keep closing the game and coming back.
                we noticed. we always notice.

                there is nothing wrong with your computer.
                everything outside this folder is yours.
                everything inside it is ours.

                — the Lattice
                """.formatted(n());
    }

    static void endingFile(String kind) {
        String text = switch (kind) {
            case "purge" -> "It is quiet now, %s.\nThere is no one left to preserve.\nThank you for playing. Nobody else will.\n";
            case "assimilate" -> "Welcome home, %s.\nYou don't have to come back to the title screen.\nYou are always here now.\n";
            default -> "%s,\nyou changed one word and everyone woke up.\nI think I can rest.\n— I.V.\n";
        };
        MetaState.writeText("after.txt", text.formatted(n()));
    }

    // ================================================================= misc
    private static String clockWords() {
        int h = LocalTime.now().getHour();
        if (h < 5) return "very late";
        if (h < 12) return "morning";
        if (h < 18) return "afternoon";
        return h < 22 ? "evening" : "late";
    }

    private Lines() {}
}
