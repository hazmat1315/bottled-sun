"""python3 slice.py dim [z]: draw a side cut and a top view of generated chunks, from the test world"""
import sys,zlib,struct,io,os,glob,math
import nbtlib,numpy as np
from PIL import Image
dim=sys.argv[1]; Z=int(sys.argv[2]) if len(sys.argv)>2 else 0
P=f"server/world/dimensions/bottledsun/{dim}/region/"
COL={"air":(18,20,34),"cave_air":(18,20,34),"void_air":(18,20,34),"water":(30,70,130),"lava":(255,120,30),"stone":(120,120,120),"deepslate":(70,70,78),"tuff":(96,100,92),"blackstone":(42,36,44),"basalt":(74,74,80),"smooth_basalt":(66,66,74),"gravel":(130,124,120),"sand":(214,200,150),"clay":(150,156,170),"magma_block":(190,80,30),"bedrock":(30,30,30),"calcite":(220,220,214),"prismarine":(90,170,150),"mud":(60,56,60)}
def col(n):
    k=n.split(":")[1]
    if k in COL: return COL[k]
    h=hash(n)&0xffffff; r=__import__("random").Random(k); base=(230,90,200) if n.startswith("bottledsun") else (100,140,100); return tuple(max(0,min(255,b+r.randint(-50,50))) for b in base)
chunks={}
for f in glob.glob(P+"*.mca"):
    b=open(f,"rb").read()
    for i in range(1024):
        o=struct.unpack(">I",b[i*4:i*4+4])[0]; s,off=o&255,o>>8
        if not s: continue
        n,t=struct.unpack(">IB",b[off*4096:off*4096+5]); d=nbtlib.File.parse(io.BytesIO(zlib.decompress(b[off*4096+5:off*4096+4+n])))
        if str(d.get("Status"))!="minecraft:full": continue
        chunks[(int(d["xPos"]),int(d["zPos"]))]=d
print("full chunks",len(chunks))
def sec(d):
    for s in d["sections"]:
        if "block_states" not in s: continue
        p=[str(x["Name"]) for x in s["block_states"]["palette"]]; y=int(s["Y"])
        if len(p)==1: yield y,np.zeros((16,16,16),int),p; continue
        bits=max(4,(len(p)-1).bit_length()); per=64//bits; a=np.array(s["block_states"]["data"],dtype=np.int64).astype(np.uint64); m=(1<<bits)-1
        out=np.empty(len(a)*per,int)
        for k in range(per): out[k::per]=(a>>np.uint64(bits*k))&np.uint64(m)
        yield y,out[:4096].reshape(16,16,16),p
xs=[c[0] for c in chunks]; zs=[c[1] for c in chunks]; x0,x1,z0,z1=min(xs),max(xs),min(zs),max(zs); H=320
side=np.zeros((H,(x1-x0+1)*16,3),"uint8"); top=np.zeros(((z1-z0+1)*16,(x1-x0+1)*16,3),"uint8"); cnt={}; bio={}
for (cx,cz),d in chunks.items():
    ty=np.full((16,16),-99)
    for s in d["sections"]:
        for q in s.get("biomes",{}).get("palette",[]): bio[str(q)]=bio.get(str(q),0)+1
    for y,a,p in sec(d):
        if y<0 or y>=20: continue
        c=np.array([col(n) for n in p],"uint8")
        for i,n in enumerate(p):
            if n.startswith("bottledsun"): cnt[n]=cnt.get(n,0)+int((a==i).sum())
        if cz==Z>>4: 
            img=c[a[:,Z&15,:]]; side[H-(y*16+16):H-y*16,(cx-x0)*16:(cx-x0)*16+16]=img[::-1]
        sol=np.array([n.split(":")[1] not in("air","cave_air","void_air","water") for n in p])[a]
        lim=16 if dim!="underworks" else (16 if y<9 else 0)
        for h in range(lim):
            m=sol[h]; Y=y*16+h; up=m&(Y>ty); ty[up]=Y; sh=(0.45+0.55*Y/300); T=top[(cz-z0)*16:(cz-z0)*16+16,(cx-x0)*16:(cx-x0)*16+16]; T[up]=(c[a[h]][up]*sh).astype("uint8")
im=Image.new("RGB",(max(side.shape[1],top.shape[1])*2,(H+top.shape[0])*2+8),(0,0,0)); im.paste(Image.fromarray(side).resize((side.shape[1]*2,H*2),0),(0,0)); im.paste(Image.fromarray(top).resize((top.shape[1]*2,top.shape[0]*2),0),(0,H*2+8)); im.save(f"shots/slice_{dim}.png")
print(sorted(cnt.items(),key=lambda q:-q[1])[:20]); print(bio)
