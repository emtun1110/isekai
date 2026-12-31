from pathlib import Path
from zipfile import ZipFile
import hashlib,base64,io,sys
out,dst=map(Path,sys.argv[1:3])
dst.mkdir(parents=True,exist_ok=True)
payloads=[]
for side in ['CLIENT','SERVER','BOTH']:
    p=out/f'CAP-NHAT-{side}.bat'
    lines=p.read_bytes().splitlines()
    head=b'\n'.join(l for l in lines if not l.startswith(b'::DATA '))
    payload=base64.b64decode(b''.join(l[7:] for l in lines if l.startswith(b'::DATA ')),validate=True)
    assert lines[1]==f'::ISEKAI {side.lower()} 9.3'.encode()
    assert lines[2]==b'::PRODUCT ISEKAI Launcher 1.0.2'
    assert hashlib.sha256(payload).hexdigest().upper().encode() in head
    assert b'/plain' not in head and b'javaw.exe' in head and len(p.read_bytes())<4194304
    with ZipFile(io.BytesIO(payload)) as z:
        assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
        assert 'LauncherHealth.class' in z.namelist() and 'Launcher.class' in z.namelist()
        assert all('/' not in n and '\\' not in n and '..' not in n for n in z.namelist())
        if side=='BOTH':z.extractall(dst)
    payloads.append(payload)
    print('EXACT PAYLOAD VERIFIED',side)
assert payloads[0]==payloads[1]==payloads[2]
