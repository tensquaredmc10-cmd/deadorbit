package com.deadorbit.network;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class ModNetwork {
    public static final String DODGE_UNTIL = "deadorbit_dodge_until";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(StatsPayload.TYPE, StatsPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            ClientStats.infection = p.infection();
            ClientStats.stamina = p.stamina();
            ClientStats.maxStamina = p.maxStamina();
        }));
        r.playToServer(CraftPayload.TYPE, CraftPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.deadorbit.crafting.StationCrafting.craft(sp, p.recipe(), p.pos());
        }));
        r.playToServer(DodgePayload.TYPE, DodgePayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) return;
            float cost = DeadOrbitConfig.DODGE_STAMINA_COST.get().floatValue();
            float st = sp.getData(ModAttachments.STAMINA);
            if (st < cost) return;
            sp.setData(ModAttachments.STAMINA, st - cost);
            sp.getPersistentData().putLong(DODGE_UNTIL, sp.level().getGameTime() + 8);
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6f, 1.4f);
            sync(sp);
        }));
    }

    public static void sync(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new StatsPayload(p.getData(ModAttachments.INFECTION), p.getData(ModAttachments.STAMINA),
                DeadOrbitConfig.MAX_STAMINA.get().floatValue()));
    }

    private ModNetwork() {}
}
