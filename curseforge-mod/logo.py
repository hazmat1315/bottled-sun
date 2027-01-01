"""Logo for the Halden Works mod: the collider ring, in pixels. python3 cf_mod/logo.py"""
import numpy as np,os
from PIL import Image,ImageFilter
N=64; Y,X=np.mgrid[0:N,0:N].astype(float); c=(N-1)/2; im=np.zeros((N,N,3)); em=np.zeros((N,N,3))
t=Y/N; im[:]=np.array((18,20,34))*(1-t[...,None])+np.array((40,30,52))*t[...,None]
rng=np.random.default_rng(4)
for _ in range(46): x,y=rng.integers(0,N,2); im[y,x]+=rng.choice([30,60,110])
d=np.hypot(X-c,Y-c); a=(np.degrees(np.arctan2(Y-c,X-c))+360)%360
ring=(d>18.5)&(d<27.5); light=np.clip(.62+.38*np.cos(np.radians(a+125)),0,1); edge=(d<19.6)|(d>26.4); mid=abs(d-23)<1.15
im[ring]=(np.array((232,238,246))*light[...,None])[ring]; im[ring&edge]*=.62
seg=(a%30<3.4)&ring; im[seg]=(np.array((96,106,128))*(.55+.5*light[...,None]))[seg]
im[mid]=(120,232,255); em[mid]=(70,190,240); im[seg&mid]=(210,250,255)
for ang,col in((305,(255,196,92)),(125,(255,196,92))):           # two bunches about to meet
    px,py=c+23*np.cos(np.radians(ang)),c+23*np.sin(np.radians(ang)); m=np.hypot(X-px,Y-py)<2.3; im[m]=(255,240,205); em+=np.exp(-(np.hypot(X-px,Y-py)/4)**2)[...,None]*np.array(col)
star=np.maximum(0,1-np.minimum(abs(X-c)+abs(Y-c)*3.2,abs(Y-c)+abs(X-c)*3.2)/15); im+=star[...,None]*np.array((255,214,140))*1.5; em+=np.exp(-(d/7)**2)[...,None]*np.array((255,150,60))*.8
g=np.asarray(Image.fromarray(np.clip(em,0,255).astype("uint8")).filter(ImageFilter.GaussianBlur(3.2))).astype(float)
o=Image.fromarray(np.clip(im+g*.9,0,255).astype("uint8")); D=os.path.dirname(os.path.abspath(__file__))
for s in(400,800): o.resize((s,s),0).save(f"{D}/logo-{s}.png")
