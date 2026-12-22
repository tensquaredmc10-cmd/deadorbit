"""DEAD ORBIT procedural audio: every sound effect + 3 music tracks, synthesized from scratch.
Run from repo root: python3 tools/gen_sounds.py   (needs numpy, scipy, ffmpeg with libvorbis)"""
import json, os, subprocess, sys, tempfile
import numpy as np
from scipy import signal
from scipy.io import wavfile

SR = 44100
OUT = "src/main/resources/assets/deadorbit/sounds"
rng = np.random.default_rng(2491)
# The seven-note motif (same ratios as the Signal Recorder / Tone Fragment pitches)
MOTIF = [0.6, 0.75, 0.9, 0.67, 1.0, 1.2, 0.8]

# ---------------- DSP helpers ----------------
def t(d): return np.arange(int(SR * d)) / SR
def env(n, a=0.01, d=0.1, s=0.7, r=0.2):
    a, d, r = int(SR * a), int(SR * d), int(SR * r)
    sus = max(0, n - a - d - r)
    e = np.concatenate([np.linspace(0, 1, a, False), np.linspace(1, s, d, False), np.full(sus, s), np.linspace(s, 0, r)])
    return np.pad(e, (0, max(0, n - len(e))))[:n]
def bp(x, lo, hi, order=2):
    lo, hi = max(20, lo), min(SR / 2 - 100, hi)
    return signal.sosfilt(signal.butter(order, [lo, hi], "bandpass", fs=SR, output="sos"), x)
def lp(x, f, order=2): return signal.sosfilt(signal.butter(order, min(f, SR / 2 - 100), "lowpass", fs=SR, output="sos"), x)
def hp(x, f, order=2): return signal.sosfilt(signal.butter(order, max(20, f), "highpass", fs=SR, output="sos"), x)
def noise(n): return rng.standard_normal(n)
def phase(freq):  # freq: array or scalar per sample -> phase
    f = np.broadcast_to(freq, freq.shape if hasattr(freq, "shape") else (1,)).astype(float)
    return 2 * np.pi * np.cumsum(f) / SR
def osc(freq, n, shape="sine"):
    f = np.full(n, freq) if np.isscalar(freq) else freq
    ph = 2 * np.pi * np.cumsum(f) / SR
    if shape == "sine": return np.sin(ph)
    if shape == "saw": return 2 * ((ph / (2 * np.pi)) % 1) - 1
    if shape == "square": return np.sign(np.sin(ph))
    if shape == "tri": return 2 * np.abs(2 * ((ph / (2 * np.pi)) % 1) - 1) - 1
def glide(f0, f1, n, curve=1.0): return f0 + (f1 - f0) * np.linspace(0, 1, n) ** curve
def jitter(n, amt, rate=7):
    k = max(2, int(n / SR * rate) + 2)
    return 1 + amt * np.interp(np.arange(n), np.linspace(0, n, k), rng.standard_normal(k))
def mix(*xs):
    """Sum arrays of slightly different lengths (pads to the longest)."""
    n = max(len(x) for x in xs)
    return sum(np.pad(x, (0, n - len(x))) for x in xs)
def norm(x, peak=0.9):
    m = np.max(np.abs(x)) or 1
    return x / m * peak
def reverb(x, size=0.35, amount=0.25):
    ir_n = int(SR * size)
    ir = lp(noise(ir_n) * np.exp(-np.linspace(0, 6, ir_n)), 5000)
    wet = signal.fftconvolve(x, ir)
    dry = np.pad(x, (0, len(wet) - len(x)))
    return dry * (1 - amount) + norm(wet, np.max(np.abs(x)) or 1) * amount
def crush(x, bits=6, keep=4):
    q = np.round(x * 2 ** bits) / 2 ** bits
    return np.repeat(q[::keep], keep)[: len(x)]
def nanite(x, f=2600, amt=0.15):
    """Ring-modulated digital fizz - the Lattice's signature texture."""
    return x + amt * x * np.sin(phase(np.full(len(x), f)))

