#!/usr/bin/env python3
"""Build and verify the Bottled Sun CurseForge-format modpack zip.

    python3 package.py      builds dist/Bottled-Sun-2.2.0.zip, reopens it, checks it

Reads mods.json, overrides/ and (for the checks) mods/ and client/. Changes nothing
outside dist/. Exits 1 if any check fails. Needs Node for the KubeJS texture check.
"""
import fnmatch, glob, html, json, os, re, shutil, subprocess, sys, tomllib, urllib.request, zipfile
from collections import Counter

NAME, VERSION, AUTHOR = "Bottled Sun", "2.2.0", "Halden Works"
MC, LOADER = "1.21.1", "neoforge-21.1.269"
ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "overrides")
OUT = os.path.join(ROOT, "dist", f"Bottled-Sun-{VERSION}.zip")
DIFFICULTY = "config/bottledsun_difficulty.json"
QUESTS = "overrides/config/ftbquests/quests/"
MIN_MB, MAX_MB = 1, 100

TEST_NAMES = ["zz_*", "dump.js", "*testcmd*", "*shadertest*"]
TEST_TEXT = re.compile(rb"testcmd|shadertest", re.I)
TEXT_EXT = (".js", ".json", ".toml", ".txt", ".snbt", ".cfg", ".properties", ".mcmeta", ".zs", ".mcfunction")
JUNK_FILES = [".DS_Store", "._*", "Thumbs.db", "*.log", "*.log.gz", "*.bak", "*.tmp", "*.swp", "*~", "*.pyc"]
JUNK_DIRS = {"cache", ".cache", "caches", "logs", "crash-reports", "__pycache__", "__MACOSX", ".git"}

failed = []


def check(name, ok, detail=""):
    print(f"{'PASS' if ok else 'FAIL'}  {name}" + (f": {detail}" if detail else ""))
    if not ok:
        failed.append(name)


def some(items, n=8):
    items = [str(i) for i in items]
    return "; ".join(items[:n]) + (f"; and {len(items) - n} more" if len(items) > n else "")


def why_excluded(rel, data):
    parts = rel.split("/")
    if any(fnmatch.fnmatchcase(parts[-1], p) for p in TEST_NAMES):
        return "test-only name"
    if any(d.lower() in JUNK_DIRS for d in parts[:-1]) or any(fnmatch.fnmatchcase(parts[-1], p) for p in JUNK_FILES):
        return "cache, log or junk"
    if rel.endswith(TEXT_EXT) and TEST_TEXT.search(data):
        return "MENTIONS TEST CODE"
    return None


# ---------------------------------------------------------------- mod details
def mod_info(ids):
    """Names and the third-party download setting. The endpoints cf.py uses do not expose
    that setting, so this asks the public api.curse.tools mirror. Only mod ids are sent."""
    req = urllib.request.Request("https://api.curse.tools/v1/mods", json.dumps({"modIds": ids}).encode(),
                                 {"User-Agent": "Mozilla/5.0 modpack-builder", "Content-Type": "application/json"})
    try:
        return {m["id"]: m for m in json.load(urllib.request.urlopen(req, timeout=60))["data"]}
    except Exception as e:
        print(f"WARN  mod details lookup failed ({e}); modlist.html will use file names")
        return {}


def modlist(mods, info):
    rows = []
    for m in mods:
        i = info.get(m["project"], {})
        url = (i.get("links") or {}).get("websiteUrl") or f"https://www.curseforge.com/projects/{m['project']}"
        by = ", ".join(a["name"] for a in i.get("authors") or [])
        label = i.get("name", m["name"]) + (f" (by {by})" if by else "")
        rows.append((label.lower(), f'<li><a href="{html.escape(url)}">{html.escape(label)}</a></li>'))
    return "<ul>\n" + "\n".join(r for _, r in sorted(rows)) + "\n</ul>\n"


