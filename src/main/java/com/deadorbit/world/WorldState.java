package com.deadorbit.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Per-world DEAD ORBIT state (overworld). The story system extends this in Stage 5. */
public class WorldState extends SavedData {
    public static final Factory<WorldState> FACTORY = new Factory<>(WorldState::new, WorldState::load, null);

    public boolean podPlaced;
    public BlockPos podOrigin = BlockPos.ZERO;
    public final CompoundTag story = new CompoundTag();

    public static WorldState get(ServerLevel any) {
        return any.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "deadorbit_world");
    }

    private static WorldState load(CompoundTag tag, HolderLookup.Provider reg) {
        WorldState s = new WorldState();
        s.podPlaced = tag.getBoolean("podPlaced");
        NbtUtils.readBlockPos(tag, "podOrigin").ifPresent(p -> s.podOrigin = p);
        s.story.merge(tag.getCompound("story"));
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider reg) {
        tag.putBoolean("podPlaced", podPlaced);
        tag.put("podOrigin", NbtUtils.writeBlockPos(podOrigin));
        tag.put("story", story.copy());
        return tag;
    }
}