VOWELS = {"oh": (450, 800, 2500), "ah": (700, 1150, 2600), "uh": (550, 1000, 2400), "ee": (300, 2200, 3000), "aw": (600, 900, 2500)}
def voice(dur, f0, f1, vowel="uh", rough=0.35, breath=0.25, jit=0.04, a=0.05, r=0.25, curve=1.0, growl=0.0):
    n = int(SR * dur)
    f = glide(f0, f1, n, curve) * jitter(n, jit)
    src = osc(f, n, "saw") * (1 - breath) + noise(n) * breath
    if growl: src *= 1 + growl * osc(np.full(n, 30 + rng.uniform(-5, 5)), n, "sine")
    src += rough * noise(n) * np.abs(osc(f, n, "sine"))
    F = VOWELS[vowel]
    out = sum(bp(src, fr * 0.8, fr * 1.25) * g for fr, g in zip(F, (1.0, 0.6, 0.25)))
    return norm(out * env(n, a, 0.1, 0.8, r))

# ---------------- creature sound recipes ----------------
def keeper_hum(variant):
    n = int(SR * 2.6)
    note = 196 * MOTIF[variant % 7]
    f = note * (1 + 0.006 * np.sin(phase(np.full(n, 4.5))))
    x = osc(f, n) + 0.3 * osc(f * 2, n) + 0.12 * osc(f * 3.01, n)
    x = x * (0.75 + 0.25 * np.sin(phase(np.full(n, 0.8))))
    x = mix(x, 0.15 * voice(2.6, note, note * 0.98, "oh", 0.1, 0.4, 0.01))[:n]
    return reverb(nanite(x * env(n, 0.5, 0.3, 0.8, 0.8), 3100, 0.05), 0.5, 0.3)

