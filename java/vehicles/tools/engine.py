"""Draws the sounds of the submarine motor, the ship thrusters and the mining laser as waves: two second loops, every
partial fits a whole number of times so there is no click.
Run: python3 tools/engine.py   (needs numpy and ffmpeg with libvorbis)"""
import numpy as np, subprocess, pathlib, tempfile, wave
RATE = 44100; SECONDS = 2
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/haldensub/sounds"
t = np.arange(RATE * SECONDS) / RATE
rng = np.random.default_rng(3)
f = np.fft.rfftfreq(t.size, 1 / RATE)

def tone(*partials): return sum(a * np.sin(2 * np.pi * hz * t + p) for hz, a, p in partials)
def noise(middle, width):
    """Noise shaped in the frequency domain, so that it loops too."""
    n = np.fft.irfft(np.fft.rfft(rng.normal(size=t.size)) * np.exp(-((f - middle) / width) ** 2), t.size)
    return n / np.abs(n).max()
def lfo(hz, depth): return 1 + depth * np.sin(2 * np.pi * hz * t)

def write(name, x):
    x = (x / np.abs(x).max() * .7 * 32767).astype("<i2"); out = OUT / (name + ".ogg")
    with tempfile.NamedTemporaryFile(suffix=".wav") as tmp:
        with wave.open(tmp.name, "wb") as w:
            w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE); w.writeframes(x.tobytes())
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", tmp.name, "-map_metadata", "-1", "-c:a", "libvorbis", "-q:a", "3", str(out)], check=True)
    print("wrote", out, out.stat().st_size, "bytes")

write("engine", tone((55, .5, 0), (110, .33, 1), (165, .16, 2), (220, .10, .5), (331, .05, 1.5), (442, .03, 0)) * lfo(7, .16) + .22 * noise(260, 220) * lfo(3.5, .4))
write("thruster", .55 * noise(140, 160) + .35 * noise(600, 500) * lfo(2, .2) + .22 * tone((41, .6, 0), (82, .5, 1), (123.5, .25, 2)) * lfo(11, .1))
write("laser", tone((220, .4, 0), (222, .4, 1), (440, .25, 0), (663, .2, 2), (1320, .08, 0), (1326, .08, 1)) * lfo(30, .25) + .12 * noise(3200, 900))
