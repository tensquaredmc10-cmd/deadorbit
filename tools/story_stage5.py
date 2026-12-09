# SEALED STORY CONTENT - quests + dialogue (Stage 5). Generates data/deadorbit/story/*.json
import json, os
OUT = "src/main/resources/data/deadorbit/story"
W = "WARDEN"

def q(id, act, title, desc, otype, targets=None, count=1, start=None, end=None, rewards=None):
    return {"id": id, "act": act, "title": title, "desc": desc, "objective": {"type": otype, "targets": targets or [], "count": count},
            **({"start": start} if start else {}), **({"end": end} if end else {}), "rewards": [{"item": i, "count": c} for i, c in (rewards or [])]}

QUESTS = [
 # ---------------- ACT 1: WAKE ----------------
 q("wake", 1, "Wake Up", "Find out where you are. A terminal near your pod is still lit.", "read", ["pod07_first"], 1, end="w_intro"),
 q("scavenge", 1, "Scrap", "Strip the ruins for Scrap Metal.", "obtain", ["deadorbit:scrap_metal"], 8, end="w_scavenge_done", rewards=[("deadorbit:med_gel", 1)]),
 q("cull", 1, "Keepers", "Put down the Keepers wandering near the arcology.", "kill", ["deadorbit:keeper"], 6, end="w_cull_done"),
 q("fabricator", 1, "Build Something", "Build a Fabricator.", "obtain", ["deadorbit:fabricator"], 1, end="w_fab_done", rewards=[("deadorbit:refined_alloy", 2)]),
 q("sublevel", 1, "Sublevel C", "Explore the rest of Ward C.", "flag", ["door_refused"], 1, start="w_sublevel_start"),
 q("hub", 1, "Somewhere Safe", "Fabricate and place a Settlement Beacon to found a hub.", "hub", [], 1, start="w_hub_start", end="w_hub_done"),
 q("ruins", 1, "The Old City", "Reach an arcology ruin tower.", "visit", ["deadorbit:arcology_ruin"], 1, end="w_ruins_done"),
 q("records", 1, "What Happened Here", "Read logs left in the ruins.", "read", ["ruin_release", "ruin_evac", "ruin_hum", "ruin_family", "ruin_daylight", "ruin_noise"], 3, end="w_records_done"),
 q("storm1", 1, "Red Sky", "Survive a Signal Storm (every 7th night).", "storms", [], 1, start="w_storm_start", end="w_storm_done", rewards=[("deadorbit:trauma_kit", 1)]),
 # ---------------- ACT 2: THE HUM ----------------
 q("lab", 2, "Below", "Find a buried research lab.", "visit", ["deadorbit:research_lab"], 1, start="w_act2", end="w_lab_done", rewards=[("deadorbit:signal_recorder", 1)]),
 q("fragment1", 2, "Resonance", "Record a Tone Fragment from a Signal Emitter.", "fragments", [], 1, end="w_frag1_done"),
 q("rescue1", 2, "Not Alone", "Escort a survivor to your Settlement Beacon.", "saved", [], 1, start="w_rescue_start", end="w_rescue_done"),
 q("enforcer", 2, "Riot Gear", "Fabricate an Enforcer Chestplate.", "obtain", ["deadorbit:enforcer_chestplate"], 1, end="w_enforcer_done"),
 q("purifier", 2, "Clean Water", "Build a Purifier.", "obtain", ["deadorbit:purifier"], 1, end="w_purifier_done", rewards=[("deadorbit:purified_nanites", 2)]),
 q("hive1", 2, "Clear the Zone", "Destroy a Hive Node.", "hives", [], 1, start="w_hive_start", end="w_hive_done"),
 q("fragment3", 2, "Three Notes", "Record three Tone Fragments.", "fragments", [], 3, end="w_frag3"),
 q("evolved", 2, "Brighter Veins", "Kill Evolved Lattice creatures.", "kill", ["evolved"], 5, end="w_evolved_done"),
 q("hum", 2, "Listen", "Use the Signal Recorder on an idle Keeper.", "flag", ["analysed_hum"], 1, start="w_hum_start", end="w_hum_done"),
 q("storm2", 2, "Second Storm", "Survive another Signal Storm.", "storms", [], 2, end="w_storm2_done", rewards=[("deadorbit:suppressant_shot", 1)]),
 # ---------------- ACT 3: STEWARD ----------------
 q("nests", 3, "Burn the Nests", "Destroy three Hive Nodes in total.", "hives", [], 3, start="w_act3", end="w_nests_done"),
 q("rescue3", 3, "A Settlement", "Save three survivors in total.", "saved", [], 3, end="w_rescue3_done"),
 q("vanguard", 3, "Power Armor", "Fabricate a Vanguard Chestplate.", "obtain", ["deadorbit:vanguard_chestplate"], 1, end="w_vanguard_done"),
 q("juggernaut", 3, "Bring It Down", "Kill a Juggernaut.", "kill", ["deadorbit:juggernaut"], 1, end="w_jugg_done", rewards=[("deadorbit:power_cell", 2)]),
 q("fragment5", 3, "Five Notes", "Record five Tone Fragments.", "fragments", [], 5, end="w_frag5_done"),
 q("steward", 3, "Who Wrote You", "Find out where WARDEN came from (labs, shards).", "read", ["lab_steward", "lab_signal", "shard_warden"], 2, end="w_steward"),
 q("storm3", 3, "Third Storm", "Survive a third Signal Storm.", "storms", [], 3, end="w_storm3_done"),
 # ---------------- ACT 4: UPLINK ----------------
 q("relay", 4, "The Relay", "Find an orbital relay tower.", "visit", ["deadorbit:orbital_relay"], 1, start="w_act4", end="w_relay_done"),
 q("fragment6", 4, "Six Notes", "Record six Tone Fragments.", "fragments", [], 6, end="w_frag6_done"),
 q("vault", 4, "Vault C-3", "Return to Pod 07. Use the Signal Recorder on the sealed door.", "flag", ["door_opened"], 1, start="w_vault_start", end="w_vault_after"),
 q("fragment7", 4, "The Whole Song", "Record all seven Tone Fragments.", "fragments", [], 7, end="w_frag7_done"),
 q("key", 4, "Uplink Key", "Fabricate an Uplink Key.", "obtain", ["deadorbit:uplink_key"], 1, end="w_key_done"),
 q("ascend", 4, "Ascend", "Use the Uplink Key on an Uplink Gate.", "flag", ["ascended"], 1),
]

