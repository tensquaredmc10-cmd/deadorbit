package com.deadorbit.entity;

import com.deadorbit.story.DialogueManager;
import com.deadorbit.story.Quests;
import com.deadorbit.story.StoryData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.UUID;

/** A named living survivor. Talk to them, escort them to your Settlement Beacon, or leave them. */
public class Survivor extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Nullable private UUID escortBy;
    private boolean settled, checked;

    public Survivor(EntityType<? extends Survivor> type, Level level) { super(type, level); setPersistenceRequired(); }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(NAME, "okafor"); }
    public String survivorName() { return entityData.get(NAME); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, DOZombie.class, 7f, 1.0, 1.35));
        goalSelector.addGoal(2, new FollowEscortGoal());
        goalSelector.addGoal(3, new StayHomeGoal());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel sl)) return;
        if (awakened()) return;
        StoryData sd = StoryData.get(sl);
        String st = sd.survivor(survivorName());
        if (com.deadorbit.story.Finale.ending.equals("assimilate") && settled) { com.deadorbit.story.Finale.convert(sl, this); return; }
        if (!checked) {
            checked = true;
            // Structures repeat: only one copy of each named survivor may exist
            if ((st.equals("saved") && !settled) || st.equals("dead") || (st.equals("escort") && escortBy == null)) { discard(); return; }
            if (st.isEmpty()) sd.setSurvivor(survivorName(), "waiting");
        }
        if (escortBy != null && tickCount % 20 == 0) {
            BlockPos hub = sd.hub();
            if (hub != null && blockPosition().closerThan(hub, 12)) settle(sl, sd);
        }
    }

    private void settle(ServerLevel sl, StoryData sd) {
        escortBy = null;
        settled = true;
        sd.setSurvivor(survivorName(), "saved");
        sl.getServer().getPlayerList().broadcastSystemMessage(Component.literal(displayName() + " reached the settlement.").withStyle(ChatFormatting.GREEN), false);
        Quests.check(sl);
    }

    public void setAwakened() { entityData.set(NAME, "awakened"); settled = false; }
    public boolean awakened() { return "awakened".equals(survivorName()); }

    /** Hidden survivors are invisible to the Lattice until you find them. */
    public boolean exposed() { return (escortBy != null || settled) && !awakened(); }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!exposed() && src.getEntity() instanceof DOZombie) return false;
        return super.hurt(src, amount);
    }

    public String displayName() { return Component.translatable("survivor.deadorbit." + survivorName()).getString(); }

    /** Called from dialogue effects. */
    public void storyAction(ServerPlayer p, String action) {
        StoryData sd = StoryData.get(p.serverLevel());
        switch (action) {
            case "escort" -> { escortBy = p.getUUID(); sd.setSurvivor(survivorName(), "escort"); }
            case "abandon" -> { escortBy = null; sd.setSurvivor(survivorName(), "abandoned"); }
            case "wait" -> escortBy = null;
            case "settle" -> settle(p.serverLevel(), sd);
            default -> {}
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer sp && awakened()) { DialogueManager.open(sp, "s_awakened", getId(), null); return InteractionResult.SUCCESS; }
        if (player instanceof ServerPlayer sp) {
            String st = StoryData.get(sp.serverLevel()).survivor(survivorName());
            String node = switch (st) {
                case "saved" -> "s_" + survivorName() + "_home";
                case "escort" -> "s_" + survivorName() + "_escort";
                case "abandoned" -> "s_" + survivorName() + "_abandoned";
                default -> "s_" + survivorName() + "_meet";
            };
            DialogueManager.open(sp, node, getId(), null);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel sl && !awakened()) {
            StoryData.get(sl).setSurvivor(survivorName(), "dead");
            sl.getServer().getPlayerList().broadcastSystemMessage(Component.literal(displayName() + " is dead.").withStyle(ChatFormatting.DARK_RED), false);
        }
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("SurvivorName", survivorName());
        tag.putBoolean("Settled", settled);
        if (escortBy != null) tag.putUUID("EscortBy", escortBy);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SurvivorName")) entityData.set(NAME, tag.getString("SurvivorName"));
        settled = tag.getBoolean("Settled");
        escortBy = tag.hasUUID("EscortBy") ? tag.getUUID("EscortBy") : null;
    }

    private class FollowEscortGoal extends Goal {
        FollowEscortGoal() { setFlags(EnumSet.of(Flag.MOVE)); }
        private Player owner() { return escortBy == null ? null : level().getPlayerByUUID(escortBy); }
        @Override public boolean canUse() { Player o = owner(); return o != null && distanceToSqr(o) > 9; }
        @Override public void tick() {
            Player o = owner();
            if (o == null) return;
            if (distanceToSqr(o) > 900) teleportTo(o.getX(), o.getY(), o.getZ());
            else getNavigation().moveTo(o, 1.15);
        }
    }

    private class StayHomeGoal extends Goal {
        StayHomeGoal() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (!settled || !(level() instanceof ServerLevel sl)) return false;
            BlockPos hub = StoryData.get(sl).hub();
            return hub != null && !blockPosition().closerThan(hub, 10);
        }
        @Override public void start() {
            BlockPos hub = StoryData.get((ServerLevel) level()).hub();
            getNavigation().moveTo(hub.getX() + 0.5, hub.getY(), hub.getZ() + 0.5, 0.8);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        RawAnimation idle = RawAnimation.begin().thenLoop("animation.survivor.idle"), walk = RawAnimation.begin().thenLoop("animation.survivor.walk");
        c.add(new AnimationController<>(this, "main", 4, s -> s.setAndContinue(s.isMoving() ? walk : idle)));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
