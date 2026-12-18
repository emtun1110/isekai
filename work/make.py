from pathlib import Path as P
import zipfile as z,hashlib,subprocess as sp
base=P('repo/Isekai-1.1.2-beta.1.jar')
packer=P('repo/Pack.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='415d92d72e0d5a05f42c553568ba6942091e6056ae5db3b70adc2aa97ff9e7c9'
assert hashlib.sha256(packer.read_bytes()).hexdigest()=='655b9e8f3a5b73ec2df5294017540d842386d268fdd919036012f0dc31cceb6e'
sp.run(['bash','compile.sh'],check=True)
v='1.1.2-beta.3'
out=P('../output');out.mkdir(exist_ok=True)
mod=out/f'Isekai-{v}.jar'
with z.ZipFile(base) as a,z.ZipFile(packer) as b,z.ZipFile(mod,'w') as dst:
 data={n:a.read(n) for n in a.namelist()}
 key='META-INF/mods.toml'
 data[key]=data[key].replace(b'1.1.2-beta.1',v.encode())
 for n in ['Isekai','ArenaCache','MoonBuild','Sanctum','Keeper','Retreat','Fast','Friends']:
  k='vn/isekai/'+n+'.class'
  data[k]=b.read(k) if n=='Friends' else (P('classes')/k).read_bytes()
 for k,r in data.items():dst.writestr(z.ZipInfo(k),r,z.ZIP_DEFLATED)
with z.ZipFile(mod) as a,z.ZipFile(base) as b:
 assert a.testzip() is None and len(a.namelist())==407
 print('Changed', [n for n in b.namelist() if a.read(n)!=b.read(n)])
 assert all(int.from_bytes(a.read(n)[6:8],'big')<=61 for n in a.namelist() if n.endswith('.class'))
s=P('repo/tools/Pack.java').read_text().replace('1.1.2-beta.2',v)
s=s[:s.index('        byte[] base=')]+f'        byte[] mod=read("{mod.name}","{hashlib.sha256(mod.read_bytes()).hexdigest()}");\n'+s[s.index('        byte[] backup='):]
P('Pack.java').write_text(s)
sp.run(['java','-jar','ecj.jar','-17','-warn:none','-encoding','UTF-8','-proc:none','-d','classes','Pack.java'],check=True)
with z.ZipFile(packer) as a,z.ZipFile('Pack.jar','w') as b:
 for k in a.namelist():
  if not k.endswith('Friends.class'):b.writestr(z.ZipInfo(k),P('classes/Pack.class').read_bytes() if k=='Pack.class' else a.read(k))
P('verify.py').write_text(P('repo/tools/verify.py').read_text().replace('1.1.2-beta.2',v))
print(hashlib.sha256(mod.read_bytes()).hexdigest())
