import zipfile,glob,gzip,re,json
ids=set(json.load(open("server/kubejs/dump_ids.json"))["item"]); tiers={int(k):set(v) for k,v in json.load(open("data/tiers.json")).items()}
early=tiers[1]; from collections import defaultdict
leak=defaultdict(set); lootrefs=defaultdict(set)
for j in glob.glob("mods/*.jar"):
    z=zipfile.ZipFile(j)
    for n in z.namelist():
        if re.match(r"data/[^/]+/structures?/.*\.nbt$",n):
            d=z.read(n)
            try: d=gzip.decompress(d)
            except Exception: pass
            for m in set(re.findall(rb"[a-z_0-9]+:[a-z_0-9/]+",d)):
                m=m.decode()
                if m in ids and m not in early and not m.startswith("minecraft:"): leak[m].add(j.split("/")[1][:22])
for k,v in sorted(leak.items()): print(k,sorted(v)[:3])
