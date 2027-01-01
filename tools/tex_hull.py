"""textures for Pressure Alloy Plating and Pressure Alloy Glass (items2.js). Drawn here, nothing is copied. python3 tex_hull.py"""
import random
from PIL import Image
B="overrides/kubejs/assets/bottledsun/textures/block/"
random.seed(400)
cl=lambda v:max(0,min(255,int(v)))
def nz(c,a): k=random.randint(-a,a); return tuple(cl(x+k) for x in c[:3])+(c[3] if len(c)>3 else 255,)
def sh(c,k): return tuple(cl(x*k) for x in c[:3])+tuple(c[3:])
AL=(44,78,96); RIB=(112,170,178); HI=(196,236,234)      # the ingot's own colours, a good bit darker than Hull Plating so the two don't get mixed up
def save(n,f):
    im=Image.new("RGBA",(16,16)); p=im.load()
    for y in range(16):
        for x in range(16): c=f(x,y); p[x,y]=c if len(c)>3 else c+(255,)
    im.save(B+n+".png")
def rim(x,y,c):
    if x==0 or y==0: return sh(c,1.28)
    if x==15 or y==15: return sh(c,.62)
    return c
def plate(x,y):
    c=AL
    d=min(abs(x-y),abs(x+y-15))
    if 1<=x<=14 and 1<=y<=14:
        if d==0: c=RIB                                      # pressed ribs, corner to corner
        elif abs(x-y)==1 and y>x or abs(x+y-15)==1 and x+y>15: c=sh(AL,.66)
    if 5<=x<=10 and 5<=y<=10: c=sh(RIB,.82) if (x in(5,10) or y in(5,10)) else sh(AL,1.12)
    if (x,y) in((2,7),(2,8),(13,7),(13,8),(7,2),(8,2),(7,13),(8,13)): return HI
    return nz(rim(x,y,c),4)
def glass(x,y):
    e=min(x,y,15-x,15-y)
    if e==0: return rim(x,y,AL)+(255,)
    if e==1: return sh(RIB,.9 if (x+y)%5 else 1.25)+(245,)
    if (x in(2,13) and y in(2,13)): return HI+(230,)
    if 11<x+y<14 and 3<=x<=8: return (232,252,255,130)
    return (96,186,206,66)
if __name__=="__main__": save("alloy_plating",plate); save("alloy_glass",glass); print("alloy_plating, alloy_glass")
