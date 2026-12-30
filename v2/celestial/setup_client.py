"""Install vanilla/Forge compile libraries; no sound assets or user profile."""
from pathlib import Path
import json,hashlib,urllib.request,sys,subprocess,time
root=Path(sys.argv[1]).resolve();installer=Path(sys.argv[2]).resolve()
def get(url):
    for attempt in range(3):
        try:
            with urllib.request.urlopen(url,timeout=90) as response:return response.read()
        except OSError:
            if attempt==2:raise
            time.sleep(3*(attempt+1))
manifest=json.loads(get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
entry=next(x for x in manifest['versions'] if x['id']=='1.20.1')
meta=get(entry['url']);assert hashlib.sha1(meta).hexdigest()==entry['sha1']
info=json.loads(meta);d=root/'versions/1.20.1';d.mkdir(parents=True)
(d/'1.20.1.json').write_bytes(meta)
binary=get(info['downloads']['client']['url']);assert hashlib.sha1(binary).hexdigest()==info['downloads']['client']['sha1']
(d/'1.20.1.jar').write_bytes(binary)
for lib in info['libraries']:
    a=lib.get('downloads',{}).get('artifact')
    if not a:continue
    # Only compile-time Java libraries; never fetch game asset objects.
    path=root/'libraries'/a['path'];path.parent.mkdir(parents=True,exist_ok=True)
    blob=get(a['url']);assert hashlib.sha1(blob).hexdigest()==a['sha1']
    path.write_bytes(blob)
(root/'launcher_profiles.json').write_text('{"profiles":{}}')
for attempt in range(3):
    try:
        subprocess.run(['java','-jar',str(installer),'--installClient',str(root)],check=True)
        break
    except subprocess.CalledProcessError:
        if attempt==2:raise
        time.sleep(5*(attempt+1))