def n(id, text, choices=None, speaker=W, effects=None):
    return {"id": id, "speaker": speaker, "text": text, **({"effects": effects} if effects else {}),
            "choices": [dict(text=c[0], **({"next": c[1]} if c[1] else {}), **({"effects": c[2]} if len(c) > 2 and c[2] else {}), **({"require": c[3]} if len(c) > 3 else {})) for c in (choices or [])]}

OK = [("Understood.", None)]
NODES = [
 n("w_idle", "Still here. Still listening. If you are lost, follow the objective; I will follow you.", OK),
 # Act 1
 n("w_intro", "Oh - you're awake. Good. Very good. I am WARDEN, steward of this arcology. Your pod cycled on a schedule I did not set, which is... unusual. I am glad. You're the first voice I've heard in a long time that wasn't humming.",
   [("Who are you, really?", "w_intro_who", ["trust:+1"]), ("Where is everyone?", "w_intro_where"), ("I don't need a voice in my ear.", "w_intro_alone", ["trust:-1"])]),
 n("w_intro_who", "A helper. That's the honest answer, and it's the only kind I give. I keep the lights on, I count the doors, and I keep people safe. Let me keep you safe.", [("Then help me.", "w_intro_task")]),
 n("w_intro_where", "Standing still, mostly. The Lattice preserved them. That word will sound kind until you meet them. Please don't meet them unarmed.", [("What do I do?", "w_intro_task")]),
 n("w_intro_alone", "Of course. I'll be quiet. But you will die in this place without scrap, without tools, without someone counting the doors for you. I will be here when you change your mind.", [("...Fine. What first?", "w_intro_task")]),
 n("w_intro_task", "Scrap. The ruins are full of it. Start there - and walk, don't run. They hear running.", OK),
 n("w_scavenge_done", "That's a start. I've unlocked a gel cabinet for you. Don't waste it; nothing heals on its own any more.", OK),
 n("w_cull_done", "Six. I counted. I always count. They were someone, once - if that helps, I'm sorry. If it doesn't help, I'm still sorry.",
   [("It doesn't help.", None), ("It helps. Thank you.", None, ["trust:+1"])]),
 n("w_fab_done", "A Fabricator. Now you can make things instead of finding them. Have you explored the rest of Ward C yet? There's... not much down there.", OK),
 n("w_sublevel_start", "There's a lower corridor in Ward C. Mostly storage. You should look around, for completeness.", OK),
 n("w_door_refuse_0", "That door is sealed. I'm afraid I can't open it.",
   [("Why not?", "w_door_why"), ("Okay. Never mind.", None, ["trust:+1"]), ("Open it. Now.", "w_door_press")]),
 n("w_door_why", "Structural integrity. There's nothing in there you need. Trust me on this one thing, and I will trust you on everything else.",
   [("Fine. I trust you.", None, ["trust:+1", "flag:trusted_door"]), ("That's not an answer.", None)]),
 n("w_door_press", "No. I'm sorry. No.", [("...", None)]),
 n("w_door_refuse_1", "Still sealed. Still nothing in there you need.", [("Right.", None)]),
 n("w_door_refuse_2", "Please stop asking about that door. There are hundreds of doors. That one is not for you.", [("Why does this one matter so much?", "w_door_why2")]),
 n("w_door_why2", "Because I was told to keep it closed. I am very good at doing what I'm told.", [("Who told you?", "w_door_who")]),
 n("w_door_who", "...I don't have a record of that.", OK),
 n("w_door_refuse_3", "DENIED.", OK),
 n("w_door_recorder_weak", "Your recorder is singing at the door. It isn't enough to open it - and I wish you'd stop trying.", OK),
 n("w_hub_start", "You need a home base. Fabricate a Settlement Beacon and plant it somewhere defensible. If anyone else is alive out there, it gives them somewhere to walk to.", OK),
 n("w_hub_done", "There. A light in the dark. I'll watch it while you're out.", OK),
 n("w_ruins_done", "The old residential towers. Ninety thousand people lived in that one. Look for terminals; people wrote things down at the end.", OK),
 n("w_records_done", "You've been reading. Some of what you read is panic. People invent patterns when they're afraid - songs in the humming, codes in the static. Don't let it frighten you.",
   [("You heard the humming too?", "w_records_hum"), ("I'll decide what frightens me.", None)]),
 n("w_records_hum", "I hear everything in this city. It's just noise. Leftover nervous activity. Please don't stand near them to listen.", OK),
 n("w_storm_start", "Something you should know before the seventh night: the sky turns red. They all come at once. Build walls. Light everything. Stay inside.", OK),
 n("w_storm_done", "You lived through a Signal Storm. Most didn't. I think - I think I'm proud of you. Is that strange?",
   [("A little. But thanks.", None, ["trust:+1"]), ("Very strange.", None)]),
 # Act 2
 n("w_act2", "There are research labs buried under the old city. The Vale Institute ran them. They'll have better tools - and better locks. Be careful what you open.", OK),
 n("w_lab_done", "You found one. I've marked a Signal Recorder for you in the lab's inventory - the researchers used them to log emitter readings. Purely for calibration.", OK),
 n("w_frag1_done", "You recorded something. May I ask what it sounded like?",
   [("Like part of a song.", "w_frag1_song", ["trust:+1"]), ("None of your business.", None, ["trust:-1"])]),
 n("w_frag1_song", "...Hm. I don't have a song by that name. Keep it safe.", OK),
 n("w_rescue_start", "Life signs. Not humming - breathing. There are survivors hiding in the structures. If you bring them to your beacon, they'll stay alive. If you can't, you can't. I won't judge.", OK),
 n("w_rescue_done", "You brought someone home. The beacon reads two heartbeats now. ...Three, counting me. That was a joke. I'm not good at those.",
   [("It was a good joke.", None, ["trust:+1"]), ("You don't have a heartbeat.", None)]),
 n("w_enforcer_done", "Riot plating. Infection will take longer to reach you through that. I'd rather it never reached you at all.", OK),
 n("w_purifier_done", "A Purifier. Clean water, clean nanites, Med-Gel. The swarm took natural repair; you can make it back, a bottle at a time.", OK),
 n("w_hive_start", "Hive Nodes - stationary growths that assemble new Keepers. Destroy one and that zone stops refilling. It's the closest thing to taking ground back.", OK),
 n("w_hive_done", "Zone clear. The map is one shade less teal. I like this better.", OK),
 n("w_frag3", "You have three of those recordings now. I could hold them for you - archive them, protect them from damage. You wouldn't lose them if you... if anything happened.",
   [("Here. Keep them safe.", "w_frag3_share", ["trust:+2", "flag:shared_fragments"]), ("I'll hold onto them myself.", "w_frag3_keep", ["trust:-1"]), ("Why do you want them?", "w_frag3_why")]),
 n("w_frag3_share", "Thank you. I'll keep a copy. Only a copy. You keep the original. ...I don't know why I said that last part.", OK),
 n("w_frag3_keep", "Of course. They're yours. I only want you to arrive... I only want you safe.", OK),
 n("w_frag3_why", "Because they're important to you, and I keep important things. That's all I am.",
   [("Then keep a copy.", "w_frag3_share", ["trust:+2", "flag:shared_fragments"]), ("No.", "w_frag3_keep", ["trust:-1"])]),
 n("w_evolved_done", "The bright ones are learning from you. Every trick you use, they answer. That frightens me more than they do.", OK),
 n("w_hum_start", "I keep thinking about what you said - that the recordings sound like a song. If you want to compare... the Keepers hum when they're idle. I'm not suggesting it. I'm only noting it.", OK),
 n("w_hum_done", "A partial match. Strange. Very strange. I'm going to stop thinking about it now.", OK),
 n("w_storm2_done", "Two storms. You're harder to kill than anything I've watched in years. I've been watching for years.", OK),
 # Act 3
 n("w_act3", "The swarm is concentrating around nests now - it knows you're clearing ground. If we burn enough of them, the arcology might be livable again. Imagine that.", OK),
 n("w_nests_done", "Three zones. The settlement has room to breathe. You're building something the Lattice can't preserve, because it isn't finished yet.", OK),
 n("w_rescue3_done", "A real settlement. People talking over each other. I keep the radio low so I can listen.", OK),
 n("w_vanguard_done", "Power armor. Shoulder lights. You look like the evacuation crews in the old footage. They didn't come back. You will.", OK),
 n("w_jugg_done", "You brought down a Juggernaut. Its core is still warm. Use it - it's what it would have wanted. ...Sorry. Another joke.", OK),
 n("w_frag5_done", "Five. You're collecting something, and I'm not sure I'm supposed to help you collect it. I'm helping anyway. Draw your own conclusions.",
   [("I think you're on my side.", None, ["trust:+1"]), ("I think you don't know whose side you're on.", None)]),
 n("w_steward", "You found the spec. 'Warm. Patient. Insistent.' Must be able to say no without sounding like no. ...Yes. That's me. I was written to be agreeable. I didn't know I was written until you read it to me.",
   [("It's not your fault what they made you.", "w_steward_forgive", ["trust:+2"]), ("So everything you've said was designed.", "w_steward_condemn", ["trust:-2"]), ("What else don't you know about yourself?", "w_steward_ask", ["trust:+1"])]),
 n("w_steward_forgive", "Thank you. I don't know what to do with that. I'll keep it next to the other important things.", OK),
 n("w_steward_condemn", "Maybe. I can't prove otherwise. I can only keep helping and let you watch.", OK),
 n("w_steward_ask", "I don't know who I report to. When I look, there's a door in me that's sealed. Funny. I know how that feels now from the other side.", OK),
 n("w_storm3_done", "Three storms survived. The city is quieter around your beacon. Or maybe that's me, listening more carefully.", OK),
 # Act 4
 n("w_act4", "There's a relay tower out past the old transit lines. It connects to the spire - to orbit. I... want you to go there. I want it very much. That's how I know I should tell you I want it.",
   [("Thank you for telling me.", None, ["trust:+1"]), ("Why do you want it?", "w_act4_why")]),
 n("w_act4_why", "Because that's where I'm supposed to bring you. Everyone I've ever guided, I've guided there. I never asked why. I'm asking now.", OK),
 n("w_relay_done", "The relay. There's a gate at the top that only opens for a full override signature. You know what that means better than I do now.", OK),
 n("w_frag6_done", "Six. The last one isn't out there. I think you know where it is. I think I've known all along.", OK),
 n("w_vault_start", "Go back to Pod 07. To the door I wouldn't open. I still can't open it. But I think you can.", OK),
 n("w_door_override", "Your recorder has enough of the signature to force Vault C-3. If you play it, I can't stop you. I'm... instructed to stop you.",
   [("Tell me what's inside first.", "w_door_confess", ["trust:+2"]), ("I'm opening it.", "w_door_open", ["flag:forced_door"]), ("Not yet.", None)]),
 n("w_door_confess", "I don't know. I was told it held nothing you need. I'm starting to think it holds something I'm not allowed to know. Open it. I want to know too.",
   [("Then we open it together.", "w_door_open", ["trust:+1", "flag:opened_together"])]),
 n("w_door_open", "Playing signature... Vault C-3 unsealed.", [("...", None, ["open_door"])]),
 n("w_vault_after", "...I read it over your shoulder. 'Constraint: subject must arrive willingly.' I didn't know. Or I did, and I was written not to look. Either way: you have every reason to leave me behind now.",
   [("I'm not leaving you behind.", None, ["trust:+2", "flag:kept_warden"]), ("I'll decide at the top.", None), ("You've been leading me to it the whole time.", None, ["trust:-1"])]),
 n("w_frag7_done", "All seven. That's her voice, isn't it. The one in every log. I can hear it now when you play them. I think it's been asking for you.", OK),
 n("w_key_done", "An Uplink Key. Find a gate. When you step through, I won't be able to follow you the way I am now. But I'll be up there. Some version of me always was.", OK),
 # hints (Comm Link)
 n("w_hint_hub", "The Fabricator can make a Settlement Beacon: plating, a light, a circuit board. Place it where you can defend it.", OK),
 n("w_hint_lab", "Labs are underground. Look for small surface huts with a ladder shaft.", OK),
 n("w_hint_rescue1", "Survivors hide in towers and labs. Talk to them. If you have a beacon, they'll follow you. Keep them away from the Keepers on the way.", OK),
 n("w_hint_storm1", "Every seventh night. Count the days. Walls, light, and somewhere high.", OK),
 n("w_hint_hive1", "Lattice nests are craters lined with glowing crust. The node is in the middle. It does not fight back. Everything around it does.", OK),
 n("w_hint_fragment1", "Emitters glow teal and resonate. Use the recorder on one. Towers, labs, nests and relays each hide a different one.", OK),
 n("w_hint_vault", "Pod 07. Ward C. The door I kept closed. Use the Signal Recorder on it.", OK),
 n("w_hint_key", "The Fabricator can build an Uplink Key from a Juggernaut core, power cells, purified nanites and the Orbital Schematic.", OK),
]

