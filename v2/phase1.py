"""Build a test overlay from the verified 0.3.3 server mod and installed Forge server."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
from hashlib import sha256
import os,sys,subprocess,tempfile
if Path("v2/hud/PactChapters.java").exists():
 raise SystemExit("Phase 2 needs the full build. Run python3 v2/build_harbor.py <baseline-mod.jar> <server>")
base,server=map(Path,sys.argv[1:3])
assert sha256(base.read_bytes()).hexdigest()=="e39bd3427f62decfed4a2b31fa878928a319233a302edb1086687822574699a1"
lib=server/'libraries'
cp=os.pathsep.join(map(str,[base,*lib.glob('net/minecraftforge/forge/*/*-server.jar'),*lib.rglob('*.jar'),*(server/'mods').glob('rpgleveling-*.jar'),*(server/'mods').glob('irons_spellbooks-*.jar')]))
out=Path('output/V2')
out.mkdir(parents=True,exist_ok=True)
with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as z:
 src=['Titan','PactBossScale','PactSummit','PactTowerVariety','PactBossFocus','PactShadowVeil','PactEncounter','PactCheckpoint','PactPantheon','PactAscent']
 subprocess.run(['java','-jar','work/ecj.jar','-17','-proc:none','-nowarn','-encoding','UTF-8','-cp',cp,'-d',tmp,'v2/PatchRoutes.java',*['v2/hud/'+s+'.java' for s in src]],check=True)
 d=Path(tmp)/'vn/isekai'
 routes=d/'Routes.class'
 routes.write_bytes(z.read('vn/isekai/Routes.class'))
 subprocess.run(['java','-cp',tmp+os.pathsep+cp,'PatchRoutes',str(routes)],check=True)
 data={n:z.read(n) for n in z.namelist()}
 for f in d.glob('*.class'):data['vn/isekai/'+f.name]=f.read_bytes()
 with ZipFile(out/'Isekai-0.3.10-phase1.jar','w',ZIP_DEFLATED) as dest:
  for k,v in data.items():dest.writestr(k,v)
