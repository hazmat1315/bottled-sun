"""CurseForge art: a cut through the whole game, from the Long Dark down to the Underworks. All drawn here."""
import numpy as np,math,random
from PIL import Image,ImageDraw,ImageFilter
def scene(W,H,cx,gy,sun=(.80,.20,.085),icon=False):
    rng=np.random.default_rng(7); random.seed(7)
    im=np.zeros((H,W,3),float); em=np.zeros((H,W,3),float)
    Y,X=np.mgrid[0:H,0:W].astype(float)
    # sky
    t=np.clip(Y/gy,0,1)[...,None]
    c=[(6,6,20),(22,16,52),(74,34,72),(196,92,62)]; seg=np.clip(t[...,0]*3,0,2.999); i=seg.astype(int); f=(seg-i)[...,None]; C=np.array(c,float)
    im[:]=C[i]*(1-f)+C[np.minimum(i+1,3)]*f
    for _ in range(W*H//520):
        x,y=rng.integers(0,W),rng.integers(0,int(gy*.62)); k=rng.random()**2; im[y,x]+=np.array((190,200,240))*(.25+.75*k)
    # dead suns of the Long Dark, a few relit
    for k,(sx,sy,r,lit) in enumerate([(.07,.12,9,0),(.16,.24,6,1),(.27,.09,5,0),(.93,.09,8,1),(.64,.07,5,0),(.96,.30,6,0)]):
        a,b=W*sx,H*sy; d=np.hypot(X-a,Y-b); m=d<r
        if lit:
            col=np.array([(120,220,255),(255,140,220)][k%3%2],float); im[m]=col*(1.1-.5*d[m]/r)[:,None]; em+=np.exp(-(d/(r*2.1))**2)[...,None]*col*.55
        else:
            sh=np.clip(((X-a)+(Y-b))/r*.5+.55,0,1); im[m]=(np.array((22,18,38))+np.array((34,24,54))*sh[m][:,None]); ring=(abs(d-r)<.8); im[ring]=im[ring]*.4+np.array((90,60,130))*.6
    # the real sun, half wrapped
    sx,sy,sr=W*sun[0],H*sun[1],H*sun[2]; d=np.hypot(X-sx,Y-sy); m=d<sr; im[m]=np.array((255,226,150)); em+=np.exp(-(d/(sr*2.4))**2)[...,None]*np.array((255,130,60))*(.8*np.clip((d-sr*1.12)/(sr*.12),.12,1))[...,None]
    for hx in range(-9,10):
        for hy in range(-9,10):
            px=sx+hx*sr*.27+(hy%2)*sr*.135; py=sy+hy*sr*.235
            if np.hypot(px-sx,py-sy)<sr*1.25 and px<sx+sr*.30:
                q=(abs(X-px)*.87+abs(Y-py)*.5<sr*.125)&(abs(Y-py)<sr*.115); im[q]=np.array((52,120,220)) if (hx+hy)%3 else np.array((96,190,255))
    # hills
    def ridge(base,amp,col,seed):
        r=np.random.default_rng(seed); h=np.zeros(W)
        for o in range(1,7): h+=np.sin(np.arange(W)/W*6.28*(o*1.3+r.random())+r.random()*6.28)/o
        top=(base-amp*h).round(); im[Y>=top[None,:]]=col; return top
    ridge(gy-H*.10,H*.028,(74,40,70),3); far=ridge(gy-H*.05,H*.02,(46,28,56),5)
    # camp fires in the hills
    for fx in(.035,.975): a=int(W*fx); b=int(far[a])-1; im[b-1:b+1,a-1:a+2]=(255,150,60); em+=np.exp(-(np.hypot(X-a,Y-b)/7)**2)[...,None]*np.array((255,110,40))*.8
    def rect(x0,y0,x1,y1,col):
        x0,y0,x1,y1=[int(round(v)) for v in(x0,y0,x1,y1)]; im[max(0,y0):max(0,y1),max(0,x0):max(0,x1)]=col
    dk=(26,22,36); mid=(40,34,50); hi=(66,54,68)
    lights=[]
    def shed(x,w,h,saw=False):
        rect(x,gy-h,x+w,gy,mid); rect(x,gy-h,x+1,gy,hi); rect(x+w-1,gy-h,x+w,gy,dk); rect(x,gy-h,x+w,gy-h+1,hi)
        if saw:
            for s in range(int(w//10)):
                for q in range(8): rect(x+s*10+q,gy-h-q*.6-1,x+s*10+q+1,gy-h,dk)
        for wy in range(int(gy-h+4),int(gy-4),6):
            for wx in range(int(x+3),int(x+w-3),5):
                if rng.random()<.62: im[wy:wy+2,wx:wx+2]=(255,196,96); lights.append((wx,wy))
    def stack(x,h,w=5):
        for q in range(int(h)): e=int(w/2+1.6*(1-q/h)); rect(x-e,gy-q-1,x+e,gy-q,dk if (q//7)%2 else mid)
        for s in range(26):
            a=x+s*1.9+3*math.sin(s*.8); b=gy-h-3-s*1.5; r=2.4+s*.36; m=np.hypot(X-a,(Y-b)*1.25)<r; im[m]=im[m]*(.72+.01*s)+np.array((150,112,120))*(.28-.01*s)
        im[int(gy-h-1),int(x)-1:int(x)+2]=(255,80,60)
    def tower(x,w,h):
        for q in range(int(h)): k=q/h; e=w*(1-.42*math.sin(min(1,k*1.25)*math.pi/2)+.5*max(0,k-.8))/2; rect(x-e,gy-q-1,x+e,gy-q,mid if (q//5)%2 else dk); rect(x-e,gy-q-1,x-e+1,gy-q,hi)
    s=H/270
    for x,h in((cx-170*s,62*s),(cx-154*s,50*s),(cx+150*s,70*s)): stack(x,h)
    tower(cx-122*s,44*s,56*s); tower(cx+112*s,38*s,48*s)
    shed(cx-205*s,30*s,26*s,True); shed(cx-104*s,46*s,30*s,True); shed(cx+52*s,40*s,34*s,True); shed(cx+128*s,60*s,24*s,True); shed(cx+186*s,30*s,38*s)
    # belts and pipes
    for y in(gy-14*s,gy-20*s): rect(cx-60*s,y,cx+54*s,y+2,(120,84,46)); rect(cx-60*s,y,cx+54*s,y+1,(170,122,64))
    for lx,ly in lights: em[ly-1:ly+3,lx-1:lx+3]+=np.array((90,52,14))
    # rocket and railgun shot
    rx=cx+212*s
    for q in range(int(150*s)): 
        a=int(rx-q*.34); b=int(gy-34*s-q)
        if 0<=b<H and 0<=a<W: im[b,a:a+1]=im[b,a:a+1]*.5+np.array((150,220,255))*.5
    # the Bottle
    bw,bh=30*s,66*s; bt=gy-bh; prof=[(0,.30),(.10,.30),(.12,.36),(.15,.27),(.26,.27),(.40,.92),(.48,1),(.97,1),(1,.96)]
    gl=(170,214,226)
    sunx,suny,sr2=cx,gy-22*s,13.5*s
    em+=np.exp(-(np.hypot(X-sunx,(Y-suny))/(62*s))**2)[...,None]*np.array((255,150,56))*.62
    for yy in range(int(bt),int(gy)):
        k=(yy-bt)/bh; w=np.interp(k,[p[0] for p in prof],[p[1] for p in prof])*bw
        a,b=int(cx-w),int(cx+w)
        if k<.115: im[yy,a:b]=(150,98,56) if yy%3 else (118,74,40); continue
        im[yy,a:b]=im[yy,a:b]*.62+np.array((255,170,84))*.24+np.array(gl)*.12
        im[yy,a:a+2]=gl; im[yy,b-2:b]=(110,160,180)
        if .5<k<.92: im[yy,a+4:a+6]=im[yy,a+4:a+6]*.35+np.array((255,255,255))*.6
        if abs(k-.42)<.012 or abs(k-.985)<.02: im[yy,a:b]=(206,160,76)
    d=np.hypot(X-sunx,Y-suny); m=d<sr2; k=(d/sr2)[m][:,None]; im[m]=np.array((255,252,224))*(1-k)+np.array((255,170,50))*k
    for a in range(0,360,20):
        l=sr2*(1.28+.2*((a//20)%2)); q=(abs(np.degrees(np.arctan2(Y-suny,X-sunx))%360-a)<3.2)&(d<l)&(d>=sr2); im[q]=(255,206,96)
    # ground, then what is under it: sea on the left, rock on the right
    rect(0,gy,W,gy+2,(92,128,74)); rect(0,gy+2,W,gy+4,(84,60,46))
    sea=cx-24*s; dep=H-gy; g=np.clip((Y-gy)/dep,0,1)[...,None]
    shore=sea+10*s*np.sin(Y/6)+ (Y-gy)*.35
    um=(Y>=gy+4); wa=um&(X<shore); ro=um&~wa
    im[wa]=(np.array((36,112,140))*(1-g)+np.array((4,16,38))*g)[wa]; im[ro]=(np.array((62,48,54))*(1-g)+np.array((34,22,28))*g)[ro]
    n=rng.random((H//4+1,W//4+1)).repeat(4,0).repeat(4,1)[:H,:W]; im[ro]*= (.84+.32*n[ro])[:,None]
    rect(0,gy,sea-6*s,gy+4,(96,180,196))
    for q in range(7): a=W*(.02+.055*q); m=wa&(abs(X-a-(Y-gy)*.4)<3+q%3*2); im[m]+=np.array((24,46,50))*(1-g[m])
    # sea floor glow gardens
    fl=H-10*s+4*np.sin(X[0]/9)+3*np.sin(X[0]/4.1); fm=wa&(Y>fl[None,:]); im[fm]=(26,34,48)
    for a in range(6,int(sea+20*s),int(15*s)):
        hh=rng.integers(5,16)*s; col=np.array([(90,240,220),(190,120,255),(120,255,170)][rng.integers(0,3)],float); b=fl[min(W-1,a)]
        for q in range(int(hh)): xx=int(a+2*math.sin(q/2.2)); im[int(b)-q-1:int(b)-q,xx:xx+2]=col*(.5+.5*q/hh)
        em+=np.exp(-(np.hypot(X-a,Y-b+hh)/(8*s))**2)[...,None]*col*.42
    # submarine with a lamp
    ux,uy=W*.17,gy+dep*.44; L=((X-ux)>0)&(abs(Y-uy-1-(X-ux)*.10)<(X-ux)*.24)&((X-ux)<62*s)&wa; im[L]+=np.array((90,96,60))*np.clip(1-(X-ux)/(62*s),0,1)[L][:,None]
    m=((X-ux)/(17*s))**2+((Y-uy)/(7.5*s))**2<1; im[m]=(226,164,60); im[m&(Y>uy+2*s)]=(172,112,42); im[m&(Y<uy-4*s)]=(255,214,120)
    rect(ux-5*s,uy-11*s,ux+4*s,uy-6*s,(200,140,50)); rect(ux-21*s,uy-5*s,ux-17*s,uy+5*s,(110,90,70)); m=np.hypot(X-ux-8*s,Y-uy+.5*s)<4*s; im[m]=(190,246,255)
    for q in range(-1,2): m=np.hypot(X-ux+(3+5*q)*s,Y-uy)<1.5*s; im[m]=(190,246,255)
    # the Underworks: caverns, slag, a sleeping turbine
    for a,b,rw,rh in((cx+70*s,gy+dep*.50,52*s,15*s),(cx+165*s,gy+dep*.66,66*s,19*s)):
        m=ro&(((X-a)/rw)**2+((Y-b)/rh)**2+.12*np.sin(X/5)+.1*np.sin(X/2.3)<1); im[m]=(26,16,20); q=m&(Y>b+rh*.62); im[q]=(255,120,36); em+=np.exp(-((X-a)/(rw*.9))**2-((Y-b-rh*.8)/(9*s))**2)[...,None]*np.array((255,96,24))*.6
    tx,ty=cx+165*s,gy+dep*.62; d=np.hypot(X-tx,Y-ty); an=np.degrees(np.arctan2(Y-ty,X-tx))
    m=(d<13*s); im[m]=(112,68,46); m=(d<11*s)&((an%36)<17); im[m]=(170,106,62); m=d<3.6*s; im[m]=(236,178,72)
    for q in range(5): a=cx+(42+q*11)*s; b=gy+dep*.42; rect(a,b,a+1.5*s,b+(5+q%2*3)*s,(80,190,255)); em+=np.exp(-(np.hypot(X-a,Y-b-3)/(5*s))**2)[...,None]*np.array((40,130,255))*.5
    for a in(cx+30*s,cx+112*s): rect(a,gy+4,a+3*s,gy+dep*.5,(98,62,44)); rect(a,gy+4,a+1,gy+dep*.5,(150,98,62))
    # light
    e=Image.fromarray(np.clip(em,0,255).astype("uint8")).filter(ImageFilter.GaussianBlur(1.2*s)); im=im+np.asarray(e,float)*.9
    im=np.clip(im,0,255); v=1-.34*(((X-W/2)/(W/2))**2*.6+((Y-H/2)/(H/2))**2*.4)[...,None]; im*=v
    return Image.fromarray(im.astype("uint8"))
F={"B":["1110","1001","1110","1001","1001","1110"],"O":["0110","1001","1001","1001","1001","0110"],"T":["11111","00100","00100","00100","00100","00100"],"L":["1000","1000","1000","1000","1000","1111"],"E":["1111","1000","1110","1000","1000","1111"],"D":["1110","1001","1001","1001","1001","1110"],"S":["0111","1000","0110","0001","1001","0110"],"U":["1001","1001","1001","1001","1001","0110"],"N":["10001","11001","10101","10011","10001","10001"]}
def word(t,px,top,bot,sh):
    w=sum(len(F[c][0])+1 for c in t)*px-px; im=Image.new("RGBA",(w+px,7*px+px),(0,0,0,0)); d=ImageDraw.Draw(im); x=0
    for dy,cols in((int(px*.9),None),(0,1)):
        x=0
        for c in t:
            for y,r in enumerate(F[c]):
                for i,b in enumerate(r):
                    if b=="1":
                        k=y/5; col=sh if cols is None else tuple(int(a*(1-k)+q*k) for a,q in zip(top,bot)); d.rectangle([x+i*px,y*px+dy,x+i*px+px-1,y*px+dy+px-1],fill=col+(255,))
            x+=(len(F[c][0])+1)*px
    return im
def title(im,px,cy,cx=None,stack=False):
    a=word("BOTTLED",px,(232,246,250),(150,190,206),(40,28,44)); b=word("SUN",px,(255,232,130),(255,150,40),(84,36,20)); cx=cx or im.width//2
    if stack: im.paste(a,(cx-a.width//2,cy),a); im.paste(b,(cx-b.width//2,cy+int(8*px)),b)
    else: w=a.width+b.width+px*2; im.paste(a,(cx-w//2,cy),a); im.paste(b,(cx-w//2+a.width+px*2,cy),b)
    return im
if __name__=="__main__":
    b=scene(480,270,240,158).resize((1920,1080),0); title(b,17,96).save("cf/cover-1920x1080.png")
    q=scene(200,200,100,142,sun=(.80,.17,.09)).crop((30,58,170,198)).resize((840,840),0); q.save("cf/logo-800.png"); q.resize((400,400),Image.LANCZOS).save("cf/logo-400.png")