# ---------------------------------------------------------------------- build
def build():
    with open(os.path.join(ROOT, "mods.json"), encoding="utf-8") as f:
        mods = json.load(f)
    info = mod_info([m["project"] for m in mods])
    manifest = {
        "minecraft": {"version": MC, "modLoaders": [{"id": LOADER, "primary": True}]},
        "manifestType": "minecraftModpack", "manifestVersion": 1,
        "name": NAME, "version": VERSION, "author": AUTHOR,
        "files": [{"projectID": m["project"], "fileID": m["file"], "required": True} for m in mods],
        "overrides": "overrides",
    }
    entries = {"manifest.json": json.dumps(manifest, indent=2).encode(), "modlist.html": modlist(mods, info).encode()}
    for base, dirs, names in os.walk(SRC):
        dirs.sort()
        for n in sorted(names):
            path = os.path.join(base, n)
            rel = os.path.relpath(path, SRC).replace(os.sep, "/")
            try:
                with open(path, "rb") as f:
                    data = f.read()
            except FileNotFoundError:
                print(f"WARN  {rel} vanished while packaging (is a test session running?)")
                continue
            reason = why_excluded(rel, data)
            if reason:
                print(f"SKIP  {rel} ({reason})")
                continue
            entries["overrides/" + rel] = data

    # Test sessions switch this file for a while, so the shipped copy is always written fresh.
    key = "overrides/" + DIFFICULTY
    try:
        on_disk = json.loads(entries.get(key, b"{}")).get("difficulty")
    except ValueError:
        on_disk = "unreadable"
    if on_disk != "medium":
        print(f"WARN  difficulty on disk was {on_disk!r}; shipping medium")
    entries[key] = b'{"difficulty":"medium"}\n'

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    part = OUT + ".part"
    with zipfile.ZipFile(part, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name, data in entries.items():
            zi = zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0))   # fixed date: same input, same zip
            zi.compress_type, zi.external_attr = zipfile.ZIP_DEFLATED, 0o644 << 16
            z.writestr(zi, data)
    os.replace(part, OUT)
    print(f"BUILT {OUT}\n")
    return mods, info


# --------------------------------------------------------------- verification
def mod_ids(jar):
    try:
        with zipfile.ZipFile(jar) as z:
            toml = tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode("utf-8", "replace"))
        return {m["modId"] for m in toml["mods"]}
    except (KeyError, OSError, zipfile.BadZipFile, tomllib.TOMLDecodeError):
        return None


def count_quests(text):
    """Number of objects directly inside the quests: [ ... ] list of a chapter."""
    start = re.search(r"^\s*quests: \[", text, re.M)
    if not start:
        return 0
    depth = n = 0
    for t in re.finditer(r'"(?:\\.|[^"\\])*"|[\[\]{}]', text[start.end():]):
        c = t.group()
        if c in "[{":
            n += depth == 0
            depth += 1
        elif c in "]}":
            if depth == 0:
                break
            depth -= 1
    return n


# Runs our startup scripts against stand-ins for KubeJS and records what each item and block draws with.
NODE = r"""
const vm = require('vm'), out = [], other = []
const any = () => new Proxy(function () {}, { get: (t, k) => k === Symbol.toPrimitive ? () => '' : any(), apply: () => any(), construct: () => any() })
const strs = a => a.flatMap(x => typeof x === 'string' ? [x] : x && typeof x === 'object' ? Object.values(x) : []).filter(s => typeof s === 'string' && s.includes(':'))
const builder = r => { const p = new Proxy({}, { get: (t, k) => (...a) => {
  if (/^texture/i.test(String(k))) r.textures.push(...strs(a))
  else if (/^(parent|parentModel|model)$/.test(String(k))) r.models.push(...strs(a))
  else if (k === 'modelGenerator' && typeof a[0] === 'function') a[0](p)
  return p } }); return p }
const registry = (kind, cb) => {
  if (kind !== 'item' && kind !== 'block') { other.push(kind); return }
  cb({ create: id => { const r = { id: id.includes(':') ? id : 'kubejs:' + id, kind, textures: [], models: [] }; out.push(r); return builder(r) } }) }
const StartupEvents = new Proxy({ registry }, { get: (t, k) => t[k] || any() })
const base = { StartupEvents, console: { log() {}, info() {}, warn() {}, error() {} } }
for (const k of ['Text', 'Java', 'Platform', 'JsonIO', 'Utils', 'Item', 'Block', 'Ingredient', 'NativeEvents', 'global', 'Color', 'ItemEvents', 'BlockEvents']) base[k] = any()
const ctx = vm.createContext(base)
for (const [name, src] of JSON.parse(require('fs').readFileSync(0, 'utf8'))) vm.runInContext(src, ctx, { filename: name })
console.log(JSON.stringify({ out, other }))
"""


def registered(z, names):
    scripts = [[n, z.read(n).decode()] for n in names if n.startswith("overrides/kubejs/startup_scripts/") and n.endswith(".js")]
    node = shutil.which("node")
    if not node:
        raise RuntimeError("Node is not installed, so the startup scripts cannot be read")
    p = subprocess.run([node, "-e", NODE], input=json.dumps(scripts), capture_output=True, text=True, timeout=60)
    if p.returncode:
        raise RuntimeError("startup script did not run: " + p.stderr.strip()[:400])
    d = json.loads(p.stdout)
    if d["other"]:
        print("WARN  textures not checked for registry types: " + ", ".join(sorted(set(d["other"]))))
    return d["out"]


