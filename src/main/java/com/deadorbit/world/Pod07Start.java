package com.deadorbit.world;

import com.deadorbit.DeadOrbit;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Builds the Pod 07 chamber at world spawn and wakes every new survivor inside it. */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class Pod07Start {
    /** Must match tools/gen_structures.py (pod07 layout). */
    public static final BlockPos POD_OFFSET = new BlockPos(10, 1, 9);
    private static final String WOKE = "deadorbit_woke";

    public static BlockPos ensurePlaced(ServerLevel level) {
        WorldState st = WorldState.get(level);
        if (st.podPlaced) return st.podOrigin;
        BlockPos spawn = level.getSharedSpawnPos();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
        BlockPos origin = new BlockPos(spawn.getX() - POD_OFFSET.getX(), y - 1, spawn.getZ() - POD_OFFSET.getZ());
        level.getStructureManager().get(DeadOrbit.id("pod07")).ifPresentOrElse(t -> {
            t.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, 2);
            BlockPos pod = origin.offset(POD_OFFSET);
            level.setDefaultSpawnPos(pod, 0f);
        }, () -> DeadOrbit.LOG.error("DEAD ORBIT: pod07 template missing"));
        st.podPlaced = true;
        st.podOrigin = origin;
        st.setDirty();
        return origin;
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getPersistentData().getBoolean(WOKE)) return;
        ServerLevel ow = p.server.overworld();
        BlockPos origin = ensurePlaced(ow);
        BlockPos pod = origin.offset(POD_OFFSET);
        p.getPersistentData().putBoolean(WOKE, true);
        p.teleportTo(ow, pod.getX() + 0.5, pod.getY(), pod.getZ() + 0.5, 180f, 0f);
        p.setRespawnPosition(ow.dimension(), pod, 180f, true, false);
        p.getInventory().add(new net.minecraft.world.item.ItemStack(com.deadorbit.registry.ModItems.COMM_LINK.get()));
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 2, false, false));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("POD 07").withStyle(ChatFormatting.AQUA)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("cryo cycle complete - year 2491").withStyle(ChatFormatting.GRAY)));
    }

    private Pod07Start() {}
}
