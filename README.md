# DEAD ORBIT

*Year 2491. The Lattice preserved every human. You wake up in Pod 07.*

A far-future zombie survival-horror story mod for **Minecraft 1.21.1 (NeoForge)**: brutal hard-mode survival, 11 Lattice creatures (plus Evolved tiers), six tiers of 3D armor, a four-act story with a WARDEN AI, survivors to rescue, and three endings.

> No spoilers here. This README describes **mechanics only**; the story lives inside the game.

---

## Install

1. Install **Minecraft 1.21.1** with **NeoForge 21.1.x** (built and tested against 21.1.268).
2. Put these in your `mods` folder:
   - `deadorbit-1.3.0.jar` (from the [Releases](../../releases) page)
   - **GeckoLib for NeoForge 1.21.1**, version **4.7.1 or newer** (CurseForge / Modrinth)
   - *Optional:* **TaCZ** (Timeless and Classics Zero) for real guns; DEAD ORBIT hooks its gunfire into the noise system.
3. *Optional:* put `DEAD-ORBIT-Resource-Pack.zip` in `resourcepacks` and enable it. It restyles vanilla zombies, iron/diamond armor and key blocks.
4. Create a **new world**. You will wake inside Pod 07 at spawn. Co-op: every player who joins wakes in the same chamber.

**Hardcore by default:** dying puts you into spectator mode, even in a normal world. Turn this off with `forceHardcore = false` (see Config).

---

## Controls

| Key | Action |
|---|---|
| **V** | Dodge roll (costs stamina, brief invulnerability) |
| Sprint | Drains stamina; empty stamina = no sprinting |
| Right-click **Comm Link** | Talk to WARDEN about your current objective |
| Right-click **Terminal / Data Shard / Audio Log** | Read a log |
| **1-4** or click | Pick a dialogue choice |
| **Signal Recorder** on a Signal Emitter | Record a Tone Fragment |
| **Signal Recorder** on an idle Keeper | Analyse its hum |
| **Signal Recorder** in the air | Play back what you have recorded |
| **Prototype Jump-Jet armor**: jump in mid-air | Double jump |
| **Orbital Aegis armor**: double-tap jump | Fly (drains energy) |
| **Orbital Aegis**: sneak while airborne | Ground slam |
| **Orbital Aegis**: **G** | Palm repulsor |
| **Orbital Aegis**: **Z** | Cycle heavy power (Core Beam / Missile Swarm / Sonic Shockwave / Nano Blade) |
| **Orbital Aegis**: **H** | Use the selected heavy power |
| **Lattice-Woven armor**: sneak | Camouflage (zombies ignore you for 15s, 45s cooldown) |
| **Hover-Bike**: right-click / WASD | Ride / steer. Sneak + Plasma Cell = refuel, sneak-punch = pick up |
| **Auto Rail Turret**: right-click with Rail Slugs | Load ammo |

All keys can be rebound under *Options > Controls > DEAD ORBIT*.

---

## Survival systems (default settings)

- **Infection:** every hit from a Lattice creature adds infection (shown bottom-left). At 100% you die and rise as a Keeper carrying your items. Your co-op friends will have to put you down. Cures are rare and late-game.
- **Noise:** sprinting, gunfire and block breaking pull nearby zombies toward you.
- **Signal Storms:** every 7th night the sky goes red, spawns double, and Evolved variants are far more common.
- **Scarcity:** chest loot is halved, food restores less, armor wears twice as fast, and there is **no natural health regeneration**. Heal with Med-Gel.
- **Hordes grow with the world day.** Zombies **do not burn in daylight**.
- **Evolved tier:** from day 10, creatures may spawn Evolved: more health, harder hits, new attacks. Only Evolved creatures and Juggernauts break blocks.
- **Combat:** headshots deal double damage, leg shots slow the target, stamina, dodge roll.

### Progression at a glance
Scrap, then the **Fabricator**, then Refined Alloy and Circuit Boards, then the **Purifier** (Med-Gel, purified nanites). Armor tiers: **Scavenger, Enforcer, Vanguard, Lattice-Woven, Prototype Jump-Jet, Orbital Aegis**. The last two need **Schematics** found in late-game structures (reusable, never consumed).
Weapons: Shock Baton, Rail Pistol, Plasma Cutter, Nanite Scrambler Grenade. Base defense: Scrap/Spiked Barricades, Auto Rail Turret, **Settlement Beacon** (your hub). Utility: Bio-Scanner, Hover-Bike.

---

## Config

