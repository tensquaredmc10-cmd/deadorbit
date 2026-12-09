package com.deadorbit.entity.zombie;

import com.deadorbit.entity.DOZombie;
import com.deadorbit.registry.ModEntities;
import com.deadorbit.registry.ModSounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Standard shambler. Slow, tanky, tougher in groups. Hums when idle. */
public class Keeper extends DOZombie {
    private final List<ItemStack> carried = new ArrayList<>();

    public Keeper(EntityType<? extends Keeper> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.ARMOR, 4).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override public String variantName() { return "keeper"; }

    @Override protected SoundEvent getAmbientSound() { return getTarget() == null ? ModSounds.ENTITY_KEEPER_HUM.get() : super.getAmbientSound(); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && tickCount % 40 == 0) {
            int pack = level().getEntitiesOfClass(Keeper.class, getBoundingBox().inflate(6)).size();
            if (pack >= 3) addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
        }
    }

    /** Holds a turned player's belongings until it is put down. */
    public void carry(List<ItemStack> items) { carried.addAll(items); setPersistenceRequired(); }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource src, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, src, recentlyHit);
        carried.forEach(this::spawnAtLocation);
        carried.clear();
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel sl && random.nextFloat() < 0.35f) {
            int n = 1 + random.nextInt(isEvolved() ? 4 : 2);
            for (int i = 0; i < n; i++) {
                Crawler c = ModEntities.CRAWLER.get().create(sl);
                if (c == null) continue;
                c.moveTo(getX() + random.nextGaussian() * 0.4, getY(), getZ() + random.nextGaussian() * 0.4, random.nextFloat() * 360, 0);
                c.finalizeSpawn(sl, sl.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                c.setTarget(getTarget());
                sl.addFreshEntity(c);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        HolderLookup.Provider reg = registryAccess();
        ListTag list = new ListTag();
        for (ItemStack s : carried) if (!s.isEmpty()) list.add(s.save(reg));
        tag.put("Carried", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        carried.clear();
        ListTag list = tag.getList("Carried", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) ItemStack.parse(registryAccess(), list.getCompound(i)).ifPresent(carried::add);
    }
}
