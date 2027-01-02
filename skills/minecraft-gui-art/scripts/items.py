"""items.py - a few stand-in items to judge slots with. Not for the mod."""
import numpy as np
from paint import *
from lettering import plain
KINDS = ('ingot', 'steel', 'ore', 'coal', 'red', 'blue', 'sword', 'scroll', 'fish', 'gem')
def item(kind):
    c=Canvas(16,16); k='#1c1418'
    if kind in('ingot','copper','steel'):
        R=ramp({'ingot':'#e0a03a','copper':'#c8663a','steel':'#9aa8b8'}[kind],6); t=c.poly([(4,5),(13,3),(15,6),(6,8)]); f=c.poly([(6,8),(15,6),(15,9),(6,12)])|c.poly([(1,9),(4,5),(6,8),(6,12)]); a=t|f
        c.flat(grow(a),k); c.levels(t,R,np.full(c.shape,4.6)); c.levels(f,R,2+(np.mgrid[0:16,0:16][1]>6)*1.); c.flat(c.line([(5,6),(11,4)],1),R[5])
    if kind=='ore':
        R=ramp('#b0643a',6); m=rough(c.ellipse(5,10,4.4,4)|c.ellipse(11,9,4,4.6)|c.ellipse(8,5,3.6,3),1,3,4); c.flat(grow(m),k); c.form(m,R,kind='round',tex=noise(c.shape,2,2,3),amp=1)
    if kind=='tin':
        R=ramp('#a8b0b8',6); m=rough(c.ellipse(5,10,4,4)|c.ellipse(11,10,4,3.6)|c.ellipse(9,5,3.6,3),1,3,9); c.flat(grow(m),k); c.form(m,R,kind='round',tex=noise(c.shape,2,2,6),amp=1)
    if kind=='coal':
        R=ramp('#34323c',6,light='#9fb0d0'); m=rough(c.ellipse(8,8,6,5.6),1.5,4,3); c.flat(grow(m),'#0c0a10'); c.form(m,R,tex=hammered(c,4,2),amp=1.3)
    if kind in('red','blue','green','violet'):
        R=ramp({'red':'#d8303c','blue':'#2f7ae0','green':'#4ab04a','violet':'#9a48d8'}[kind],6,high=.9); g=ramp('#a8c4d0',6); m=c.ellipse(7.5,10,5,4.6); n=c.rect(6,3,4,5); c.flat(grow(m|n),k); c.form(m|n,g,edge=1); l=shrink(m)&(np.mgrid[0:16,0:16][0]>7); c.form(l,R,edge=1); c.flat(c.rect(6,1,4,2),'#8a5a34'); c.flat(c.rect(5,8,1,2),'#ffffff')
    if kind=='sword':
        b=c.line([(5,10),(13,2)],3); s=ramp('#b8c8d8',6); h=c.line([(2,13),(4,11)],2); g=c.line([(3,8),(7,12)],2); c.flat(grow(b|h|g),k); c.form(b,s,edge=1); c.form(h,ramp('#7a4a2c',5)); c.form(g,ramp('#d9a441',5))
    if kind=='scroll':
        p=ramp('#e0cc9a',6); m=c.poly([(3,4),(13,2),(14,11),(4,13)]); c.flat(grow(m),k); c.form(m,p); 
        for y in (6,8,10): c.flat(c.line([(6,y),(11,y-1)],1),'#8a6a4a')
    if kind=='fish':
        R=ramp('#5aa0b8',6); m=c.ellipse(8,8,6,3.4,-25)|c.poly([(1,8),(4,11),(2,15),(1,12)]); c.flat(grow(m),k); c.form(m,R,kind='round'); c.px[5,11]=(20,16,24,255)
    if kind=='gem':
        R=ramp('#36c8a0',6); m=c.poly([(8,1),(14,7),(8,15),(2,7)]); c.flat(grow(m),k); c.form(m,R,edge=1,tex=hammered(c,5,4)); c.flat(c.line([(5,6),(8,3)],1),'#ffffff')
    return c
def count(c,x,y,n): 
    t=str(n); w=sum(6 for _ in t)-1; plain(c,x+16-w,y+9,t,'#ffffff','auto')