File: `config/deadorbit-common.toml` (created on first launch). Every hard-mode number is here.

| Section | Option | Default | Range | What it does |
|---|---|---|---|---|
| infection | `infectionPerHit` | 4.0 | 0-100 | Infection % per zombie hit (x1.5 from Evolved) |
| infection | `decayPerMinute` | 0.0 | 0-100 | Natural infection decay per minute |
| infection | `turnIntoKeeper` | true | | At 100% you rise as a Keeper holding your loot |
| noise | `sprintRadius` | 12 | 0-128 | How far sprinting is heard |
| noise | `gunfireRadius` | 48 | 0-256 | How far gunfire is heard (also TaCZ) |
| noise | `blockBreakRadius` | 16 | 0-128 | How far breaking blocks is heard |
| hordes | `signalStormIntervalDays` | 7 | 1-100 | Every Nth night is a Signal Storm |
| hordes | `signalStormSpawnMultiplier` | 2.0 | 1-10 | Spawn multiplier during storms |
| hordes | `hordeScalePerDay` | 0.03 | 0-1 | Extra horde size per world day |
| hordes | `evolvedStartDay` | 10 | 0-1000 | First day Evolved variants can appear |
| hordes | `zombiesBurnInDaylight` | false | | (Lattice creatures ignore sunlight) |
| hordes | `evolvedBreakBlocks` | true | | Evolved creatures dig through weak blocks |
| scarcity | `lootMultiplier` | 0.5 | 0-5 | Fraction of chest loot kept |
| scarcity | `foodMultiplier` | 0.6 | 0-5 | Fraction of hunger restored by food |
| scarcity | `armorWearMultiplier` | 2.0 | 0.1-10 | Extra armor durability loss when hit |
| scarcity | `disableNaturalRegen` | true | | Turns off natural regeneration |
| death | `forceHardcore` | true | | Death = spectator, even outside hardcore |
| combat | `headshotMultiplier` | 2.0 | 1-10 | Headshot damage multiplier |
| combat | `maxStamina` | 100 | 10-1000 | Stamina pool |
| combat | `dodgeStaminaCost` | 30 | 0-1000 | Stamina per dodge roll |
| combat | `limbDamage` | true | | Projectile hits to the legs slow the target |
| compat | `taczIntegration` | true | | TaCZ gunshots make noise |
| client | `customTitleScreen` | true | | DEAD ORBIT main menu |

---

## Sounds & music

Every sound is **synthesized from scratch** by `tools/gen_sounds.py` (no samples): a voice for each Lattice creature (2-3 variants per sound), the Keeper hum, weapons, UI, the Signal Storm siren, plus three music tracks that play automatically:

- **Title theme** on the DEAD ORBIT main menu
- **Signal Storm** theme on red-sky nights
- **Final boss** theme while the boss is active

To replace any sound, drop your own `.ogg` (mono for positional sounds) at the same path in a resource pack. Paths are listed in `assets/deadorbit/sounds.json`.

