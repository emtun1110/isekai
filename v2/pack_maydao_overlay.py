"""Repack the verified 0.1.1 install media with the same new mod for both sides."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
from shutil import copyfile
import subprocess, re, json, hashlib, sys
from release_assets import assets, BATS, catalog, verify
from key_profile import fresh_options, profile

OLD,NEW='0.1.1','0.3.12'
base,mod,out=map(Path,sys.argv[1:4])
verify(base,OLD)
out.mkdir(parents=True,exist_ok=True)
def sha(data):return hashlib.sha256(data).hexdigest()
old_name,new_name=f'Isekai-{OLD}.jar',f'Isekai-{NEW}.jar'
champ='champions-forge-1.20.1-2.1.10.2.jar'
elite=Path('work/champions.jar').read_bytes()
elite_sha=hashlib.sha512(elite).hexdigest()
assert elite_sha=='1712ea49acb28a2ce624fcd0a3f82c28c38db8691b7e7498f5d14e77dd0abdb6b186ddade2f9e2f97dcaf1863c4bbc2cfbfa84eae095d5ba6d6f9a79329f7998'
binary=mod.read_bytes()
with ZipFile(mod) as game:
    assert game.testzip() is None
    assert f'version="{NEW}"'.encode() in game.read('META-INF/mods.toml')
    assert {'vn/isekai/PactMayaViews.class','vn/isekai/PactMayaData.class','vn/isekai/PactTowerMenu.class','vn/isekai/PactSkillPulse.class','vn/isekai/PactMenuFlow.class'}<=set(game.namelist())
subprocess.run(['java','-jar','work/ecj.jar','-17','-encoding','UTF-8','-proc:none','-d','output/backup117','work/repo/tools/Backup.java'],check=True)
helper=Path('output/backup117/Backup.class').read_bytes()
for side,n in enumerate(assets(OLD)[:2]):
    target=out/assets(NEW)[side]
    prefix=('overrides/','Server/')[side]
    with ZipFile(base/n) as src,ZipFile(target,'w') as dst:
        dst.writestr(ZipInfo(prefix+'mods/'+champ),elite,ZIP_DEFLATED)
        changes=0
        for old_path in src.namelist():
            name=old_path
            data=src.read(name)
            if name==prefix+'mods/'+old_name:
                assert sha(data)=='2b09d7708bd74368991ce269bc58b2c5b1a0573d1ab8acadbab013ce4e8dc6ed'
                name=prefix+'mods/'+new_name
                data=binary
                changes+=1
            elif name==('' if side else 'overrides/')+BATS[side]:
                data=Path(BATS[side]).read_bytes()
            elif name in ('Server/HUONG-DAN.txt','overrides/00-MRPACK.txt'):
                data=data.replace(b'ISEKAI 0.0.5',b'ISEKAI '+NEW.encode())
            elif side and name=='CHAY-SERVER.bat':
                data=data.replace(b'Kiem tra 43 mod',b'Kiem tra mod')
                data=re.sub(rb'Isekai-[0-9.]+[.]jar',new_name.encode(),data)
                data=re.sub(rb'title ISEKAI [0-9.]+',b'title ISEKAI '+NEW.encode(),data)
                data=data.replace(b'-cp backup Backup\r\n',b'-cp backup Backup --rpg\r\n')
                assert new_name.encode() in data and b'Backup --rpg' in data
            elif not side and name=='overrides/options.txt':
                data=fresh_options(data) # Only fresh install media; existing updater preserves options.txt.
            elif name=='modrinth.index.json':
                index=json.loads(data);index.update(versionId=NEW,name=f'ISEKAI {NEW} • Sổ Dị Giới')
                data=json.dumps(index,ensure_ascii=False).encode()
            elif name==prefix+'DANH-SACH-MOD.tsv':
                rows=data.decode().splitlines()
                rows.append(f'mods/{champ}\t{len(elite)}\t{elite_sha}\thttps://cdn.modrinth.com/data/VJZc5cJx/versions/lC2uBBu2/{champ}')
                i=next(i for i,line in enumerate(rows) if line.startswith('mods/'+old_name+'\t'))
                fields=rows[i].split('\t')
                fields[:3]=['mods/'+new_name,str(len(binary)),hashlib.sha512(binary).hexdigest()]
                rows[i]='\t'.join(fields);data=('\n'.join(rows)+'\n').encode()
            elif side and name=='Server/backup/Backup.class':
                data=helper
            elif side and name=='Server/SHA256.txt':
                data=data.rstrip()+f'\n{sha(elite)}  mods/{champ}\n'.encode()
                guide=src.read('Server/HUONG-DAN.txt')
                data=data.replace(sha(guide).encode(),sha(guide.replace(b'ISEKAI 0.0.5',b'ISEKAI '+NEW.encode())).encode())
                prior=sha(src.read('Server/backup/Backup.class')).encode()
                assert data.count(prior)==1
                data=data.replace(prior,sha(helper).encode())
                old_hash='2b09d7708bd74368991ce269bc58b2c5b1a0573d1ab8acadbab013ce4e8dc6ed'
                assert data.count(old_name.encode())==1 and data.count(old_hash.encode())==1
                data=data.replace(old_name.encode(),new_name.encode()).replace(old_hash.encode(),sha(binary).encode())
            dst.writestr(ZipInfo(name),data,ZIP_DEFLATED,compresslevel=1)
        assert changes==1
    with ZipFile(target) as z:
        assert z.testzip() is None and len(set(z.namelist()))==len(z.namelist())
        assert not any('/world/' in p or '/playerdata/' in p for p in z.namelist())
        if side:
            assert re.search(rb'(?m)^\s*maxLevel\s*=\s*500\s*$',z.read('Server/config/rpgleveling/player.toml'))
            assert {b'online-mode=true',b'max-players=5'}<=set(z.read('Server/server.properties').splitlines())
            for line in z.read('Server/SHA256.txt').decode().splitlines():
                h,p=line.split('  ',1)
                assert sha(z.read('Server/'+p))==h,p
        else:
            assert hashlib.sha512(binary).hexdigest().encode() in z.read('overrides/DANH-SACH-MOD.tsv')
            options=dict(line.split(':',1) for line in z.read('overrides/options.txt').decode().splitlines() if ':' in line)
            assert all(options.get('key_'+name)==key for name,key in profile().items())
    with ZipFile(target) as z, ZipFile(out/assets(NEW)[6+side],'w',compression=ZIP_DEFLATED) as patch:
        reuse=[]
        for path in z.namelist():
            if path.startswith(prefix+'mods/') and path.endswith('.jar') and not path.endswith(('/'+new_name,'/'+champ)):
                reuse.append(sha(z.read(path))+'\t'+path.split('/')[-1])
            elif path=='Server/config/rpgleveling/player.toml' or path.endswith(('.bat','.txt','.tsv','Backup.class','/'+champ,'/'+new_name)):
                patch.writestr(path,z.read(path))
        patch.writestr("SMART.tsv","\n".join(reuse))
for bat in BATS:
    copyfile(bat,out/bat)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
(out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in assets(NEW)),encoding='ascii')
verify(out,NEW)
print('MAYA PACK PASS: identical mod, server constraints, archive checksums and original Smart Updater')