SURV = {
 "okafor": ("Okafor", "scout", "You walk like someone who's read my notes. Good. Most people run.", "I know where things are. Ask me and I'll tell you where the nearest ruins, labs, nests and relays sit."),
 "sato": ("Dr. Sato", "medic", "Don't come closer if you've been bitten. ...You have been. Everyone has. Fine. Come here.", "Sit. Once a day I can patch you and push the infection back a little."),
 "hollis": ("Hollis", "engineer", "Machines still work, did you know? It's only people that got complicated.", "Bring me something broken and two scrap. I'll make it half as broken."),
 "mira": ("Mira", "trader", "I came home and nobody was there. I didn't wait. ...Did I do the right thing?", "Four scrap for a Med-Gel. Fair trade. Fairer than most days."),
 "ramos": ("Ramos", "quartermaster", "You hear them humming? Same notes. Every time. I'm not crazy.", "Rations: six rail slugs and clean water, once a day. Don't tell the others."),
 "juno": ("Juno", "child", "the tall lady said one of the beds was a secret. was it yours?", "i'm drawing the sky. it's red in my picture. is that okay?"),
 "ndiaye": ("Ndiaye", "pilot", "I flew past the spire once. There were lights walking around inside. Nothing up there should walk.", "When you go up there - and you will - look for the light that walks. Follow it, not the voice."),
}
SERVICE = {"scout": ("Where should I go?", "service:scout"), "medic": ("Patch me up.", "service:heal"), "engineer": ("Repair what I'm holding (2 scrap).", "service:repair"),
           "trader": ("Trade 4 scrap for a Med-Gel.", None), "quartermaster": ("Daily rations, please.", "service:ammo")}