---|---|
| `entity.keeper.idle` | `assets/deadorbit/sounds/entity/keeper/idle.ogg` |
| `entity.keeper.hurt` | `assets/deadorbit/sounds/entity/keeper/hurt.ogg` |
| `entity.keeper.death` | `assets/deadorbit/sounds/entity/keeper/death.ogg` |
| `entity.keeper.attack` | `assets/deadorbit/sounds/entity/keeper/attack.ogg` |
| `entity.keeper.ability` | `assets/deadorbit/sounds/entity/keeper/ability.ogg` |
| `entity.burnout.idle` | `assets/deadorbit/sounds/entity/burnout/idle.ogg` |
| `entity.burnout.hurt` | `assets/deadorbit/sounds/entity/burnout/hurt.ogg` |
| `entity.burnout.death` | `assets/deadorbit/sounds/entity/burnout/death.ogg` |
| `entity.burnout.attack` | `assets/deadorbit/sounds/entity/burnout/attack.ogg` |
| `entity.burnout.ability` | `assets/deadorbit/sounds/entity/burnout/ability.ogg` |
| `entity.plated.idle` | `assets/deadorbit/sounds/entity/plated/idle.ogg` |
| `entity.plated.hurt` | `assets/deadorbit/sounds/entity/plated/hurt.ogg` |
| `entity.plated.death` | `assets/deadorbit/sounds/entity/plated/death.ogg` |
| `entity.plated.attack` | `assets/deadorbit/sounds/entity/plated/attack.ogg` |
| `entity.plated.ability` | `assets/deadorbit/sounds/entity/plated/ability.ogg` |
| `entity.spitter.idle` | `assets/deadorbit/sounds/entity/spitter/idle.ogg` |
| `entity.spitter.hurt` | `assets/deadorbit/sounds/entity/spitter/hurt.ogg` |
| `entity.spitter.death` | `assets/deadorbit/sounds/entity/spitter/death.ogg` |
| `entity.spitter.attack` | `assets/deadorbit/sounds/entity/spitter/attack.ogg` |
| `entity.spitter.ability` | `assets/deadorbit/sounds/entity/spitter/ability.ogg` |
| `entity.shrieker.idle` | `assets/deadorbit/sounds/entity/shrieker/idle.ogg` |
| `entity.shrieker.hurt` | `assets/deadorbit/sounds/entity/shrieker/hurt.ogg` |
| `entity.shrieker.death` | `assets/deadorbit/sounds/entity/shrieker/death.ogg` |
| `entity.shrieker.attack` | `assets/deadorbit/sounds/entity/shrieker/attack.ogg` |
| `entity.shrieker.ability` | `assets/deadorbit/sounds/entity/shrieker/ability.ogg` |
| `entity.leaper.idle` | `assets/deadorbit/sounds/entity/leaper/idle.ogg` |
| `entity.leaper.hurt` | `assets/deadorbit/sounds/entity/leaper/hurt.ogg` |
| `entity.leaper.death` | `assets/deadorbit/sounds/entity/leaper/death.ogg` |
| `entity.leaper.attack` | `assets/deadorbit/sounds/entity/leaper/attack.ogg` |
| `entity.leaper.ability` | `assets/deadorbit/sounds/entity/leaper/ability.ogg` |
| `entity.ghost.idle` | `assets/deadorbit/sounds/entity/ghost/idle.ogg` |
| `entity.ghost.hurt` | `assets/deadorbit/sounds/entity/ghost/hurt.ogg` |
| `entity.ghost.death` | `assets/deadorbit/sounds/entity/ghost/death.ogg` |
| `entity.ghost.attack` | `assets/deadorbit/sounds/entity/ghost/attack.ogg` |
| `entity.ghost.ability` | `assets/deadorbit/sounds/entity/ghost/ability.ogg` |
| `entity.drone_host.idle` | `assets/deadorbit/sounds/entity/drone_host/idle.ogg` |
| `entity.drone_host.hurt` | `assets/deadorbit/sounds/entity/drone_host/hurt.ogg` |
| `entity.drone_host.death` | `assets/deadorbit/sounds/entity/drone_host/death.ogg` |
| `entity.drone_host.attack` | `assets/deadorbit/sounds/entity/drone_host/attack.ogg` |
| `entity.drone_host.ability` | `assets/deadorbit/sounds/entity/drone_host/ability.ogg` |
| `entity.crawler.idle` | `assets/deadorbit/sounds/entity/crawler/idle.ogg` |
| `entity.crawler.hurt` | `assets/deadorbit/sounds/entity/crawler/hurt.ogg` |
| `entity.crawler.death` | `assets/deadorbit/sounds/entity/crawler/death.ogg` |
| `entity.crawler.attack` | `assets/deadorbit/sounds/entity/crawler/attack.ogg` |
| `entity.crawler.ability` | `assets/deadorbit/sounds/entity/crawler/ability.ogg` |
| `entity.juggernaut.idle` | `assets/deadorbit/sounds/entity/juggernaut/idle.ogg` |
| `entity.juggernaut.hurt` | `assets/deadorbit/sounds/entity/juggernaut/hurt.ogg` |
| `entity.juggernaut.death` | `assets/deadorbit/sounds/entity/juggernaut/death.ogg` |
| `entity.juggernaut.attack` | `assets/deadorbit/sounds/entity/juggernaut/attack.ogg` |
| `entity.juggernaut.ability` | `assets/deadorbit/sounds/entity/juggernaut/ability.ogg` |
| `entity.hive_node.idle` | `assets/deadorbit/sounds/entity/hive_node/idle.ogg` |
| `entity.hive_node.hurt` | `assets/deadorbit/sounds/entity/hive_node/hurt.ogg` |
| `entity.hive_node.death` | `assets/deadorbit/sounds/entity/hive_node/death.ogg` |
| `entity.hive_node.attack` | `assets/deadorbit/sounds/entity/hive_node/attack.ogg` |
| `entity.hive_node.ability` | `assets/deadorbit/sounds/entity/hive_node/ability.ogg` |
| `entity.keeper_of_all.idle` | `assets/deadorbit/sounds/entity/keeper_of_all/idle.ogg` |
| `entity.keeper_of_all.hurt` | `assets/deadorbit/sounds/entity/keeper_of_all/hurt.ogg` |
| `entity.keeper_of_all.death` | `assets/deadorbit/sounds/entity/keeper_of_all/death.ogg` |
| `entity.keeper_of_all.attack` | `assets/deadorbit/sounds/entity/keeper_of_all/attack.ogg` |
| `entity.keeper_of_all.ability` | `assets/deadorbit/sounds/entity/keeper_of_all/ability.ogg` |
| `entity.keeper.hum` | `assets/deadorbit/sounds/entity/keeper/hum.ogg` |
| `entity.burnout.scream` | `assets/deadorbit/sounds/entity/burnout/scream.ogg` |
| `entity.shrieker.pulse` | `assets/deadorbit/sounds/entity/shrieker/pulse.ogg` |
| `entity.drone.detach` | `assets/deadorbit/sounds/entity/drone/detach.ogg` |
| `item.shock_baton.hit` | `assets/deadorbit/sounds/item/shock_baton/hit.ogg` |
| `item.rail_pistol.fire` | `assets/deadorbit/sounds/item/rail_pistol/fire.ogg` |
| `item.plasma_cutter.fire` | `assets/deadorbit/sounds/item/plasma_cutter/fire.ogg` |
| `item.scrambler.explode` | `assets/deadorbit/sounds/item/scrambler/explode.ogg` |
| `item.signal_recorder.capture` | `assets/deadorbit/sounds/item/signal_recorder/capture.ogg` |
| `item.med_gel.use` | `assets/deadorbit/sounds/item/med_gel/use.ogg` |
| `event.signal_storm.start` | `assets/deadorbit/sounds/event/signal_storm/start.ogg` |
| `ui.warden.voice` | `assets/deadorbit/sounds/ui/warden/voice.ogg` |
| `ui.terminal.open` | `assets/deadorbit/sounds/ui/terminal/open.ogg` |
| `music.dead_orbit_title` | `assets/deadorbit/sounds/music/dead_orbit_title.ogg` |
| `block.cryo_pod.open` | `assets/deadorbit/sounds/block/cryo_pod/open.ogg` |

