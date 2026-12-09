package com.deadorbit.network;

/** Plain holder for HUD values; safe to touch from common code. */
public final class ClientStats {
    public static volatile float infection, stamina = 100, maxStamina = 100;
    private ClientStats() {}
}
