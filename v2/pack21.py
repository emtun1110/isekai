"""Run in the directory with the two official 2.0.1 archives."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json
def sha(data):
    return hashlib.sha256(data).hexdigest()
mod=Path(__file__).with_name('Isekai-2.2.1.jar').read_bytes()
for source,digest in [
 ('ISEKAI-2.0.1-Client.mrpack','213cd422283f7008783ee05a39310c2c496b497bb1c49b2269c397db9e538bf8'),
 ('Isekai-2.0.1-Server.zip','f1ec02da858eba9b0f7552b94fb6c9ff1a9739f6bfbc4553afba2da1c7232261')]:
    assert sha(Path(source).read_bytes())==digest
    dest=source.replace('2.0.1','2.2.1')
    with ZipFile(source) as inp, ZipFile(dest,'w',ZIP_DEFLATED,compresslevel=1) as out:
        for name in inp.namelist():
            data=inp.read(name)
            if name.endswith('/Isekai-2.0.0.jar'):
                name=name.replace('2.0.0','2.2.1')
                data=mod
            elif name=='modrinth.index.json':
                index=json.loads(data)
                index.update(versionId='2.2.1',name='ISEKAI 2.2.1 • Hầm Sao')
                data=json.dumps(index,ensure_ascii=False).encode()
            elif name.endswith(('.txt','.bat','.properties')):
                data=data.replace(b'Isekai-2.0.0.jar',b'Isekai-2.2.1.jar').replace(b'ISEKAI 2.0.1',b'ISEKAI 2.2.1').replace(b'ISEKAI 2.0.0',b'ISEKAI 2.2.1').replace(b'09cfd7b83785a78da6988524005c839ab972e023df8b3d1b5f2a5d8e13e7bd1e',sha(mod).encode())
            if name=='Server/server.properties':
                data=data.replace(b'max-players=20',b'max-players=5').replace(b'white-list=false',b'white-list=true')
            elif name=='Server/HUONG-DAN.txt':
                data=data.decode().replace('Server mở cho mọi tài khoản được xác thực.', 'Server giới hạn 5 người, đã bật danh sách trắng.').replace('Để chỉ chơi với bạn bè, dùng whitelist add Tên cho từng người rồi whitelist on.', 'Sau khi thấy Done, gõ whitelist add TenMinecraft trong console cho cả chủ máy và từng bạn. Kiểm tra bằng whitelist list.').encode()
            elif name=='CHAY-SERVER.bat':
                data=data.replace(b'echo Cho dong Done',b'echo Sau Done, go whitelist add TenMinecraft cho chu may va tung ban. Kiem tra bang whitelist list.\r\necho Cho dong Done')
            out.writestr(name,data)
    with ZipFile(dest) as z:
        assert z.testzip() is None
        assert [z.read(n) for n in z.namelist() if n.endswith('/Isekai-2.2.1.jar')]==[mod]
        if dest.endswith('zip'):
            for line in z.read('Server/SHA256.txt').decode().splitlines():
                h,p=line.split('  ',1)
                assert sha(z.read('Server/'+p))==h
            assert b'whitelist add TenMinecraft' in z.read('CHAY-SERVER.bat')
            assert b'Isekai-2.2.1.jar' in z.read('CHAY-SERVER.bat')
            assert {b'online-mode=true',b'server-ip=',b'server-port=25565',b'max-players=5',b'white-list=true'}<=set(z.read('Server/server.properties').splitlines())
        else:
            assert all(a in z.read('overrides/servers.dat') for a in [b'localhost',b'mtunz.ddns.net'])
        print(dest,sha(Path(dest).read_bytes()))