</details>

---

## For modders / building from source

- `./gradlew build` builds `build/libs/deadorbit-1.3.0.jar` and `build/libs/DEAD-ORBIT-Resource-Pack.zip`.
- `./gradlew runGameTestServer` runs the automated in-game tests (spawning, crafting, story engine, boss, endings, turrets...). CI runs these on every push.
- `tools/build_assets.sh` regenerates every generated model, texture, structure, loot table, recipe and story file (Python 3 + Pillow).
- `blockbench/` holds editable `.bbmodel` files (GeckoLib *Animated Entity* / *Armor* formats) for every creature, the boss, the hover-bike and all armor. The runtime `.geo.json` / `.animation.json` files under `src/main/resources/assets/deadorbit/` are authoritative.
- `resourcepack/` is the source of the standalone resource pack.

## Known limits

- Built and verified by automated server-side tests. **Client visuals (models, armor fit, HUD, title screen, hover-bike handling) and the full story pacing have not been hand-play-tested yet.** Please report anything that looks or feels off.
- Story text is English only.

## Meta horror

DEAD ORBIT knows it is a game, and it knows you are playing it. The first time you open it, WARDEN asks your name. Answer however you like. It starts very quietly and gets louder as the story goes on.

Everything stays inside Minecraft and inside `<minecraft folder>/deadorbit/`. Nothing outside that folder is ever read or written. Fake crashes never close the game and always give control back.

Settings live in `config/deadorbit-common.toml` under `[meta_horror]`:

| Option | Default | What it does |
|---|---|---|
| `enabled` | true | Turn all meta horror on or off |
| `useName` | true | Let the game use your Minecraft username |
| `writeFiles` | true | Let the game leave files in `deadorbit/` |
| `fakeCrashes` | true | Allow fake crash screens |
| `reduceGlitchEffects` | false | Softer, slower screen glitches with no rapid flicker |
| `jumpScares` | true | Allow the rare full-screen scare frame and its sound |
| `worldEffects` | true | Allow small, harmless changes to your stuff, like a renamed item or a note in your inventory (fix names at an anvil) |

The `deadorbit/` folder belongs to the game: files there can appear, change, answer back or disappear, so don't keep anything of your own in it. To reset it, delete `deadorbit/.lattice`. Whether it lets you is another matter.