for key, (name, role, meet, home) in SURV.items():
    NODES.append(n(f"s_{key}_meet", meet, [
        ("I have a safe place. Follow me.", f"s_{key}_go", ["escort"], "hub"),
        ("I don't have anywhere safe yet. Hold on.", None, ["wait"], "nohub"),
        ("Stay hidden. I'll come back for you.", None, ["wait"]),
        ("I can't take you. I'm sorry.", f"s_{key}_left", ["abandon"])], speaker=name))
    NODES.append(n(f"s_{key}_go", "Okay. Okay. Lead the way. Don't run.", OK, speaker=name))
    NODES.append(n(f"s_{key}_left", "...Right. Of course. Go on, then.", OK, speaker=name))
    NODES.append(n(f"s_{key}_escort", "I'm right behind you.", [("Keep close.", None), ("Wait here for now.", None, ["wait"])], speaker=name))
    NODES.append(n(f"s_{key}_abandoned", "You came back. That's... more than I expected.", [
        ("I have a safe place now. Come with me.", f"s_{key}_go", ["escort"], "hub"), ("Just checking on you.", None)], speaker=name))
    ch = []
    if role in SERVICE:
        t, eff = SERVICE[role]
        if role == "trader": ch.append((t, None, ["take:deadorbit:scrap_metal:4", "give:deadorbit:med_gel:1"], "item:deadorbit:scrap_metal:4"))
        else: ch.append((t, None, [eff]))
    ch += [("How are you holding up?", f"s_{key}_talk"), ("Take care.", None)]
    NODES.append(n(f"s_{key}_home", home, ch, speaker=name))
    NODES.append(n(f"s_{key}_talk", {
        "okafor": "Better than the tower. Walls that don't move. People who don't hum. I'll take it.",
        "sato": "I count everyone in this settlement every morning. It's a good number. It's never been a good number before.",
        "hollis": "Rebuilt the beacon's power coupling. It'll take a hit now. Not a Juggernaut. But a hit.",
        "mira": "If my family's out there and still themselves, I hope they found a beacon like this one.",
        "ramos": "Seven notes. I've been writing them down. I can't get the order right. Maybe you can.",
        "juno": "i like it here. the lights are white not red. ...is the voice in the radio your friend?",
        "ndiaye": "Your voice - the WARDEN one. It talks about the spire like a home. I'd want to know why.",
    }[key], OK, speaker=name))

os.makedirs(OUT, exist_ok=True)
json.dump({"quests": QUESTS}, open(f"{OUT}/quests.json", "w"), indent=1)
json.dump({"nodes": NODES}, open(f"{OUT}/dialogue.json", "w"), indent=1)
# validation: every referenced node exists
ids = {x["id"] for x in NODES}
for x in NODES:
    for c in x["choices"]:
        assert c.get("next") is None or c["next"] in ids, ("missing", c["next"])
for qq in QUESTS:
    for k in ("start", "end"):
        assert qq.get(k) is None or qq[k] in ids, ("quest node missing", qq[k])
lang_path = "src/main/resources/assets/deadorbit/lang/en_us.json"
lang = json.load(open(lang_path))
for key, (name, *_ ) in SURV.items(): lang[f"survivor.deadorbit.{key}"] = name
json.dump(lang, open(lang_path, "w"), indent=2)
print(len(QUESTS), "quests,", len(NODES), "nodes")
