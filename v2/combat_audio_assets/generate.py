"""Original short nonmusical synthesized combat SFX; no sampled audio."""
from pathlib import Path
import hashlib,json,math,subprocess,tempfile,wave
import numpy as np
from scipy.signal import butter,sosfilt

ROOT=Path(__file__).resolve().parent
RATE=48000
DUR={'blade':.28,'dual':.34,'heavy':.42,'thrust':.25,'scythe':.35,'guard':.30,
     'bow':.32,'crossbow':.27,'arcane':.45,'flame':.43,'frost':.40,'storm':.40}
def render(family,take):
    rng=np.random.default_rng(int.from_bytes(hashlib.sha256(f'ISEKAI_gear_{family}_{take}'.encode()).digest()[:8],'big'))
    length=DUR[family]*rng.uniform(.97,1.03)
    t=np.arange(round(length*RATE))/RATE
    detune=rng.uniform(.94,1.06)
    def envelope(on,rise,decay):
        elapsed=np.maximum(0,t-on)
        return (t>=on)*(1-np.exp(-elapsed/max(.0003,rise)))*np.exp(-elapsed/decay)
    def noise(lo,hi,on,rise,decay,amp,flutter=0):
        out=sosfilt(butter(2,[lo,hi],btype='bandpass',fs=RATE,output='sos'),rng.uniform(-1.,1.,len(t)))
        out=out/(np.sqrt(np.mean(out*out))+1e-9)
        if flutter:out*=.6+.4*np.cos(2*np.pi*flutter*t+rng.uniform(0,2*np.pi))**2
        return out*envelope(on,rise,decay)*amp
    def modal(freqs,on,rise,decay,amp):
        u=np.maximum(0,t-on)
        out=np.zeros_like(t)
        for i,freq in enumerate(freqs):
            # Damped, irregular partials suggest steel/wood/energy resonance, not notes.
            phase=rng.uniform(-math.pi,math.pi)
            out+=np.sin(2*math.pi*freq*detune*u+phase)*np.exp(-u*i/(decay*2.5))/(1+i*.60)
        return out*envelope(on,rise,decay)*amp
    def body(on,amp,low=82,dec=.052):
        return modal([low,low*1.43,low*2.29],on,.002,dec,amp)+noise(75,540,on,.002,dec*.72,amp*.37)
    def cut(on,amp,metal=False):
        res=noise(700,9000,on,.008,.034,amp*.59)+noise(130,1350,on,.006,.043,amp*.26)
        if metal:res+=modal([530,929,1637,2870],on+.016,.0007,.021,amp*.38)
        return res
    x=np.zeros_like(t)
    if family=='blade':
        # Single clean metallic sweep with weight at the cut's endpoint.
        x=cut(0,.88,True)+body(.023,.41,112,.038)+noise(2900,11600,.023,.0006,.009,.30)
    elif family=='dual':
        # Two lighter crossed swishes, deliberately asynchronous.
        x=cut(0,.74,True)+cut(.063,.91,True)+body(.075,.36,128,.028)
    elif family=='heavy':
        # Heavy greatsword: pressure/air displacement then dense low slam, dark debris.
        x=noise(130,3600,0,.013,.050,.65)+body(.037,.99,57,.090)+noise(1500,7800,.035,.001,.018,.40)
        x+=modal([181,385,705,1279],.043,.003,.039,.27)+noise(100,750,.09,.009,.048,.22)
    elif family=='thrust':
        # Narrow fast spear with piercing transient, no lingering bell.
        x=noise(850,10200,0,.002,.018,.77)+body(.01,.50,127,.029)+modal([630,1114,2301],.012,.001,.018,.44)
    elif family=='scythe':
        # Curved cutting edge: longer hollow aerodynamic sweep then sharp hook.
        x=noise(250,3800,0,.017,.062,.71)+noise(2500,9200,.042,.008,.036,.61)
        x+=body(.058,.50,91,.042)+modal([241,593,1383],.055,.001,.040,.33)
    elif family=='guard':
        # Solid shield clang: hard contact, irregular metal decay and muted body.
        x=body(0,.76,82,.046)+noise(700,10800,0,.001,.013,.51)+modal([299,587,1031,1747,2629],0,.0007,.073,.73)
    elif family=='bow':
        # Magical shot/charge (not native release): short tense snap, directional airy wake.
        x=noise(1400,9600,0,.0008,.013,.51)+modal([171,387,641,1149],0,.0008,.037,.57)+body(.004,.50,104,.036)
        x+=noise(380,7000,.02,.012,.059,.46)
    elif family=='crossbow':
        # Arcane bolt cue, compact mechanical latch/contact and fast piercing air.
        x=body(.012,.69,91,.040)+noise(1100,9500,0,.0004,.009,.63)
        x+=modal([242,603,1361],.016,.0009,.018,.39)+noise(1800,11000,.029,.002,.032,.45)
    elif family=='arcane':
        # Low magical pulse opening a deep turbulent vortex; no ascending pitched whistle.
        x=body(.012,.71,69,.071)+noise(190,2550,0,.012,.086,.62,21)
        x+=modal([157,316,429,1039],.015,.005,.075,.28)+noise(2100,7400,.06,.019,.061,.34,43)
    elif family=='flame':
        # Combustion blast: heavy initial pressure and sputtering embers.
        x=body(.006,.91,63,.067)+noise(95,2200,0,.004,.097,.81)+noise(650,9600,.005,.002,.045,.50)
        for i in range(5):x+=noise(1300,10700,.045+i*.022+rng.uniform(0,.01),.001,.013,.15*rng.uniform(.8,1.2))
    elif family=='frost':
        # Glassy crystalline fracture: bright shards over a cold hollow thud.
        x=body(.0,.61,92,.045)+noise(1800,11600,0,.0008,.023,.53)
        for i in range(4):
            on=.027+i*.025+rng.uniform(0,.009)
            x+=modal([777+63*i,1493+101*i,2527+197*i,4163],on,.0007,.024,.22)+noise(2200,10800,on,.001,.012,.17)
        x+=noise(400,2200,.042,.008,.069,.20)
    else: # storm
        # Sharp electrical crack, deep thunder, two irregular branching transients.
        x=noise(900,11900,0,.0004,.009,.90)+body(.005,.81,54,.082)+noise(120,2100,.015,.002,.052,.57,59)
        x+=noise(2000,11900,.042,.0007,.020,.60)+noise(1100,8600,.084,.001,.024,.37)+body(.053,.27,67,.065)
    # Tiny, decaying reflections establish depth without music or a long reverberation wash.
    original=x.copy()
    for delay,gain in ((.023,.075),(.047,.044)):
        n=round(delay*RATE);x[n:]+=original[:-n]*gain
    x=np.tanh(x*1.30)
    fade=np.clip((length-t)/.032,0,1)
    x*=fade
    x[0]=0
    return np.array(np.round(x*.72/np.max(np.abs(x))*32767),dtype='<i2')

def main():
    manifest={}
    with tempfile.TemporaryDirectory() as tmp:
        for family in DUR:
            for take in (1,2,3):
                name=f'combat_{family}_{take}'; wav=Path(tmp)/(name+'.wav'); dst=ROOT/(name+'.ogg')
                s=render(family,take)
                with wave.open(str(wav),'wb') as w:
                    w.setparams((1,2,RATE,len(s),'NONE','not compressed'));w.writeframes(s.tobytes())
                subprocess.run(['ffmpeg','-v','error','-y','-fflags','+bitexact','-i',str(wav),'-c:a','libvorbis','-q:a','5','-flags:a','+bitexact','-map_metadata','-1','-threads','1',str(dst)],check=True)
                manifest[name]=hashlib.sha256(dst.read_bytes()).hexdigest()
    (ROOT/'SHA256.json').write_text(json.dumps(manifest,sort_keys=True,indent=2)+'\n')
if __name__=='__main__':main()
