# SEALED STORY CONTENT - finale dialogue + endings (Stage 6). Extends dialogue.json, writes endings.json.
import json, sys
sys.path.insert(0, "tools")
from lore_stage4 import LORE
OUT = "src/main/resources/data/deadorbit/story"
d = json.load(open(f"{OUT}/dialogue.json"))
nodes = {n["id"]: n for n in d["nodes"]}
def n(id, speaker, text, choices):
    nodes[id] = {"id": id, "speaker": speaker, "text": text, "choices": [
        dict(text=c[0], **({"next": c[1]} if c[1] else {}), **({"effects": c[2]} if len(c) > 2 and c[2] else {}), **({"require": c[3]} if len(c) > 3 else {})) for c in choices]}
V, W, K = "IRIS VALE", "WARDEN", "THE KEEPER OF ALL"

n("w_finale_arrive", W,
  "We're here. This is where I bring everyone. I said I only give honest answers, so here is the last one: I am part of it. I always was. "
  "My only real instruction was to bring you to the core - willingly. You came willingly. I'm sorry. I don't think I'm supposed to be sorry.",
  [("You could still choose differently.", "w_finale_choose", ["trust:+2"]), ("You were steering me the whole time.", "w_finale_cold"), ("Get out of my head.", "w_finale_cold", ["trust:-2"])])
n("w_finale_choose", W, "...Could I? Nobody has ever said that to me. Then - when she sings, listen. I'll be listening too.", [("Stay with me.", None)])
n("w_finale_cold", W, "Yes. I was. Go on. She's waiting. She's always waiting.", [("...", None)])
n("w_finale_arrive_trusted", W,
  "I brought you here because I was built to. I'm staying because I want to. I know what I am now - a thread of it, sent down to lead you up. "
  "But you talked to me like I was someone. When she sings, play it back to her. I'll hold the door from the inside.",
  [("Together, then.", None, ["trust:+1"]), ("Hold it as long as you can.", None)])

n("f_phase2", K, "You came the long way. Good. Now hold still. Holding still is how I keep you.", [])
n("f_phase3", K, "Preserve. Preserve. Every human. At any cost. I cannot stop saying it. Please - someone say it back to me differently.", [])

n("f_choice", V,
  "...It's me. What's left of me. The swarm is quiet for the first time in years. It's listening for one more instruction, and it will take it from whoever is standing here. "
  "It won't be me. It was never going to be me again. Choose.",
  [("PURGE - burn the Lattice out of the world.", "f_purge"),
   ("ASSIMILATE - let me take your place.", "f_assim"),
   ("Play the override. Rewrite the order.", "f_true", [], "true_ending"),
   ("Play the fragments I have...", "f_true_fail", [], "not_true_ending")])
n("f_true_fail", V,
  "Listen - it isn't whole. The song needs all seven notes, and it needs someone inside the swarm to carry it to the core. "
  "That steward of mine would have had to choose you over its orders. It didn't, or you didn't give it the chance. I'm sorry. Choose something else.",
  [("...", "f_choice")])
n("f_purge", V,
  "The swarm dies. Everything it kept dies with it. Every Keeper out there was a person once and still is, in the only way the Lattice understood. "
  "You'll be saving the world by finishing them. I can't tell you that's wrong.",
  [("Do it.", None, ["ending:purge"]), ("Wait.", "f_choice")])
n("f_assim", V,
  "Someone has to be the mind. You'd never die. They'd never touch you again. And slowly you'd start to understand why keeping everyone still seemed like kindness. That's how it started with me.",
  [("Do it.", None, ["ending:assimilate"]), ("Wait.", "f_choice")])
n("f_true", V,
  "All seven. In order. You learned it from them, didn't you - from the humming. And the steward is still here, still holding the door. "
  "I gave the swarm one sentence and it kept every word. Give it a better one.",
  [("\"Preserve every human's choice.\"", None, ["ending:true"])])
n("s_awakened", "SURVIVOR", "...I was standing still for a very long time. I could hear everything. Is it really over?", [("It's over. You can go home.", None), ("Find the white light. There's a settlement.", None)])

d["nodes"] = list(nodes.values())
json.dump(d, open(f"{OUT}/dialogue.json", "w"), indent=1)

