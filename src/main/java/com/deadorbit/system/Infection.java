package com.deadorbit.system;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.entity.zombie.Keeper;
import com.deadorbit.registry.ModAttachments;
import com.deadorbit.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class Infection {
    public static float get(ServerPlayer p) { return p.getData(ModAttachments.INFECTION); }

    public static void set(ServerPlayer p, float v) { p.setData(ModAttachments.INFECTION, Math.max(0f, Math.min(100f, v))); }

    public static void add(ServerPlayer p, float v) {
        if (p.isCreative() || p.isSpectator() || com.deadorbit.story.Finale.ending.equals("assimilate")) return;
        set(p, get(p) + v);
    }

    /** Called once per second from the player tick. */
    public static void secondTick(ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return;
        float inf = get(p);
        double decay = DeadOrbitConfig.INFECTION_DECAY_PER_MINUTE.get() / 60.0;
        if (decay > 0 && inf > 0) set(p, inf - (float) decay);
        if (inf >= 50) p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, true, false));
        if (inf >= 75 && p.getRandom().nextFloat() < 0.08f) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, true, false));
        if (inf >= 90) p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
        if (inf >= 100) turn(p);
    }

    private static void turn(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        set(p, 0);
        if (DeadOrbitConfig.TURN_INTO_KEEPER.get()) {
            Keeper k = ModEntities.KEEPER.get().create(level);
            if (k != null) {
                List<ItemStack> items = new ArrayList<>();
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                    ItemStack s = p.getInventory().getItem(i);
                    if (!s.isEmpty()) items.add(s.copy());
                }
                p.getInventory().clearContent();
                k.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                k.finalizeSpawn(level, level.getCurrentDifficultyAt(p.blockPosition()), MobSpawnType.CONVERSION, null);
                k.setCustomName(Component.literal(p.getGameProfile().getName() + " (Turned)"));
                k.carry(items);
                level.addFreshEntity(k);
            }
        }
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal(p.getGameProfile().getName() + " has turned.").withStyle(ChatFormatting.DARK_AQUA), false);
        p.kill();
    }

    private Infection() {}
}
