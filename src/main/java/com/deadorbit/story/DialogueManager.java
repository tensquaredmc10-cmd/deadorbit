package com.deadorbit.story;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.Survivor;
import com.deadorbit.network.DialoguePayload;
import com.deadorbit.registry.ModBlocks;
import com.deadorbit.system.Infection;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

/** Opens dialogue nodes, validates choices, applies effects. */
public final class DialogueManager {
    private record Pending(String node, List<Integer> shown, int entityId, BlockPos pos) {}
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    public static void open(ServerPlayer p, String nodeId) { open(p, nodeId, -1, null); }

    public static void open(ServerPlayer p, String nodeId, int entityId, BlockPos pos) {
        StoryJson.Node n = StoryJson.nodes().get(nodeId);
        if (n == null) { DeadOrbit.LOG.warn("DEAD ORBIT: missing dialogue node {}", nodeId); return; }
        for (String eff : n.effects()) apply(p, n, eff, entityId, pos);
        List<String> texts = new ArrayList<>();
        List<Integer> shown = new ArrayList<>();
        for (int i = 0; i < n.choices().size(); i++) {
            StoryJson.Choice c = n.choices().get(i);
            if (c.require() == null || requirementMet(p, c.require())) { texts.add(c.text()); shown.add(i); }
        }
        if (texts.isEmpty()) { texts.add("[Continue]"); shown.add(-1); }
        PENDING.put(p.getUUID(), new Pending(nodeId, shown, entityId, pos));
        String text = n.text().replace("{player}", p.getGameProfile().getName());
        com.deadorbit.network.Net.send(p, new DialoguePayload(nodeId, n.speaker(), text, texts));
        if (n.speaker().equals("WARDEN")) p.level().playSound(null, p.blockPosition(), com.deadorbit.registry.ModSounds.UI_WARDEN_VOICE.get(), SoundSource.VOICE, 0.6f, 1f);
    }

    public static void choose(ServerPlayer p, String nodeId, int index) {
        Pending pend = PENDING.get(p.getUUID());
        if (pend == null || !pend.node().equals(nodeId) || index < 0 || index >= pend.shown().size()) return;
        PENDING.remove(p.getUUID());
        int real = pend.shown().get(index);
        if (real < 0) return;
        StoryJson.Node n = StoryJson.nodes().get(nodeId);
        StoryJson.Choice c = n.choices().get(real);
        StoryData sd = StoryData.get(p.serverLevel());
        // In co-op, WARDEN's story choices only count once per world
        boolean worldChoice = nodeId.startsWith("w_");
        boolean counted = !worldChoice || !sd.flag("answered:" + nodeId);
        if (worldChoice && counted) sd.setFlag("answered:" + nodeId);
        if (counted) sd.recordChoice(nodeId + "#" + real);
        for (String eff : c.effects()) {
            boolean storyEffect = eff.startsWith("trust:") || eff.startsWith("flag:") || eff.startsWith("give:");
            if (storyEffect && !counted) continue;
            apply(p, n, eff, pend.entityId(), pend.pos());
        }
        if (c.next() != null) open(p, c.next(), pend.entityId(), pend.pos());
        Quests.check(p.serverLevel());
    }

    public static boolean requirementMet(ServerPlayer p, String req) {
        StoryData sd = StoryData.get(p.serverLevel());
        String[] r = req.split(":");
        return switch (r[0]) {
            case "hub" -> sd.hub() != null;
            case "nohub" -> sd.hub() == null;
            case "fragments" -> sd.fragmentCount() >= Integer.parseInt(r[1]);
            case "flag" -> sd.flag(r[1]);
            case "noflag" -> !sd.flag(r[1]);
            case "trust" -> sd.trust() >= Integer.parseInt(r[1]);
            case "true_ending" -> Finale.trueEndingAvailable(sd);
            case "not_true_ending" -> !Finale.trueEndingAvailable(sd);
            case "item" -> count(p, r[1] + ":" + r[2]) >= Integer.parseInt(r[3]);
            default -> true;
        };
    }

