import sys; sys.argv=["x"]; sys.path.insert(0,"book"); import build as b
from PIL import Image,ImageDraw,ImageFont
F=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",11)
ims=[]
for c in b.CH:
    P=c["_pos"]; xs=[p[0] for p in P.values()]; ys=[p[1] for p in P.values()]; S=42
    W=int((max(xs)-min(xs))*S+190); H=int((max(ys)-min(ys))*S+90); im=Image.new("RGB",(W,H),(38,38,44)); d=ImageDraw.Draw(im)
    f=lambda p:((p[0]-min(xs))*S+60,(p[1]-min(ys))*S+45)
    for q in c["q"]:
        for x in q["deps"]:
            if x in P: d.line([f(P[x]),f(P[q["key"]])],fill=(110,110,120),width=2)
    for q in c["q"]:
        x,y=f(P[q["key"]]); r=13*(q["size"] or 1)
        d.ellipse([x-r,y-r,x+r,y+r],fill=(200,150,60) if q["shape"]=="gear" else (90,140,190) if q["shape"] else (90,90,100) if q["opt"] else (90,150,110))
        d.text((x,y+r+1),q["title"][:20],font=F,fill="white",anchor="ma")
    d.text((5,3),c["title"],font=F,fill=(255,210,120)); ims.append(im)
W=2200; x=y=h=0; pl=[]
for i in ims:
    if x+i.width>W: x=0;y+=h+8;h=0
    pl.append((i,x,y)); x+=i.width+8; h=max(h,i.height)
sheet=Image.new("RGB",(W,y+h),(20,20,20)); [sheet.paste(i,(a,b_)) for i,a,b_ in pl]; sheet.save("quests_preview.png"); print(sheet.size)
