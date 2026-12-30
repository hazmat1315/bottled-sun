"""title screen art: a night valley with the works on the horizon, projected onto the six panorama faces; plus the logo"""
import numpy as np, os, random
from PIL import Image,ImageDraw,ImageFilter
O="overrides/kubejs/assets/minecraft/textures/gui/title/"; os.makedirs(O+"background",exist_ok=True)
rng=np.random.default_rng(9); random.seed(9)
W,H=1536,768                      # equirectangular, deliberately chunky
im=np.zeros((H,W,3)); el=np.linspace(90,-90,H)[:,None]; az=np.linspace(-180,180,W,endpoint=False)[None,:]
def mix(a,b,t): t=np.clip(t,0,1)[...,None]; return np.array(a)*(1-t)+np.array(b)*t
sky=mix((58,34,52),(9,12,30),(np.broadcast_to(el,(H,W))+2)/48)
g=np.exp(-(((az+0)/34)**2+((el-1)/15)**2)); sky=sky+np.array((190,96,30))[None,None]*g[...,None]*.95
im[:]=sky
for _ in range(900):
    y=rng.integers(0,int(H*.47)); x=rng.integers(0,W); k=rng.random(); im[y,x]=im[y,x]*.4+np.array((200,210,235))*(.35+.65*k)*(.6)
def ridge(base,amp,col,seed,step):
    r=np.random.default_rng(seed); n=W//step+1; h=np.zeros(W)
    for o in range(1,6):
        ph=r.random()*6.28; h+=np.sin(np.arange(W)/W*2*np.pi*(o*3+r.integers(1,3))+ph)/o
    h=base+amp*np.round(h*step/2)/(step/2)
    top=((90-h)/180*H).astype(int)
    for x in range(W): im[top[x]:,x]=col
    return top
ridge(7,2.6,(36,30,50),3,8); ridge(3.6,1.9,(24,22,40),5,8)
gt=ridge(-.2,.7,(13,14,26),8,8)
hz=H//2
def rect(x0,x1,y0,y1,c):
    for x in range(int(x0),int(x1)): im[max(0,int(y0)):int(y1),x%W]=c
