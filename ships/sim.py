"""python3 ships/sim.py <ship> [seconds] [y] : build a ship in the air on the headless test server, let go of it and write down what it does"""
import sys,re,time,os; H=os.path.dirname(os.path.abspath(__file__)); sys.path[:0]=[H,os.path.dirname(H),os.path.join(os.path.dirname(H),"tools")]
from rcon import rcon; import ships
n=sys.argv[1]; secs=int(sys.argv[2]) if len(sys.argv)>2 else 20; Y=int(sys.argv[3]) if len(sys.argv)>3 else 150; X,Z=8,8
f=ships.SHIPS[n]
kw=dict(free=True)
if len(sys.argv)>4: kw['only']=int(sys.argv[4])
if len(sys.argv)>6: kw.update(eval('dict('+sys.argv[6]+')'))
try: B=f(**kw)
except TypeError: B=f()
late=lambda i: bool(re.search('gyro|wheel|link|rcs|thruster|'+"lever|bearing|trapdoor|ladder|seat|redstone|clutch",i))
rcon(["forceload add -16 -32 31 1248","sable remove @e","kill @e[type=!player]","forceload remove all"]+["forceload add -16 -32 31 1248"]); time.sleep(3)
rcon([f"fill {X-20} {y} {Z-30} {X+20} {y+9} {Z+30} air" for y in range(Y-4,Y+16,10)])
o=rcon([f"setblock {x+X} {y+Y} {z+Z} {i}" for (x,y,z),i in sorted(B.items(),key=lambda t:(late(t[1]),t[0][1]))]); bad=[a for a in o if "Changed" not in a]; print("blocks",len(B),"bad",bad[:4])
F='{Inventory:{item:{id:"minecraft:coal_block",count:16},index:0}}'
rcon([f"data merge block {x+X} {y+Y} {z+Z} {F}" for (x,y,z),i in B.items() if "portable_engine" in i]+[f'data merge block {x+X} {y+Y} {z+Z} {{Items:[{{Slot:0b,id:"minecraft:coal",count:64}}]}}' for (x,y,z),i in B.items() if "barrel" in i])
W='{CurrentStack:{id:"offroad:tire",count:1}}'
rcon([f'data merge block {x+X} {y+Y} {z+Z} {W}' for (x,y,z),i in B.items() if 'wheel_mount' in i])
if len(sys.argv)>5 and sys.argv[5]=='g': rcon([f"fill {X-21} {Y-3} -32 {X+21} {Y-2} 300 stone",f"fill {X-21} {Y-2} 301 {X+21} {Y-2} 460 stone"])
k=next(iter(B)); print(rcon([f"sable assemble connected {k[0]+X} {k[1]+Y} {k[2]+Z} 3000"])[0][:200])
last=None
for s in range(secs+1):
    i=rcon(["sable info @e"])[0]
    if s==0: print(i[:700])
    g=lambda w:[float(v) for v in re.findall(r"-?\d+\.?\d*(?:E-?\d+)?",re.search(w+r"[^:]*:(.*)",i)[1])]
    try: p,q,v=g("Position"),g("Orientation"),g("Linear")
    except Exception: print("gone",i[:200]); break
    a,b,c,w=q[:4]; import math
    pitch=math.degrees(math.asin(max(-1,min(1,2*(w*a-b*c))))); yaw=math.degrees(math.atan2(2*(a*c+w*b),1-2*(a*a+b*b))); roll=math.degrees(math.atan2(2*(a*b+w*c),1-2*(a*a+c*c)))
    if s%3==0 or s<3: print(f"{s:3d}s  pos {p[0]:7.1f} {p[1]:6.1f} {p[2]:7.1f}  speed {math.hypot(v[0],v[2]):5.1f} climb {v[1]:5.1f}  nose-down {pitch:5.1f} heading {yaw:6.1f} bank {roll:5.1f}")
    time.sleep(1)
print("tps",rcon(["tick query"])[0][:160]); rcon(["sable remove @e"])
