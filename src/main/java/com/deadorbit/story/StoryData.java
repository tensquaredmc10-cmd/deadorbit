package com.deadorbit.story;

import com.deadorbit.world.WorldState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

/** World-wide (co-op shared) story state. Everything the endings look at lives here. */
public final class StoryData {
    private final WorldState ws;
    private final CompoundTag t;

    private StoryData(WorldState ws) { this.ws = ws; this.t = ws.story; }
    public static StoryData get(ServerLevel level) { return new StoryData(WorldState.get(level)); }
    private void dirty() { ws.setDirty(); }

    public int questIndex() { return t.getInt("quest"); }
    public void setQuestIndex(int i) { t.putInt("quest", i); dirty(); }
    public int progress() { return t.getInt("qprog"); }
    public void setProgress(int v) { t.putInt("qprog", v); dirty(); }

    public int trust() { return t.getInt("trust"); }
    public void addTrust(int d) { t.putInt("trust", Math.max(-10, Math.min(10, trust() + d))); dirty(); }

    public boolean flag(String f) { return t.getCompound("flags").getBoolean(f); }
    public void setFlag(String f) { CompoundTag fl = t.getCompound("flags"); fl.putBoolean(f, true); t.put("flags", fl); dirty(); }

    public int counter(String k) { return t.getCompound("counters").getInt(k); }
    public void addCounter(String k, int d) { CompoundTag c = t.getCompound("counters"); c.putInt(k, c.getInt(k) + d); t.put("counters", c); dirty(); }

    public int fragmentMask() { return t.getInt("fragments"); }
    public boolean hasFragment(int n) { return (fragmentMask() & (1 << (n - 1))) != 0; }
    public void addFragment(int n) { t.putInt("fragments", fragmentMask() | (1 << (n - 1))); dirty(); }
    public int fragmentCount() { return Integer.bitCount(fragmentMask()); }

    /** survivor status: "", "met", "escort", "saved", "abandoned", "dead". */
    public String survivor(String name) { return t.getCompound("survivors").getString(name); }
    public void setSurvivor(String name, String status) { CompoundTag s = t.getCompound("survivors"); s.putString(name, status); t.put("survivors", s); dirty(); }
    public List<String> survivorsWith(String status) {
        List<String> out = new ArrayList<>();
        CompoundTag s = t.getCompound("survivors");
        for (String k : s.getAllKeys()) if (s.getString(k).equals(status)) out.add(k);
        return out;
    }

    public BlockPos hub() { return NbtUtils.readBlockPos(t, "hub").orElse(null); }
    public void setHub(BlockPos p) { t.put("hub", NbtUtils.writeBlockPos(p)); dirty(); }

    /** Ordered list of choice ids taken (for epilogue). */
    public void recordChoice(String id) {
        ListTag l = t.getList("choices", Tag.TAG_STRING);
        l.add(StringTag.valueOf(id));
        t.put("choices", l);
        dirty();
    }
    public boolean choseAny(String id) { return t.getList("choices", Tag.TAG_STRING).stream().anyMatch(x -> x.getAsString().equals(id)); }
}
