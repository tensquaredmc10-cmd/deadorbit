package com.deadorbit.system;

import com.deadorbit.config.DeadOrbitConfig;
import com.deadorbit.network.MetaActPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

/**
 * The only meta-horror effects that touch the world. Small, harmless and reversible:
 * an item gets renamed (fix it at an anvil) or a piece of paper appears. Rate limited, and the server's
 * own config can switch them off.
 */
public final class MetaActions {
    private static final String LAST = "deadorbit_meta_last";

    public static void handle(ServerPlayer p, int action) {
        if (!DeadOrbitConfig.META_HORROR.get() || !DeadOrbitConfig.META_WORLD_EFFECTS.get()) return;
        long now = p.level().getGameTime();
        if (now - p.getPersistentData().getLong(LAST) < 6000) return; // at most once every 5 minutes
        p.getPersistentData().putLong(LAST, now);
        String name = p.getGameProfile().getName();
        switch (action) {
            case MetaActPayload.RENAME_ITEM -> {
                List<Integer> slots = new ArrayList<>();
                for (int i = 9; i < 36; i++) if (!p.getInventory().getItem(i).isEmpty()) slots.add(i);
                if (slots.isEmpty()) for (int i = 0; i < 9; i++) if (i != p.getInventory().selected && !p.getInventory().getItem(i).isEmpty()) slots.add(i);
                if (slots.isEmpty()) return;
                ItemStack s = p.getInventory().getItem(slots.get(p.getRandom().nextInt(slots.size())));
                s.set(DataComponents.CUSTOM_NAME, Component.literal("it remembers " + name).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
            }
            case MetaActPayload.LEAVE_NOTE -> {
                ItemStack note = new ItemStack(Items.PAPER);
                note.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(ChatFormatting.WHITE));
                note.set(DataComponents.LORE, new ItemLore(List.of(
                        Component.literal("in your handwriting:").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC),
                        Component.literal("\"don't trust the version of me").withStyle(ChatFormatting.GRAY),
                        Component.literal(" that wakes up after this\"").withStyle(ChatFormatting.GRAY))));
                if (!p.getInventory().add(note)) p.drop(note, false);
            }
            default -> {}
        }
    }

    private MetaActions() {}
}