def creature(kind, sfx, v):
    R = rng.uniform
    if kind == "keeper":
        P = {"idle": lambda: voice(R(1.2, 1.8), 90, 75, "oh", .3, .3, growl=.3), "hurt": lambda: voice(.45, 140, 95, "ah", .5, .2),
             "death": lambda: voice(1.6, 120, 55, "aw", .5, .3, curve=.6, growl=.4), "attack": lambda: voice(.5, 110, 140, "ah", .6, .2, growl=.5),
             "ability": lambda: voice(1.0, 80, 60, "oh", .4, .2, growl=.6)}
        return nanite(P[sfx](), 2400, .12)
    if kind == "burnout":
        P = {"idle": lambda: voice(R(.5, .8), 200, 230, "ah", .4, .4, .08), "hurt": lambda: voice(.3, 380, 300, "ee", .6, .3),
             "death": lambda: voice(.9, 420, 120, "ah", .6, .3, curve=.5), "attack": lambda: voice(.35, 300, 420, "ah", .7, .3),
             "ability": lambda: voice(1.2, 600, 900, "ee", .8, .45, .1)}
        return crush(nanite(P[sfx](), 3300, .2), 7, 2)
    if kind == "plated":
        clank = lambda d: norm(bp(noise(int(SR * d)), 1800, 6000) * np.exp(-np.linspace(0, 40, int(SR * d))) + 0.5 * osc(np.full(int(SR * d), 830), int(SR * d)) * np.exp(-np.linspace(0, 12, int(SR * d))))
        P = {"idle": lambda: mix(voice(1.4, 70, 65, "oh", .4, .25, growl=.5), .3 * np.pad(clank(.3), (int(SR * .5), int(SR * .6)))),
             "hurt": lambda: mix(np.pad(clank(.35), (0, int(SR * .2))), .6 * voice(.55, 100, 80, "uh", .5, .2)),
             "death": lambda: mix(voice(1.5, 90, 40, "aw", .5, .3, growl=.6), .5 * np.pad(clank(.5), (int(SR * .9), int(SR * .1)))),
             "attack": lambda: mix(voice(.5, 90, 120, "ah", .6, .2), .5 * np.pad(clank(.2), (int(SR * .25), int(SR * .05)))),
             "ability": lambda: clank(.6)}
        return P[sfx]()
    if kind == "spitter":
        gurgle = lambda d: norm(bp(noise(int(SR * d)), 200, 900) * (0.5 + 0.5 * np.sin(phase(np.full(int(SR * d), 14)))) * env(int(SR * d), .05, .1, .8, .2))
        spit = lambda: norm(np.concatenate([gurgle(.35), hp(noise(int(SR * .25)), 2500) * np.exp(-np.linspace(0, 10, int(SR * .25)))]))
        P = {"idle": lambda: gurgle(1.2) * .7 + voice(1.2, 120, 100, "uh", .3, .4) * .4, "hurt": lambda: voice(.4, 200, 140, "uh", .5, .4) + .5 * gurgle(.4),
             "death": lambda: gurgle(1.4) + voice(1.4, 150, 60, "aw", .5, .4, curve=.6) * .6, "attack": spit, "ability": spit}
        return nanite(P[sfx](), 1900, .1)
    if kind == "shrieker":
        def pulse():
            n = int(SR * 2.0)
            sweep = osc(glide(300, 1800, n, .7), n, "square") * .4 + osc(glide(150, 900, n, .7), n, "saw") * .4
            trem = 0.5 + 0.5 * np.sign(np.sin(phase(np.full(n, 9))))
            return reverb(norm(bp(sweep * trem, 200, 6000) * env(n, .05, .2, .9, .6)), .6, .35)
        P = {"idle": lambda: voice(1.3, 160, 150, "ee", .3, .5, .02) * .6, "hurt": lambda: voice(.5, 500, 380, "ee", .6, .4),
             "death": lambda: voice(1.6, 700, 90, "ee", .6, .4, curve=.4), "attack": lambda: voice(.4, 300, 420, "ah", .5, .3), "ability": pulse}
        return nanite(P[sfx](), 2900, .2)
    if kind == "leaper":
        P = {"idle": lambda: norm(bp(noise(int(SR * 1.0)), 2500, 7000) * (np.sin(phase(np.full(int(SR * 1.0), 22))) > .3)) * .5 + voice(1.0, 110, 100, "uh", .5, .6) * .4,
             "hurt": lambda: voice(.35, 320, 240, "ee", .6, .5), "death": lambda: voice(1.1, 260, 70, "aw", .6, .5, curve=.5),
             "attack": lambda: voice(.4, 200, 380, "ah", .7, .4), "ability": lambda: voice(.6, 180, 520, "ah", .8, .5, .1)}
        return nanite(P[sfx](), 3500, .12)
    if kind == "ghost":
        def shimmer(d):
            n = int(SR * d)
            x = sum(osc(np.full(n, f), n) * rng.uniform(.3, 1) for f in rng.uniform(1800, 4200, 6))
            return reverb(norm(x * (0.5 + 0.5 * np.sin(phase(np.full(n, 3)))) * env(n, .3, .2, .7, .5)) * .6, .8, .5)
        P = {"idle": lambda: shimmer(1.6), "hurt": lambda: crush(voice(.4, 260, 200, "ee", .4, .6), 5, 3), "death": lambda: mix(shimmer(1.2), voice(1.2, 200, 80, "oh", .4, .6) * .5),
             "attack": lambda: voice(.35, 240, 300, "ee", .4, .7), "ability": lambda: shimmer(.9)}
        return P[sfx]()
    if kind in ("drone_host", "security_drone"):
        def whir(d, f=180):
            n = int(SR * d)
            x = osc(f * jitter(n, .02, 3), n, "saw") * .5 + osc(np.full(n, f * 2.02), n, "square") * .2
            return norm(lp(x, 2500) * (0.7 + 0.3 * np.sin(phase(np.full(n, 30)))) * env(n, .05, .1, .9, .2))
        if kind == "security_drone":
            P = {"idle": lambda: whir(1.2, 240), "hurt": lambda: crush(whir(.3, 400), 5, 4), "death": lambda: crush(whir(.8, 300) * np.linspace(1, 0, int(SR * .8)), 4, 6),
                 "attack": lambda: whir(.3, 520), "ability": lambda: whir(.6, 600)}
            return P[sfx]()
        P = {"idle": lambda: voice(1.3, 85, 75, "oh", .3, .3) * .7 + whir(1.3) * .3, "hurt": lambda: voice(.45, 140, 100, "ah", .5, .2) + .3 * crush(whir(.45, 300), 5, 4),
             "death": lambda: voice(1.5, 110, 50, "aw", .5, .3), "attack": lambda: voice(.5, 110, 140, "ah", .6, .2),
             "ability": lambda: norm(np.concatenate([whir(.2, 120), whir(.6, 160) * np.linspace(.5, 1, int(SR * .6))]))}
        return nanite(P[sfx](), 2400, .1)
    if kind == "crawler":
        skitter = lambda d: norm(hp(noise(int(SR * d)), 3000) * (np.sin(phase(np.full(int(SR * d), 35))) > .6) * env(int(SR * d), .02, .1, .8, .1))
        P = {"idle": lambda: skitter(.7) * .6 + voice(.7, 220, 210, "ee", .4, .6) * .3, "hurt": lambda: voice(.25, 500, 400, "ee", .6, .5),
             "death": lambda: voice(.6, 480, 160, "ee", .6, .5, curve=.5), "attack": lambda: voice(.25, 380, 520, "ee", .7, .5), "ability": lambda: skitter(.5)}
        return nanite(P[sfx](), 3800, .15)
    if kind == "juggernaut":
        def servo(d, f0=60, f1=110):
            n = int(SR * d)
            return norm(lp(osc(glide(f0, f1, n), n, "saw") + .5 * osc(glide(f0 * 3, f1 * 3, n), n, "square"), 900) * env(n, .05, .1, .9, .2))
        def charge():
            n = int(SR * 1.6)
            x = servo(1.6, 40, 140) * .6 + lp(noise(n), 300) * np.linspace(.2, 1, n) * .8 + voice(1.6, 60, 90, "aw", .6, .3, growl=.8) * .6
            return norm(x)
        P = {"idle": lambda: voice(1.8, 55, 50, "oh", .4, .2, growl=.6) * .7 + servo(1.8, 50, 55) * .3, "hurt": lambda: voice(.6, 90, 70, "uh", .6, .2, growl=.7),
             "death": lambda: norm(mix(voice(2.2, 80, 30, "aw", .6, .3, curve=.5, growl=.8), servo(2.2, 120, 20) * .4)), "attack": lambda: voice(.6, 70, 110, "ah", .7, .2, growl=.8),
             "ability": charge}
        return P[sfx]()
    if kind == "hive_node":
        def pulse(d):
            n = int(SR * d)
            beat = sum(np.exp(-np.clip(t(d) - k, 0, None) * 18) * (t(d) >= k) for k in np.arange(0, d, .6))
            return norm(lp(noise(n), 160) * beat + .4 * osc(np.full(n, 48), n) * beat)
        P = {"idle": lambda: mix(pulse(2.4), .3 * keeper_hum(v)[: int(SR * 2.4)]), "hurt": lambda: norm(lp(noise(int(SR * .5)), 600) * env(int(SR * .5), .01, .1, .5, .3)),
             "death": lambda: norm(lp(noise(int(SR * 2)), 400) * np.exp(-np.linspace(0, 4, int(SR * 2))) + voice(2, 100, 30, "aw", .5, .5) * .5),
             "attack": lambda: pulse(.8), "ability": lambda: norm(pulse(1.4) + bp(noise(int(SR * 1.4)), 300, 1200) * np.linspace(0, 1, int(SR * 1.4)) * .5)}
        return nanite(P[sfx](), 1500, .1)
    if kind == "keeper_of_all":
        def choir(d, notes, vow="oh"):
            n = int(SR * d)
            return norm(sum(voice(d, 110 * m, 110 * m * 1.01, vow, .1, .3, .01, .3, .6) for m in notes))
        P = {"idle": lambda: reverb(mix(choir(3, [MOTIF[v % 7], MOTIF[(v + 2) % 7]]) * .6, keeper_hum(v)[: int(SR * 3)] * .4), 1.0, .4),
             "hurt": lambda: reverb(nanite(voice(.7, 220, 150, "ah", .5, .3), 2600, .3), .6, .3),
             "death": lambda: reverb(choir(3.5, [1.0, 1.2, 0.6], "ah") * np.linspace(1, 0, int(SR * 3.5)), 1.2, .5),
             "attack": lambda: reverb(voice(.8, 90, 140, "ah", .7, .3, growl=.8), .5, .3),
             "ability": lambda: reverb(norm(mix(choir(2, MOTIF[:3], "ee"), crush(choir(2, MOTIF[3:6]), 6, 2) * .5)), 1.0, .4)}
        return P[sfx]()
    raise KeyError(kind)

