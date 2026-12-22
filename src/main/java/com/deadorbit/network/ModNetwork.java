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
            ClientStats.energy = p.energy();
            ClientStats.shield = p.shield();
        }));
        r.playToClient(OpenLorePayload.TYPE, OpenLorePayload.CODEC, (p, ctx) -> ctx.enqueueWork(
                () -> com.deadorbit.client.ClientAccess.openLore(p.entry(), p.isNew())));
        r.playToClient(DialoguePayload.TYPE, DialoguePayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> com.deadorbit.client.ClientAccess.openDialogue(p)));
        r.playToClient(EndingPayload.TYPE, EndingPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> com.deadorbit.client.ClientAccess.openEnding(p)));
        r.playToClient(QuestPayload.TYPE, QuestPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientStats.quest = p));
        r.playToServer(DialogueChoicePayload.TYPE, DialogueChoicePayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.deadorbit.story.DialogueManager.choose(sp, p.node(), p.index());
        }));
        r.playToServer(CraftPayload.TYPE, CraftPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.deadorbit.crafting.StationCrafting.craft(sp, p.recipe(), p.pos());
        }));
        r.playToServer(AbilityPayload.TYPE, AbilityPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.deadorbit.system.TechSuits.handle(sp, p.action());
        }));
        r.playToServer(MetaActPayload.TYPE, MetaActPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.deadorbit.system.MetaActions.handle(sp, p.action());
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
        com.deadorbit.network.Net.send(p, new StatsPayload(p.getData(ModAttachments.INFECTION), p.getData(ModAttachments.STAMINA),
                DeadOrbitConfig.MAX_STAMINA.get().floatValue(), p.getData(ModAttachments.ENERGY), p.getData(ModAttachments.SHIELD)));
    }

    private ModNetwork() {}
}
