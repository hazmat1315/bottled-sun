import json,sys,urllib.request,time,os
UA={"User-Agent":"Mozilla/5.0 modpack-builder"}
def j(u):
    for i in range(4):
        try: return json.load(urllib.request.urlopen(urllib.request.Request(u,headers=UA),timeout=40))
        except urllib.error.HTTPError as e:
            if e.code in(404,403,400): raise
            time.sleep(2+i*2)
        except Exception: time.sleep(2+i*2)
    raise RuntimeError(u)
C="cfcache.json"; cache=json.load(open(C)) if os.path.exists(C) else {}
def pid(slug):
    if slug in cache: return cache[slug]
    d=j("https://api.cfwidget.com/minecraft/mc-mods/"+slug); 
    if "id" not in d: raise RuntimeError("queued")
    cache[slug]=[d["id"],d["title"]]; json.dump(cache,open(C,"w")); return cache[slug]
def files(i):
    out=[]
    for p in range(6):
        d=j(f"https://www.curseforge.com/api/v1/mods/{i}/files?pageIndex={p}&pageSize=50&sort=dateCreated&sortDescending=true&removeAlphas=false&gameVersionId=11779")
        out+=d["data"]
        if len(out)>=d["pagination"]["totalCount"] or not d["data"]: break
    return out
def best(i):
    f=[x for x in files(i) if "1.21.1" in x["gameVersions"] and "NeoForge" in x["gameVersions"]]
    f.sort(key=lambda x:(x["releaseType"]==3,-x["id"])); return f[0] if f else None
if __name__=="__main__":
    from concurrent.futures import ThreadPoolExecutor
    def one(s):
        for t in range(3):
            try:
                i,ti=pid(s); b=best(i)
                return s,i,ti,(b["id"],b["fileName"],b["fileLength"],b["releaseType"],b["dateCreated"][:10]) if b else None
            except Exception as e: err=e; time.sleep(3)
        return s,None,"ERR "+str(err)[:80],None
    with ThreadPoolExecutor(3) as ex:
        for r in ex.map(one,sys.argv[1:]): print(*r)
