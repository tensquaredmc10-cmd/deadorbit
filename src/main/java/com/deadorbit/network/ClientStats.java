package com.deadorbit.network;

/** Plain holder for HUD values; safe to touch from common code. */
public final class ClientStats {
    public static volatile float infection, stamina = 100, maxStamina = 100, energy = 100, shield;
    public static volatile QuestPayload quest;
    private ClientStats() {}
}