def check_textures(z, names):
    assets = {n.removeprefix("overrides/kubejs/assets/") for n in names if n.startswith("overrides/kubejs/assets/")}
    missing, refs, outside = [], set(), set()

    def need(ref, kind, where):
        ns, path = ref.split(":", 1) if ":" in ref else ("minecraft", ref)
        full = f"{ns}/textures/{path}.png" if kind == "texture" else f"{ns}/models/{path}.json"
        refs.add(full)
        if full not in assets:
            if ns == "bottledsun":
                missing.append(f"{full} (needed by {where})")
            else:
                outside.add((full, where))

    models = sorted(a for a in assets if "/models/" in a and a.endswith(".json"))
    for a in models:
        try:
            m = json.loads(z.read("overrides/kubejs/assets/" + a))
        except ValueError:
            continue    # reported by the JSON check
        for t in (m.get("textures") or {}).values():
            t = t.get("sprite", "") if isinstance(t, dict) else t
            if t and not t.startswith("#"):
                need(t, "texture", a)
        if m.get("parent") and not m["parent"].removeprefix("minecraft:").startswith("builtin/"):
            need(m["parent"], "model", a)
    try:
        items = registered(z, names)
    except (RuntimeError, ValueError, subprocess.TimeoutExpired) as e:
        check("KubeJS items and blocks can be read", False, str(e))
        items = []
    else:
        check("KubeJS items and blocks can be read", bool(items), f"{len(items)} registered")
    for i in items:
        ns, path = i["id"].split(":", 1)
        for t in i["textures"]:
            need(t, "texture", i["id"])
        for m in i["models"]:
            need(m, "model", i["id"])
        if not i["textures"] and not i["models"] and f"{ns}/models/{i['kind']}/{path}.json" not in assets:
            need(f"{ns}:{i['kind']}/{path}", "texture", i["id"])
    # full texture paths written out in quests and scripts, such as the line diagrams
    for n in names:
        if n.endswith((".snbt", ".js")):
            for r in re.findall(r"bottledsun:(textures/[\w/.\-]+\.png)", z.read(n).decode("utf-8", "replace")):
                refs.add("bottledsun/" + r)
                if "bottledsun/" + r not in assets:
                    missing.append(f"bottledsun/{r} (needed by {n})")
    # anything borrowed from the game or another mod: look in the local jars
    if outside:
        found = set()
        for jar in glob.glob(os.path.join(ROOT, "client/versions", MC, "*.jar")) + glob.glob(os.path.join(ROOT, "mods/*.jar")):
            with zipfile.ZipFile(jar) as j:
                inside = set(j.namelist())
            found |= {f for f, _ in outside if "assets/" + f in inside}
        have_game = bool(glob.glob(os.path.join(ROOT, "client/versions", MC, "*.jar")))   # optional: a local copy of the game to check vanilla models
        missing += [f"{f} (needed by {w}, not in the game or any mod jar here)" for f, w in sorted(outside)
                    if f not in found and (have_game or not f.startswith("minecraft/"))]
    check("every texture and model we refer to exists", not missing and bool(refs),
          some(sorted(set(missing))) if missing else f"{len(refs)} references, {len(models)} of our own models")


