package com.deadorbit.story;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.lore.LoreLog;
import com.deadorbit.network.QuestPayload;
import com.deadorbit.system.HordeRules;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Shared (co-op) quest chain. Objectives are data-driven from story/quests.json. */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class Quests {

    public static StoryJson.Quest current(ServerLevel l) { return StoryJson.quest(StoryData.get(l).questIndex()); }

    /** Progress toward the current objective (event counters or live state). */
    public static int progress(ServerLevel l, StoryJson.Quest q) {
        StoryData sd = StoryData.get(l);
        StoryJson.Objective o = q.objective();
        List<ServerPlayer> ps = l.getServer().getPlayerList().getPlayers();
        return switch (o.type()) {
            case "kill" -> sd.progress();
            case "read" -> ps.stream().mapToInt(p -> (int) o.targets().stream().filter(t -> LoreLog.hasRead(p, t)).count()).max().orElse(0);
            case "obtain" -> {
                var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.targets().get(0)));
                yield ps.stream().mapToInt(p -> p.getInventory().countItem(item) + (p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(item) ? 1 : 0)).max().orElse(0);
            }
            case "hives" -> sd.counter("hives");
            case "fragments" -> sd.fragmentCount();
            case "saved" -> sd.survivorsWith("saved").size();
            case "storms" -> sd.counter("storms");
            case "hub" -> sd.hub() != null ? 1 : 0;
            case "flag" -> sd.flag(o.targets().get(0)) ? 1 : 0;
            case "day" -> (int) HordeRules.day(l);
            case "visit" -> visited(l, ps, o) ? 1 : 0;
            default -> 0;
        };
    }

    private static boolean visited(ServerLevel l, List<ServerPlayer> ps, StoryJson.Objective o) {
        var reg = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (String t : o.targets()) {
            var s = reg.get(ResourceLocation.parse(t));
            if (s == null) continue;
            for (ServerPlayer p : ps)
                if (p.serverLevel() == l && l.structureManager().getStructureWithPieceAt(p.blockPosition(), s).isValid()) return true;
        }
        return false;
    }

    public static void check(ServerLevel any) {
        ServerLevel l = any.getServer().overworld();
        StoryData sd = StoryData.get(l);
        StoryJson.Quest q = current(l);
        if (q == null) return;
        if (progress(l, q) >= q.objective().count()) complete(l, sd, q);
    }

    private static void complete(ServerLevel l, StoryData sd, StoryJson.Quest q) {
        List<ServerPlayer> ps = l.getServer().getPlayerList().getPlayers();
        for (ServerPlayer p : ps) {
            for (StoryJson.Reward r : q.rewards()) {
                ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(r.item())), r.count());
                if (!p.getInventory().add(s)) p.drop(s, false);
            }
            p.sendSystemMessage(Component.literal("OBJECTIVE COMPLETE: " + q.title()).withStyle(ChatFormatting.AQUA));
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.4f);
            if (q.endNode() != null) DialogueManager.open(p, q.endNode());
        }
        sd.setQuestIndex(sd.questIndex() + 1);
        sd.setProgress(0);
        StoryJson.Quest next = current(l);
        if (next != null) {
            for (ServerPlayer p : ps) {
                if (next.act() != q.act()) p.sendSystemMessage(Component.literal("ACT " + next.act()).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                if (next.startNode() != null && q.endNode() == null) DialogueManager.open(p, next.startNode());
                else if (next.startNode() != null) p.getPersistentData().putString("deadorbit_queued_node", next.startNode());
            }
        }
        sync(l);
        check(l); // chain if the next objective is already satisfied
    }

    public static void sync(ServerLevel any) {
        ServerLevel l = any.getServer().overworld();
        StoryJson.Quest q = current(l);
        QuestPayload pl = q == null ? new QuestPayload(5, "", "", 0, 0)
                : new QuestPayload(q.act(), q.title(), q.desc(), Math.min(progress(l, q), q.objective().count()), q.objective().count());
        com.deadorbit.network.Net.sendAll(l.getServer(), pl);
    }

    // ---------- events ----------
    @SubscribeEvent
    public static void kill(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel l)) return;
        LivingEntity dead = e.getEntity();
        if (dead instanceof com.deadorbit.entity.zombie.HiveNode) StoryData.get(l).addCounter("hives", 1);
        if (!(dead instanceof DOZombie z) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        StoryData sd = StoryData.get(l);
        StoryJson.Quest q = current(l);
        if (q == null || !q.objective().type().equals("kill")) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString();
        for (String t : q.objective().targets()) {
            if (t.equals("any") || t.equals(id) || (t.equals("evolved") && z.isEvolved())) { sd.setProgress(sd.progress() + 1); break; }
        }
        check(l);
        sync(l);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        var server = e.getServer();
        if (server.getTickCount() % 20 != 0) return;
        ServerLevel l = server.overworld();
        check(l);
        if (server.getTickCount() % 40 == 0) sync(l);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            String queued = p.getPersistentData().getString("deadorbit_queued_node");
            if (!queued.isEmpty() && !(p.containerMenu instanceof net.minecraft.world.inventory.AbstractContainerMenu m && m != p.inventoryMenu)
                    && server.getTickCount() % 100 == 0) {
                p.getPersistentData().remove("deadorbit_queued_node");
                DialogueManager.open(p, queued);
            }
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) sync(p.serverLevel());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { DialogueManager.forget(e.getEntity().getUUID()); }

    private Quests() {}
}
