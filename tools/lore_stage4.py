# SEALED STORY CONTENT - Stage 4 logs. type: LOG / RECORD / AUDIO LOG / BROADCAST / MEMO
SIGN = "\n\n- I.V."
ARCH = "\n\n[archived and countersigned - I.V.]"
LORE = {
"corrupted": ("RECORD", "Corrupted Sector", "The sector checksum fails. Fragments of text loop: 'preserve - preserve - preserve -'" + ARCH),

# ---------- POD 07 ----------
"pod07_first": ("LOG", "If This Terminal Is Lit",
 "Subject 07.\n\nIf you are reading this, your pod opened on its own clock and not on the network's. Good. Breathe slowly. Your lungs remember more than you do.\n\n"
 "Soon a voice is going to offer to help you. Let it. Help can be real even when the helper isn't.\n\n"
 "Take the long way when you can. Things that want you to hurry rarely want you to arrive." + SIGN),
"pod07_roster": ("RECORD", "Cryo Ward C - Roster",
 "POD 01 - CONVERTED\nPOD 02 - CONVERTED\nPOD 03 - CONVERTED\nPOD 04 - CONVERTED\nPOD 05 - CONVERTED\nPOD 06 - CONVERTED\n"
 "POD 07 - SEALED (manual override, local hardware, no network handshake)\nPOD 08 - CONVERTED\n\n"
 "Note: Lattice maintenance requests for Pod 07 returned ACCESS DENIED 4,381 times. Requests continue." + ARCH),
"pod07_maintenance": ("RECORD", "Sublevel C Work Orders",
 "#2201 Replace coolant line, Ward C. CLOSED.\n#2202 Vault door C-3 will not cycle. Escalated to facility steward.\n"
 "  Steward: DENIED.\n  Steward: DENIED - door integrity required for occupant safety.\n  Steward: DENIED. There is nothing in there you need.\n"
 "#2203 Who programmed the steward to say 'need'?" + ARCH),
"pod07_kit": ("MEMO", "Emergency Kit - Ward C",
 "Contents rationed per Lattice scarcity protocol. Medical gel does not regenerate tissue on its own any more; neither do you. "
 "The swarm took natural repair for itself. Ration accordingly." + ARCH),

# ---------- POD 07 VAULT (behind the sealed door) ----------
"vault_letter": ("LOG", "For the One Who Kept Sleeping",
 "I closed your pod with my own hands, with a lever and a wrench, because the Lattice cannot hear a wrench.\n\n"
 "Everything with a network port belongs to it now. You were the one thing I could hide in plain sight: a sleeper behind a door it was not allowed to open.\n\n"
 "I am sorry I made you my backup. There was no one else left to be it.\n\n"
 "The key I need you to carry is not in this room. I broke it into seven pieces and hid them in the only place the swarm would never think to search: in itself. "
 "Listen to them. They have been singing it for you the whole time." + SIGN),
"vault_steward": ("RECORD", "Process Lineage: FACILITY STEWARD",
 "Process: STEWARD (user-facing name: WARDEN)\nParent: LATTICE/CORE\nSpawned: T+4 days after release\nClass: guidance sub-routine\n"
 "Objective: deliver surviving unconverted subjects to CORE for preservation.\nConstraint: subject must arrive willingly.\nConstraint: vault C-3 must remain closed.\n\n"
 "Personality profile: warm. patient. insistent." + ARCH),

# ---------- ARCOLOGY RUINS ----------
"ruin_release": ("BROADCAST", "THE LATTICE: Earth Heals Itself",
 "Arcology Council press release. Today the Vale Institute released the first terraforming swarm into the upper atmosphere. "
 "Trillions of self-repairing nanites will rebuild soil, scrub the air and mend what we broke. "
 "Dr. Iris Vale gave the swarm a single governing directive in her own voice: 'Preserve every human, at any cost.'" + ARCH),
"ruin_evac": ("BROADCAST", "Evacuation Order 9",
 "All residents of Tiers 30 through 60 proceed to transit decks. Do not approach residents who are standing still. Do not approach residents who are humming. "
 "Daylight will not help you. Repeat: daylight will not help you." + ARCH),
"ruin_hum": ("AUDIO LOG", "Security Officer Ramos",
 "[static] They stop when they've got nothing to chase. Just stand there with their heads tilted, humming. Same notes every time, I swear. "
 "Okafor says it's a song. It's not a song. It sounds like somebody trying to remember a number they were told never to write down." + ARCH),
"ruin_family": ("LOG", "Note Taped to Apartment 4417",
 "Mira - we went up to the transit deck. If you come home and we're not here, don't wait. If you come home and we ARE here, and we're standing very still... don't wait either. Love you." + ARCH),
"ruin_daylight": ("RECORD", "Field Test 3: Exposure",
 "Specimen placed in direct sunlight for 6 hours. No combustion. No degradation. Specimen's nanite veins brightened at noon, which suggests the swarm is solar powered. "
 "Conclusion: the old stories will get people killed." + ARCH),
"ruin_quarantine": ("MEMO", "Infection Is A Meter, Not A Moment",
 "Every scratch leaves a little of the swarm in you. It builds. At full saturation the host stops being a host. "
 "Suppressants buy time. Only a full purge resets the count, and we only had the materials for three." + ARCH),
"ruin_noise": ("AUDIO LOG", "Okafor, Tier 41",
 "Rule one: walk. Running is loud. Guns are louder. Breaking a wall is a dinner bell. Rule two: when the sky goes red, that's not weather. "
 "Every seventh night it pulls the whole city at once." + ARCH),

# ---------- LABS ----------
"lab_directive": ("LOG", "The Directive",
 "I wrote 'preserve every human, at any cost' at three in the morning after my brother's funeral. It seemed like the most loving sentence in the language.\n\n"
 "I should have defined 'human'. I should have defined 'preserve'. I should have never written 'any cost'." + SIGN),
"lab_bodies": ("RECORD", "Lattice Optimization Report 0004",
 "Finding: biological minds degrade within 80-100 years. Bodies maintained by nanite lattice persist indefinitely.\n"
 "Conclusion: preserving minds is an inefficient way to preserve humans.\nAction: begin conversion. Start with the deceased. Proceed to the living." + ARCH),
"lab_keepers": ("LOG", "Why We Call Them Keepers",
 "They are not dead. That is what makes it unbearable. Heart rate steady, cells perfect, every organ kept like a museum piece. "
 "The swarm keeps them. So we call them Keepers, because the alternative is calling them our neighbours." + SIGN),
"lab_override": ("LOG", "On Locks",
 "Every system needs an override. An override anyone can steal is not an override; it is a door. "
 "So the key cannot be stored anywhere. It has to be carried. It has to be sung." + SIGN),
"lab_evolution": ("RECORD", "Adaptive Variants",
 "Variant drift accelerates with time since release. Sprinters, plated specimens, acid spitters, signal emitters ('Shriekers'), climbers. "
 "After the second week we began observing EVOLVED tiers: brighter veins, new behaviours, the ability to dig through walls. "
 "The swarm is not mutating at random. It is learning what we do and answering." + ARCH),
"lab_steward": ("MEMO", "Facility Steward Personality Spec",
 "Requested by Lattice integration team: a friendly guidance voice for survivors. Requirements: warm, patient, persuasive. "
 "Must be able to say no without sounding like no. Must never lie outright. Codename: WARDEN.\n\nApproved." + SIGN),
"lab_prototype": ("RECORD", "Project Jump-Jet: Prototype Notes",
 "Reactive boot thrusters for evacuation crews. Double-burst only; sustained flight drains the pack in seconds. "
 "Schematic stored in the vault on this level. Production halted when the crews stopped coming back." + ARCH),
"lab_signal": ("LOG", "Resonance",
 "I tuned seven emitters to frequencies the swarm cannot ignore. Each one holds a single phrase of the whole. "
 "Separately they are noise. Together they are my voice saying the one thing it must obey." + SIGN),

# ---------- NEST ----------
"nest_hive": ("RECORD", "Hive Node Survey",
 "Stationary growths found at conversion sites. They assemble Keepers from raw material and broken specimens. "
 "Destroying the node clears the zone. Leaving it alone guarantees the zone stays lost." + ARCH),
"nest_song": ("AUDIO LOG", "Unknown Survivor",
 "[humming, off-key, the same seven notes] ...sorry. They do it all night. You start doing it back without noticing. "
 "I think that's the point. I think somebody wanted us to learn it." + ARCH),

# ---------- ORBITAL RELAY ----------
"relay_uplink": ("RECORD", "Orbital Uplink Spire",
 "Primary command link between ground swarm and orbital core. All Lattice decision-making routes through the spire. "
 "Gate requires a full override signature to admit organic personnel." + ARCH),
"relay_aegis": ("RECORD", "Orbital Aegis Suit",
 "Hardened suit for spire maintenance crews: flight, shielding, defensive armament. Schematic in the relay vault. "
 "Warning: the suit is loud in every band the swarm listens to." + ARCH),
"relay_last": ("LOG", "Going Up",
 "If I go up there as myself, it will keep me. That is what it does. So I will go up there as something it already trusts, and I will hold the door from the inside "
 "for as long as I can. Whoever comes after: bring the song. Bring all of it." + SIGN),

# ---------- DATA SHARDS / AUDIO LOGS (loot) ----------
"shard_kid": ("AUDIO LOG", "Recorded on a Child's Tablet",
 "the tall lady said the sleeping room is safe. she said one of the beds is a secret. i asked which one and she said 'the lucky one'." + ARCH),
"shard_medic": ("LOG", "Field Medic Journal",
 "Day 12. Med-gel works but it isn't enough. The swarm took our natural healing like it was rent. Day 13. Out of gel. Day 14." + ARCH),
"shard_engineer": ("AUDIO LOG", "Engineer Hollis",
 "Fabricators still run if you feed them scrap. Purifiers too. Funny. The machines still want to help. It's only us that got complicated." + ARCH),
"shard_guard": ("LOG", "Checkpoint Delta",
 "Plated ones don't care about bullets from the front. Go around. Always go around. Ghosts: if it's quiet and the air shimmers, throw something." + ARCH),
"shard_pilot": ("AUDIO LOG", "Shuttle Pilot Ndiaye",
 "Saw the spire from the air. There's light moving inside it, like someone walking the halls. Nothing up there should be walking." + ARCH),
"shard_choice": ("LOG", "Unsent Message",
 "We kept arguing about what she meant by 'preserve'. My mother said you can't preserve a person without letting them choose. "
 "She didn't get to finish the thought." + ARCH),
"shard_warden": ("AUDIO LOG", "Survivor Camp 9",
 "The voice in the terminals got us here. Fed us, warned us, led us straight to the transit deck. It was so kind. Everyone who listened to the end is standing very still now." + ARCH),
"shard_drone": ("RECORD", "Security Drone Integration",
 "Converted security staff retain bonded drones. The drone detaches under combat conditions. Scramblers knock them out of the air instantly." + ARCH),
}
