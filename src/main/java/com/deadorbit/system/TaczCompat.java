package com.deadorbit.system;

import com.deadorbit.DeadOrbit;
import com.deadorbit.config.DeadOrbitConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

/**
 * Optional TaCZ support without a compile-time dependency: any gunshot sound from the "tacz"
 * namespace counts as gunfire noise. TaCZ bullets are projectiles, so headshots/limb hits already apply.
 */
@EventBusSubscriber(modid = DeadOrbit.MODID)
public final class TaczCompat {
    private static Boolean loaded;

    private static boolean active() {
        if (loaded == null) loaded = ModList.get().isLoaded("tacz");
        return loaded && DeadOrbitConfig.TACZ_INTEGRATION.get();
    }

    private static boolean isGunshot(SoundEvent s) {
        var id = s.getLocation();
        return id.getNamespace().equals("tacz") && (id.getPath().contains("shoot") || id.getPath().contains("fire"));
    }

    @SubscribeEvent
    public static void atPos(PlayLevelSoundEvent.AtPosition e) {
        if (e.getLevel().isClientSide || e.getSound() == null || !active() || !isGunshot(e.getSound().value())) return;
        NoiseSystem.emit(e.getLevel(), BlockPos.containing(e.getPosition()), DeadOrbitConfig.NOISE_GUNFIRE_RADIUS.get());
    }

    @SubscribeEvent
    public static void atEntity(PlayLevelSoundEvent.AtEntity e) {
        if (e.getLevel().isClientSide || e.getSound() == null || !active() || !isGunshot(e.getSound().value())) return;
        NoiseSystem.emit(e.getLevel(), e.getEntity().blockPosition(), DeadOrbitConfig.NOISE_GUNFIRE_RADIUS.get());
    }

    private TaczCompat() {}
}