    private static int count(ServerPlayer p, String id) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return p.getInventory().countItem(it);
    }

    private static void apply(ServerPlayer p, StoryJson.Node n, String eff, int entityId, BlockPos pos) {
        StoryData sd = StoryData.get(p.serverLevel());
        String[] e = eff.split(":");
        switch (e[0]) {
            case "trust" -> sd.addTrust(Integer.parseInt(e[1].replace("+", "")));
            case "flag" -> sd.setFlag(e[1]);
            case "give" -> {
                Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(e[1], e[2]));
                ItemStack s = new ItemStack(it, Integer.parseInt(e[3]));
                if (!p.getInventory().add(s)) p.drop(s, false);
            }
            case "take" -> {
                Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(e[1], e[2]));
                int need = Integer.parseInt(e[3]);
                var inv = p.getInventory();
                for (int i = 0; i < inv.getContainerSize() && need > 0; i++) {
                    ItemStack s = inv.getItem(i);
                    if (s.is(it)) { int t = Math.min(need, s.getCount()); s.shrink(t); need -= t; }
                }
            }
            case "escort", "abandon", "settle", "wait" -> {
                if (p.level().getEntity(entityId) instanceof Survivor sv) sv.storyAction(p, e[0]);
            }
            case "open_door" -> openDoor(p, pos);
            case "ending" -> Finale.execute(p, e[1]);
            case "service" -> service(p, e[1], entityId);
            default -> DeadOrbit.LOG.warn("DEAD ORBIT: unknown dialogue effect {}", eff);
        }
    }

    public static void openDoor(ServerPlayer p, BlockPos pos) {
        if (pos == null) return;
        ServerLevel l = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2)))
            if (l.getBlockState(q).is(ModBlocks.SEALED_BLAST_DOOR.get())) l.destroyBlock(q.immutable(), false);
        l.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 2f, 0.5f);
        l.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2f, 0.6f);
        StoryData.get(l).setFlag("door_opened");
    }

    private static void service(ServerPlayer p, String kind, int entityId) {
        long day = p.level().getDayTime() / 24000L;
        var data = p.getPersistentData();
        String key = "deadorbit_service_" + kind + "_" + entityId;
        switch (kind) {
            case "heal" -> {
                if (data.getLong(key) == day + 1) { p.displayClientMessage(Component.literal("Come back tomorrow.").withStyle(ChatFormatting.GRAY), true); return; }
                data.putLong(key, day + 1);
                p.setHealth(p.getMaxHealth());
                Infection.set(p, Infection.get(p) - 5);
                p.displayClientMessage(Component.literal("Patched up. Infection -5%").withStyle(ChatFormatting.GREEN), true);
            }
            case "repair" -> {
                ItemStack held = p.getMainHandItem();
                if (!held.isDamageableItem() || held.getDamageValue() == 0) { p.displayClientMessage(Component.literal("Hold something damaged.").withStyle(ChatFormatting.GRAY), true); return; }
                if (count(p, "deadorbit:scrap_metal") < 2) { p.displayClientMessage(Component.literal("Need 2 Scrap Metal.").withStyle(ChatFormatting.RED), true); return; }
                apply(p, null, "take:deadorbit:scrap_metal:2", entityId, null);
                held.setDamageValue(Math.max(0, held.getDamageValue() - held.getMaxDamage() / 2));
                p.displayClientMessage(Component.literal("Repaired.").withStyle(ChatFormatting.GREEN), true);
            }
            case "ammo" -> {
                if (data.getLong(key) == day + 1) { p.displayClientMessage(Component.literal("Rations already handed out today.").withStyle(ChatFormatting.GRAY), true); return; }
                data.putLong(key, day + 1);
                apply(p, null, "give:deadorbit:rail_slug:6", entityId, null);
                apply(p, null, "give:deadorbit:filtered_water:1", entityId, null);
            }
            case "scout" -> Scout.report(p);
            default -> {}
        }
    }

    public static void forget(UUID id) { PENDING.remove(id); }
    private DialogueManager() {}
}
