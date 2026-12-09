import random, math
from PIL import Image, ImageDraw, ImageFilter, ImageFont
random.seed(2491)
W,H=480,270
TEAL=(47,243,224); RED=(224,49,59)
img=Image.new("RGB",(W,H))
d=ImageDraw.Draw(img)
# red signal-storm sky gradient
for y in range(H):
    t=y/H
    c=(int(40+120*t),int(6+20*t),int(14+20*t))
    d.line([(0,y),(W,y)],fill=c)
# stars / nanite specks
for _ in range(140):
    x,y=random.randrange(W),random.randrange(int(H*0.55))
    img.putpixel((x,y),(255,180,170) if random.random()<.7 else TEAL)
# orbital ring arc + spire (distant)
for a in range(0,360):
    r=a*math.pi/180
    x=int(W*0.72+170*math.cos(r)); y=int(40+18*math.sin(r))
    if 0<=x<W and 0<=y<H and math.sin(r)<0.2: img.putpixel((x,y),(255,120,120))
d.polygon([(W*0.72-4,H*0.62),(W*0.72,8),(W*0.72+4,H*0.62)],fill=(30,10,16))
for y in range(10,int(H*0.6),6): img.putpixel((int(W*0.72),y),TEAL)
# far megastructures
def towers(base,count,hmin,hmax,col,win,wchance):
    x=0
    while x<W:
        w=random.randint(10,30); h=random.randint(hmin,hmax)
        d.rectangle([x,base-h,x+w,base],fill=col)
        # broken top
        for i in range(0,w,3): d.rectangle([x+i,base-h-random.randint(0,6),x+i+2,base-h],fill=col)
        for wy in range(base-h+4,base-2,5):
            for wx in range(x+2,x+w-2,4):
                if random.random()<wchance: d.point((wx,wy),fill=win)
        x+=w+random.randint(0,6)
towers(int(H*0.72),0,60,150,(48,22,28),(140,40,48),0.15)
towers(int(H*0.80),0,40,110,(32,30,36),TEAL,0.08)
# vines on near layer
towers(int(H*0.88),0,20,70,(22,24,28),RED,0.05)
for _ in range(60):
    x=random.randrange(W); y0=random.randint(int(H*0.5),int(H*0.85))
    for k in range(random.randint(4,18)): img.putpixel((min(W-1,x+random.choice([-1,0,0,1])),min(H-1,y0+k)),(40,70,40))
# ground
d.rectangle([0,int(H*0.88),W,H],fill=(18,16,18))
for x in range(0,W,2):
    if random.random()<.3: d.point((x,int(H*0.88)),fill=(70,40,30))
# cryo pod (center-left), cracked glass, open
px,py=150,int(H*0.88)
d.rounded_rectangle([px-22,py-78,px+22,py],radius=10,fill=(70,74,82),outline=(120,126,134))
d.rounded_rectangle([px-15,py-70,px+15,py-8],radius=7,fill=(20,60,62))
for i in range(6):  # cracks
    x1,y1=px+random.randint(-12,12),py-random.randint(12,66)
    d.line([x1,y1,x1+random.randint(-8,8),y1+random.randint(-8,8)],fill=(180,255,250))
d.text((px-9,py-6),"07",fill=TEAL)
# human silhouette stepping out
d.rectangle([px+28,py-30,px+34,py-8],fill=(8,8,10)); d.ellipse([px+27,py-38,px+35,py-30],fill=(8,8,10))
d.line([px+29,py-8,px+27,py],fill=(8,8,10),width=2); d.line([px+33,py-8,px+36,py],fill=(8,8,10),width=2)
d.line([px+34,py-26,px+40,py-18],fill=(8,8,10),width=2)
# keepers silhouettes (right), teal veins + eyes
def keeper(x,s):
    y=py
    d.rectangle([x-3*s,y-26*s,x+3*s,y-8*s],fill=(10,10,12)); d.ellipse([x-3*s,y-33*s,x+3*s,y-26*s],fill=(10,10,12))
    d.line([x-2*s,y-8*s,x-3*s,y],fill=(10,10,12),width=2*s); d.line([x+2*s,y-8*s,x+3*s,y],fill=(10,10,12),width=2*s)
    d.line([x+3*s,y-24*s,x+10*s,y-20*s],fill=(10,10,12),width=2*s); d.line([x-3*s,y-24*s,x+8*s,y-17*s],fill=(10,10,12),width=2*s)
    d.point((x+1*s,y-30*s),fill=TEAL); d.point((x-1*s,y-30*s),fill=TEAL)
    for k in range(4): d.point((x+random.randint(-2,2)*s,y-random.randint(9,25)*s),fill=TEAL)
for x,s in [(330,1),(355,1),(380,1),(410,1),(300,1),(440,1)]: keeper(x,s)
img=img.resize((W*4,H*4),Image.NEAREST)
# glow pass
glow=Image.new("RGB",img.size)
src=img.load(); g=glow.load()
for y in range(0,img.size[1],2):
    for x in range(0,img.size[0],2):
        r,gg,b=src[x,y]
        if gg>200 and b>200 and r<120: g[x,y]=(r,gg,b)
glow=glow.filter(ImageFilter.GaussianBlur(10))
from PIL import ImageChops
img=ImageChops.add(img,glow)
# scanlines + title
d=ImageDraw.Draw(img)
for y in range(0,img.size[1],4): d.line([(0,y),(img.size[0],y)],fill=(0,0,0),width=1)
try: f=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf",120); f2=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",34)
except: f=f2=ImageFont.load_default()
title="DEAD ORBIT"
tw=d.textlength(title,font=f); x=(img.size[0]-tw)/2
d.text((x+6,66),title,font=f,fill=RED); d.text((x,60),title,font=f,fill=TEAL)
sub="YEAR 2491  //  POD 07  //  THE LATTICE PRESERVES"
sw=d.textlength(sub,font=f2); d.text(((img.size[0]-sw)/2,200),sub,font=f2,fill=(230,220,220))
import os, sys
out = sys.argv[1] if len(sys.argv) > 1 else "DEAD ORBIT theme.png"
img.save(out)
