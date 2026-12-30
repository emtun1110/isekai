"""Build scoped boss model overlay on a supplied candidate, preserving all other entries."""
from pathlib import Path
import sys,zipfile,json,subprocess,tempfile,os
src=Path(__file__).resolve().parent
base,libs,ecj,deps,out=map(lambda p:Path(p).resolve(),sys.argv[1:6])
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','server-'))]
jars.extend(p for p in sorted(deps.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
sources=[src/(n+'.java') for n in ('BossSkinPlan','PactBossSkinIdentity','PactBossSkinCueMixin','PactBossSkinRenderMixin','PactBossSkinClient','BossSkinPlanCheck')]
with tempfile.TemporaryDirectory() as tmp:
 cls=Path(tmp);cp=os.pathsep.join(map(str,[base,forge,*jars]))
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(cls),*map(str,sources)],check=True)
 subprocess.run(['java','-cp',str(cls),'vn.isekai.BossSkinPlanCheck'],check=True)
 changes={x.relative_to(cls).as_posix():x.read_bytes() for x in cls.rglob('*.class') if x.stem!='BossSkinPlanCheck'}
 changes.update({x.relative_to(src).as_posix():x.read_bytes() for x in (src/'assets').rglob('*.png')})
 with zipfile.ZipFile(base) as a:
  path='isekai.structures.mixins.json'
  cfg=json.loads(a.read(path));assert 'PactBossSkinCueMixin' not in cfg['client'];cfg['client'].extend(['PactBossSkinCueMixin','PactBossSkinRenderMixin'])
  changes[path]=json.dumps(cfg,separators=(',',':')).encode()
  with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as b:
   for n in a.namelist():b.writestr(n,changes[n] if n in changes else a.read(n))
   for n,d in changes.items():
    if n not in a.namelist():b.writestr(n,d)
 print('BOSS SKIN OVERLAY READY',len(changes))
