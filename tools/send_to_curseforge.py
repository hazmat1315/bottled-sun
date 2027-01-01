#!/usr/bin/env python3
"""Checks a pack zip and sends it to CurseForge. Run by .github/workflows/curseforge.yml.

    python3 tools/send_to_curseforge.py <folder with one zip> <tag>

Needs CURSEFORGE_TOKEN and CURSEFORGE_PROJECT_ID. Only uploads if UPLOAD is "true".
"""
import glob, json, os, re, sys, urllib.error, urllib.request, uuid, zipfile

SITE = os.environ.get("CURSEFORGE_SITE", "https://minecraft.curseforge.com")
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def stop(why):
    print("::error::" + why)
    sys.exit(1)


def call(path, data=None, kind=None):
    head = {"X-Api-Token": os.environ["CURSEFORGE_TOKEN"], "User-Agent": "bottled-sun-release", "Accept": "application/json"}
    if kind: head["Content-Type"] = kind
    try:
        with urllib.request.urlopen(urllib.request.Request(SITE + path, data, head), timeout=600) as r: return json.load(r)
    except urllib.error.HTTPError as e:
        said = e.read().decode("utf-8", "replace")[:600]
        stop(f"CurseForge said {e.code} to {path}: {said}" + (" (is the token right?)" if e.code in (401, 403) else ""))


def notes(version):
    """The part of the changelog that belongs to this version."""
    text = open(os.path.join(ROOT, "curseforge", "CHANGELOG.md"), encoding="utf-8").read()
    for part in re.split(r"(?m)^(?=# )", text):
        if re.match(r"# v?%s\s*$" % re.escape(version), part.split("\n", 1)[0]): return part.split("\n", 1)[1].strip()
    stop(f"curseforge/CHANGELOG.md has no part called '# {version}'. CurseForge wants a changelog with every file.")


def check_zip(path, version):
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        if "manifest.json" not in names: stop("manifest.json is not at the top of the zip, so this isn't a CurseForge pack.")
        m = json.loads(z.read("manifest.json"))
    if str(m.get("version", "")).lstrip("v") != version: stop(f"The zip says version {m.get('version')} and the release says {version}.")
    allow = os.path.join(ROOT, "curseforge", "allowed-jars.txt")
    ok = [l.strip() for l in open(allow, encoding="utf-8") if l.strip() and not l.startswith("#")] if os.path.exists(allow) else []
    jars = [os.path.basename(n) for n in names if n.startswith("overrides/") and n.endswith(".jar")]
    bad = [j for j in jars if j not in ok]
    if bad: stop("CurseForge turns down packs with these jars inside: " + ", ".join(bad) + ". Attach the zip that the CurseForge app exported, with our mods added from CurseForge.")
    return m


def version_ids(minecraft, loader):
    types = {t["id"]: t.get("slug", "") for t in call("/api/game/version-types")}
    every = call("/api/game/versions")
    major = "minecraft-" + "-".join(minecraft.split(".")[:2])
    mc = [v["id"] for v in every if v["name"] == minecraft and types.get(v["gameVersionTypeID"]) == major]
    ld = [v["id"] for v in every if v["name"].lower() == loader and "modloader" in types.get(v["gameVersionTypeID"], "")]
    if len(mc) != 1 or len(ld) != 1: stop(f"Could not find one id each for Minecraft {minecraft} and {loader}: {mc} {ld}")
    return mc + ld


def form(meta, path):
    line = uuid.uuid4().hex
    name = os.path.basename(path).replace('"', "")
    top = (f'--{line}\r\nContent-Disposition: form-data; name="metadata"\r\nContent-Type: application/json\r\n\r\n{json.dumps(meta)}\r\n'
           f'--{line}\r\nContent-Disposition: form-data; name="file"; filename="{name}"\r\nContent-Type: application/zip\r\n\r\n').encode()
    return top + open(path, "rb").read() + f"\r\n--{line}--\r\n".encode(), f"multipart/form-data; boundary={line}"


def main():
    folder, tag = sys.argv[1:3]
    version = tag.lstrip("v")
    zips = glob.glob(os.path.join(folder, "*.zip"))
    if len(zips) != 1: stop(f"The release needs exactly one zip attached, and it has {len(zips)}.")
    project = os.environ.get("CURSEFORGE_PROJECT_ID", "").strip()
    if not os.environ.get("CURSEFORGE_TOKEN") or not project:
        if os.environ.get("GITHUB_EVENT_NAME") == "release":
            print("::notice::CurseForge isn't set up yet, so nothing was sent. See curseforge/HOW-TO-UPLOAD.md."); return
        stop("Add the secret CURSEFORGE_TOKEN and the variable CURSEFORGE_PROJECT_ID first. See curseforge/HOW-TO-UPLOAD.md.")
    if not project.isdigit(): stop("CURSEFORGE_PROJECT_ID has to be the number from the project page.")
    pack = check_zip(zips[0], version)
    loader = next(l["id"] for l in pack["minecraft"]["modLoaders"] if l.get("primary", True)).split("-")[0].lower()
    early = os.path.exists("prerelease.txt") and open("prerelease.txt").read().strip() == "true"
    meta = {"changelog": notes(version), "changelogType": "markdown", "displayName": f"Bottled Sun {version}",
            "gameVersions": version_ids(pack["minecraft"]["version"], loader), "releaseType": "beta" if early else "release"}
    print(f"{os.path.basename(zips[0])}: {len(pack['files'])} mods, {meta['releaseType']}, game versions {meta['gameVersions']}, {len(meta['changelog'])} letters of changelog")
    if os.environ.get("UPLOAD") != "true": print("::notice::Everything checks out. Nothing was uploaded, because this was only a check."); return
    body, kind = form(meta, zips[0])
    print(f"::notice::Sent. CurseForge file number {call(f'/api/projects/{project}/upload-file', body, kind)['id']}. They check it before it goes live.")


if __name__ == "__main__":
    main()
