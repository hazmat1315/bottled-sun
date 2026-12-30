import re,json,sys
import cost as C
js=open("overrides/kubejs/server_scripts/55_factory.js").read()
O=[(int(u),[(p.split("|"),int(n),nm) for p,n,nm in re.findall(r"\['([^']+)', (\d+), '([^']+)'\]",x)]) for u,x in re.findall(r"\{ units: (\d+), parts: \[(.*?)\] \}",js)]
# rough income in raw units a minute: hand mining with ultimine, then a growing number of drills
INC=[60,90,150,260,320,380,450,600,750,900]
print("order  raw(medium)  per unit   minutes of income: easy medium hard impossible   | dearest part")
for i,(u,ps) in enumerate(O):
    c,w=C.solve(i+1); per=[]; 
    for ids,n,nm in ps:
        v=min((c[k]*n for k in ids if k in c),default=None); per.append((v if v is not None else -999,nm))
    s=sum(v for v,_ in per); print(f"{i+1}   {s*u:9.0f}   {s:7.1f}      "+"  ".join(f"{s*u*m/INC[i]:6.1f}" for m in(.5,1,1.5,2)),"  |",max(per), [n for v,n in per if v<0])
