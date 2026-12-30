"""Build a private candidate of all ten official 0.3.48 release files."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,sys,shutil,re,subprocess,copy
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import assets,verify,catalog,BATS,external_pins
old,jar,out,ecj,bats=map(lambda p:Path(p).resolve(),sys.argv[1:6])
OLD,NEW='0.3.47','0.3.48'
sha=lambda b:hashlib.sha256(b).hexdigest()
PIN=json.loads((root/'v2/astral048/photon-dependency.json').read_text())
PN,PH,PU=PIN['name'],PIN['sha256'],PIN['url']
assert len(verify(old,OLD))==10
def entry_digest(path):
 h=hashlib.sha256()
 with ZipFile(path) as z:
  assert len(z.namelist())==len(set(z.namelist()))
  for n in sorted(z.namelist()):
   h.update(n.encode());h.update(b'\0');h.update(hashlib.sha256(z.read(n)).digest())
 return h.hexdigest()
assert entry_digest(jar)=='1a4b67df0c3596745631e0818c32510997f62825850fe13922fdcc8ddd8ba639'
out.mkdir(parents=True,exist_ok=False);newjar=out.parent/'Isekai-0.3.48.jar'
with ZipFile(old/'Isekai-0.3.47-Server.zip') as z:BASE_SHA=sha(z.read('Server/mods/Isekai-0.3.47.jar'))
with ZipFile(jar) as a,ZipFile(newjar,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for i in a.infolist():
  d=a.read(i.filename)
  if i.filename=='META-INF/mods.toml':
   assert d.count(b'version="0.3.47"')==2;d=d.replace(b'version="0.3.47"',b'version="0.3.48"')
  b.writestr(copy.copy(i),d)
with ZipFile(jar) as a,ZipFile(newjar) as b:
 assert b.testzip() is None and set(a.namelist())==set(b.namelist())
 assert [n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]==['META-INF/mods.toml']
 assert not any('/gui/cosmetics/' in n or n.endswith(('.ysm','.igm')) or any(t in n for t in ('NativeQA','MotionProbe','MotionStudio','PrivateYsmForgeCheck')) for n in b.namelist())
binary=newjar.read_bytes()
for n in BATS:
 assert (bats/n).read_bytes().splitlines()[1]==('::ISEKAI '+n[9:-4].lower()+' 8.2').encode(),n
 shutil.copy2(bats/n,out/n)
# Server fresh installation downloads original Photon from pinned official URL. Existing installation reuses matching SHA.
phline=f'powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference=\'Stop\';$p=\'mods/{PN}\';if(!(Test-Path -LiteralPath $p -PathType Leaf)){{$t=$p+\'.download\';try{{Invoke-WebRequest -UseBasicParsing -Uri \'{PU}\' -OutFile $t;if((Get-FileHash -LiteralPath $t -Algorithm SHA256).Hash -ne \'{PH}\'){{throw \'Sai SHA-256 Photon\'}};Move-Item -LiteralPath $t -Destination $p}}finally{{if(Test-Path -LiteralPath $t){{Remove-Item -LiteralPath $t -Force}}}}}}"'
note='\nISEKAI 0.3.48 Astral VFX / BAT 8.2\n- Photon Editor 1.1.17 (KilaBash), tải nguyên bản từ Modrinth: https://modrinth.com/mod/photon-editor/version/a7chTVuf ; mã nguồn: https://github.com/Low-Drag-MC/Photon .\n- Cập nhật client và server cùng phiên bản, giữ dữ liệu và cấu hình cũ.\n- Không tự cập nhật khi mở BAT.\n'
phrow=(PN+'\t'+PH+'\t'+PU+'\n').encode()
for idx,prefix in enumerate(('overrides/','Server/')):
 oldName,newName=assets(OLD)[idx],assets(NEW)[idx];oldJar=prefix+'mods/Isekai-'+OLD+'.jar';newJar=prefix+'mods/Isekai-'+NEW+'.jar';changes={}
 with ZipFile(old/oldName) as src:
  assert src.testzip() is None and sha(src.read(oldJar))==BASE_SHA and len(src.namelist())==len(set(src.namelist()))
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',n) for n in src.namelist())
  changes[oldJar]=(newJar,binary)
  bat=('' if idx else 'overrides/')+BATS[idx];changes[bat]=(bat,(bats/BATS[idx]).read_bytes())
  ext=src.read('EXTERNAL-MODS.tsv');assert phrow not in ext and len(ext.splitlines())==3
  changes['EXTERNAL-MODS.tsv']=('EXTERNAL-MODS.tsv',ext.rstrip(b'\r\n')+b'\n'+phrow)
  for name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
   if name in src.namelist():
    data=src.read(name);fresh=data.replace(OLD.encode(),NEW.encode())
    if name in ('Server/HUONG-DAN.txt','overrides/00-MRPACK.txt'):fresh+=note.encode()
    if name=='CHAY-SERVER.bat':
     sep=b'\r\n' if b'\r\n' in fresh else b'\n';mark=b'echo Kiem tra mod va bo cai Forge...'
     assert fresh.count(mark)==1
     fresh=fresh.replace(mark,phline.encode()+sep+b'if errorlevel 1 goto damaged'+sep+mark)
    changes[name]=(name,fresh)
  if idx==0:
   name='modrinth.index.json';ind=json.loads(src.read(name));assert ind['versionId']==OLD and not any('photon-' in f['path'] for f in ind['files'])
   ind.update(versionId=NEW,name='ISEKAI '+NEW+' • Astral VFX · BAT 8.2')
   ind['files'].append({'path':'mods/'+PN,'hashes':{'sha1':PIN['sha1'],'sha512':PIN['sha512']},'downloads':[PU],'fileSize':PIN['size'],'env':{'client':'required','server':'required'}})
   changes[name]=(name,json.dumps(ind,ensure_ascii=False).encode())
   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   matches=[i for i,s in enumerate(rows) if s.startswith('mods/Isekai-'+OLD+'.jar\t')];assert len(matches)==1
   i=matches[0];row=rows[i].split('\t');row[:3]=['mods/Isekai-'+NEW+'.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[i]='\t'.join(row)
   assert not any(PN in r for r in rows);rows.append('\t'.join(['mods/'+PN,str(PIN['size']),PIN['sha512'],PU]))
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(('mods/Isekai-'+OLD+'.jar').encode(),('mods/Isekai-'+NEW+'.jar').encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   sep=b'\r\n' if b'\r\n' in data else b'\n';data=data.rstrip(b'\r\n')+sep+(PH+'  mods/'+PN).encode()+sep
   changes[name]=(name,data)
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=3) as dst:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dst.writestr(n,src.read(info.filename) if b is None else b)
  with ZipFile(out/newName) as chk:
   assert chk.testzip() is None and len(chk.namelist())==len(src.namelist()) and len(chk.namelist())==len(set(chk.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert chk.read(n)==(src.read(info.filename) if b is None else b)
 smartName='Smart-Server.zip' if idx else 'Smart-Client.zip'
 with ZipFile(old/smartName) as prev,ZipFile(out/newName) as full,ZipFile(out/smartName,'w',ZIP_DEFLATED,compresslevel=3) as sm:
  for name in prev.namelist():
   if name=='SMART.tsv':sm.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];sm.writestr(actual,full.read(actual))
 with ZipFile(out/smartName) as sm,ZipFile(out/newName) as full:
  assert sm.testzip() is None and sm.read(newJar)==full.read(newJar)==binary
  assert sm.read('EXTERNAL-MODS.tsv')==full.read('EXTERNAL-MODS.tsv')
  for n in sm.namelist():
   if n!='SMART.tsv':assert sm.read(n)==full.read(n)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
(out/'SHA256.txt').write_text(''.join(f'{sha((out/n).read_bytes())}  {n}\n' for n in assets(NEW)),encoding='ascii')
subprocess.run([sys.executable,str(root/'v2/repair_rpg.py'),str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('ASTRAL048 CANDIDATE TEN PACKAGE PASS',sha(binary),flush=True)
