"""Compile a reviewed set of native fixtures onto a temporary copy; never distribute it."""
from pathlib import Path
import os,sys,subprocess,zipfile
root=Path(__file__).resolve().parents[2]
candidate,server,client,ecj,deps,out=map(lambda x:Path(x).resolve(),sys.argv[1:7])
out.mkdir(parents=True,exist_ok=False); classes=out/'classes';classes.mkdir()
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
assert forge.is_file()
libs=[candidate,forge]+[f for d in (server/'libraries',client/'libraries',server/'mods',client/'overrides/mods',deps) for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','installertools'))]
# Only the explicitly selected fixtures execute; helpers included with their
# original coverage. A separate copy of the candidate must be used in game.
paths=[root/'v2/tests'/n for n in ('GearFreeCastForgeCheck.java','StaffMagicForgeCheck.java','GearIdentity0331ForgeCheck.java','tower/BossRecovery0331ForgeCheck.java')]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(classes),*map(str,paths)],check=True)
with zipfile.ZipFile(candidate) as z,zipfile.ZipFile(out/'qa.jar','w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
 for item in z.infolist():dst.writestr(item,z.read(item.filename))
 for f in classes.rglob('*.class'):dst.write(f,f.relative_to(classes).as_posix())
print('QA FIXTURE OVERLAY READY')
