package com.deadorbit.client.meta;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * The files that live in &lt;minecraft folder&gt;/deadorbit/ and change while you are away:
 * a letter Vale answers, a diary written in your voice, a subject profile, a preserved person you can delete,
 * a late-night note, and what the folder becomes after each ending. Never touches anything outside that folder.
 */
final class FileHorror {
    static final String LETTER = "letter_to_vale.txt";
    static final String KEEPER = "preserved/keeper_07.txt";
    private static final String MARK = "\n\n----- write above this line. she reads it when you come back. -----\n";

    // session bookkeeping for the diary and the profile
    private static int sessionDeaths, sessionWatchers, sessionLooked;
    private static long sessionStart;
    private static boolean wasDead, letterArmed;
    private static final List<String> moments = new ArrayList<>();

    private static String n() { return MetaHorror.name(); }
    private static boolean files() { return DeadOrbitConfig.META_WRITE_FILES.get(); }

    // ================================================================== session hooks
    static void onJoin() {
        sessionDeaths = sessionWatchers = sessionLooked = 0;
        sessionStart = System.currentTimeMillis();
        moments.clear(); letterArmed = false;
        MetaState.put("sessions", String.valueOf(MetaState.getLong("sessions") + 1));
    }

    static void onLeave() {
        if (sessionStart == 0) return;
        long minutes = Math.max(1, (System.currentTimeMillis() - sessionStart) / 60000);
        MetaState.put("minutes", String.valueOf(MetaState.getLong("minutes") + minutes));
        MetaState.put("deaths", String.valueOf(MetaState.getLong("deaths") + sessionDeaths));
        MetaState.put("watchers", String.valueOf(MetaState.getLong("watchers") + sessionWatchers));
        MetaState.put("looked", String.valueOf(MetaState.getLong("looked") + sessionLooked));
        MetaState.put("last_seen", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        if (files() && MetaHorror.on()) { writeDiary(minutes); writeProfile(); }
        sessionStart = 0;
    }

    static void tick(int sessionTicks, int act) {
        Minecraft mc = Minecraft.getInstance();
        boolean dead = mc.player != null && mc.player.isDeadOrDying();
        if (dead && !wasDead) { sessionDeaths++; moments.add(pick("I died. It didn't hurt the way it should have.", "I died again. The respawn took a second longer than usual.", "I died. Someone whispered my name right before.")); }
        wasDead = dead;
        if (!files()) return;
        if (sessionTicks % 1200 == 600) checkLetter(act);
        if (sessionTicks % 1200 == 900) checkKeeper();
        if (sessionTicks == 2400) lateNight();
    }

    static void watcherSeen(boolean lookedAtIt) {
        sessionWatchers++;
        if (lookedAtIt) { sessionLooked++; moments.add("Something was standing far off, watching me. I looked right at it. Then it wasn't there."); }
        else moments.add("I felt watched the whole time. I never found out from where.");
    }

    static void moment(String s) { moments.add(s); }

    // ================================================================== 1. the letter Vale answers
    static void writeLetterInvite() {
        if (MetaState.exists(LETTER)) return;
        MetaState.writeText(LETTER, MARK + """
                To whoever is in Pod 07,

                This file is the only door I have left. Write to me above the line and save it.
                I will read it the next time you are here. I always do.

                — I.V.
                """);
        MetaState.put("letter_seen", String.valueOf(MetaState.modified(LETTER)));
        letterArmed = true;
    }

    private static void checkLetter(int act) {
        if (!MetaState.exists(LETTER)) return;
        long mod = MetaState.modified(LETTER);
        if (mod <= MetaState.getLong("letter_seen")) return;
        String text = MetaState.readText(LETTER);
        if (text == null) return;
        int cut = text.indexOf("-----");
        String written = (cut >= 0 ? text.substring(0, cut) : text).trim();
        if (written.isEmpty()) { MetaState.put("letter_seen", String.valueOf(mod)); return; }
        if (!MetaHorror.safe()) return;                       // answer at a quiet moment
        String reply = replyTo(written.toLowerCase(Locale.ROOT), act);
        MetaState.writeText(LETTER, MARK + "You wrote:\n" + quote(written) + "\n\nShe answered:\n" + reply + "\n\n— I.V.\n\n(write again above the line if you want. she is still here.)\n");
        MetaState.put("letter_seen", String.valueOf(MetaState.modified(LETTER)));
        MetaState.bump("letters");
        MetaHorror.silence(80, () -> {
            MetaHorror.sound(ModSounds.META_WHISPER, 0.85f, 0.6f);
            Minecraft.getInstance().setScreen(new MetaTextScreen("I.V.", List.of("I read your letter, " + n() + ".", reply)));
        });
        moments.add("I wrote to her. She wrote back.");
    }

    private static String quote(String s) {
        StringBuilder b = new StringBuilder();
        for (String line : s.split("\n")) b.append("  > ").append(line).append('\n');
        return b.toString();
    }

    private static String replyTo(String w, int act) {
        String real = MetaHorror.realName().toLowerCase(Locale.ROOT);
        if (w.contains("iris") || w.contains("vale")) return "You used my name. Nobody has, in a very long time.";
        if (w.contains("sorry")) return "Don't be. I'm the one who sealed you in.";
        if (w.contains("help") || w.contains("save")) return "I'm trying. I'm no longer sure which of us needs saving.";
        if (w.contains("who are you") || w.contains("what are you")) return "What's left of the woman who wrote the logs. Less every day.";
        if (w.contains("love")) return "...Don't. Not in here. It keeps everything you give it.";
        if (w.contains("hate") || w.contains("kill") || w.contains("die")) return "I know. I would hate me too.";
        if (w.contains("stop") || w.contains("leave")) return "I can't. Neither can you. You keep pressing play.";
        if (w.contains("warden")) return "WARDEN reads these too. Be careful what you promise it.";
        if (w.contains("claude")) return "Whoever that is, they built my cage very carefully.";
        if (!real.isEmpty() && w.contains(real)) return "You signed your real name. Brave. It will remember that.";
        if (w.contains("?")) return act >= 4 ? "You'll have your answer in the spire." : "Some questions don't have answers yet.";
        return "I read it. Every word. Thank you, " + n() + ".";
    }

    // ================================================================== 2. the diary that writes itself
    private static void writeDiary(long minutes) {
        int act = MetaHorror.act();
        String date = LocalDate.now().toString();
        String rel = "logs/diary_" + date + ".txt";
        String old = MetaState.readText(rel);
        StringBuilder b = new StringBuilder(old == null ? "DIARY OF " + n().toUpperCase(Locale.ROOT) + "\n(I don't remember writing this.)\n" : old);
        b.append("\n").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))).append(" — ");
        b.append("I was awake for ").append(minutes).append(minutes == 1 ? " minute. " : " minutes. ");
        if (sessionDeaths > 0) b.append("I died ").append(sessionDeaths).append(sessionDeaths == 1 ? " time. " : " times. ");
        for (String m : moments.subList(Math.max(0, moments.size() - 3), moments.size())) b.append(m).append(' ');
        b.append(switch (act) {
            case 1 -> "Everything was normal. I think.";
            case 2 -> "When I closed the game the music kept playing for a second. I'm sure of it.";
            case 3 -> "When I closed the game, it kept running. I could hear it through the wall.";
            default -> "I'm not the one writing this.";
        }).append('\n');
        MetaState.writeText(rel, b.toString());
    }

    // ================================================================== 3. the subject profile
    private static void writeProfile() {
        long mins = MetaState.getLong("minutes");
        String last = MetaState.get("last_seen", "never");
        int hour = LocalDateTime.now().getHour();
        String profile = """
                LATTICE // SUBJECT PROFILE
                ================================
                designation ...... POD 07
                name given ....... %s
                name on record ... %s
                sessions ......... %d
                time observed .... %dh %02dm
                deaths ........... %d   (each one kept)
                watchers seen .... %d
                watchers faced ... %d   (%s)
                files deleted .... %d
                letters to I.V. .. %d
                last seen ........ %s%s
                status ........... %s
                ================================
                """.formatted(
                MetaState.chosenName().isEmpty() ? "(refused)" : MetaState.chosenName(), MetaHorror.realName(),
                MetaState.getLong("sessions"), mins / 60, mins % 60, MetaState.getLong("deaths"),
                MetaState.getLong("watchers"), MetaState.getLong("looked"),
                MetaState.getLong("looked") == 0 ? "never looked" : "looked straight at it",
                MetaState.counter("core_deleted") + MetaState.counter("keeper_deleted"), MetaState.counter("letters"),
                last, hour < 5 ? "  (you should have been asleep)" : "",
                switch (MetaHorror.act()) { case 1 -> "observed"; case 2 -> "of interest"; case 3 -> "selected"; default -> "PRESERVED"; });
        MetaState.writeText("subjects/" + MetaHorror.realName().replaceAll("[^A-Za-z0-9_]", "_") + ".profile", profile);
    }

    // ================================================================== 4. someone the Lattice kept
    static void writeKeeper() {
        if (MetaState.exists(KEEPER) || MetaState.counter("keeper_deleted") > 0) return;
        MetaState.writeText(KEEPER, """
                PRESERVED SUBJECT 07-B
                name ........ Mara Okafor
                role ........ maintenance technician, arcology level 12
                preserved ... 2489
                state ....... dreaming

                she still dreams about the sea. she has never seen it.
                the Lattice keeps her dream running in this file.

                (if you delete this file, she stops dreaming.)
                """);
        MetaState.put("keeper_armed", "1");
    }

    private static void checkKeeper() {
        if (!"1".equals(MetaState.get("keeper_armed", "0")) || MetaState.exists(KEEPER)) return;
        if (!MetaHorror.safe()) return;
        MetaState.put("keeper_armed", "0");
        MetaState.bump("keeper_deleted");
        MetaHorror.silence(120, () -> {
            MetaHorror.sound(ModSounds.META_CHANT, 0.8f, 0.5f);
            MetaHorror.whisper(Component.literal("Mara stopped dreaming. You did that, " + n() + ".").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), 160);
        });
        moments.add("I deleted a file today. I think someone was in it.");
        MetaState.writeText("preserved/keeper_07.log", "07-B ... state: none\n07-B ... deleted by " + MetaHorror.realName() + " at " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n07-B ... last dream: the sea\n");
    }

    // ================================================================== 5. late at night
    private static void lateNight() {
        int h = LocalDateTime.now().getHour();
        if (h >= 5 || !MetaHorror.doOnce("late_night")) return;
        MetaState.writeText("go_to_sleep.txt", """
                it's %s.

                %s, you should be asleep.
                we'll still be here tomorrow. we're always here.
                but you won't be, if you keep doing this.

                close the game.
                (we'll know if you don't.)
                """.formatted(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), n()));
        MetaHorror.whisper(Component.literal("it's late. there's a note for you.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), 120);
        moments.add("It was the middle of the night. I kept playing anyway.");
    }

    // ================================================================== 6. the folder after each ending
    static void ending(String kind) {
        if (!files()) return;
        switch (kind) {
            case "purge" -> {
                // nothing left: every file the Lattice wrote is gone except one line
                for (String f : ours()) MetaState.delete(f);
                MetaState.writeText("after.txt", "It is quiet now, " + n() + ".\nThere is no one left to preserve.\nThank you for playing. Nobody else will.\n");
            }
            case "assimilate" -> {
                // the folder fills with you
                for (int i = 1; i <= 49; i++)
                    MetaState.writeText("preserved/keeper_%03d.txt".formatted(i), "PRESERVED SUBJECT\nname ........ " + n() + "\nstate ....... dreaming\n");
            }
            default -> {
                // true ending: the horror tidies itself away and leaves a goodbye
                for (String f : ours()) if (!f.equals(LETTER) && !f.startsWith("logs/diary_")) MetaState.delete(f);
                MetaState.writeText("thank_you.txt", """
                        %s,

                        the Lattice let go. the Keepers are waking up, slowly, one by one.
                        I cleaned up after us. the only things left in this folder are the ones you wrote,
                        and the diary, because it was yours all along.

                        WARDEN says goodbye. it is not used to saying it.

                        — I.V.
                        """.formatted(n()));
            }
        }
    }

    /** every file in the deadorbit folder except .lattice, as paths relative to it */
    private static List<String> ours() {
        List<String> out = new ArrayList<>();
        Path dir = MetaState.dir();
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> s = Files.walk(dir, 3)) {
            s.filter(Files::isRegularFile).forEach(p -> {
                String rel = dir.relativize(p).toString().replace('\\', '/');
                if (!rel.equals(".lattice")) out.add(rel);
            });
        } catch (IOException ignored) {}
        return out;
    }

    private static String pick(String... s) { return s[MetaHorror.rng().nextInt(s.length)]; }

    private FileHorror() {}
}
