"""Draws examples/before-after.png: typical AI particle code (left) vs this skill's sprites (right).
A mockup at game scale, not an in-game screenshot. Needs Pillow. Run: python make_before_after.py"""
import os, sys, math, random
K=os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..'))+os.sep
sys.path.insert(0, K+'minecraft-pixel-art/scripts')
from pixelgrid import parse_grid, render
from PIL import Image, ImageDraw, ImageFont
def frames(path):
    p,fr,w,h=parse_grid(K+path); return [render(f,p,w,h) for f in fr]
P='minecraft-vfx-style-kits/examples/particles/'
S={n:frames(P+n+'.grid') for n in ['fire_lick','anime_cross_slash','anime_dash_lines','anime_domain_edge','anime_shadow_rise','void_tear','lightning_fork','holy_glint','ice_shard']}
S['ember']=frames('minecraft-pixel-art/examples/ember.grid')
S['smoke']=frames('minecraft-ability-vfx/examples/particles/smoke_puff.grid')
BL=32; W,H=16*BL,9*BL   # panel 16x9 blocks at 32 px/block
GY=7*BL                  # ground top y
rnd=random.Random(7)

def scene():
    im=Image.new('RGBA',(W,H),(0,0,0,255)); d=ImageDraw.Draw(im)
    d.rectangle([0,0,W,GY//2],fill=(120,160,220)); d.rectangle([0,GY//2,W,GY],fill=(150,185,235))
    for x in range(0,W,BL):          # grass blocks, stepped shading per block
        d.rectangle([x,GY,x+BL-1,GY+5],fill=(92,148,52)); d.rectangle([x,GY+6,x+BL-1,GY+9],fill=(70,118,40))
        d.rectangle([x,GY+10,x+BL-1,H],fill=(120,86,56)); d.rectangle([x+6,GY+16,x+11,GY+20],fill=(96,68,44)); d.rectangle([x+20,GY+28,x+25,GY+31],fill=(96,68,44))
    return im
def person(im,x,body=(60,110,160),skin=(198,150,110)):   # generic box humanoid, 2 blocks tall, feet at GY
    d=ImageDraw.Draw(im); top=GY-2*BL
    d.rectangle([x-8,top,x+7,top+15],fill=skin); d.rectangle([x-8,top+16,x+7,top+39],fill=body)
    d.rectangle([x-8,top+40,x-1,GY-1],fill=(50,50,90)); d.rectangle([x,top+40,x+7,GY-1],fill=(44,44,80))
    d.rectangle([x-4,top+6,x-3,top+7],fill=(40,30,30)); d.rectangle([x+2,top+6,x+3,top+7],fill=(40,30,30))
def mob(im,x): person(im,x,body=(70,120,90),skin=(90,140,90))
def put(im,spr,cx,cy,scale):
    s=spr.resize((spr.width*scale,spr.height*scale),Image.NEAREST); im.alpha_composite(s,(int(cx-s.width/2),int(cy-s.height/2)))
def put_squash(im,spr,cx,cy,sx,sy):
    s=spr.resize((spr.width*sx,spr.height*sy),Image.NEAREST); im.alpha_composite(s,(int(cx-s.width/2),int(cy-s.height/2)))
def dust(im,x,y,col,r=3):   # vanilla-dust-ish soft dot, as AI code spams it
    o=Image.new('RGBA',im.size,(0,0,0,0)); d=ImageDraw.Draw(o)
    d.ellipse([x-r,y-r,x+r,y+r],fill=col+(230,)); im.alpha_composite(o)
def glow(im,cx,cy,rad,col):
    o=Image.new('RGBA',im.size,(0,0,0,0)); px=o.load()
    for y in range(max(0,cy-rad),min(H,cy+rad)):
        for x in range(max(0,cx-rad),min(W,cx+rad)):
            t=math.hypot(x-cx,y-cy)/rad
            if t<1: px[x,y]=col+(int(200*(1-t)**2),)
    im.alpha_composite(o)

def fire_before():
    im=scene(); person(im,3*BL); mob(im,11*BL); cx,cy=11*BL,GY-BL
    glow(im,cx,cy,70,(255,140,40))
    for a in range(0,360,10): dust(im,cx+int(56*math.cos(math.radians(a))),cy+int(56*math.sin(math.radians(a))),(255,120,20))
    for a in range(0,360,15): dust(im,cx+int(30*math.cos(math.radians(a))),cy+int(30*math.sin(math.radians(a))),(255,200,60),2)
    for i in range(40): dust(im,3*BL+12+i*6,GY-44,(255,110,20),2)
    return im
def fire_after():
    im=scene(); person(im,3*BL); mob(im,11*BL); cx=11*BL
    put(im,S['fire_lick'][2],cx-6,GY-30,4); put(im,S['fire_lick'][3],cx+18,GY-46,3); put(im,S['fire_lick'][1],cx-22,GY-14,3)
    for i,(dx,dy,f) in enumerate([(-30,-70,0),(26,-84,1),(40,-40,2),(-44,-50,1),(8,-100,2),(52,-70,3)]): put(im,S['ember'][f],cx+dx,GY+dy,2)
    put(im,S['smoke'][1],cx-40,GY-96,3); put(im,S['smoke'][2],cx+30,GY-110,3)
    for i,f in enumerate([2,1,0]): put(im,S['ember'][f],3*BL+60+i*70,GY-44-i*4,2)
    return im
def slash_before():
    im=scene(); person(im,9*BL); mob(im,12*BL); cx,cy=12*BL,GY-40
    for i in range(60): dust(im,2*BL+i*6,GY-30,(230,230,255),2)
    glow(im,cx,cy,60,(200,180,255))
    for t in range(-40,41,4): dust(im,cx+t,cy+t,(255,255,255),3); dust(im,cx+t,cy-t,(255,255,255),3)
    return im
def slash_after():
    im=scene(); person(im,9*BL); mob(im,12*BL); cx,cy=12*BL,GY-40
    for i,x in enumerate([3*BL,5*BL+8,7*BL+4]): put(im,S['anime_dash_lines'][min(3,2-i+1) if i<2 else 0],x,GY-34+(i%2)*6,4)
    put(im,S['anime_cross_slash'][2],cx,cy,5)
    return im

def topdown():
    im=Image.new('RGBA',(W,H),(0,0,0,255)); d=ImageDraw.Draw(im)
    for by in range(9):
        for bx in range(16):
            x,y=bx*BL,by*BL; c=(92,148,52) if (bx*7+by*3)%5 else (84,138,48)
            d.rectangle([x,y,x+BL-1,y+BL-1],fill=c); d.rectangle([x+5,y+7,x+8,y+9],fill=(110,168,60)); d.rectangle([x+19,y+21,x+22,y+23],fill=(70,118,40))
    return im
def head(im,cx,cy):
    d=ImageDraw.Draw(im); d.rectangle([cx-8,cy-8,cx+7,cy+7],fill=(90,64,40)); d.rectangle([cx-8,cy+4,cx+7,cy+7],fill=(198,150,110))
CX,CY,R=8*BL,4*BL+BL//2,3.6
def domain_before():
    im=topdown(); cx,cy=CX,CY; r=int(R*BL)
    glow(im,cx,cy,r+20,(170,90,255))
    for a in range(0,360,4): dust(im,cx+int(r*math.cos(math.radians(a))),cy+int(r*math.sin(math.radians(a))),(190,90,255),3)
    for a in range(0,360,9): dust(im,cx+int(r*0.6*math.cos(math.radians(a))),cy+int(r*0.6*math.sin(math.radians(a))),(235,190,255),2)
    head(im,cx,cy); return im
def domain_after():
    im=topdown(); x0,x1,y0,y1=4,12,1,7
    for by in range(y0,y1+1):
        for bx in range(x0,x1+1):
            if bx in (x0,x1) or by in (y0,y1):
                t=S['anime_domain_edge'][(bx+by)%4]
                if bx in (x0,x1) and by not in (y0,y1): t=t.rotate(90)
                im.alpha_composite(t.resize((BL,BL),Image.NEAREST),(bx*BL,by*BL))
                if bx in (x0,x1) and by in (y0,y1):   # corner: two tiles overlap
                    im.alpha_composite(t.rotate(90).resize((BL,BL),Image.NEAREST),(bx*BL,by*BL))
    head(im,int(CX),int(CY)); return im
def summon_before():
    im=scene(); person(im,3*BL)
    for k,cx in enumerate([8*BL,10*BL+16,13*BL]):
        glow(im,cx,GY-40,40,(120,40,200))
        for i in range(48):
            a=i*0.5; y=GY-i*2; dust(im,cx+int(22*math.cos(a)),y,(40,10,60) if i%2 else (150,60,230),3)
    return im
def summon_after():
    im=scene(); person(im,3*BL)
    for cx,f in [(8*BL,4),(10*BL+16,3),(13*BL,2)]: put(im,S['anime_shadow_rise'][f],cx,GY-30,4)
    put(im,S['void_tear'][1],6*BL+10,GY-70,3)
    return im
def bolt_before():
    im=scene(); person(im,2*BL); mob(im,13*BL)
    x0,y0,x1,y1=2*BL+10,GY-44,13*BL,GY-40
    for i in range(80): t=i/79; dust(im,int(x0+(x1-x0)*t)+rnd.randint(-2,2),int(y0+(y1-y0)*t)+rnd.randint(-2,2),(150,200,255),2)
    glow(im,x1,y1,60,(140,200,255)); return im
def bolt_after():
    im=scene(); person(im,2*BL); mob(im,13*BL)
    # bolt as textured strip: three fork sprites laid end to end (stands in for a beam quad)
    for i,f in enumerate([0,1,0,1]): put(im,S['lightning_fork'][f].rotate(90,expand=True),3*BL+16+i*BL*2+BL,GY-44,4)
    put(im,S['lightning_fork'][0],13*BL,GY-40,4)
    for dx,dy in [(-30,-70),(26,-20),(34,-80)]: put(im,S['lightning_fork'][2],13*BL+dx,GY+dy,2)
    return im

rows=[('Fireball impact (fire kit)',fire_before,fire_after),
      ('Dash + cross slash (anime)',slash_before,slash_after),
      ('Lightning (lightning kit)',bolt_before,bolt_after),
      ('Domain edge (anime), seen from above',domain_before,domain_after),
      ('Shadow summon (anime)',summon_before,summon_after)]
try: F=ImageFont.load_default(size=22); FS=ImageFont.load_default(size=16)
except TypeError: F=FS=ImageFont.load_default()
pad,lab=16,34
out=Image.new('RGBA',(pad*3+W*2,pad+lab+len(rows)*(H+lab+pad)+40),(34,34,38,255)); d=ImageDraw.Draw(out)
d.text((pad,pad),'WITHOUT the skill (typical AI code)',font=F,fill=(240,120,110)); d.text((pad*2+W,pad),'WITH minecraft-vfx-style-kits',font=F,fill=(140,220,140))
y=pad+lab
for name,b,a in rows:
    d.text((pad,y),name,font=FS,fill=(220,220,220)); y+=lab-10
    out.alpha_composite(b(),(pad,y)); out.alpha_composite(a(),(pad*2+W,y)); y+=H+pad
d.text((pad,y),'Mockup at game scale (32 px per block), not an in-game screenshot. Right side uses the real sprites from examples/particles/.',font=FS,fill=(170,170,170))
dst=K+'minecraft-vfx-style-kits/examples/before-after.png'
out.convert('RGB').save(dst); print(dst,out.size)
