"""Verify exact bow-release overlay and, when given a JAR, its in-game resource path.

python v2/tests/bow-release-audio.py <official .30 jar> [candidate.jar]
"""
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
import array, hashlib, json, math, struct, subprocess, sys

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from bow_release_audio import ROOT, SOUNDS, ALIASES, append


def validate(base, candidate=None):
    original=json.loads(base.read(SOUNDS))
    overlay={}
    append(overlay,base)
    changed=json.loads(overlay[SOUNDS])
    assert set(original)==set(changed)
    assert {k for k in original if original[k]!=changed[k]}==set(ALIASES)
    hashset=set()
    for alias, family in ALIASES.items():
        choices=changed[alias]['sounds']
        assert len(choices)==3
        for take,choice in enumerate(choices,1):
            name=f'bow_release_{family}_{take}'
            assert choice=={'name':'isekai:'+name,'stream':False}
            path='assets/isekai/sounds/'+name+'.ogg'
            clip=overlay[path]
            if candidate:
                assert candidate.read(path)==clip
            hashset.add(hashlib.sha256(clip).hexdigest())
            # Decode every canonical Vorbis asset and assess levels in the actual decoded PCM.
            meta=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_streams','-of','json','-i','pipe:0'],input=clip))['streams'][0]
            assert meta['codec_name']=='vorbis' and meta['channels']==1 and meta['sample_rate']=='48000'
            pcm=subprocess.check_output(['ffmpeg','-v','error','-i','pipe:0','-f','f32le','-acodec','pcm_f32le','pipe:1'],input=clip)
            values=array.array('f');values.frombytes(pcm)
            if sys.byteorder!='little':values.byteswap()
            assert 0.26<=len(values)/48000<=.40
            peak=max(map(abs,values))
            assert .65<=peak<.98,(name,peak)
            rms=lambda x: math.sqrt(sum(v*v for v in x)/len(x))
            front=rms(values[:3600]);tail=rms(values[-2400:])
            assert front>tail*5 and tail<.025,(name,front,tail)
            print(name, f'{len(values)/48000:.3f}s peak={peak:.3f} impact/tail={front/tail:.1f}')
    assert len(hashset)==15
    assert len(overlay)==16
    if candidate:
        assert json.loads(candidate.read(SOUNDS))==changed
        for p in base.namelist():
            if p.startswith('assets/isekai/sounds/') and p.endswith('.ogg'):
                assert base.read(p)==candidate.read(p),p
    print('BOW RELEASE PASS: 5 event aliases; 15 distinct mono Vorbis clips; shared cues preserved; decoded impact and tail checks.')

if len(sys.argv)>1:
    with ZipFile(sys.argv[1]) as base:
        if len(sys.argv)>2:
            with ZipFile(sys.argv[2]) as candidate:validate(base,candidate)
        else:validate(base)
else:
    # Asset-only smoke mode uses the exact checked-in prior release definitions.
    b=BytesIO()
    with ZipFile(b,'w') as z:
        z.writestr(SOUNDS,(ROOT.parent/'cecombat0329/resources/assets/isekai/sounds.json').read_bytes())
    b.seek(0)
    with ZipFile(b) as z:validate(z)
