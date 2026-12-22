"""DEAD ORBIT meta-horror audio, synthesized from scratch (run after gen_sounds.py).
Run from repo root: python3 tools/gen_meta_sounds.py   (needs numpy, scipy, ffmpeg with libvorbis)
All mono so Minecraft can position them in 3D."""
import json, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
from gen_sounds import (SR, OUT, t, env, bp, lp, hp, noise, osc, glide, jitter, mix, norm, reverb, crush, nanite, voice, write)

rng = np.random.default_rng(707)

def fade(x, a=0.05, r=0.3):
    n = len(x); e = np.ones(n)
    ai, ri = int(SR * a), int(SR * r)
    e[:ai] = np.linspace(0, 1, ai); e[n - ri:] = np.linspace(1, 0, ri)
    return x * e

def whisper(v):
    """several breathy voices overlapping, some reversed - you can't quite make out the words"""
    d = 2.6 + 0.4 * v
    parts = []
    for k in range(4):
        vow = ["ah", "ee", "oh", "uh", "aw"][(v + k) % 5]
        seg = voice(0.5 + 0.5 * rng.random(), 110 + 40 * rng.random(), 90 + 30 * rng.random(), vow, rough=0.1, breath=0.97, jit=0.08, a=0.08, r=0.2)
        seg = bp(seg, 900, 6500) * (0.6 + 0.4 * rng.random())
        if k % 2: seg = seg[::-1]
        start = int(SR * (0.15 + 0.5 * k * rng.random()))
        buf = np.zeros(int(SR * d)); end = min(len(buf), start + len(seg)); buf[start:end] = seg[:end - start]
        parts.append(buf)
    x = mix(*parts)
    x = x * (1 + 0.5 * osc(np.full(len(x), 5.5), len(x)))          # tremble
    x = reverb(x, 1.2, 0.45)
    return norm(fade(x, 0.2, 0.6), 0.7)

def heartbeat():
    n = int(SR * 1.3); x = np.zeros(n)
    for start, amp in ((0.0, 1.0), (0.28, 0.7)):
        s = int(SR * start); k = t(0.22)
        thump = np.sin(2 * np.pi * glide(62, 34, len(k)) * k) * np.exp(-k * 22)
        thump = np.tanh(thump * 2.2) * amp
        x[s:s + len(thump)] += thump
    x = lp(x, 260) + 0.08 * lp(noise(n), 120) * env(n, 0.01, 0.1, 0.2, 0.4)
    return norm(x, 0.95)

def drone():
    d = 9; n = int(SR * d)
    x = (osc(np.full(n, 36.7), n) + 0.7 * osc(np.full(n, 37.4), n) + 0.4 * osc(np.full(n, 55.1), n, "tri")
         + 0.25 * lp(noise(n), 180) + 0.12 * bp(noise(n), 1400, 1900) * (0.5 + 0.5 * osc(np.full(n, 0.15), n)))
    x = nanite(x, 2200, 0.05)
    return norm(fade(x, 2.5, 3.0), 0.9)

def glitch(v):
    d = 0.45 + 0.2 * v; n = int(SR * d)
    tone = osc(glide(880 * (v + 1), 120, n, 0.4), n, "square") * 0.5
    x = crush(mix(tone, noise(n) * 0.6), bits=3 + v, keep=8 + 6 * v)
    gate = (osc(np.full(n, 23 + 9 * v), n, "square") > 0).astype(float)
    x = x * (0.35 + 0.65 * gate)
    # stutter: repeat a tiny slice
    sl = x[: int(SR * 0.04)]; x[: len(sl) * 4] = np.tile(sl, 4)[: len(sl) * 4]
    return norm(fade(x, 0.002, 0.05), 0.75)

def tinnitus():
    d = 6.5; n = int(SR * d)
    x = osc(np.full(n, 7350), n) * 0.5 + osc(np.full(n, 7362), n) * 0.3
    x = x * env(n, 1.5, 0.5, 0.9, 2.5)
    muffled = lp(noise(n), 90) * 0.15
    return norm(x + muffled, 0.35)

