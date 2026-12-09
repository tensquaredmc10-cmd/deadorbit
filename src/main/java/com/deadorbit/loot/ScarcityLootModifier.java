package com.deadorbit.loot;

import com.deadorbit.config.DeadOrbitConfig;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Thins out every chest in the world according to config lootMultiplier. */
public class ScarcityLootModifier extends LootModifier {
    public static final MapCodec<ScarcityLootModifier> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
            inst -> codecStart(inst).apply(inst, ScarcityLootModifier::new));

    public ScarcityLootModifier(LootItemCondition[] conditions) { super(conditions); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!ctx.getQueriedLootTableId().getPath().startsWith("chests/")) return loot;
        double keep = DeadOrbitConfig.LOOT_MULTIPLIER.get();
        if (keep >= 1.0) return loot;
        loot.removeIf(s -> ctx.getRandom().nextDouble() >= keep);
        return loot;
    }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
