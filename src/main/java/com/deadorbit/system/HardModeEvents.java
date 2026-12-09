package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.entity.DOZombie;
import com.deadorbit.network.ModNetwork;
import com.deadorbit.registry.ModAttachments;
import com.deadorbit.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class HardModeEvents {

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent e) {
        if (DeadOrbitConfig.DISABLE_NATURAL_REGEN.get())
            e.getServer().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, e.getServer());
    }

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        boolean active = !p.isCreative() && !p.isSpectator();

        // Stamina
        float max = DeadOrbitConfig.MAX_STAMINA.get().floatValue();
        float st = p.getData(ModAttachments.STAMINA);
        if (active && p.isSprinting()) st -= 0.45f;
        else st += p.onGround() ? 0.7f : 0.3f;
        st = Math.max(0, Math.min(max, st));
        p.setData(ModAttachments.STAMINA, st);
        if (active && st <= 0) {
            p.setSprinting(false);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, true, false));
        }

        if (p.tickCount % 20 == 0) {
            if (active) Infection.secondTick(p);
            if (active && p.isSprinting()) NoiseSystem.emit(p.level(), p.blockPosition(), DeadOrbitConfig.NOISE_SPRINT_RADIUS.get());
        }
        if (p.tickCount % 5 == 0) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void incoming(LivingIncomingDamageEvent e) {
        LivingEntity target = e.getEntity();
        // Dodge roll i-frames
        if (target instanceof ServerPlayer p && e.getSource().getEntity() != null
                && p.getPersistentData().getLong(ModNetwork.DODGE_UNTIL) > p.level().getGameTime()) {
            e.setCanceled(true);
            return;
        }
        // Headshots and limb hits
        Entity direct = e.getSource().getDirectEntity();
        if (direct instanceof Projectile) {
            double rel = (direct.getY() - target.getY()) / Math.max(0.1, target.getBbHeight());
            if (rel >= 0.78) {
                e.setAmount(e.getAmount() * DeadOrbitConfig.HEADSHOT_MULTIPLIER.get().floatValue());
                if (e.getSource().getEntity() instanceof ServerPlayer shooter)
                    shooter.displayClientMessage(Component.literal("HEADSHOT").withStyle(ChatFormatting.RED), true);
            } else if (rel <= 0.35 && DeadOrbitConfig.LIMB_DAMAGE.get()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            }
        }
    }

    @SubscribeEvent
    public static void damaged(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getNewDamage() <= 0) return;
        if (e.getSource().getEntity() instanceof DOZombie z) {
            float amt = DeadOrbitConfig.INFECTION_PER_HIT.get().floatValue() * (z.isEvolved() ? 1.5f : 1f) * ArmorSets.infectionFactor(p);
            Infection.add(p, amt);
        }
        // Armour wears faster
        double mult = DeadOrbitConfig.ARMOR_WEAR_MULTIPLIER.get();
        int extra = (int) Math.round((mult - 1.0) * Math.max(1f, e.getNewDamage() / 4f));
        if (extra > 0) for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            ItemStack s = p.getItemBySlot(slot);
            if (!s.isEmpty() && s.isDamageableItem()) s.hurtAndBreak(extra, p, slot);
        }
    }

    @SubscribeEvent
    public static void blockBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof Level level)
            NoiseSystem.emit(level, e.getPos(), DeadOrbitConfig.NOISE_BLOCK_BREAK_RADIUS.get());
    }

    @SubscribeEvent
    public static void ate(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        FoodProperties food = e.getItem().getFoodProperties(p);
        if (food == null) return;
        double mult = DeadOrbitConfig.FOOD_MULTIPLIER.get();
        int lost = (int) Math.round(food.nutrition() * (1.0 - mult));
        if (lost > 0) p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - lost));
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.isEndConquered()) return;
        Infection.set(p, 0);
        p.setData(ModAttachments.STAMINA, DeadOrbitConfig.MAX_STAMINA.get().floatValue());
        if (DeadOrbitConfig.FORCE_HARDCORE.get() && !p.serverLevel().getLevelData().isHardcore()) {
            p.setGameMode(GameType.SPECTATOR);
            p.sendSystemMessage(Component.literal("You did not survive. In DEAD ORBIT, death is permanent.").withStyle(ChatFormatting.RED));
        }
    }

    private static boolean wasStorm;

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        boolean storm = HordeRules.isSignalStorm(level);
        if (storm && !wasStorm) {
            for (ServerPlayer p : level.players()) {
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("SIGNAL STORM").withStyle(ChatFormatting.RED)));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Day " + HordeRules.day(level) + " - they are coming").withStyle(ChatFormatting.DARK_RED)));
                level.playSound(null, p.blockPosition(), ModSounds.EVENT_SIGNAL_STORM_START.get(), SoundSource.HOSTILE, 1f, 1f);
            }
        }
        if (!storm && wasStorm) com.deadorbit.story.StoryData.get(level).addCounter("storms", 1);
        wasStorm = storm;
        HordeSpawner.tick(level);
    }

    private HardModeEvents() {}
}