# ---------------- items / events / UI ----------------
def item_sound(key, v):
    if key == "shock_baton.hit":
        n = int(SR * .35)
        x = noise(n) * (rng.random(n) > .85) + .6 * osc(np.full(n, 120), n, "square")
        return norm(bp(x, 300, 8000) * np.exp(-np.linspace(0, 9, n)))
    if key == "rail_pistol.fire":
        n = int(SR * .7)
        zap = osc(glide(3200, 180, n, .25), n, "saw") * np.exp(-np.linspace(0, 7, n))
        crack = hp(noise(n), 1500) * np.exp(-np.linspace(0, 30, n))
        return reverb(norm(zap * .6 + crack + lp(noise(n), 200) * np.exp(-np.linspace(0, 12, n))), .4, .2)
    if key == "plasma_cutter.fire":
        n = int(SR * .8)
        x = bp(noise(n), 400, 5000) * (0.6 + 0.4 * np.sin(phase(np.full(n, 60)))) + .4 * osc(np.full(n, 95), n, "saw")
        return norm(x * env(n, .03, .1, .9, .2))
    if key == "scrambler.explode":
        n = int(SR * 1.4)
        boom = lp(noise(n), 250) * np.exp(-np.linspace(0, 5, n))
        emp = osc(glide(1800, 60, n, .3), n, "square") * np.exp(-np.linspace(0, 4, n)) * .5
        fizz = crush(bp(noise(n), 2000, 9000), 4, 3) * np.exp(-np.linspace(0, 3, n)) * .6
        return reverb(norm(boom + emp + fizz), .8, .3)
    if key == "signal_recorder.capture":
        d = 1.6; n = int(SR * d); x = np.zeros(n)
        for i, m in enumerate(MOTIF[:3]):
            s = int(SR * i * .18); k = n - s
            x[s:] += osc(np.full(k, 660 * m), k) * np.exp(-np.linspace(0, 5, k))
        return reverb(norm(nanite(x, 4000, .05)), .9, .4)
    if key == "med_gel.use":
        n = int(SR * .9)
        squelch = bp(noise(n), 300, 1500) * (0.5 + 0.5 * np.sin(phase(glide(6, 18, n))))
        hiss = hp(noise(n), 4000) * .3
        return norm((squelch + hiss) * env(n, .05, .2, .6, .3))
    raise KeyError(key)

