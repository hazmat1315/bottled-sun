"""Makes the four sounds of Halden Collider as waves. Run: python3 tools/sounds.py (needs numpy and ffmpeg with libvorbis)"""
import numpy as np, subprocess, pathlib, tempfile, wave
RATE = 44100
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldencollider/sounds"; OUT.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(9)
def T(s): return np.arange(int(RATE * s)) / RATE
def noise(n, mid, width):
    f = np.fft.rfftfreq(n, 1 / RATE); x = np.fft.irfft(np.fft.rfft(rng.normal(size=n)) * np.exp(-((f - mid) / width) ** 2), n); return x / np.abs(x).max()
def sweep(t, f): return np.sin(2 * np.pi * np.cumsum(f) / RATE)
def write(name, x, vol=.7):
    x = (x / np.abs(x).max() * vol * 32767).astype("<i2"); out = OUT / (name + ".ogg")
    with tempfile.NamedTemporaryFile(suffix=".wav") as tmp:
        with wave.open(tmp.name, "wb") as w: w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE); w.writeframes(x.tobytes())
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", tmp.name, "-map_metadata", "-1", "-c:a", "libvorbis", "-q:a", "3", str(out)], check=True)
    print(name, out.stat().st_size, "bytes", round(len(x) / RATE, 2), "s")
# hum: a warm chord of whole cycles per two seconds, so the loop has no seam. The game plays it from half speed to one and a half
t = T(2); hum = sum(a * np.sin(2 * np.pi * f * t + p) for f, a, p in ((82, .5, 0), (82.5, .4, 1), (123, .34, 2), (164, .3, .5), (246, .16, 1), (328.5, .1, 2), (492, .05, 0), (656, .03, 1)))
hum *= 1 + .12 * np.sin(2 * np.pi * 4 * t) + .05 * np.sin(2 * np.pi * 9 * t); write("hum", hum + .05 * noise(t.size, 900, 500), .6)
# collide: a small bright crack, a bell that is slightly out of tune, and a shiver going up
t = T(1.6); x = noise(t.size, 3800, 2600) * np.exp(-t * 34) * .9
x += sum(a * np.sin(2 * np.pi * f * t) * np.exp(-t * d) for f, a, d in ((523, .5, 4), (787, .4, 5), (1052, .3, 6), (1571, .22, 7), (2637, .14, 9), (66, .9, 11)))
x += .16 * sweep(t, 1400 + 2400 * (1 - np.exp(-t * 6))) * np.exp(-t * 5) * np.minimum(1, t * 30); write("collide", x * np.minimum(1, t * 900))
# dump: everything winds down, then one heavy thud. No bang: nothing explodes
t = T(2.4); f = 40 + 620 * np.exp(-t * 2.6); x = (.5 * sweep(t, f) + .3 * sweep(t, f * 1.505) + .15 * sweep(t, f * 2.01)) * np.exp(-np.maximum(0, t - .9) * 4) * np.minimum(1, t * 60)
k = np.maximum(0, t - .85); hit = (t > .85) * np.exp(-k * 9); x += hit * (1.3 * np.sin(2 * np.pi * (62 * k + 3 * np.exp(-k * 20))) + .5 * noise(t.size, 220, 260)) + .25 * noise(t.size, 2600, 1800) * (t > .9) * np.exp(-k * 3.2)
write("dump", x * np.minimum(1, (t[-1] - t) * 12))
# form: motors, then four clamps closing one after another
t = T(1.9); x = .28 * sweep(t, 70 + 60 * np.minimum(1, t * 1.2)) * (t < 1.25) * np.minimum(1, t * 20) * np.minimum(1, np.maximum(0, 1.25 - t) * 12) + .12 * noise(t.size, 500, 300) * (t < 1.25)
for i, s in enumerate((.35, .62, .89, 1.25)):
    k = np.maximum(0, t - s); g = 1.0 if i < 3 else 2.2
    x += (t > s) * g * (np.exp(-k * 26) * noise(t.size, 1500, 900) * .5 + np.exp(-k * 14) * np.sin(2 * np.pi * (180 - i * 24) * k) * .5 + np.exp(-k * 9) * np.sin(2 * np.pi * (740 + 90 * i) * k) * .12)
write("form", x * np.minimum(1, (t[-1] - t) * 12))
