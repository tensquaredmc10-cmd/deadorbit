package com.deadorbit.client;

import com.deadorbit.crafting.Station;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Only ever called on the client. */
public final class ClientAccess {
    public static void openStation(Station station, BlockPos pos) {
        Minecraft.getInstance().setScreen(new StationScreen(station, pos));
    }
    public static void openLore(String entry, boolean isNew) {
        Minecraft.getInstance().setScreen(new LoreScreen(entry, isNew));
    }
    public static void openDialogue(com.deadorbit.network.DialoguePayload p) {
        Minecraft.getInstance().setScreen(new DialogueScreen(p));
    }
    public static void openEnding(com.deadorbit.network.EndingPayload p) {
        if (com.deadorbit.config.DeadOrbitConfig.META_HORROR.get()) com.deadorbit.client.meta.MetaHorror.onEnding(p.kind());
        Minecraft.getInstance().setScreen(new EndingScreen(p));
    }
    private ClientAccess() {}
}