def sting():
    """the scare: a cluster of screaming voices rising + a hit"""
    d = 2.2; n = int(SR * d)
    voices = [voice(d, f, f * 1.9, vw, rough=0.55, breath=0.35, jit=0.06, a=0.01, r=0.9, curve=0.5, growl=0.6)
              for f, vw in ((180, "ah"), (191, "ee"), (243, "ah"), (322, "aw"), (97, "oh"))]
    x = mix(*voices)
    hit = np.zeros(n); k = t(0.6); hit[:len(k)] = np.tanh(4 * (np.sin(2 * np.pi * glide(90, 30, len(k)) * k) * np.exp(-k * 7)))
    x = mix(x, hit * 1.4, hp(noise(n), 3000) * env(n, 0.001, 0.2, 0.1, 0.8) * 0.6)
    x = np.tanh(nanite(x, 3100, 0.3) * 1.6)
    return norm(reverb(x, 0.9, 0.3), 0.98)

def breath():
    d = 3.2; n = int(SR * d); x = np.zeros(n)
    for s, inhale in ((0.0, True), (1.1, False), (2.0, True)):
        k = int(SR * 0.9); seg = bp(noise(k), 350 if inhale else 250, 2200 if inhale else 1400)
        e = np.sin(np.linspace(0, np.pi, k)) ** (1.5 if inhale else 0.8)
        i = int(SR * s); x[i:i + k] += (seg * e)[: max(0, min(k, n - i))]
    return norm(x * (1 + 0.2 * jitter(n, 0.3, 4)), 0.6)

def knock():
    n = int(SR * 1.6); x = np.zeros(n)
    for s in (0.0, 0.32, 0.64):
        k = t(0.12); hit = (np.sin(2 * np.pi * 170 * k) + 0.5 * np.sin(2 * np.pi * 420 * k)) * np.exp(-k * 45) + bp(noise(len(k)), 400, 2500) * np.exp(-k * 80) * 0.6
        i = int(SR * s); x[i:i + len(k)] += hit
    return norm(reverb(x, 0.5, 0.25), 0.9)

def chant():
    """the Keepers, together, almost saying something"""
    d = 4.5; vs = []
    for f in (73, 73.6, 110, 109.2, 146, 220):
        a = voice(d / 2, f, f * 0.98, "ah", rough=0.2, breath=0.3, jit=0.02, a=0.6, r=0.4)
        b = voice(d / 2, f * 0.98, f * 0.94, "oh", rough=0.2, breath=0.3, jit=0.02, a=0.3, r=1.0)
        vs.append(np.concatenate([a, b]))
    x = nanite(mix(*vs), 1800, 0.12)
    return norm(reverb(fade(x, 1.0, 1.2), 1.4, 0.5), 0.8)

def static():
    n = int(SR * 2.2)
    x = bp(noise(n), 500, 7000) * (0.6 + 0.4 * (rng.random(n) > 0.997).astype(float).cumsum() % 2)
    return norm(fade(crush(x, 5, 3), 0.05, 0.4), 0.55)

SOUNDS = {
    "meta.whisper": [("meta/whisper%d" % (v + 1), lambda v=v: whisper(v)) for v in range(4)],
    "meta.heartbeat": [("meta/heartbeat", heartbeat)],
    "meta.drone": [("meta/drone", drone)],
    "meta.glitch": [("meta/glitch%d" % (v + 1), lambda v=v: glitch(v)) for v in range(3)],
    "meta.tinnitus": [("meta/tinnitus", tinnitus)],
    "meta.sting": [("meta/sting", sting)],
    "meta.breath": [("meta/breath", breath)],
    "meta.knock": [("meta/knock", knock)],
    "meta.chant": [("meta/chant", chant)],
    "meta.static": [("meta/static", static)],
}
# captions only where they make it worse: a deaf player should still get "Knocking"
SUBTITLES = {"meta.knock": "Knocking", "meta.breath": "Breathing nearby"}

def main():
    path = "src/main/resources/assets/deadorbit/sounds.json"
    js = json.load(open(path))
    os.makedirs(f"{OUT}/meta", exist_ok=True)
    for ev, files in SOUNDS.items():
        names = []
        for f, fn in files:
            write(f"{OUT}/{f}.ogg", fn(), 4); names.append({"name": f"deadorbit:{f}"})
        e = {"sounds": names}
        if ev in SUBTITLES: e["subtitle"] = f"subtitles.deadorbit.{ev}"
        js[ev] = e
    json.dump(js, open(path, "w"), indent=2)
    lang_p = "src/main/resources/assets/deadorbit/lang/en_us.json"; lang = json.load(open(lang_p))
    for ev, s in SUBTITLES.items(): lang[f"subtitles.deadorbit.{ev}"] = s
    json.dump(lang, open(lang_p, "w"), indent=2)
    print(len(SOUNDS), "meta sound events")

if __name__ == "__main__":
    main()