def event_sound(key, v):
    if key == "signal_storm.start":
        n = int(SR * 4.5)
        siren = osc(400 + 250 * np.sin(phase(np.full(n, .7))), n, "saw")
        sub = osc(np.full(n, 38), n) * .8
        x = lp(siren, 2500) * .5 + sub + crush(bp(noise(n), 800, 4000), 4, 4) * .15
        return reverb(norm(x * env(n, .8, .3, .9, 1.2)), 1.5, .45)
    if key == "cryo_pod.open":
        n = int(SR * 2.0)
        hiss = bp(noise(n), 2000, 9000) * np.exp(-np.linspace(0, 3, n))
        thunk = lp(noise(n), 150) * np.exp(-np.linspace(0, 20, n))
        whine = osc(glide(900, 300, n), n) * np.exp(-np.linspace(0, 4, n)) * .3
        return reverb(norm(hiss + thunk * 2 + whine), .7, .3)
    raise KeyError(key)

def ui_sound(key, v):
    if key == "terminal.open":
        d = .45; n = int(SR * d); x = np.zeros(n)
        for i, f in enumerate((880, 1320, 990)):
            s = int(SR * i * .09); k = min(int(SR * .08), n - s)
            x[s:s + k] += osc(np.full(k, f), k, "square") * .3
        return norm(lp(x, 5000))
    if key == "warden.voice":
        d = .6; n = int(SR * d)
        carrier = osc(glide(520, 700 + 80 * v, n), n, "tri")
        x = carrier * (0.5 + 0.5 * np.sign(np.sin(phase(np.full(n, 11 + v)))))
        return reverb(norm(nanite(lp(x, 3500), 1800, .25) * env(n, .02, .1, .8, .2)), .3, .2)
    raise KeyError(key)

