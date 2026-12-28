"""Construct all ten 0.3.34 packages from exact public 0.3.33; pinned YSM via official URL, no third-party model files."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,sys,shutil,re,subprocess
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'v2'))
from release_assets import assets,verify,catalog,BATS
OLD,NEW='0.3.33','0.3.34'
BASE_SHA='dfa21c41d467bcd31f73c63b25c9471a83aba3d6c6b4067c0cc95e09a42030bd'
old,jar,out,ecj,bats=map(lambda p:Path(p).resolve(),sys.argv[1:6])
ysm=json.loads((root/'v2/world0334/ysm-dependency.json').read_text())
external_line=('\t'.join(ysm[k] for k in ('name','sha256','url'))+'\n').encode('ascii')
config=b'DefaultModelId = "default"\nDefaultModelTexture = "default"\nCanSwitchModel = false\nClientNotDisplayModels = []\n'
config_path='defaultconfigs/yes_steve_model-server.toml'
sha=lambda x:hashlib.sha256(x).hexdigest()
assert len(verify(old,OLD))==10
out.mkdir(parents=True,exist_ok=False)
newjar=out.parent/'Isekai-0.3.34.jar'
with ZipFile(jar) as a,ZipFile(newjar,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for info in a.infolist():
  data=a.read(info.filename)
  if info.filename=='META-INF/mods.toml':
   assert data.count(b'version="0.3.33"')==2
   data=data.replace(b'version="0.3.33"',b'version="0.3.34"')
  b.writestr(info,data)
binary=newjar.read_bytes()
with ZipFile(jar) as a,ZipFile(newjar) as b:
 assert b.testzip() is None
 assert set(a.namelist())==set(b.namelist()) and [n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]==['META-INF/mods.toml']
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n for n in b.namelist())
for n in BATS:shutil.copy2(bats/n,out/n)
for index,prefix in enumerate(('overrides/','Server/')):
 oldName,newName=assets(OLD)[index],assets(NEW)[index]
 oldJar,newJar=prefix+'mods/Isekai-'+OLD+'.jar',prefix+'mods/Isekai-'+NEW+'.jar'
 changes={}
 with ZipFile(old/oldName) as src:
  assert src.testzip() is None and sha(src.read(oldJar))==BASE_SHA
  assert len(src.namelist())==len(set(src.namelist()))
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',n) for n in src.namelist())
  changes[oldJar]=(newJar,binary)
  bat=("" if index else "overrides/")+BATS[index]
  changes[bat]=(bat,(bats/BATS[index]).read_bytes())
  name="EXTERNAL-MODS.tsv";changes[name]=(name,src.read(name)+external_line)
  additions={prefix+config_path:config}
  if index:
   name="CHAY-SERVER.bat";fixed=src.read(name).replace(OLD.encode(),NEW.encode())
   # A literal percent in BAT must be doubled; PowerShell receives the pinned URL.
   url=ysm['url'].replace('%','%%')
   cmd=("$p='mods/"+ysm['name']+"';if(!(Test-Path -LiteralPath $p -PathType Leaf)){$t=$p+'.download';try{Invoke-WebRequest -UseBasicParsing -Uri '"+url+"' -OutFile $t;if((Get-FileHash -LiteralPath $t -Algorithm SHA256).Hash -ne '"+ysm['sha256']+"'){throw 'Sai SHA-256 YSM'};Move-Item -LiteralPath $t -Destination $p}finally{if(Test-Path -LiteralPath $t){Remove-Item -LiteralPath $t -Force}}}")
   launch="powershell.exe -NoProfile -NonInteractive -Command \"$ErrorActionPreference='Stop';"+cmd+"\"\r\nif errorlevel 1 goto damaged\r\n"
   # Append a separate bounded command, preserving earlier dependency checks.
   assert fixed.count(b'echo Kiem tra mod va bo cai Forge...')==1
   fixed=fixed.replace(b'echo Kiem tra mod va bo cai Forge...',launch.encode('ascii')+b'echo Kiem tra mod va bo cai Forge...')
   changes[name]=(name,fixed)

  for name in ('Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
   if name in src.namelist():
    data=src.read(name);newData=data.replace(OLD.encode(),NEW.encode())
    if name in ('Server/HUONG-DAN.txt','overrides/00-MRPACK.txt'):
     newData+=("""
