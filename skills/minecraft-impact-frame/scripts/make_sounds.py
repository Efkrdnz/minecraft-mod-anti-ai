"""sounds.py - makes the layers of the impact frame from noise and plucked tones. Own synthesis, nothing recorded or sampled."""
# Needs numpy and ffmpeg. Usage: python make_sounds.py OUT_FOLDER
import os,subprocess,sys,wave
import numpy as np
R=44100; OUT=sys.argv[1]
def env(n,a,d,p=1): 
    t=np.arange(n)/R; return np.minimum(1,t/max(a,1e-4))*np.exp(-np.maximum(0,t-a)/d)**p
def noise(n,r): return r.uniform(-1,1,n)
def band(x,lo,hi):
    f=np.fft.rfft(x); q=np.fft.rfftfreq(len(x),1/R)
    f*=1/(1+(lo/np.maximum(q,1))**6)/(1+(q/hi)**6); return np.fft.irfft(f,len(x))
def sweep(n,f0,f1,d): 
    t=np.arange(n)/R; f=f1+(f0-f1)*np.exp(-t/d); return np.sin(2*np.pi*np.cumsum(f)/R)
def save(name,x,peak):
    x=x/np.abs(x).max()*peak; k=int(.012*R); x[-k:]*=np.linspace(1,0,k)
    x=np.round(x*127)/127*.35+x*.65                      # a little coarse, like the game's own old samples
    w=f'/tmp/{name}.wav'; f=wave.open(w,'wb'); f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes((np.clip(x,-1,1)*32767).astype('<i2').tobytes()); f.close()
    subprocess.check_call(['ffmpeg','-y','-loglevel','error','-i',w,'-c:a','libvorbis','-q:a','5','-map_metadata','-1',f'{OUT}/{name}.ogg'])
for v in range(1,4):
    r=np.random.default_rng(40+v)
    # crack: two edges a few ms apart, dry wood and bone, no tail
    n=int(.16*R); x=band(noise(n,r),900,9000)*env(n,.0006,.012)
    k=int((.006+.003*v)*R); x[k:]+=.8*band(noise(n-k,r),500,5200)*env(n-k,.0005,.022)
    for f in (610+40*v,1240-50*v,1910+70*v): x+=.35*np.sin(2*np.pi*f*np.arange(n)/R+v)*env(n,.0004,.018)
    save(f'crack{v}',np.tanh(2.6*x),.82)
    # body: a short low thud with a soft knock on it
    n=int(.42*R); x=1.3*sweep(n,155+9*v,46,.045)*env(n,.002,.105)+.55*band(noise(n,r),60,420)*env(n,.002,.05)+.25*band(noise(n,r),300,1400)*env(n,.001,.014)
    save(f'body{v}',np.tanh(1.9*x),.84)
    # swing: air, rises fast and stops short
    n=int(.24*R); t=np.linspace(0,1,n); a=(t**2.2)*np.exp(-((t-.8)/.16)**2*(t>.8)); x=np.zeros(n)
    for i in range(6): 
        lo=260*2**(i*.45); x+=band(noise(n,r),lo,lo*1.7)*np.exp(-((t-.25-.11*i)/.2)**2)
    save(f'swing{v}',x*a,.62)
    # debris: a dozen small stones, uneven
    n=int(.62*R); x=np.zeros(n); at=.0
    for i in range(13):
        at+=r.uniform(.012,.075)*(1+i*.05); s=int(at*R); m=min(n-s,int(.05*R))
        if m<200: break
        f=r.uniform(700,2600); x[s:s+m]+=r.uniform(.3,1)*(1-at/.8)*(band(noise(m,r),f*.6,f*1.9)*env(m,.0005,.009)+.3*np.sin(2*np.pi*f*np.arange(m)/R)*env(m,.0005,.006))
    save(f'debris{v}',x,.5)
for v in range(1,3):
    r=np.random.default_rng(90+v)
    # gather: leather and a dull scrape that tightens
    n=int(.34*R); t=np.linspace(0,1,n); x=band(noise(n,r),180,900)*(.25+.75*np.abs(np.sin(2*np.pi*(5+7*t)*t+v)))*np.sin(np.pi*np.minimum(1,t*1.02))**.7
    x+=.2*band(noise(n,r),1800,4200)*t**3
    save(f'gather{v}',x,.42)
    # ring: a struck blade, bell partials that are not in tune, short
    n=int(.75*R); T=np.arange(n)/R; x=np.zeros(n)
    for i,(f,d,g) in enumerate(((742,.20,.8),(1391,.16,1),(2217,.13,.7),(3304,.09,.5),(4823,.05,.35))): x+=g*np.sin(2*np.pi*f*(1+.012*v)*T*(1+.0004*np.sin(2*np.pi*31*T))+i*v)*np.exp(-T/d)
    x*=np.minimum(1,T/.004); save(f'ring{v}',x,.4)