# ---------------- music ----------------
def put(buf, start, seg):
    """Add seg into buf at start, clipping at the end of buf."""
    if start >= len(buf): return
    k = min(len(seg), len(buf) - start)
    buf[start:start + k] += seg[:k]
def pad(freqs, d, det=0.004, cutoff=1800):
    n = int(SR * d)
    x = sum(osc(np.full(n, f * (1 + det * k)), n, "saw") for f in freqs for k in (-1, 0, 1))
    return lp(x, cutoff)
def stereo(l, r): return np.stack([l, r], 1)
def music_title():
    d = 96; n = int(SR * d); L = np.zeros(n); R = np.zeros(n)
    chords = [[55, 82.4, 110, 130.8], [49, 73.4, 98, 116.5], [41.2, 61.7, 82.4, 98], [46.2, 69.3, 92.5, 110]]
    for i in range(12):
        s = int(SR * i * 8); seg = pad(chords[i % 4], 9, cutoff=900 + 400 * np.sin(i)) * env(int(SR * 9), 2.5, .5, .8, 3)
        put(L, s, seg * .5); put(R, s, np.roll(seg, 300) * .5)
    # the motif, slow, as distant bells from 0:24
    for rep in range(4):
        for j, m in enumerate(MOTIF):
            s = int(SR * (24 + rep * 18 + j * 2.2)); k = int(SR * 3)
            if s + k > n: break
            bell = (osc(np.full(k, 440 * m), k) + .4 * osc(np.full(k, 440 * m * 2.76), k)) * np.exp(-np.linspace(0, 4, k)) * .18
            pan = (j % 3) / 2
            put(L, s, bell * (1 - pan)); put(R, s, bell * pan)
    wind = lp(noise(n), 500) * .08 * (0.6 + 0.4 * np.sin(phase(np.full(n, .05))))
    L += wind; R += np.roll(wind, 5000)
    for gs in (40, 70):  # distant groans
        g = voice(2.5, 80, 60, "oh", .3, .3) * .12; s = int(SR * gs)
        put(L, s, g * .4); put(R, s, g)
    L, R = reverb(L, 2.0, .35)[:n], reverb(R, 2.0, .35)[:n]
    fade = np.ones(n); fade[-SR * 6:] = np.linspace(1, 0, SR * 6); fade[:SR * 3] = np.linspace(0, 1, SR * 3)
    return stereo(norm(L * fade, .8), norm(R * fade, .8))
