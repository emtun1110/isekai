"""Repack the verified 0.0.6 install media with the same new mod for both sides."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
from shutil import copyfile
import json, hashlib, sys
from release_assets import assets, BATS, catalog, verify

OLD,NEW='0.0.6','0.0.7'
base,mod,out=map(Path,sys.argv[1:4])
verify(base,OLD)
out.mkdir(parents=True,exist_ok=True)
def sha(data):return hashlib.sha256(data).hexdigest()
old_name,new_name=f'Isekai-{OLD}.jar',f'Isekai-{NEW}.jar'
binary=mod.read_bytes()
with ZipFile(mod) as game:
    assert game.testzip() is None
    assert f'version="{NEW}"'.encode() in game.read('META-INF/mods.toml')
    assert {'vn/isekai/PactMayaViews.class','vn/isekai/PactMayaData.class'}<=set(game.namelist())
for side,n in enumerate(assets(OLD)[:2]):
    target=out/assets(NEW)[side]
    prefix=('overrides/','Server/')[side]
    with ZipFile(base/n) as src,ZipFile(target,'w') as dst:
        changes=0
        for old_path in src.namelist():
            name=old_path
            data=src.read(name)
            if name==prefix+'mods/'+old_name:
                assert sha(data)=='5f59be6827588b2e4491b361c563adf9b51041526d6cc8f688b30ed4a6f6d954'
                name=prefix+'mods/'+new_name
                data=binary
                changes+=1
            elif name=='modrinth.index.json':
                index=json.loads(data);index.update(versionId=NEW,name=f'ISEKAI {NEW} • Danh mục tính năng')
                data=json.dumps(index,ensure_ascii=False).encode()
            elif name==prefix+'DANH-SACH-MOD.tsv':
                rows=data.decode().splitlines()
                i=next(i for i,line in enumerate(rows) if line.startswith('mods/'+old_name+'\t'))
                fields=rows[i].split('\t')
                fields[:3]=['mods/'+new_name,str(len(binary)),hashlib.sha512(binary).hexdigest()]
                rows[i]='\t'.join(fields);data=('\n'.join(rows)+'\n').encode()
            elif side and name=='Server/SHA256.txt':
                old_hash='5f59be6827588b2e4491b361c563adf9b51041526d6cc8f688b30ed4a6f6d954'
                assert data.count(old_name.encode())==1 and data.count(old_hash.encode())==1
                data=data.replace(old_name.encode(),new_name.encode()).replace(old_hash.encode(),sha(binary).encode())
            dst.writestr(ZipInfo(name),data,ZIP_DEFLATED,compresslevel=1)
        assert changes==1
    with ZipFile(target) as z:
        assert z.testzip() is None and len(set(z.namelist()))==len(z.namelist())
        assert not any('/world/' in p or '/playerdata/' in p for p in z.namelist())
        if side:
            assert {b'online-mode=true',b'max-players=5'}<=set(z.read('Server/server.properties').splitlines())
            for line in z.read('Server/SHA256.txt').decode().splitlines():
                h,p=line.split('  ',1)
                assert sha(z.read('Server/'+p))==h,p
        else:
            assert hashlib.sha512(binary).hexdigest().encode() in z.read('overrides/DANH-SACH-MOD.tsv')
for bat in BATS:
    copyfile(base/bat,out/bat)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
(out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in assets(NEW)),encoding='ascii')
verify(out,NEW)
print('MAYA PACK PASS: identical mod, server constraints, archive checksums and original Smart Updater')
