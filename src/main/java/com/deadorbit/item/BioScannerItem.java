package com.deadorbit.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Hold in either hand: night vision + threat scanner readout on the HUD. */
public class BioScannerItem extends Item {
    public BioScannerItem(Properties p) { super(p); }

    public static boolean active(Player p) { return p.getMainHandItem().getItem() instanceof BioScannerItem || p.getOffhandItem().getItem() instanceof BioScannerItem; }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity e, int slot, boolean selected) {
        if (!level.isClientSide && e instanceof Player p && active(p) && p.tickCount % 40 == 0)
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
    }
}
