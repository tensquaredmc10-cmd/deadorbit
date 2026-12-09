package com.deadorbit.registry;

import com.deadorbit.DeadOrbit;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, DeadOrbit.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_IDLE = reg("entity.keeper.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_HURT = reg("entity.keeper.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_DEATH = reg("entity.keeper.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_ATTACK = reg("entity.keeper.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_ABILITY = reg("entity.keeper.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_IDLE = reg("entity.burnout.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_HURT = reg("entity.burnout.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_DEATH = reg("entity.burnout.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_ATTACK = reg("entity.burnout.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_ABILITY = reg("entity.burnout.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PLATED_IDLE = reg("entity.plated.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PLATED_HURT = reg("entity.plated.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PLATED_DEATH = reg("entity.plated.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PLATED_ATTACK = reg("entity.plated.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PLATED_ABILITY = reg("entity.plated.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SPITTER_IDLE = reg("entity.spitter.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SPITTER_HURT = reg("entity.spitter.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SPITTER_DEATH = reg("entity.spitter.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SPITTER_ATTACK = reg("entity.spitter.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SPITTER_ABILITY = reg("entity.spitter.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_IDLE = reg("entity.shrieker.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_HURT = reg("entity.shrieker.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_DEATH = reg("entity.shrieker.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_ATTACK = reg("entity.shrieker.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_ABILITY = reg("entity.shrieker.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LEAPER_IDLE = reg("entity.leaper.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LEAPER_HURT = reg("entity.leaper.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LEAPER_DEATH = reg("entity.leaper.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LEAPER_ATTACK = reg("entity.leaper.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LEAPER_ABILITY = reg("entity.leaper.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GHOST_IDLE = reg("entity.ghost.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GHOST_HURT = reg("entity.ghost.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GHOST_DEATH = reg("entity.ghost.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GHOST_ATTACK = reg("entity.ghost.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GHOST_ABILITY = reg("entity.ghost.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_HOST_IDLE = reg("entity.drone_host.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_HOST_HURT = reg("entity.drone_host.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_HOST_DEATH = reg("entity.drone_host.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_HOST_ATTACK = reg("entity.drone_host.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_HOST_ABILITY = reg("entity.drone_host.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CRAWLER_IDLE = reg("entity.crawler.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CRAWLER_HURT = reg("entity.crawler.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CRAWLER_DEATH = reg("entity.crawler.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CRAWLER_ATTACK = reg("entity.crawler.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CRAWLER_ABILITY = reg("entity.crawler.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_JUGGERNAUT_IDLE = reg("entity.juggernaut.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_JUGGERNAUT_HURT = reg("entity.juggernaut.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_JUGGERNAUT_DEATH = reg("entity.juggernaut.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_JUGGERNAUT_ATTACK = reg("entity.juggernaut.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_JUGGERNAUT_ABILITY = reg("entity.juggernaut.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_HIVE_NODE_IDLE = reg("entity.hive_node.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_HIVE_NODE_HURT = reg("entity.hive_node.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_HIVE_NODE_DEATH = reg("entity.hive_node.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_HIVE_NODE_ATTACK = reg("entity.hive_node.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_HIVE_NODE_ABILITY = reg("entity.hive_node.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_OF_ALL_IDLE = reg("entity.keeper_of_all.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_OF_ALL_HURT = reg("entity.keeper_of_all.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_OF_ALL_DEATH = reg("entity.keeper_of_all.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_OF_ALL_ATTACK = reg("entity.keeper_of_all.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_OF_ALL_ABILITY = reg("entity.keeper_of_all.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_KEEPER_HUM = reg("entity.keeper.hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BURNOUT_SCREAM = reg("entity.burnout.scream");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SHRIEKER_PULSE = reg("entity.shrieker.pulse");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DRONE_DETACH = reg("entity.drone.detach");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_SHOCK_BATON_HIT = reg("item.shock_baton.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_RAIL_PISTOL_FIRE = reg("item.rail_pistol.fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_PLASMA_CUTTER_FIRE = reg("item.plasma_cutter.fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_SCRAMBLER_EXPLODE = reg("item.scrambler.explode");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_SIGNAL_RECORDER_CAPTURE = reg("item.signal_recorder.capture");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_MED_GEL_USE = reg("item.med_gel.use");
    public static final DeferredHolder<SoundEvent, SoundEvent> EVENT_SIGNAL_STORM_START = reg("event.signal_storm.start");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_WARDEN_VOICE = reg("ui.warden.voice");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_TERMINAL_OPEN = reg("ui.terminal.open");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DEAD_ORBIT_TITLE = reg("music.dead_orbit_title");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CRYO_POD_OPEN = reg("block.cryo_pod.open");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SECURITY_DRONE_IDLE = reg("entity.security_drone.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SECURITY_DRONE_HURT = reg("entity.security_drone.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SECURITY_DRONE_DEATH = reg("entity.security_drone.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SECURITY_DRONE_ATTACK = reg("entity.security_drone.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SECURITY_DRONE_ABILITY = reg("entity.security_drone.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LATTICE_CONDUIT_IDLE = reg("entity.lattice_conduit.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LATTICE_CONDUIT_HURT = reg("entity.lattice_conduit.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LATTICE_CONDUIT_DEATH = reg("entity.lattice_conduit.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LATTICE_CONDUIT_ATTACK = reg("entity.lattice_conduit.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LATTICE_CONDUIT_ABILITY = reg("entity.lattice_conduit.ability");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_KEEPER_OF_ALL = reg("music.keeper_of_all");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SIGNAL_STORM = reg("music.signal_storm");

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(DeadOrbit.id(name)));
    }
    private ModSounds() {}
}
