package com.deadorbit.lore;

import com.deadorbit.network.OpenLorePayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tracks which logs each player has read (the story system reads this) and opens the log screen. */
public final class LoreLog {
    private static final String KEY = "deadorbit_read_logs", FIRST = "deadorbit_first_log";

    public static void open(ServerPlayer p, String entry) {
        CompoundTag data = p.getPersistentData();
        ListTag list = data.getList(KEY, Tag.TAG_STRING);
        boolean isNew = list.stream().noneMatch(t -> t.getAsString().equals(entry));
        if (isNew) {
            list.add(StringTag.valueOf(entry));
            data.put(KEY, list);
            if (!data.contains(FIRST)) data.putString(FIRST, entry);
        }
        PacketDistributor.sendToPlayer(p, new OpenLorePayload(entry, isNew));
        if (isNew) com.deadorbit.story.Quests.check(p.serverLevel());
    }

    public static boolean hasRead(ServerPlayer p, String entry) {
        return p.getPersistentData().getList(KEY, Tag.TAG_STRING).stream().anyMatch(t -> t.getAsString().equals(entry));
    }

    public static int readCount(ServerPlayer p) { return p.getPersistentData().getList(KEY, Tag.TAG_STRING).size(); }

    /** The very first log this player ever opened (the finale refers back to it). */
    public static String firstRead(ServerPlayer p) { return p.getPersistentData().getString(FIRST); }

    private LoreLog() {}
}
