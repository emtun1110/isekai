"""Original synthesized fantasy cues. The OGGs are checked in; no build-time codec dependency."""
import math,random,struct,wave,tempfile,pathlib,subprocess,hashlib,json,sys
ROOT=pathlib.Path(__file__).resolve().parent
RATE=24000
PRESETS={
 # duration, fundamental, rising/falling semitone sweep, transient/noise, resonant harmonics, echo
 'gear_blade':(.27,720,-9,.36,(1,1.9,3.01),.07),
 'gear_heavy':(.39,155,-7,.30,(1,2.4,4.1),.06),
 'gear_thrust':(.23,420,13,.32,(1,2.02,3.45),.04),
 'gear_bow':(.31,510,12,.17,(1,2.24,4.05),.09),
 'gear_crossbow':(.26,220,-5,.47,(1,2.9,5.12),.045),
 'gear_frost':(.50,710,4,.09,(1,1.51,2.02,2.69),.12),
 'gear_flame':(.39,260,9,.42,(1,1.99,3.02),.07),
 'gear_storm':(.34,350,-4,.44,(1,2.73,4.1),.085),
 'gear_arcane':(.52,440,7,.06,(1,1.5,2.01,3.02),.14),
 'gear_guard':(.35,290,-3,.14,(1,2.75,4.12),.09),
 'gear_scythe':(.34,490,-15,.46,(1,1.53,2.92),.085),
 'gear_dual':(.29,860,-4,.33,(1,2.15,3.20),.065),
}
def render(name,preset):
    duration,freq,sweep,noise,partials,echo=preset
    rng=random.Random('ISEKAI original '+name);out=[];phase=0;lp=0
    for i in range(round(duration*RATE)):
        t=i/RATE;u=t/duration
        env=min(1,t/.012)*math.exp(-3.4*u)*min(1,(1-u)*9)
        phase+=2*math.pi*freq*(2**(sweep*u/12))/RATE
        tone=sum(math.sin(phase*h+(.035*j)*math.sin(2*math.pi*(5+j)*t))*math.exp(-j*1.3*u)/(j+1) for j,h in enumerate(partials))
        white=rng.uniform(-1,1);lp=.88*lp+.12*white;air=white-lp
        transient=air*noise*math.exp(-8*u)*(1+.25*math.sin(2*math.pi*12*t))
        if name=='gear_crossbow':transient+=.13*math.sin(2*math.pi*120*t)*math.exp(-35*t)
        if name=='gear_dual':transient+=.25*air*math.exp(-((t-.075)/.018)**2)
        if name=='gear_scythe':tone*=.72+.28*math.sin(math.pi*u)
        if name=='gear_storm':transient*=.65+.35*math.sin(2*math.pi*35*t)
        if name=='gear_arcane':tone+=.18*math.sin(2*math.pi*660*t)*math.sin(math.pi*u)**2
        sample=(.57*tone+transient)*env
        lag=int(echo*RATE)
        if i>=lag:sample+=.14*out[i-lag]*(1-u)
        out.append(sample)
    peak=max(abs(x) for x in out);return [max(-32767,min(32767,round(x*(.64/peak)*32767))) for x in out]

def main():
    selected=set(sys.argv[1:])
    manifest=json.loads((ROOT/'SHA256.json').read_text()) if selected else {}
    if selected and not selected<=PRESETS.keys():raise ValueError('unknown cue')
    with tempfile.TemporaryDirectory() as tmp:
        for name,preset in PRESETS.items():
            if selected and name not in selected:continue
            wav=pathlib.Path(tmp)/f'{name}.wav';samples=render(name,preset)
            with wave.open(str(wav),'wb') as f:
                f.setparams((1,2,RATE,len(samples),'NONE','not compressed'));f.writeframes(struct.pack('<'+'h'*len(samples),*samples))
            dest=ROOT/f'{name}.ogg'
            subprocess.run(['ffmpeg','-v','error','-y','-fflags','+bitexact','-i',str(wav),'-c:a','libvorbis','-q:a','3','-flags:a','+bitexact','-map_metadata','-1','-threads','1',str(dest)],check=True)
            manifest[name]=hashlib.sha256(dest.read_bytes()).hexdigest()
    (ROOT/'SHA256.json').write_text(json.dumps(manifest,sort_keys=True,indent=2)+'\n')
if __name__=='__main__':main()
