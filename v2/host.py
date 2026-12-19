from pathlib import Path
import hashlib,json,struct,zipfile
def string(s):
    raw=s.encode()
    return struct.pack('>H',len(raw))+raw
def entry(name,ip):
    return b'\x08'+string('name')+string(name)+b'\x08'+string('ip')+string(ip)+b'\0'
servers=b'\x0a\0\0\x09'+string('servers')+b'\x0a\0\0\0\x02'+entry('ISEKAI | Online','mtunz.ddns.net')+entry('ISEKAI | Host','localhost')+b'\0'
guide="""ISEKAI 2.0.1 • Minecraft 1.20.1 • Forge 47.4.28 • Java 17
Máy host giải nén vào thư mục mới, chạy CHAY-SERVER.bat và chờ Done. Gõ stop để lưu và tắt.
Mọi người import Client.mrpack vào instance mới. Máy host chọn Host (localhost), người ngoài chọn Online (mtunz.ddns.net).
Cần tài khoản Minecraft Java hợp lệ. Server mở cho mọi tài khoản được xác thực.
Để chỉ chơi với bạn bè, dùng whitelist add Tên cho từng người rồi whitelist on.
Cập nhật DDNS tới IP public, mở tường lửa TCP 25565 và chuyển tiếp cổng đó tới IP LAN của máy host.
Nếu dùng CGNAT, liên hệ nhà mạng để có IP public. Kiểm tra từ mạng khác.
Sao lưu world trước khi nâng cấp. Chuyển từ offline sang online có thể đổi UUID, cần di chuyển dữ liệu nhân vật.
"""
for old,new,digest in [
('Isekai-2.0.0-Server-local.zip','Isekai-2.0.1-Server.zip','25f6d68e70aa489ba3eebf2e71e29b65773b94561ce8e26f83365ed568d8cdb4'),
('ISEKAI-2.0.0-Client.mrpack','ISEKAI-2.0.1-Client.mrpack','3493fbe1811383f460ccdea16cf5569e615729b281202747a0c1f31bb298b6e6')]:
    assert hashlib.sha256(Path(old).read_bytes()).hexdigest()==digest
    with zipfile.ZipFile(old) as src,zipfile.ZipFile(new,'w',zipfile.ZIP_DEFLATED,compresslevel=1) as dst:
        for k in src.namelist():
            b=src.read(k)
            if k=='Server/server.properties':
                settings=dict(line.split('=',1) for line in b.decode('latin1').splitlines() if '=' in line and not line.startswith('#'))
                settings.update({'server-ip':'','online-mode':'true','enforce-secure-profile':'true','motd':'ISEKAI 2.0.1 | mtunz.ddns.net'})
                b=''.join(f'{key}={v}\r\n' for key,v in settings.items()).encode('latin1')
            if k=='CHAY-SERVER.bat':
                b=b.replace(b'Backup --local',b'Backup').replace(b':launch\r\n',b':launch\r\nfindstr /i /x /c:"online-mode=true" server.properties >nul || goto fail\r\n').replace(b'May host dung localhost.',b'Host: localhost. Online: mtunz.ddns.net.')
                assert b'--local' not in b and b'online-mode=true' in b
            if k in ['Server/HUONG-DAN.txt','overrides/00-MRPACK.txt']:
                b=guide.encode('utf-8-sig')
            if k=='modrinth.index.json':
                d=json.loads(b)
                d.update(versionId='2.0.1',name='ISEKAI 2.0.1 • Vân Mây',summary='Online • mtunz.ddns.net | Host • localhost')
                b=json.dumps(d,ensure_ascii=False).encode()
            dst.writestr(k,b)
        if new.endswith('mrpack'):
            dst.writestr('overrides/servers.dat',servers)
    with zipfile.ZipFile(new) as z:
        assert z.testzip() is None
        if new.endswith('zip'):
            cfg=z.read('Server/server.properties').decode().splitlines()
            assert [x for x in cfg if x.startswith('server-ip=')]==['server-ip=']
            assert {'online-mode=true','server-port=25565','enable-rcon=false','enable-query=false'}<=set(cfg)
            for line in z.read('Server/SHA256.txt').decode().splitlines():
                h,path=line.split('  ',1)
                assert hashlib.sha256(z.read('Server/'+path)).hexdigest()==h
        else:
            assert z.read('overrides/servers.dat')==servers
        print(new,'OK')
