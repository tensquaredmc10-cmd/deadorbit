package com.deadorbit.client.meta;

import com.deadorbit.config.DeadOrbitConfig;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Client-side meta state. Lives ONLY inside &lt;minecraft folder&gt;/deadorbit/.
 * Tracks the furthest act reached (for the title screen), the last ending, and which one-shot events fired per world.
 */
public final class MetaState {
    private static final Properties P = new Properties();
    private static boolean loaded;

    public static Path dir() { return Minecraft.getInstance().gameDirectory.toPath().resolve("deadorbit"); }
    private static Path file() { return dir().resolve(".lattice"); }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try (Reader r = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) { P.load(r); } catch (IOException ignored) {}
    }

    private static void save() {
        if (!DeadOrbitConfig.META_WRITE_FILES.get()) return;
        try {
            Files.createDirectories(dir());
            try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) { P.store(w, "do not edit. it remembers anyway."); }
        } catch (IOException ignored) {}
    }

    public static int maxAct() { load(); return Integer.parseInt(P.getProperty("act", "0")); }
    public static void reachAct(int act) { load(); if (act > maxAct()) { P.setProperty("act", String.valueOf(act)); save(); } }

    /** the name you gave WARDEN when you woke up (empty = not asked yet) */
    public static String chosenName() { load(); return P.getProperty("name", ""); }
    public static void setChosenName(String n) { load(); P.setProperty("name", n); save(); }
    public static boolean flag(String f) { load(); return P.containsKey("flag." + f); }
    public static void setFlag(String f) { load(); P.setProperty("flag." + f, "1"); save(); }

    public static String ending() { load(); return P.getProperty("ending", ""); }
    public static void setEnding(String kind) { load(); P.setProperty("ending", kind); save(); }

    public static int counter(String key) { load(); return Integer.parseInt(P.getProperty("n." + key, "0")); }
    public static void bump(String key) { load(); P.setProperty("n." + key, String.valueOf(counter(key) + 1)); save(); }

    /** one-shot events are remembered per world, so a new world gets its own slow burn */
    public static boolean seen(String world, String event) { load(); return P.containsKey("seen." + world + "." + event); }
    public static void markSeen(String world, String event) { load(); P.setProperty("seen." + world + "." + event, "1"); save(); }

    public static void writeText(String relative, String text) {
        if (!DeadOrbitConfig.META_WRITE_FILES.get()) return;
        try {
            Path target = dir().resolve(relative).normalize();
            if (!target.startsWith(dir())) return; // never leave the deadorbit folder
            Files.createDirectories(target.getParent());
            Files.writeString(target, text, StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    public static String readText(String relative) {
        try {
            Path target = dir().resolve(relative).normalize();
            if (!target.startsWith(dir()) || !Files.exists(target)) return null;
            return Files.readString(target, StandardCharsets.UTF_8);
        } catch (IOException e) { return null; }
    }

    public static long modified(String relative) {
        try {
            Path target = dir().resolve(relative).normalize();
            return target.startsWith(dir()) && Files.exists(target) ? Files.getLastModifiedTime(target).toMillis() : 0L;
        } catch (IOException e) { return 0L; }
    }

    /** delete one of OUR files; never anything outside the deadorbit folder, never .lattice */
    public static void delete(String relative) {
        if (!DeadOrbitConfig.META_WRITE_FILES.get()) return;
        try {
            Path target = dir().resolve(relative).normalize();
            if (target.startsWith(dir()) && !target.equals(file())) Files.deleteIfExists(target);
        } catch (IOException ignored) {}
    }

    public static String get(String key, String def) { load(); return P.getProperty(key, def); }
    public static void put(String key, String value) { load(); P.setProperty(key, value); save(); }
    public static long getLong(String key) { try { return Long.parseLong(get(key, "0")); } catch (NumberFormatException e) { return 0L; } }

    public static boolean exists(String relative) {
        Path target = dir().resolve(relative).normalize();
        return target.startsWith(dir()) && Files.exists(target);
    }

    private MetaState() {}
}
