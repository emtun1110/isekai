from pathlib import Path
from zipfile import ZipFile
import hashlib,sys,re,json
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from release_assets import verify,BATS
old,new,jar=map(Path,sys.argv[1:4]);binary=jar.read_bytes()
assert len(verify(old,'0.3.30'))==len(verify(new,'0.3.31'))==10
deps=json.loads((Path(__file__).resolve().parents[1]/'gear0328'/'dependencies.json').read_text());external={d['name'] for d in deps}
manifest=''.join(d['name']+'\t'+d['sha256']+'\t'+d['url']+'\n' for d in sorted(deps,key=lambda d:d['name'])).encode()
for n,side in zip(BATS,('client','server','both')):assert (new/n).read_bytes().splitlines()[1]==f'::ISEKAI {side} 7.1'.encode()
for side,prefix,oldn,newn in [('Client','overrides/','ISEKAI-0.3.30-Client.mrpack','ISEKAI-0.3.31-Client.mrpack'),('Server','Server/','Isekai-0.3.30-Server.zip','Isekai-0.3.31-Server.zip')]:
 with ZipFile(old/oldn) as a,ZipFile(new/newn) as b,ZipFile(new/f'Smart-{side}.zip') as smart:
  mods=lambda z:{n:hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n.startswith(prefix+'mods/') and n.endswith('.jar') and '/Isekai-' not in n}
  assert mods(a)==mods(b),'unrelated old mods changed'
  for z in (b,smart):
   assert z.read(prefix+'mods/Isekai-0.3.31.jar')==binary
   assert z.read('EXTERNAL-MODS.tsv')==manifest
   assert not any(n.rsplit('/',1)[-1] in external for n in z.namelist()),'third-party binaries must not be rehosted'
   assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',p) for p in z.namelist())
  if side=='Client':
   idx=json.loads(b.read('modrinth.index.json'));assert {p['path'].split('/')[-1] for p in idx['files']}==external
   for f in idx['files']:
    d=next(d for d in deps if f['path']=='mods/'+d['name'])
    assert f['downloads']==[d['url']] and f['hashes']['sha512']==d['sha512']
  else:
   check=b.read('Server/SHA256.txt').decode();boot=b.read('CHAY-SERVER.bat').decode()
   for d in deps:assert d['sha256']+'  mods/'+d['name'] in check and d['url'] in boot
  print(side,'unchanged existing non-ISEKAI mods',len(mods(b)))
print('ISEKAI0331 10 PACKS PASS, 4 EXACT JARS, OFFICIAL CDN DEPENDENCIES ONLY')