def drum(kind, k):
    if kind == "kick": return osc(glide(120, 40, k, .3), k) * np.exp(-np.linspace(0, 8, k))
    if kind == "snare": return (bp(noise(k), 1500, 7000) * .7 + osc(np.full(k, 190), k) * .3) * np.exp(-np.linspace(0, 14, k))
    return hp(noise(k), 7000) * np.exp(-np.linspace(0, 40, k)) * .4
def music_boss():
    bpm = 112; beat = 60 / bpm; bars = 40; d = bars * 4 * beat; n = int(SR * d)
    L = np.zeros(n); R = np.zeros(n); k = int(SR * .4)
    for b in range(bars * 4):
        s = int(SR * b * beat)
        for kind, off, gain in (("kick", 0, 1.0), ("hat", .5, .5)) + ((("snare", 0, .8),) if b % 2 else ()):
            ss = s + int(SR * off * beat)
            dd = drum(kind, k) * gain * .6; put(L, ss, dd); put(R, ss, dd)
    roots = [55, 55, 51.9, 49]
    for bar in range(bars):
        s = int(SR * bar * 4 * beat); seg_n = int(SR * 4 * beat)
        f = roots[bar % 4]
        bass = lp(osc(np.full(seg_n, f), seg_n, "saw") * (0.6 + 0.4 * (np.sin(phase(np.full(seg_n, bpm / 60 * 2))) > 0)), 500)
        bass = np.tanh(bass * 2.5) * .35
        put(L, s, bass); put(R, s, bass)
    # choir sings the motif over the second half
    for rep in range(3):
        for j, m in enumerate(MOTIF):
            s = int(SR * (d * .35 + rep * 7 * 2 * beat + j * 2 * beat))
            if s + int(SR * 2 * beat) >= n: break
            c = voice(2 * beat, 220 * m, 220 * m, "ah", .1, .25, .01, .1, .3) * .22
            put(L, s, c); put(R, s, c * .8)
    stab = crush(pad([110, 164.8, 207.7], d, cutoff=2500), 6, 2) * .05
    put(L, 0, stab); put(R, 0, stab)
    L, R = reverb(L, 1.2, .2)[:n], reverb(R, 1.2, .2)[:n]
    return stereo(norm(L, .85), norm(R, .85))
def music_storm():
    d = 80; n = int(SR * d)
    drone = lp(osc(np.full(n, 36.7), n, "saw") + osc(np.full(n, 36.9), n, "saw"), 300) * .6
    beat = np.zeros(n); hb = int(SR * .25)
    for s in np.arange(0, d, .85):
        for off in (0, .22):
            i = int(SR * (s + off))
            put(beat, i, drum("kick", hb) * (1 if off == 0 else .6))
    alarm = osc(700 + 120 * np.sign(np.sin(phase(np.full(n, .5)))), n, "square") * .04 * (np.sin(phase(np.full(n, .1))) > .6)
    static = crush(bp(noise(n), 1000, 5000), 4, 5) * .03
    x = mix(drone, beat * .5, alarm, static)[:n]
    for gs in range(6, 76, 9):
        g = voice(2.0, rng.uniform(70, 140), rng.uniform(50, 90), "aw", .4, .3) * .15; s = int(SR * gs)
        put(x, s, g)
    L, R = reverb(x, 1.5, .35)[:n], reverb(np.roll(x, 2000), 1.5, .35)[:n]
    return stereo(norm(L, .85), norm(R, .85))

# ---------------- export ----------------
def write(path, data, q=3):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    data = np.clip(data, -1, 1)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f: tmp = f.name
    wavfile.write(tmp, SR, (data * 32767).astype(np.int16))
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", tmp, "-c:a", "libvorbis", "-q:a", str(q), path], check=True)
    os.remove(tmp)

