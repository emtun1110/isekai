from pathlib import Path as P
import zipfile as z,hashlib,subprocess as sp
v='1.1.2-beta.6.1'
packer=P('repo/Pack.jar')
mod=P('../../output/Beta61/Isekai-'+v+'.jar')
mod.write_bytes(P('../run/b61.jar').read_bytes())
s=P('repo/tools/Pack.java').read_text().replace('1.1.2-beta.2',v)
s=s[:s.index('        byte[] base=')]+f'        byte[] mod=read("{mod.name}","{hashlib.sha256(mod.read_bytes()).hexdigest()}");\n'+s[s.index('        byte[] backup='):]
P('Pack.java').write_text(s)
sp.run(['java','-jar','ecj.jar','-17','-warn:none','-encoding','UTF-8','-proc:none','-d','classes','Pack.java'],check=True)
with z.ZipFile(packer) as a,z.ZipFile('Pack.jar','w') as b:
 for k in a.namelist():
  if not k.endswith('Friends.class'):b.writestr(z.ZipInfo(k),P('classes/Pack.class').read_bytes() if k=='Pack.class' else a.read(k))
P('verify.py').write_text(P('repo/tools/verify.py').read_text().replace('1.1.2-beta.2',v))
print(hashlib.sha256(mod.read_bytes()).hexdigest())
