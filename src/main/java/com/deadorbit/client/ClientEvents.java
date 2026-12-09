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

    private static boolean jumpWasDown, jetUsed, thrusting;

    @SubscribeEvent
    public static void suit(ClientTickEvent.Post e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isSpectator()) return;
        boolean proto = com.deadorbit.system.TechSuits.prototype(p), orb = com.deadorbit.system.TechSuits.orbital(p);
        boolean jump = Minecraft.getInstance().options.keyJump.isDown();
        if (p.onGround()) jetUsed = false;
        // Double jump (Prototype, and Orbital before hover kicks in)
        if ((proto || orb) && jump && !jumpWasDown && !p.onGround() && !jetUsed && !p.getAbilities().flying && !p.isInWater()) {
            jetUsed = true;
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x * 1.15, 0.62, v.z * 1.15);
            p.fallDistance = 0;
            PacketDistributor.sendToServer(new com.deadorbit.network.AbilityPayload(com.deadorbit.network.AbilityPayload.JUMP_JET));
        }
        // Hover flight (Orbital): hold jump after the jet burst
        boolean wantThrust = orb && jump && jetUsed && jumpWasDown && !p.onGround() && ClientStats.energy > 1 && !p.getAbilities().flying;
        if (wantThrust) {
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x * 1.03, Math.min(v.y + 0.11, 0.38), v.z * 1.03);
            p.fallDistance = 0;
        }
        if (wantThrust != thrusting) {
            thrusting = wantThrust;
            PacketDistributor.sendToServer(new com.deadorbit.network.AbilityPayload(wantThrust ? com.deadorbit.network.AbilityPayload.THRUST_ON : com.deadorbit.network.AbilityPayload.THRUST_OFF));
        }
        jumpWasDown = jump;
        while (ClientSetup.WRIST_LASER.consumeClick())
            if (orb) PacketDistributor.sendToServer(new com.deadorbit.network.AbilityPayload(com.deadorbit.network.AbilityPayload.LASER));
        while (ClientSetup.SHOULDER_ROCKET.consumeClick())
            if (orb) PacketDistributor.sendToServer(new com.deadorbit.network.AbilityPayload(com.deadorbit.network.AbilityPayload.ROCKET));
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
