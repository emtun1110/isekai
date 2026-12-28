"""Construct all 10 code-only 0.3.38 packages from the verified public 0.3.37 release.
Keep BAT 7.7, dependency pins and world/config data unchanged."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,sys,shutil,re,subprocess
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'v2'))
from release_assets import assets,verify,catalog,BATS
OLD,NEW='0.3.37','0.3.38'
with ZipFile(Path(sys.argv[1])/'Isekai-0.3.37-Server.zip') as z:BASE_SHA=hashlib.sha256(z.read('Server/mods/Isekai-0.3.37.jar')).hexdigest()
old,jar,out,ecj,bats=map(lambda p:Path(p).resolve(),sys.argv[1:6])
sha=lambda x:hashlib.sha256(x).hexdigest()
assert len(verify(old,OLD))==10
out.mkdir(parents=True,exist_ok=False)
newjar=out.parent/'Isekai-0.3.38.jar'
with ZipFile(jar) as a,ZipFile(newjar,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for info in a.infolist():
  data=a.read(info.filename)
  if info.filename=='META-INF/mods.toml':
   assert data.count(b'version="0.3.37"')==2
   data=data.replace(b'version="0.3.37"',b'version="0.3.38"')
  b.writestr(info,data)
binary=newjar.read_bytes()
with ZipFile(jar) as a,ZipFile(newjar) as b:
 assert b.testzip() is None
 assert set(a.namelist())==set(b.namelist()) and [n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]==['META-INF/mods.toml']
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n or 'PrivateYsmForgeCheck' in n for n in b.namelist())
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
  for name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
   if name in src.namelist():
    data=src.read(name);newData=data.replace(OLD.encode(),NEW.encode())
    if name in ('Server/HUONG-DAN.txt','overrides/00-MRPACK.txt'):
     newData+=("""
ISEKAI 0.3.38 • Ngoại trang được phép chia sẻ / BAT 7.7
- Cập nhật server để đồng bộ chính xác model được duyệt. Nếu model đã đủ và đúng SHA-256, tự bỏ qua. Nếu có bản sao cũ đúng checksum thì dùng lại; nếu thiếu, lấy từ nguồn công khai đã xác minh.
- Cửa hàng chỉ hiện model server đã bật hoặc người chơi đã sở hữu; chưa xác minh quyền chia sẻ thì chưa mở bán. Giữ danh mục gốc, bảng giá và quyền sở hữu.
- Không thay cổng, IP, xác thực, whitelist hoặc world. Bạn bè không cần mã mời/GitHub nếu chơi server kết nối thường.
- Chế độ riêng cũ vẫn là tùy chọn, không tự bật lại khi đã tắt.
- Cập nhật đồng bộ máy chủ và người chơi trước khi kết nối.
""").encode('utf-8')
    if data!=newData:changes[name]=(name,newData)
  if index==0:
   name='modrinth.index.json';idx=json.loads(src.read(name));assert idx['versionId']==OLD
   idx.update(versionId=NEW,name='ISEKAI '+NEW+' • Ngoại trang riêng · BAT 7.7')
   changes[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   matches=[i for i,s in enumerate(rows) if s.startswith('mods/Isekai-'+OLD+'.jar\t')];assert len(matches)==1
   n=matches[0];row=rows[n].split('\t');row[:3]=['mods/Isekai-'+NEW+'.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[n]='\t'.join(row)
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(('mods/Isekai-'+OLD+'.jar').encode(),('mods/Isekai-'+NEW+'.jar').encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   changes[name]=(name,data)
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=3) as dest:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dest.writestr(n,src.read(info.filename) if b is None else b)
  with ZipFile(out/newName) as check:
   assert check.testzip() is None and len(check.namelist())==len(src.namelist()) and len(check.namelist())==len(set(check.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert check.read(n)==(src.read(info.filename) if b is None else b)
   assert check.read('EXTERNAL-MODS.tsv')==src.read('EXTERNAL-MODS.tsv')
 smartName='Smart-Server.zip' if index else 'Smart-Client.zip'
 with ZipFile(old/smartName) as prev,ZipFile(out/newName) as full,ZipFile(out/smartName,'w',ZIP_DEFLATED,compresslevel=3) as smart:
  assert prev.testzip() is None
  for name in prev.namelist():
   if name=='SMART.tsv':smart.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];smart.writestr(actual,full.read(actual))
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
print('PUBLIC038 10 PACKAGE PASS',sha(binary),flush=True)


