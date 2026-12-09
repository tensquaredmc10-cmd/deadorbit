package com.deadorbit.client;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.network.ClientStats;
import com.deadorbit.network.DodgePayload;
import com.deadorbit.system.HordeRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = DeadOrbit.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static int dodgeCooldown;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        if (dodgeCooldown > 0) dodgeCooldown--;
        if (ClientStats.stamina <= 1f && p.isSprinting() && !p.isCreative()) p.setSprinting(false);
        while (ClientSetup.DODGE.consumeClick()) {
            float cost = DeadOrbitConfig.DODGE_STAMINA_COST.get().floatValue();
            if (dodgeCooldown > 0 || !p.onGround() || ClientStats.stamina < cost) continue;
            float strafe = p.input.leftImpulse, forward = p.input.forwardImpulse;
            if (strafe == 0 && forward == 0) forward = -1; // default: roll backwards
            float yaw = p.getYRot() * Mth.DEG_TO_RAD;
            Vec3 dir = new Vec3(strafe * Mth.cos(yaw) - forward * Mth.sin(yaw), 0, forward * Mth.cos(yaw) + strafe * Mth.sin(yaw)).normalize();
            p.setDeltaMovement(dir.x * 1.1, 0.28, dir.z * 1.1);
            ClientStats.stamina -= cost;
            dodgeCooldown = 16;
            PacketDistributor.sendToServer(DodgePayload.INSTANCE);
        }
    }

    private static boolean jumpWasDown, jetUsed, sneakWasDown;
    public static int heavyIndex;

    private static void send(int action) { PacketDistributor.sendToServer(new com.deadorbit.network.AbilityPayload(action)); }

    @SubscribeEvent
    public static void suit(ClientTickEvent.Post e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isSpectator()) return;
        boolean proto = com.deadorbit.system.TechSuits.prototype(p), orb = com.deadorbit.system.TechSuits.orbital(p);
        boolean jump = Minecraft.getInstance().options.keyJump.isDown();
        boolean sneak = Minecraft.getInstance().options.keyShift.isDown();
        if (p.onGround()) jetUsed = false;
        // Prototype double jump
        if (proto && jump && !jumpWasDown && !p.onGround() && !jetUsed && !p.isInWater()) {
            jetUsed = true;
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x * 1.15, 0.62, v.z * 1.15);
            p.fallDistance = 0;
            send(com.deadorbit.network.AbilityPayload.JUMP_JET);
        }
        // Orbital ground slam: sneak while airborne (and at least a few blocks up)
        if (orb && sneak && !sneakWasDown && !p.onGround() && !p.isInWater() && ClientStats.energy >= com.deadorbit.system.TechSuits.COST_SLAM
                && p.level().getBlockState(p.blockPosition().below(3)).isAir()) {
            p.getAbilities().flying = false;
            p.setDeltaMovement(0, -2.4, 0);
            send(com.deadorbit.network.AbilityPayload.SLAM);
        }
        jumpWasDown = jump;
        sneakWasDown = sneak;
        if (!orb) { ClientSetup.WRIST_LASER.consumeClick(); ClientSetup.SHOULDER_ROCKET.consumeClick(); ClientSetup.CYCLE_POWER.consumeClick(); return; }
        while (ClientSetup.WRIST_LASER.consumeClick()) send(com.deadorbit.network.AbilityPayload.REPULSOR);
        while (ClientSetup.CYCLE_POWER.consumeClick()) {
            heavyIndex = (heavyIndex + 1) % com.deadorbit.network.AbilityPayload.HEAVY.length;
            p.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.4f, 1.8f);
        }
        while (ClientSetup.SHOULDER_ROCKET.consumeClick()) send(com.deadorbit.network.AbilityPayload.HEAVY[heavyIndex]);
    }

    @SubscribeEvent
    public static void title(net.neoforged.neoforge.client.event.ScreenEvent.Opening e) {
        if (e.getNewScreen() instanceof net.minecraft.client.gui.screens.TitleScreen && DeadOrbitConfig.CUSTOM_TITLE_SCREEN.get())
            e.setNewScreen(new DOTitleScreen());
    }

    private static final net.minecraft.sounds.Music TITLE_MUSIC = new net.minecraft.sounds.Music(com.deadorbit.registry.ModSounds.MUSIC_DEAD_ORBIT_TITLE, 20, 600, true);
    private static final net.minecraft.sounds.Music BOSS_MUSIC = new net.minecraft.sounds.Music(com.deadorbit.registry.ModSounds.MUSIC_KEEPER_OF_ALL, 0, 0, true);
    private static final net.minecraft.sounds.Music STORM_MUSIC = new net.minecraft.sounds.Music(com.deadorbit.registry.ModSounds.MUSIC_SIGNAL_STORM, 0, 40, true);

    /** Title screen theme, final boss theme, and Signal Storm night theme. */
    @SubscribeEvent
    public static void music(net.neoforged.neoforge.client.event.SelectMusicEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DOTitleScreen || (mc.level == null && mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen)) { e.setMusic(TITLE_MUSIC); return; }
        if (mc.level == null || mc.player == null) return;
        boolean boss = !mc.level.getEntitiesOfClass(com.deadorbit.boss.KeeperOfAll.class, mc.player.getBoundingBox().inflate(96), b -> !b.subdued()).isEmpty();
        if (boss) { e.setMusic(BOSS_MUSIC); return; }
        if (mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD && HordeRules.isSignalStorm(mc.level)) e.setMusic(STORM_MUSIC);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor e) {
        var level = Minecraft.getInstance().level;
        if (level == null || !HordeRules.isSignalStorm(level)) return;
        e.setRed(Math.min(1f, e.getRed() * 0.4f + 0.45f));
        e.setGreen(e.getGreen() * 0.25f);
        e.setBlue(e.getBlue() * 0.25f);
    }

    private ClientEvents() {}
}
