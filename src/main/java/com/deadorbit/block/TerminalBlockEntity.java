package com.deadorbit.block;

import com.deadorbit.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TerminalBlockEntity extends BlockEntity {
    private String entry = "corrupted";

    public TerminalBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.TERMINAL.get(), pos, state); }

    public String entry() { return entry; }
    public void setEntry(String e) { entry = e; setChanged(); }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        tag.putString("entry", entry);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        if (tag.contains("entry")) entry = tag.getString("entry");
    }
}