ISEKAI 0.3.34 — THẾ GIỚI DỊ GIỚI SỐNG
- Người đang chơi: tắt game/server đúng cách, sao lưu world, chạy CAP-NHAT-CLIENT.bat và CAP-NHAT-SERVER.bat hiện có (hoặc BOTH). Khi chọn cập nhật, BAT tự nâng lên 7.5; không cần tạo map mới.
- YSM 2.6.5 lấy từ nguồn chính thức, tự cài khi import/khởi chạy hoặc cập nhật. Cài đúng cả client/server. Thiết lập chống mặc trái phép được sao lưu trước khi đổi; ngoại trang, xu và dữ liệu world cũ vẫn giữ.
- Menu N → Cửa hàng → Ngoại Trang: 58 mục trong danh mục, tám bậc. Chỉ những model có tệp hợp lệ trên server và được chủ server xác minh quyền sử dụng mới được bán/mặc. Gói công khai không chứa model bên thứ ba không được phép phân phối. Không trừ xu cho model thiếu.
- Menu N → Khám Phá: sự kiện gần đây, nhiệm vụ Chill tuần và gợi ý khám phá. Di tích/hầm ngục mới chỉ sinh ở vùng đất chưa tạo; nhà và tiến độ cũ không bị xóa.
- Phím Z vẫn dành cho chiêu nghề. Menu animation YSM mặc định chuyển sang F10 (nếu trùng phím, để chưa gán); cấu hình tùy chỉnh khác giữ nguyên.
""").encode('utf-8')
    if data!=newData:changes[name]=(name,newData)
  if index==0:
   name='modrinth.index.json';idx=json.loads(src.read(name));assert idx['versionId']==OLD
   idx.update(versionId=NEW,name='ISEKAI '+NEW+' • Thế Giới Dị Giới Sống · BAT 7.5')
   assert not any(f['path']=='mods/'+ysm['name'] for f in idx['files'])
   idx['files'].append({'path':'mods/'+ysm['name'],'hashes':{k:ysm[k] for k in ('sha1','sha512')},'env':{'client':'required','server':'required'},'downloads':[ysm['url']],'fileSize':ysm['size']})
   changes[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
   name=prefix+'options.txt';options=src.read(name)
   key=b'key_key.yes_steve_model.animation_roulette.desc:'
   assert key not in options and not any(l.startswith(b'key_') and l.rstrip().endswith(b':key.keyboard.f10') for l in options.splitlines())
   newline=b'\r\n' if b'\r\n' in options else b'\n'
   if not options.endswith(b'\n'):options+=newline
   changes[name]=(name,options+key+b'key.keyboard.f10'+newline)

   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   matches=[i for i,s in enumerate(rows) if s.startswith('mods/Isekai-'+OLD+'.jar\t')];assert len(matches)==1
   n=matches[0];row=rows[n].split('\t');row[:3]=['mods/Isekai-'+NEW+'.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[n]='\t'.join(row);rows.append('\t'.join(['mods/'+ysm['name'],str(ysm['size']),ysm['sha512'],ysm['url']]))
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(('mods/Isekai-'+OLD+'.jar').encode(),('mods/Isekai-'+NEW+'.jar').encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   data+=f"{ysm['sha256']}  mods/{ysm['name']}\n".encode('ascii')
   changes[name]=(name,data)
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=3) as dest:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dest.writestr(n,src.read(info.filename) if b is None else b)
   for n,b in additions.items():dest.writestr(n,b)
  with ZipFile(out/newName) as check:
   assert check.testzip() is None and len(check.namelist())==len(src.namelist())+len(additions) and len(check.namelist())==len(set(check.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert check.read(n)==(src.read(info.filename) if b is None else b)
   assert check.read('EXTERNAL-MODS.tsv')==src.read('EXTERNAL-MODS.tsv')+external_line
   assert check.read(prefix+config_path)==config
 smartName='Smart-Server.zip' if index else 'Smart-Client.zip'
 with ZipFile(old/smartName) as prev,ZipFile(out/newName) as full,ZipFile(out/smartName,'w',ZIP_DEFLATED,compresslevel=3) as smart:
  assert prev.testzip() is None
  for name in prev.namelist():
   if name=='SMART.tsv':smart.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];smart.writestr(actual,full.read(actual))
  for n in additions:smart.writestr(n,full.read(n))
 with ZipFile(out/smartName) as smart,ZipFile(out/newName) as full:
  assert smart.testzip() is None and smart.read(newJar)==full.read(newJar)==binary
  assert smart.read('EXTERNAL-MODS.tsv')==full.read('EXTERNAL-MODS.tsv')
  for name in smart.namelist():
   if name!='SMART.tsv':assert smart.read(name)==full.read(name)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
names=assets(NEW)
(out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in names),encoding='ascii')
subprocess.run([sys.executable,str(root/"v2/repair_rpg.py"),str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('WORLD0334 10 PACKAGE PASS',sha(binary),flush=True)
