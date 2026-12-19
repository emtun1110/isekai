"""Run in the directory with the two official 2.0.1 archives."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED, ZipInfo
import hashlib,json
def sha(data):
    return hashlib.sha256(data).hexdigest()
mod=Path(__file__).with_name('Isekai-3.4.0.jar').read_bytes()
from updater import bootstrap
from urllib.request import Request,urlopen
bootstrap()
extras=json.loads(Path(__file__).with_name("utilities.json").read_text())
for f in extras:
    path=Path(f["name"])
    if not path.exists():
        path.write_bytes(urlopen(Request(f["url"],headers={"User-Agent":"emtun1110/isekai/3.1"}),timeout=90).read())
    f["data"]=path.read_bytes()
    assert hashlib.sha512(f["data"]).hexdigest()==f["sha512"]
for source,digest in [
 ('ISEKAI-2.0.1-Client.mrpack','213cd422283f7008783ee05a39310c2c496b497bb1c49b2269c397db9e538bf8'),
 ('Isekai-2.0.1-Server.zip','f1ec02da858eba9b0f7552b94fb6c9ff1a9739f6bfbc4553afba2da1c7232261')]:
    assert sha(Path(source).read_bytes())==digest
    dest=source.replace('2.0.1','3.4.0')
    with ZipFile(source) as inp, ZipFile(dest,'w',ZIP_DEFLATED,compresslevel=1) as out:
        server=dest.endswith('zip')
        prefix='Server/' if server else 'overrides/'
        bat='CAP-NHAT-SERVER.bat' if server else 'CAP-NHAT-CLIENT.bat'
        out.writestr(ZipInfo(('' if server else prefix)+bat),Path(bat).read_bytes())
        for f in extras:
            if not server or f['server']:
                path=prefix+'mods/'+f['name']
                assert path not in inp.namelist()
                out.writestr(ZipInfo(path),f['data'])
        for name in inp.namelist():
            data=inp.read(name)
            if name.endswith('/Isekai-2.0.0.jar'):
                name=name.replace('2.0.0','3.4.0')
                data=mod
            elif name=='modrinth.index.json':
                index=json.loads(data)
                index.update(versionId='3.4.0',name='ISEKAI 3.4.0 • Vọng Tinh')
                data=json.dumps(index,ensure_ascii=False).encode()
            elif name.endswith(('.txt','.bat','.properties')):
                data=data.replace(b'Isekai-2.0.0.jar',b'Isekai-3.4.0.jar').replace(b'ISEKAI 2.0.1',b'ISEKAI 3.4.0').replace(b'ISEKAI 2.0.0',b'ISEKAI 3.4.0').replace(b'09cfd7b83785a78da6988524005c839ab972e023df8b3d1b5f2a5d8e13e7bd1e',sha(mod).encode())
            if name=='Server/server.properties':
                data=data.replace(b'max-players=20',b'max-players=5')
            elif name=='Server/HUONG-DAN.txt':
                data=data.decode().replace('Server mở cho mọi tài khoản được xác thực.', 'Server giới hạn 5 người, tắt danh sách trắng mặc định.').replace('Để chỉ chơi với bạn bè, dùng whitelist add Tên cho từng người rồi whitelist on.', 'Nếu nâng từ bản đã bật danh sách trắng, gõ whitelist off trong console.').encode()
            elif name.endswith('DANH-SACH-MOD.tsv'):
                rows=data.decode().splitlines()
                for i,row in enumerate(rows):
                    if row.startswith('mods/Isekai-'):
                        fields=row.split('\t')
                        fields[:3]=['mods/Isekai-3.4.0.jar',str(len(mod)),hashlib.sha512(mod).hexdigest()]
                        rows[i]='\t'.join(fields)
                rows += ['mods/'+f['name']+'\t'+str(len(f['data']))+'\t'+f['sha512']+'\t'+f['url'] for f in extras]
                data=('\n'.join(rows)+'\n').encode()
            if name=='Server/SHA256.txt':
                data=data.rstrip()+b'\r\n'+''.join(sha(f['data'])+'  mods/'+f['name']+'\r\n' for f in extras if f['server']).encode()
            out.writestr(ZipInfo(name),data,ZIP_DEFLATED,compresslevel=1)
    with ZipFile(dest) as z:
        assert z.testzip() is None
        assert [z.read(n) for n in z.namelist() if n.endswith('/Isekai-3.4.0.jar')]==[mod]
        if dest.endswith('zip'):
            for line in z.read('Server/SHA256.txt').decode().splitlines():
                h,p=line.split('  ',1)
                assert sha(z.read('Server/'+p))==h
            assert b'whitelist add' not in z.read('CHAY-SERVER.bat')
            assert b'Isekai-3.4.0.jar' in z.read('CHAY-SERVER.bat')
            assert {b'online-mode=true',b'server-ip=',b'server-port=25565',b'max-players=5',b'white-list=false'}<=set(z.read('Server/server.properties').splitlines())
        else:
            assert hashlib.sha512(mod).hexdigest().encode() in z.read('overrides/DANH-SACH-MOD.tsv')
            assert all(a in z.read('overrides/servers.dat') for a in [b'localhost',b'mtunz.ddns.net'])
        print(dest,sha(Path(dest).read_bytes()))

with ZipFile('Isekai-3.4.0-Server.zip') as a,ZipFile('ISEKAI-3.4.0-Client.mrpack') as b:
    for f in a.namelist():
        if f.startswith('Server/mods/'):
            assert a.read(f)==b.read(f.replace('Server/','overrides/',1))
paths=['Isekai-3.4.0-Server.zip','ISEKAI-3.4.0-Client.mrpack','CAP-NHAT-SERVER.bat','CAP-NHAT-CLIENT.bat']
Path('SHA256.txt').write_text(''.join(sha(Path(p).read_bytes())+'  '+p+'\n' for p in paths))
