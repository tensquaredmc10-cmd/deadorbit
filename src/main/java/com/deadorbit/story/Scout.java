package com.deadorbit.story;

import com.deadorbit.DeadOrbit;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;

/** The scout survivor points you at the nearest structure of each kind. */
public final class Scout {
    public static void report(ServerPlayer p) {
        var reg = p.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (String[] s : new String[][]{{"arcology_ruin", "Arcology ruin"}, {"research_lab", "Research lab"}, {"lattice_nest", "Lattice nest"}, {"orbital_relay", "Orbital relay"}}) {
            var holder = reg.getHolder(ResourceKey.create(Registries.STRUCTURE, DeadOrbit.id(s[0])));
            if (holder.isEmpty()) continue;
            var found = p.serverLevel().getChunkSource().getGenerator().findNearestMapStructure(p.serverLevel(), HolderSet.direct(holder.get()), p.blockPosition(), 64, false);
            if (found == null) continue;
            BlockPos pos = found.getFirst();
            int dist = (int) Math.sqrt(pos.distSqr(p.blockPosition()));
            p.sendSystemMessage(Component.literal("[Scout] " + s[1] + ": " + pos.getX() + ", " + pos.getZ() + " (" + dist + "m)").withStyle(ChatFormatting.YELLOW));
        }
    }
    private Scout() {}
}
