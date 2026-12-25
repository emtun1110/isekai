"""Validate both asset overlays using exact official or final combined candidate JAR."""
import array,hashlib,json,math,subprocess,sys
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from combat_audio import append,FAMILIES,SOUNDS
from bow_release_audio import append as bow_append,ALIASES
base,candidate=sys.argv[1],sys.argv[2] if len(sys.argv)>2 else None
def decode(b,strict=True):
    meta=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_streams','-of','json','-i','pipe:0'],input=b))['streams'][0]
    if strict:assert meta['codec_name']=='vorbis' and meta['channels']==1 and meta['sample_rate']=='48000'
    a=array.array('f');a.frombytes(subprocess.check_output(['ffmpeg','-v','error','-i','pipe:0','-f','f32le','-ac','1','-ar','48000','pipe:1'],input=b))
    if sys.byteorder!='little':a.byteswap()
    return a
def rms(a):return math.sqrt(sum(x*x for x in a)/len(a))
with ZipFile(base) as src:
    overlay={}
    bow_append(overlay,src)
    before=json.loads(overlay[SOUNDS])
    bow_assets=dict(overlay)
    append(overlay,src)
    current=json.loads(overlay[SOUNDS])
    assert set(before)==set(current)
    assert {k for k in current if before[k]!=current[k]}=={'gear_'+f for f in FAMILIES}
    assert all(before[k]==current[k] for k in ALIASES)
    assert all(overlay[k]==v for k,v in bow_assets.items() if k!=SOUNDS)
    hashes=set();levels=[]
    for alias,family in ALIASES.items():
        for i in (1,2,3):
            name=f'bow_release_{family}_{i}'
            assert current[alias]['sounds'][i-1]=={'name':'isekai:'+name,'stream':False}
            b=overlay['assets/isekai/sounds/'+name+'.ogg']
            hashes.add(hashlib.sha256(b).hexdigest())
            a=decode(b);peak=max(map(abs,a));seconds=len(a)/48000
            assert .25<=seconds<=.41 and .65<=peak<.98,(name,peak,seconds)
            assert rms(a[-1440:])<.025 and rms(a[:3600])>5*rms(a[-1440:])
    assert len(hashes)==15
    for family in FAMILIES:
        key='gear_'+family
        old=decode(src.read(f'assets/isekai/sounds/{key}.ogg'),False)
        new=[]
        for i in (1,2,3):
            name=f'combat_{family}_{i}';p=f'assets/isekai/sounds/{name}.ogg'
            assert current[key]['sounds'][i-1]=={'name':'isekai:'+name,'stream':False}
            b=overlay[p];hashes.add(hashlib.sha256(b).hexdigest())
            a=decode(b);peak=max(map(abs,a));seconds=len(a)/48000
            onset=rms(a[:3600]);tail=rms(a[-1440:]);all_db=20*math.log10(rms(a));levels.append(all_db)
            assert .22<=seconds<=.48 and .65<=peak<.98,(name,peak,seconds)
            assert tail<.025 and onset>tail*5,(name,onset,tail)
            new.append((onset,all_db))
            print(name,f'{seconds:.3f}s peak={peak:.3f} {all_db:.1f}dBFS onset/tail={onset/max(tail,1e-6):.1f}')
        # Attack is not simply a maximum-level boost: bound average of 3 variants;
        # actual gameplay volume settings and priority attenuation are preserved.
        mean_db=sum(n[1] for n in new)/3
        assert -24<=mean_db<=-10 and mean_db<=20*math.log10(rms(old))+8,(family,mean_db)
    assert len(hashes)==51 and max(levels)-min(levels)<10
    if candidate:
        with ZipFile(candidate) as out:
            assert out.testzip() is None and len(out.namelist())==len(set(out.namelist()))
            all_candidate=json.loads(out.read(SOUNDS))
            assert all(all_candidate[k]==current[k] for k in current)
            for p,b in overlay.items():
                if p!=SOUNDS:assert out.read(p)==b,p
            for p in src.namelist():
                if p.startswith('assets/isekai/sounds/') and p.endswith('.ogg'):assert src.read(p)==out.read(p),p
print('COMBAT AUDIO PASS: 12 events, 36 distinct decoded mono cues; 5 bow aliases/15 samples untouched; original OGG preserved.')
