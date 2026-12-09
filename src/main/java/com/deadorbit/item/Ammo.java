package com.deadorbit.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class Ammo {
    static boolean consume(Player p, Item ammo) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ammo)) { s.shrink(1); return true; }
        }
        return false;
    }
    private Ammo() {}
}
