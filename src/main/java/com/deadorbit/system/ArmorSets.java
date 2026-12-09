package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.item.DOArmorItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Set bonuses.
 * Scavenger: -10% infection from hits. Enforcer: -25%. Vanguard: -40% + knockback immunity.
 * Lattice-Woven: sneak to go camouflaged (zombies ignore you) for 15s, 45s cooldown;
 * wearing the full set slowly raises infection.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class ArmorSets {
    private static final String CAMO_UNTIL = "deadorbit_camo_until", CAMO_READY = "deadorbit_camo_ready";

    public static String fullSet(LivingEntity e) {
        String set = null;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(e.getItemBySlot(s).getItem() instanceof DOArmorItem a)) return null;
            if (set == null) set = a.setName;
            else if (!set.equals(a.setName)) return null;
        }
        return set;
    }

    public static float infectionFactor(Player p) {
        String set = fullSet(p);
        if (set == null) return 1f;
        return switch (set) {
            case "scavenger" -> 0.9f;
            case "enforcer" -> 0.75f;
            case "vanguard" -> 0.6f;
            case "prototype" -> 0.5f;
            case "orbital" -> 0.35f;
            default -> 1f;
        };
    }

    public static boolean camouflaged(Player p) {
        return p.getPersistentData().getLong(CAMO_UNTIL) > p.level().getGameTime() && "lattice".equals(fullSet(p));
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !"lattice".equals(fullSet(p))) return;
        long now = p.level().getGameTime();
        if (p.tickCount % 20 == 0) Infection.add(p, 0.08f);
        var data = p.getPersistentData();
        if (p.isShiftKeyDown() && now >= data.getLong(CAMO_READY)) {
            data.putLong(CAMO_UNTIL, now + 300);
            data.putLong(CAMO_READY, now + 900);
            p.displayClientMessage(Component.literal("LATTICE CAMOUFLAGE ACTIVE").withStyle(ChatFormatting.AQUA), true);
            for (DOZombie z : p.level().getEntitiesOfClass(DOZombie.class, p.getBoundingBox().inflate(32)))
                if (z.getTarget() == p) z.setTarget(null);
        } else if (data.getLong(CAMO_UNTIL) == now) {
            p.displayClientMessage(Component.literal("Camouflage faded").withStyle(ChatFormatting.DARK_AQUA), true);
        }
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent e) {
        if (e.getEntity() instanceof DOZombie && e.getNewAboutToBeSetTarget() instanceof Player p && camouflaged(p)
                && p.getLastHurtMob() != e.getEntity()) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void knockback(LivingKnockBackEvent e) {
        if (e.getEntity() instanceof Player p && "vanguard".equals(fullSet(p))) e.setCanceled(true);
    }

    private ArmorSets() {}
}