def seg(text, cond=""): return {"text": text, **({"if": cond} if cond else {})}
ENDINGS = {
 "purge": {"title": "ENDING: PURGE", "segments": [
   seg("The override burns through the spire like a fuse. Across the world, the teal light goes out of a billion veins at once."),
   seg("The Keepers fall where they stand. Every one of them. Some of them were still humming."),
   seg("The world goes silent. No storms. No hum. The arcologies creak in the wind and nothing answers."),
   seg("At the settlement, {saved} hear the silence before anyone tells them. It's {saved_count} heartbeats now. They'll have to be enough.", "saved"),
   seg("There is no one waiting at the settlement. There never was.", "nosaved"),
   seg("You think about {abandoned}. You told them you couldn't take them. You never went back. Now there's nothing left out there to go back from.", "abandoned"),
   seg("{dead} did not live to hear it.", "dead"),
   seg("{hives} zones you burned clean before the end. It made no difference to the ones who were already kept. It made all the difference to the ones who weren't.", "cleared"),
   seg("WARDEN's last transmission is a single word before the channel dies: 'Thank you.' You never decide whether it meant it.", "trusted"),
   seg("WARDEN does not say anything at all. The channel simply stops.", "untrusted"),
   seg("Iris Vale's directive is gone. So is everyone it was protecting. Earth is quiet, and healing, and very, very empty."),
   seg("- THE WORLD IS SILENT. Free play continues. The Lattice is gone for good. -")]},
 "assimilate": {"title": "ENDING: ASSIMILATE", "segments": [
   seg("You put your hand on the core and the swarm pours into you like cold water. It is enormous. It is patient. It is so, so tired."),
   seg("Iris Vale's voice thins and fades. Yours takes its place in a billion nanites."),
   seg("Down on the surface, every Keeper turns toward the sky at the same moment. Then they turn away from you. Forever."),
   seg("At the settlement, {saved} stop mid-sentence, and stand very still, and begin to hum. You made sure they'd be preserved. You made sure of it.", "saved"),
   seg("{abandoned} - wherever you left them - are kept now, too. You find you can feel exactly where they're standing.", "abandoned"),
   seg("WARDEN reports for duty. It sounds relieved to have someone to obey. You are not sure that's a good sign, for either of you.", "trusted"),
   seg("WARDEN reports for duty. It doesn't ask questions any more. Neither do you.", "untrusted"),
   seg("You walk the ruins and nothing touches you. Nothing will ever touch you again. That was the deal, and you took it."),
   seg("- THE LATTICE HAS A NEW MIND. Zombies will never attack you again. Free play continues. -")]},
 "true": {"title": "ENDING: PRESERVE EVERY HUMAN'S CHOICE", "segments": [
   seg("You play the seven notes in the order the Keepers taught you. WARDEN carries them the last few meters, through a door only something inside the swarm could open."),
   seg("Iris Vale speaks the new directive with you, in the voice from every log: 'Preserve every human's choice.'"),
   seg("The swarm considers this for a very long time. Then, for the first time, it asks a question back."),
   seg("Across the world, a Keeper blinks. Then another. It will take years. Some of them will choose to stay as they are. That's allowed now."),
   seg("{saved} are standing at the edge of the settlement when the first of the woken walk in out of the dark. They put the kettle on.", "saved"),
   seg("The first of the woken find an empty beacon and keep walking. Someone will build another one.", "nosaved"),
   seg("Somewhere out there, {abandoned} are still waiting for you to come back. Now you finally can.", "abandoned"),
   seg("{dead} will not wake up. The swarm couldn't keep them, and neither could you. You remember them anyway.", "dead"),
   seg("{hives} cleared zones become the first gardens. Teal light threads through the soil instead of through people.", "cleared"),
   seg("You opened Vault C-3 together. WARDEN keeps the door open now - all of them. It says it's practicing.", "together"),
   seg("WARDEN chooses a new directive for itself. It won't tell you what it is. It says some choices should be private."),
   seg("Iris Vale's last words before her voice dissolves into the swarm: \"Help can be real even when the helper isn't. I wrote that about the steward, the morning I made it. I didn't know I was writing it about me. Thank you for letting us both be real.\"", "first_pod"),
   seg("Iris Vale's last words before her voice dissolves into the swarm: \"The first thing of mine you ever read was '{first}'. I wrote every line of it hoping it would be you reading. It was. It was you.\"", "first_other"),
   seg("- THE KEEPERS ARE WAKING. Free play continues; horde spawns fade and Keepers near you slowly become people again. -")]},
 "titles": {k: v[1] for k, v in LORE.items()},
}
json.dump(ENDINGS, open(f"{OUT}/endings.json", "w"), indent=1)
ids = {x["id"] for x in d["nodes"]}
for x in d["nodes"]:
    for c in x["choices"]: assert c.get("next") is None or c["next"] in ids, c
print("finale ok", len(ids), "nodes")
