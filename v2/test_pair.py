"""Integration check using genuine 3.7.8 packs and the 3.7.9 Latest endpoint."""
from pathlib import Path
import subprocess, zipfile, hashlib, tempfile, shutil, os

with tempfile.TemporaryDirectory() as d:
    work=Path(d)/'Desktop & Games'
    work.mkdir()
    bat=work/'CAP-NHAT-BOTH.bat'
    shutil.copy('CAP-NHAT-BOTH.bat',bat)
    print(hashlib.sha256(bat.read_bytes()).hexdigest())
    subprocess.run(['gh','release','download','v3.7.8','-D',d],check=True)
    for line in (Path(d)/'SHA256.txt').read_text().splitlines():
        digest, name=line.split()
        assert hashlib.sha256((Path(d)/name).read_bytes()).hexdigest()==digest
    for file in ['ISEKAI-3.7.8-Client.mrpack','Isekai-3.7.8-Server.zip']:
        with zipfile.ZipFile(Path(d)/file) as z:
            z.extractall(work/('Host' if file.endswith('zip') else 'Instance'))
    client=work/'Instance/overrides'
    server=work/'Host/Server'
    saves=[client/'saves/World/level.dat',server/'world/playerdata/test.dat']
    for p in saves:
        p.parent.mkdir(parents=True,exist_ok=True)
        p.write_bytes(b'keep')
    for data in [b'1\r\n1\r\nY\r\nX\r\n',b'X\r\n']:
        result=subprocess.run(['cmd.exe','/d','/c',bat.name],cwd=work,input=data,
            stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=420)
        print(result.stdout[-1900:],flush=True)
        assert b'OK - Client + Server v3.7.9' in result.stdout
        for path in [client,server]:
            assert (path/'mods/Isekai-3.7.9.jar').exists()
            assert not (path/'mods/Isekai-3.7.8.jar').exists()
        assert all(p.read_bytes()==b'keep' for p in saves)
        assert len(list(work.rglob('ISEKAI-backup-*')))==2
    print('WINDOWS PAIR PASS')
