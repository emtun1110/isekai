"""Repack verified official 3.4.0 install media with the same 0.0.4 JAR on both sides."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED, ZipInfo
import hashlib
import json
import sys, subprocess
from release_assets import verify, catalog
from updater import launcher, compile_updater

OLD, NEW = '3.4.0', '0.0.4'
old_name, new_name = f'Isekai-{OLD}.jar', f'Isekai-{NEW}.jar'
old_mod_sha = '410e39f19a7e8ed65b7736d355ff9b87502dd694efcb4894ac529410617cdc44'
EXPECTED = (
    ('Isekai-3.4.0-Server.zip', '0f27faa3c3c5164904268f6d0ff1ac5e9aab8877c245307c7d20b4e4f1332dc1'),
    ('ISEKAI-3.4.0-Client.mrpack', '319fdd7abe8ec9fd4a884b615ef8068b5a1dfa9daebce7ded55cb7d794c46616'),
    ('CAP-NHAT-SERVER.bat', '947c2af6846d282d19f97a77fe5f02c016444f436f4418c9dd48f85dfac269ed'),
    ('CAP-NHAT-CLIENT.bat', '7127939651a51c1fd3ad5a681358df945862ee2312c6d41bc3c4c00eb5a6f634'),
)

def sha(data):
    return hashlib.sha256(data).hexdigest()

def checked(path, digest):
    data = path.read_bytes()
    if sha(data) != digest:
        raise ValueError(f'Unexpected baseline: {path}')
    return data

baseline, mod_path, out = map(Path, sys.argv[1:])
new = mod_path.read_bytes()
with ZipFile(mod_path) as z:
    assert z.testzip() is None and NEW.encode() in z.read('META-INF/mods.toml')
    assert {'vn/isekai/PactDailyShop.class','vn/isekai/PactSecretCatalog.class','vn/isekai/PactHudEditor.class','vn/isekai/PactBattleHud.class','vn/isekai/PactAtlasPeek.class','vn/isekai/PactMenuHub.class','vn/isekai/PactAtlasIcons.class'} <= set(z.namelist())
out.mkdir(parents=True, exist_ok=True)
payload = compile_updater()
def updater(name):
    return launcher('server' if 'SERVER' in name else 'client', payload)

manifest = []
archives = []
for src, digest in EXPECTED:
    data = checked(baseline / src, digest)
    dest = out / src.replace(OLD, NEW)
    if src.endswith('.bat'):
        dest.write_bytes(updater(src))
    else:
        changes = 0
        with ZipFile(baseline / src) as inp, ZipFile(dest, 'w') as target:
            if src.endswith('zip'):
                target.writestr(ZipInfo('ISEKAI-SERVER.txt'), b'ISEKAI server')
            else:
                target.writestr(ZipInfo('overrides/ISEKAI-CLIENT.txt'), b'ISEKAI client')
            for name in inp.namelist():
                data = inp.read(name)
                if name.endswith('/' + old_name):
                    assert sha(data) == old_mod_sha
                    name = name.replace(old_name, new_name)
                    data = new
                    changes += 1
                elif Path(name).name in ('CAP-NHAT-CLIENT.bat','CAP-NHAT-SERVER.bat'):
                    data = updater(name)
                elif name.endswith('/DANH-SACH-MOD.tsv'):
                    rows = data.decode().splitlines()
                    at = next(i for i,v in enumerate(rows) if v.startswith('mods/'+old_name+'\t'))
                    fields = rows[at].split('\t')
                    fields[:3] = ['mods/'+new_name, str(len(new)), hashlib.sha512(new).hexdigest()]
                    rows[at] = '\t'.join(fields)
                    data = ('\n'.join(rows)+'\n').encode()
                elif name == 'modrinth.index.json':
                    index = json.loads(data)
                    index.update(versionId=NEW, name=f'ISEKAI {NEW} • Sổ Dị Giới')
                    data = json.dumps(index, ensure_ascii=False).encode()
                elif name.endswith(('.txt','.bat')) and not name.endswith(('CAP-NHAT-SERVER.bat','CAP-NHAT-CLIENT.bat')):
                    data = data.replace(old_name.encode(), new_name.encode()).replace(
                        b'ISEKAI 3.4.0', b'ISEKAI 0.0.4').replace(old_mod_sha.encode(),sha(new).encode())
                target.writestr(ZipInfo(name), data, ZIP_DEFLATED, compresslevel=1)
        assert changes == 1
        with ZipFile(dest) as z:
            assert z.testzip() is None and len(set(z.namelist()))==len(z.namelist())
            if src.endswith('zip'):
                for line in z.read('Server/SHA256.txt').decode().splitlines():
                    h, member = line.split('  ',1)
                    assert sha(z.read('Server/'+member))==h
                assert not any('/world/' in n or '/playerdata/' in n for n in z.namelist())
                assert {b'online-mode=true',b'max-players=5'}<=set(z.read('Server/server.properties').splitlines())
            else:
                assert hashlib.sha512(new).hexdigest().encode() in z.read('overrides/DANH-SACH-MOD.tsv')
        archives.append(dest)
    manifest.append(f'{sha(dest.read_bytes())}  {dest.name}\n')
with ZipFile(archives[0]) as server, ZipFile(archives[1]) as client:
    mods = [n for n in server.namelist() if n.startswith('Server/mods/') and n.endswith('.jar')]
    for z, prefix, side in [(server,'','SERVER'),(client,'overrides/','CLIENT')]:
        bat = f'CAP-NHAT-{side}.bat'
        assert z.read(prefix+bat)==(out/bat).read_bytes()
    assert len(mods)==45 and sum(n.startswith('overrides/mods/') and n.endswith('.jar') for n in client.namelist())==63
    assert all(server.read(n)==client.read(n.replace('Server/','overrides/',1)) for n in mods)
index=out/'MODS.txt'
index.write_bytes(catalog(out,NEW))
manifest.append(f'{sha(index.read_bytes())}  {index.name}\n')
both=out/'CAP-NHAT-BOTH.bat'
subprocess.run([sys.executable,'v2/combined.py',str(both)],check=True)
manifest.append(f'{sha(both.read_bytes())}  {both.name}\n')
(out/'SHA256.txt').write_text(''.join(manifest),encoding='ascii')
verify(out,NEW)
print('PACK341 PASS: archives, manifest, 45 identical shared JARs')