def main():
    sounds = json.load(open("src/main/resources/assets/deadorbit/sounds.json"))
    MOBS = ["keeper", "burnout", "plated", "spitter", "shrieker", "leaper", "ghost", "drone_host", "crawler", "juggernaut", "hive_node", "keeper_of_all", "security_drone", "lattice_conduit"]
    out = {}
    def entry(event, files, stream=False):
        out[event] = {"subtitle": sounds.get(event, {}).get("subtitle", f"subtitles.deadorbit.{event}"),
                      "sounds": [{"name": f"deadorbit:{f}", **({"stream": True} if stream else {})} for f in files]}
    for mob in MOBS:
        kind = "hive_node" if mob == "lattice_conduit" else mob
        for sfx in ("idle", "hurt", "death", "attack", "ability"):
            files = []
            for v in range(3 if sfx in ("idle", "hurt") else 2):
                x = creature(kind, sfx, v)
                f = f"entity/{mob}/{sfx}{v + 1}"
                write(f"{OUT}/{f}.ogg", norm(x, .85)); files.append(f)
            entry(f"entity.{mob}.{sfx}", files)
    hums = []
    for v in range(7):
        f = f"entity/keeper/hum{v + 1}"; write(f"{OUT}/{f}.ogg", norm(keeper_hum(v), .7)); hums.append(f)
    entry("entity.keeper.hum", hums)
    special = {"entity.burnout.scream": ("burnout", "ability"), "entity.shrieker.pulse": ("shrieker", "ability"), "entity.drone.detach": ("drone_host", "ability")}
    for ev, (k, s_) in special.items():
        files = []
        for v in range(2):
            f = f"{ev.replace('.', '/')}{v + 1}"; write(f"{OUT}/{f}.ogg", norm(creature(k, s_, v), .9)); files.append(f)
        entry(ev, files)
    for key in ("shock_baton.hit", "rail_pistol.fire", "plasma_cutter.fire", "scrambler.explode", "signal_recorder.capture", "med_gel.use"):
        files = []
        for v in range(2):
            f = f"item/{key.replace('.', '/')}{v + 1}"; write(f"{OUT}/{f}.ogg", norm(item_sound(key, v), .85)); files.append(f)
        entry(f"item.{key}", files)
    for key in ("signal_storm.start",):
        f = f"event/{key.replace('.', '/')}"; write(f"{OUT}/{f}.ogg", event_sound(key, 0)); entry(f"event.{key}", [f])
    f = "block/cryo_pod/open"; write(f"{OUT}/{f}.ogg", event_sound("cryo_pod.open", 0)); entry("block.cryo_pod.open", [f])
    for key in ("terminal.open", "warden.voice"):
        files = []
        for v in range(3 if key == "warden.voice" else 1):
            f = f"ui/{key.replace('.', '/')}{v + 1}"; write(f"{OUT}/{f}.ogg", ui_sound(key, v)); files.append(f)
        entry(f"ui.{key}", files)
    print("music...")
    write(f"{OUT}/music/dead_orbit_title.ogg", music_title(), 4); entry("music.dead_orbit_title", ["music/dead_orbit_title"], True)
    write(f"{OUT}/music/keeper_of_all.ogg", music_boss(), 4); entry("music.keeper_of_all", ["music/keeper_of_all"], True)
    write(f"{OUT}/music/signal_storm.ogg", music_storm(), 4); entry("music.signal_storm", ["music/signal_storm"], True)
    missing = [k for k in sounds if k not in out and not k.startswith("meta.")]  # meta.* comes from gen_meta_sounds.py
    assert not missing, missing
    json.dump(out, open("src/main/resources/assets/deadorbit/sounds.json", "w"), indent=2)
    lang_p = "src/main/resources/assets/deadorbit/lang/en_us.json"; lang = json.load(open(lang_p))
    for k in out:
        lang.setdefault(f"subtitles.deadorbit.{k}", k.split(".", 1)[1].replace("_", " ").replace(".", " - ").title())
    json.dump(lang, open(lang_p, "w"), indent=2)
    print(len(out), "sound events")

if __name__ == "__main__":
    main()
