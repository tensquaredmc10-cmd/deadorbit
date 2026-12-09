package com.deadorbit.crafting;

import com.deadorbit.block.StationBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public final class StationCrafting {
    public static int available(Inventory inv, SizedIngredient in) {
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (in.ingredient().test(s)) n += s.getCount();
        }
        return n;
    }

    public static boolean canCraft(Player p, StationRecipe r) {
        for (SizedIngredient in : r.inputs()) if (available(p.getInventory(), in) < in.count()) return false;
        return true;
    }

    /** Server side: validates station proximity and ingredients, then crafts. */
    public static void craft(ServerPlayer p, ResourceLocation id, BlockPos pos) {
        if (p.distanceToSqr(pos.getCenter()) > 64) return;
        if (!(p.level().getBlockState(pos).getBlock() instanceof StationBlock block)) return;
        RecipeHolder<?> holder = p.level().getRecipeManager().byKey(id).orElse(null);
        if (holder == null || !(holder.value() instanceof StationRecipe r) || r.station() != block.station) return;
        if (!canCraft(p, r)) return;
        Inventory inv = p.getInventory();
        for (SizedIngredient in : r.inputs()) {
            int need = in.count();
            for (int i = 0; i < inv.getContainerSize() && need > 0; i++) {
                ItemStack s = inv.getItem(i);
                if (!in.ingredient().test(s)) continue;
                ItemStack remainder = s.getCraftingRemainingItem();
                int take = Math.min(need, s.getCount());
                s.shrink(take);
                need -= take;
                if (!remainder.isEmpty()) { remainder.setCount(take); if (!inv.add(remainder)) p.drop(remainder, false); }
            }
        }
        ItemStack out = r.result().copy();
        if (!inv.add(out)) p.drop(out, false);
        p.level().playSound(null, pos, block.station == Station.FABRICATOR ? SoundEvents.SMITHING_TABLE_USE : SoundEvents.BREWING_STAND_BREW,
                SoundSource.BLOCKS, 1f, 1f);
        p.containerMenu.broadcastChanges();
    }

    private StationCrafting() {}
}
