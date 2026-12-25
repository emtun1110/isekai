"""Original fantasy bow release SFX. No sampled recordings or music."""
import hashlib
import json
import math
import random
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parent
RATE = 48000
FAMILIES = {
    'bow':       (.31, 1.00, .00),
    'frost':     (.35, .93, .17),
    'storm':     (.37, 1.15, .21),
    'shade':     (.38, 1.23, .11),
    'crossbow':  (.28, 1.26, .00),
}


def render(family, take):
    duration, weight, accent = FAMILIES[family]
    rng = random.Random(f'ISEKAI bow release {family} {take}')
    variation = rng.uniform(.91, 1.10)
    phase = [rng.uniform(0, math.tau) for _ in range(10)]
    history = [0.] * 5
    def smooth(i, x, hz):
        a = 1 - math.exp(-math.tau * hz / RATE)
        history[i] += a*(x-history[i])
        return history[i]
    def attack(t, rise, decay):
        return max(0., 1-math.exp(-t/rise))*math.exp(-t/decay) if t >= 0 else 0.
    out = []
    for n in range(round(duration*RATE)):
        t = n/RATE
        white = rng.uniform(-1, 1)
        low, mid, top = smooth(0, white, 210), smooth(1, white, 1800), smooth(2, white, 9600)
        grit = top-mid
        body = (
            .65*math.sin(math.tau*100*variation*t+phase[0])+
            .32*math.sin(math.tau*173*variation*t+phase[1])+
            .16*math.sin(math.tau*247*variation*t+phase[2])+
            .46*low
        ) * attack(t,.0018,.037)*weight
        # Short irregular, damped resonances suggest string and limb vibration;
        # they die before the air tail, rather than sliding into a synthetic beep.
        twang = 0.
        for j, (hz, a, damp) in enumerate(((143,.21,.023),(307,.26,.019),(521,.14,.014),(819,.07,.010),(1313,.06,.007))):
            twang += a*math.sin(math.tau*hz*variation*t+phase[j+3])*attack(t,.0008,damp)
        snap = (1.16*grit+.55*(white-top)+.42*(mid-low))*attack(t,.0004,.0075)
        # A second subtle contact transient follows the release on heavier bows.
        second = (.35*grit+.12*mid)*attack(t-(.018 if family=='crossbow' else .011),.0007,.006)
        air = .48*(mid-low)+.50*grit+.15*(white-top)
        rush = air*attack(t-.012,.010,.055)*variation
        fx = 0.
        if family=='frost':
            fx = accent*(white-top)*attack(t-.024,.007,.058)*(0.6+0.4*math.sin(math.tau*53*t)**2)
        elif family=='storm':
            fx = accent*grit*(attack(t-.038,.002,.030)+.55*attack(t-.083,.001,.021))
        elif family=='shade':
            fx = accent*(.8*low+.15*(mid-low))*attack(t-.020,.009,.073)
        wet = 0.
        if n >= int(.027*RATE): wet += .075*out[n-int(.027*RATE)]
        if n >= int(.053*RATE): wet += .045*out[n-int(.053*RATE)]
        fade = min(1., max(0.,(duration-t)/.025))
        sample = (snap + body + twang + second + rush + fx + wet)*fade
        out.append(math.tanh(1.30*sample))
    # Perceived impact comes from the compact body and snap, not full-scale clipping.
    peak = max(map(abs,out))
    return [round(x*.72/peak*32767) for x in out]


def main():
    manifest = {}
    with tempfile.TemporaryDirectory() as tmp:
        for family in FAMILIES:
            for take in (1, 2, 3):
                name=f'bow_release_{family}_{take}'
                wav=Path(tmp)/(name+'.wav')
                samples=render(family,take)
                with wave.open(str(wav),'wb') as w:
                    w.setparams((1,2,RATE,len(samples),'NONE','not compressed'))
                    w.writeframes(struct.pack('<'+'h'*len(samples),*samples))
                destination=ROOT/(name+'.ogg')
                subprocess.run(['ffmpeg','-v','error','-y','-fflags','+bitexact','-i',str(wav),'-c:a','libvorbis','-q:a','5','-flags:a','+bitexact','-map_metadata','-1','-threads','1',str(destination)],check=True)
                manifest[name]=hashlib.sha256(destination.read_bytes()).hexdigest()
    (ROOT/'SHA256.json').write_text(json.dumps(manifest,indent=2,sort_keys=True)+'\n')

if __name__=='__main__':
    main()