cx=W//2; dk=(10,11,20); dk2=(15,16,28)
def tower(x,w,h):
    for i in range(h):
        t=i/h; hw=w*(1-.42*np.sin(min(1,t*1.25)*np.pi/2)+.10*max(0,t-.8)*5); hw=int(hw//2*2); rect(x-hw//2,x+hw//2,hz-i-1,hz-i,dk2 if (i//6)%2 else dk)
    rect(x-w*.30,x+w*.30,hz-h-2,hz-h,(28,26,40))
    r=np.random.default_rng(x)
    for k in range(16):                         # steam
        yy=hz-h-6-k*7; s=8+k*2.6; xx=x+k*4+r.integers(-4,5)
        Y,X=np.ogrid[:H,:W]; m=((X-xx)**2/s**2+(Y-yy)**2/(s*.6)**2)<1; im[m]=im[m]*.72+np.array((92,76,92))*.28
tower(cx-150,72,82); tower(cx-240,60,66)
for x,w,h in((cx-90,46,26),(cx-40,60,40),(cx+30,84,30),(cx+120,50,46),(cx+176,90,24),(cx-300,40,18),(cx+280,34,16)): rect(x,x+w,hz-h,hz+4,dk)
for x,h in((cx+100,74),(cx+112,88),(cx+186,60),(cx-28,70)):
    rect(x,x+7,hz-h,hz,dk2); rect(x-1,x+8,hz-h-2,hz-h,(40,36,50))
for i in range(5): rect(cx+30+i*17,cx+30+i*17+9,hz-38+i%2,hz-30,dk)
for _ in range(90):
    x=random.choice([(cx-90,46,26),(cx-40,60,40),(cx+30,84,30),(cx+120,50,46),(cx+176,90,24)]); xx=x[0]+2+random.randrange(0,x[1]-4)//4*4; yy=hz-x[2]+4+random.randrange(0,max(1,x[2]-8))//4*4
    rect(xx,xx+2,yy,yy+2,(255,186,84) if random.random()<.75 else (120,200,230))
# the jar on the headland, front and centre-right
jx,jy=cx+4,hz-58; Y,X=np.ogrid[:H,:W]; d=np.sqrt((X-jx)**2+(Y-jy)**2)
im+=np.array((255,150,50))[None,None]*np.exp(-(d/46)**2)[...,None]*.8
im[d<13]=(255,178,66); im[d<9]=(255,216,120); im[d<5]=(255,248,222)
ring=(np.abs(X-jx)<20)&(np.abs(Y-jy)<20)&((np.abs(np.abs(X-jx)-19)<1.2)|(np.abs((Y-jy)-19)<1.2)|((np.abs((Y-jy)+19)<1.2)&(np.abs(X-jx)>7)))
im[ring]=im[ring]*.35+np.array((190,226,238))*.65
rect(jx-8,jx-6,jy-28,jy-19,(170,206,220)); rect(jx+6,jx+8,jy-28,jy-19,(170,206,220)); rect(jx-7,jx+7,jy-36,jy-28,(142,94,54)); rect(jx-3,jx+3,jy+20,hz,(28,26,40))
# ground: road and grass texture
for y in range(hz+4,H):
    t=(y-hz)/(H-hz); n=rng.integers(-3,4,(W//8+1)).repeat(8)[:W]; im[y]=np.clip(np.array((14,16,26))[None]*(1+.7*t)+n[:,None]+np.array((60,30,10))[None]*np.exp(-((np.arange(W)-cx)/(60+300*t))**2)[:,None]*(.6-.5*t),0,255)
im=np.clip(im,0,255).astype(np.uint8); Image.fromarray(im).save("title_equirect.png"); im=np.roll(im,W//2,axis=1)
N=512; a=np.linspace(-1,1,N); U,V=np.meshgrid(a,a)
def face(vx,vy,vz):
    r=np.sqrt(vx**2+vy**2+vz**2); la=np.degrees(np.arcsin(vy/r)); lo=np.degrees(np.arctan2(vx,vz)); return im[np.clip(((90-la)/180*H).astype(int),0,H-1),((lo+180)/360*W).astype(int)%W]
F=[(U,-V,np.ones_like(U)),(np.ones_like(U),-V,-U),(-U,-V,-np.ones_like(U)),(-np.ones_like(U),-V,U),(U,np.ones_like(U),V),(U,-np.ones_like(U),-V)]
for i,f in enumerate(F): Image.fromarray(face(*f)).save(O+f"background/panorama_{i}.png")
# logo (vanilla layout: 1024x256 sheet, logo in the top 176 rows)
FONT={"B":["1110","1001","1110","1001","1110"],"O":["0110","1001","1001","1001","0110"],"T":["11111","00100","00100","00100","00100"],"L":["1000","1000","1000","1000","1111"],"E":["1111","1000","1110","1000","1111"],"D":["1110","1001","1001","1001","1110"],"S":["0111","1000","0110","0001","1110"],"U":["1001","1001","1001","1001","0110"],"N":["1001","1101","1011","1001","1001"]," ":["00"]*5}
def text(s,px):
    w=sum(len(FONT[c][0])+1 for c in s)-1; m=np.zeros((5,w),bool); x=0
    for c in s:
        for y,r in enumerate(FONT[c]):
            for i,b in enumerate(r): m[y,x+i]=b=="1"
        x+=len(FONT[c][0])+1
    return np.kron(m,np.ones((px,px),bool)).astype(bool)
L=Image.new("RGBA",(1024,256),(0,0,0,0)); q=np.array(L); m=text("BOTTLED SUN",16); h,w=m.shape; x0=(1024-w)//2; y0=46
def stamp(mask,x,y,colf):
    for j in range(mask.shape[0]):
        for i in range(mask.shape[1]):
            if mask[j,i] and 0<=y+j<176 and 0<=x+i<1024: q[y+j,x+i]=(*colf(j,i),255)
for k in range(14,0,-1): stamp(m,x0,y0+k,lambda j,i:(74,38,16) if k>2 else (120,62,22))
split=int(text("BOTTLED ",16).shape[1])
def col(j,i):
    e=j<h and (j==0 or not m[j-1,i] or j%16<2 and not m[max(0,j-2),i]); t=j/h
    if i<split: b=(206,226,234) if t<.5 else (166,192,204)
    else: b=(255,int(226-90*t),int(120-80*t))
    return tuple(min(255,int(v*(1.18 if e else 1))) for v in b)
stamp(m,x0,y0,col); Image.fromarray(q).save(O+"minecraft.png"); Image.new("RGBA",(512,64),(0,0,0,0)).save(O+"edition.png")
os.makedirs("overrides/kubejs/assets/minecraft/texts",exist_ok=True)
open("overrides/kubejs/assets/minecraft/texts/splashes.txt","w").write("\n".join(["Revision 9!","Thirty years away!","The factory must glow!","Do not eat the yellowcake!","Now with 100% more smog!","HR would like a word!","3.6 roentgen!","Mind the crater!","It was the pipes!","Ponder before you wander!","Losing is not fun here!","Always control rods first!","Overstressed? Same!","Now bottling daylight!","Technically a rivet gun!","Belts all the way down!","Also try going outside!","Delta P!","Is it still spinning?","Rated for one river!","Contains nuts and bolts!","Not a cloud, a cooling tower!","Certified by nobody!","Please do not name the arm!"])+"\n")