def verify(mods, info):
    with zipfile.ZipFile(OUT) as z:
        bad = z.testzip()
        names = z.namelist()
        check("zip opens and is intact", bad is None and len(names) == len(set(names)), bad or f"{len(names)} files")

        broken = []
        jsons = [n for n in names if n.endswith(".json")]
        for n in jsons:
            try:
                json.loads(z.read(n).decode("utf-8"))
            except ValueError as e:
                broken.append(f"{n}: {e}")
        check("every .json is valid", not broken, some(broken) if broken else f"{len(jsons)} files")

        man = json.loads(z.read("manifest.json"))
        check("manifest header", man["minecraft"] == {"version": MC, "modLoaders": [{"id": LOADER, "primary": True}]}
              and man["manifestType"] == "minecraftModpack" and man["manifestVersion"] == 1 and man["overrides"] == "overrides"
              and (man["name"], man["version"], man["author"]) == (NAME, VERSION, AUTHOR), f"{NAME} {VERSION}, {MC}, {LOADER}")

        files = man["files"]
        pids, fids = [f["projectID"] for f in files], [f["fileID"] for f in files]
        whole = all(type(i) is int and i > 0 for i in pids + fids)
        dup = [i for ids in (pids, fids) for i, n in Counter(ids).items() if n > 1]
        check("mod ids are integers and unique", whole and not dup and bool(files) and len(files) == len(mods),
              f"duplicates {dup}" if dup else f"{len(files)} mods")
        not_ok = [m["name"] for m in mods if not m.get("ok")]
        check("mods.json has no failed downloads", not not_ok, some(not_ok))

        # duplicates between the manifest and the bundled jars, by file name and by the mod id inside
        bundled = [n for n in names if n.startswith("overrides/mods/") and n.endswith(".jar")]
        listed, owner, unread = {m["name"].lower() for m in mods}, {}, []
        for m in mods:
            jar = os.path.join(ROOT, "mods", m["name"])
            if not os.path.exists(jar):
                unread.append(m["name"])
            for i in mod_ids(jar) or ():
                owner[i] = m["name"]
        clash = []
        for b in bundled:
            with z.open(b) as f:
                ids = mod_ids(f)
            if ids is None:
                clash.append(f"{b} has no readable mod id")
            clash += [f"{b} is also {owner[i]}" for i in ids or () if i in owner]
            if os.path.basename(b).lower() in listed:
                clash.append(f"{b} is in the manifest")
        check("no mod is both listed and bundled", not clash and not unread,
              some(clash + [f"{u} is not in mods/, cannot compare" for u in unread]) or f"{len(bundled)} bundled")
        check("CC: Tweaked is bundled", any("cc-tweaked" in b for b in bundled), some(map(os.path.basename, bundled)))
        lacking = [d for d in ("config", "kubejs", "tacz", "mods") if not any(n.startswith(f"overrides/{d}/") for n in names)]
        check("config, kubejs, tacz and mods are included", not lacking, "missing " + ", ".join(lacking) if lacking else "")

        left = [n for n in names if n.startswith("overrides/") and why_excluded(n.removeprefix("overrides/"), z.read(n))]
        check("no test files, caches or logs", not left, some(left))
        diff = json.loads(z.read("overrides/" + DIFFICULTY)).get("difficulty")
        check("difficulty is medium", diff == "medium", diff)

        chapters = [n for n in names if n.startswith(QUESTS + "chapters/") and n.endswith(".snbt")]
        per = {n: count_quests(z.read(n).decode("utf-8")) for n in chapters}
        need = [f for f in ("data.snbt", "chapter_groups.snbt", "lang/en_us.snbt") if QUESTS + f not in names]
        empty = [os.path.basename(n) for n, c in per.items() if not c]
        check("quest files are present", bool(chapters) and not need and not empty,
              some([f"missing {f}" for f in need] + [f"no quests in {e}" for e in empty]) or f"{sum(per.values())} quests in {len(chapters)} chapters")
        dashes = []
        for n in names:
            if n.startswith(QUESTS) and n.endswith(".snbt"):
                for i, line in enumerate(z.read(n).decode("utf-8").splitlines(), 1):
                    if re.search(r"\u2014|\\u2014|&mdash;", line, re.I):
                        dashes.append(f"{n.removeprefix(QUESTS)} line {i}")
        check("no em dashes in quest text", not dashes, some(dashes))

        check_textures(z, names)

        rows = z.read("modlist.html").decode().count("<li>")
        check("modlist.html lists every mod", rows == len(files), f"{rows} entries")
    mb = os.path.getsize(OUT) / 2**20
    check("file size is sensible", MIN_MB <= mb <= MAX_MB, f"{mb:.2f} MB (allowed {MIN_MB} to {MAX_MB})")

    print()
    unknown = [m["name"] for m in mods if info.get(m["project"], {}).get("allowModDistribution") is None]
    if unknown:
        print(f"WARN  download setting unknown for {len(unknown)} mods: {some(unknown)}")
    blocked = [m for m in mods if info.get(m["project"], {}).get("allowModDistribution") is False]
    print(f"INFO  {len(blocked)} mods block third-party downloads. The CurseForge app handles them; Prism asks for a manual download:")
    for m in blocked:
        i = info[m["project"]]
        print(f"      {i['name']}: {i['links']['websiteUrl']}/files/{m['file']}")


if __name__ == "__main__":
    verify(*build())
    print(f"\n{'FAILED: ' + ', '.join(failed) if failed else 'ALL CHECKS PASSED'}")
    sys.exit(bool(failed))
