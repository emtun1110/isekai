import glob, zipfile, hashlib, json, sys, pathlib
root=pathlib.Path(sys.argv[1])
s,c=[zipfile.ZipFile(next(root.glob('*.'+ext))) for ext in ('zip','mrpack')]
for f in s,c:
 assert f.testzip() is None
 assert len(set(f.namelist()))==len(f.namelist())
assert b'eula=false' in s.read('Server/eula.txt')
assert b'backup Backup' in s.read('CHAY-SERVER.bat')
for line in s.read('Server/SHA256.txt').decode().splitlines():
 h,p=line.split('  ')
 assert hashlib.sha256(s.read('Server/'+p)).hexdigest()==h,p
print('Server SHA256',len(s.read('Server/SHA256.txt').splitlines()))
checked=0
for line in c.read('overrides/DANH-SACH-MOD.tsv').decode('utf-8-sig').splitlines():
 if not line.startswith('mods/'):continue
 p,n,h,*_=line.split('\t')
 data=c.read('overrides/'+p)
 assert len(data)==int(n) and hashlib.sha512(data).hexdigest()==h,p
 checked+=1
assert checked==58
assert json.loads(c.read('modrinth.index.json'))['versionId']=='1.1.2-beta.1'
mods=[p for p in s.namelist() if p.startswith('Server/mods/')]
assert len(mods)==43
for p in mods:assert s.read(p)==c.read(p.replace('Server/','overrides/'))
print('58 client hashes, 43 common mods verified')
