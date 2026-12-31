"""python3 addmods.py id id ... : fetch and pin extra mods without touching what is already pinned"""
import json,sys
ids=[int(x) for x in sys.argv[1:]]; old=json.load(open("mods.json")); src=open("getmods.py").read()
new_ids=[i for i in ids if i not in {m["project"] for m in old}]
open("getmods.py","w").write(src.replace("1345066,287342","1345066,287342"+"".join(","+str(i) for i in new_ids if str(i) not in src)))
exec(src.split("with ThreadPoolExecutor")[0]); new=[one(i) for i in new_ids]
print([(x["name"],x["ok"]) for x in new]); json.dump(old+new,open("mods.json","w"),indent=1)
