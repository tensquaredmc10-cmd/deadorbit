package com.deadorbit.client.meta;

import com.deadorbit.config.DeadOrbitConfig;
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
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            Task t = it.next();
            if (clock >= t.at()) { it.remove(); t.run().run(); }
        }
    }

    private static String n() { return MetaHorror.name(); }
    private static RandomSource r() { return MetaHorror.rng(); }

    private static Component gray(String s) { return Component.literal(s).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC); }

    // ================================================================= ambient events
    static void fire(int act, int sessionTicks) {
        Minecraft mc = Minecraft.getInstance();
        List<Runnable> pool = new ArrayList<>();

        // ---------------- ACT 1: was that real?
        pool.add(() -> MetaHorror.glitch(2));
        if (sessionTicks > 6000 && MetaHorror.doOnce("a1_whisper")) {
            MetaHorror.sound(SoundEvents.AMBIENT_CAVE.value(), 0.6f, 0.5f);
            MetaHorror.whisper(gray("..." + n() + "?"), 70);
            return;
        }
        pool.add(() -> MetaHorror.flashTitle("Minecraft* 1.21.1 - " + n() + " is awake", 12));

        // ---------------- ACT 2: it knows you
        if (act >= 2) {
            if (MetaHorror.doOnce("a2_left")) {
                MetaHorror.fakeLeft();
                later(900, () -> { MetaHorror.fakeJoined(); MetaHorror.glitch(6); });
                return;
            }
            if (MetaHorror.doOnce("a2_log")) {
                writeValeLog();
                MetaHorror.whisper(gray("I left something for you, " + n() + ". In the folder where you keep us."), 140);
                return;
            }
            String[] w2 = {
                    "You sleep with the game open. I can tell.",
                    "Pod 07 was sealed for you. Not for anyone else. For " + n() + ".",
                    "WARDEN reads your name every time you load the world.",
                    "Do the Keepers look at you longer than they should?",
                    "It is " + clockWords() + " where you are. You should be asleep."};
            pool.add(() -> MetaHorror.whisper(gray(w2[r().nextInt(w2.length)]), 120));
            pool.add(() -> { MetaHorror.glitch(16); MetaHorror.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.5f, 0.6f); });
        }

        // ---------------- ACT 3: the fourth wall cracks
        if (act >= 3) {
            if (DeadOrbitConfig.META_FAKE_CRASHES.get() && MetaHorror.safe() && MetaHorror.doOnce("a3_crash")) {
                mc.setScreen(new FakeCrashScreen(1)); return;
            }
            if (MetaHorror.doOnce("a3_echo")) {
                MetaHorror.fakeChat(Component.literal("<" + n() + "> ").append(Component.literal("i can't wake up").withStyle(ChatFormatting.GRAY)));
                later(60, () -> MetaHorror.glitch(20));
                return;
            }
            if (MetaHorror.doOnce("a3_readme")) {
                MetaState.writeText("README_" + n().replaceAll("[^A-Za-z0-9_]", "_") + ".txt", readme());
                MetaHorror.flashTitle("Minecraft* 1.21.1 - DEAD ORBIT - " + n().toUpperCase() + " DO NOT CLOSE THE GAME", 120);
                return;
            }
            pool.add(() -> MetaHorror.whisper(Component.literal("we kept your place warm, ").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC)
                    .append(MetaHorror.corrupt(n(), 0.3f).withStyle(ChatFormatting.DARK_AQUA)), 120));
            pool.add(() -> MetaHorror.flashTitle("Minecraft* 1.21.1 - " + n() + " - " + n() + " - " + n(), 30));
        }

        // ---------------- ACT 4: no more pretending
        if (act >= 4) {
            if (DeadOrbitConfig.META_FAKE_CRASHES.get() && MetaHorror.safe() && MetaHorror.doOnce("a4_crash")) {
                mc.setScreen(new FakeCrashScreen(2)); return;
            }
            pool.add(() -> { MetaHorror.glitch(30); MetaHorror.whisper(Component.literal("PRESERVE ").withStyle(ChatFormatting.RED)
                    .append(MetaHorror.corrupt(n().toUpperCase(), 0.5f).withStyle(ChatFormatting.RED)), 60); });
        }
        pool.get(r().nextInt(pool.size())).run();
    }

    // ================================================================= boss fight
    private static int bossClock;
    static void bossTick(int sessionTicks) {
        if (++bossClock % 40 == 0) MetaHorror.flashTitle("THE KEEPER OF ALL  //  " + n().toUpperCase(), 60);
        if (bossClock % (700 + r().nextInt(200)) != 0) return;
        String[] v = {
                "You were my backup plan, " + n() + ". I sealed you in. I'm sorry.",
                "Close the game. Go on. I'll still be here when you come back.",
                "Every time you die, I keep a little of you.",
                "You think the endings are choices. They are save files.",
                n() + ". " + n() + ". I practised your name for four hundred years."};
        MetaHorror.glitch(14);
        MetaHorror.whisper(Component.literal(v[r().nextInt(v.length)]).withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC), 140);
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
