"""Build safe click-to-preview BATs and test the actual launcher on Windows.
These copies always run the local demo; they never enter the production updater."""
from pathlib import Path
import subprocess,sys,os,zipfile,hashlib
root=Path(__file__).resolve().parents[1]
out=Path(sys.argv[1]).resolve()
out.mkdir(parents=True,exist_ok=True)
for side in ('CLIENT','SERVER','BOTH'):
    src=out/('CAP-NHAT-'+side+'.bat')
    raw=src.read_bytes()
    switch=b'if /i "%~1"=="/preview" set "ISEKAI_PREVIEW=1"'
    assert raw.count(switch)==1
    safe=raw.replace(switch,b'set "ISEKAI_PREVIEW=1"')
    name=out/('XEM-TRUOC-'+side+'.bat')
    name.write_bytes(safe)
    assert b'::ISEKAI '+side.lower().encode()+b' 4.2' in raw
    if os.name=='nt':
        import tempfile
        with tempfile.TemporaryDirectory(prefix='ISEKAI preview & test ') as td:
            d=Path(td).resolve();home=d/'home';home.mkdir()
            env={**os.environ,'CI':'true','JAVA_TOOL_OPTIONS':f'-Duser.home="{home}"'}
            game=d/'mock game';game.mkdir();save=game/'level.dat';save.write_bytes(b'KEEP')
            for candidate,args in [(src,['/preview']),(name,[])]:
                bat=d/candidate.name;bat.write_bytes(candidate.read_bytes())
                result=subprocess.run(['cmd.exe','/d','/v:off','/c',bat.name,*args],input=b'\r\n',cwd=d,env=env,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=60)
                log=result.stdout
                print(side, candidate.name, log.decode(errors='replace'))
                assert result.returncode==0 and b'PREVIEW ONLY - KHONG CAP NHAT' in log
                assert b'Smart Updater 4.2' in log and b'100%' in log
                assert b'Ban moi nhat:' not in log and not (home/'.isekai').exists() and save.read_bytes()==b'KEEP'
                assert hashlib.sha256(bat.read_bytes()).digest()==hashlib.sha256(candidate.read_bytes()).digest()
print('UPDATER 4.2 ALL THREE SAFE PREVIEW BATs PASS' if os.name=='nt' else 'UPDATER 4.2 SAFE PREVIEW BATs GENERATED')
