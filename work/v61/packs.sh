set -eu
cp ../../output/Beta61/Isekai-1.1.2-beta.6.1.jar .
for mode in team local online; do
  dest=$(java -Xmx1G -jar Pack.jar "--$mode" | tail -n 1 | cut -d/ -f2)
  python3 verify.py "$dest"
  python3 - "$dest" "$mode" <<'PY'
import sys,zipfile,pathlib,shutil
d=pathlib.Path(sys.argv[1]);mode=sys.argv[2]
out=pathlib.Path('../../output/Beta61')
server=next(d.glob('*.zip'));client=next(d.glob('*.mrpack'))
with zipfile.ZipFile(server) as z:
 assert z.read('Server/mods/Isekai-1.1.2-beta.6.1.jar')==next(out.glob('*.jar')).read_bytes()
 cfg=z.read('Server/server.properties')
 bat=z.read('CHAY-SERVER.bat')
 assert (b'online-mode=true' in cfg)==(mode=='online')
 assert (b'friends.properties' in b' '.join(i.encode() for i in z.namelist()))==(mode=='team')
 if mode!='online': assert b'Backup --'+mode.encode() in bat and b'server-ip=127.0.0.1' in cfg
 if mode=='team':assert b'-Disekai.team=true' in bat
target=out/client.name
if target.exists():assert target.read_bytes()==client.read_bytes()
else:shutil.copy(client,target)
shutil.copy(server,out/('Isekai-1.1.2-beta.6.1-Server-'+mode+'.zip'))
PY
done
