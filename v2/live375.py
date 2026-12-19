"""After publication, run unmodified public 3.7.5 launchers against GitHub Latest."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, subprocess, tempfile, time

def checked(path, digest):
    assert hashlib.sha256(path.read_bytes()).hexdigest()==digest, path

with tempfile.TemporaryDirectory() as temp:
    folder=Path(temp)/'Downloads & Desktop'
    folder.mkdir()
    for tag in ('v3.7.5','v3.7.6'):
        subprocess.run(['gh','release','download',tag,'-D',str(folder/tag)],check=True)
        for row in (folder/tag/'SHA256.txt').read_text().splitlines():
            digest,name=row.split()
            checked(folder/tag/name,digest)
    for side,pack,digest in [
        ('CLIENT','ISEKAI-3.7.5-Client.mrpack','35abb0d0e3ff208fd10175f8883d13f55355516cda7f10a2eba6777f47f6cfb2'),
        ('SERVER','Isekai-3.7.5-Server.zip','04a6589d9381b9f905315670898bf234f4eaeb0cc589936abacdaddb79505bcb')]:
        name=f'CAP-NHAT-{side}.bat'
        old=folder/'v3.7.5'/name
        checked(old,digest)
        bat=folder/f'My {side}.bat'
        bat.write_bytes(old.read_bytes())
        root=folder/f'{side} 375'
        with ZipFile(folder/'v3.7.5'/pack) as zipfile:
            zipfile.extractall(root)
        game=root/'Server' if side=='SERVER' else root/'overrides'
        save=game/('world/playerdata' if side=='SERVER' else 'saves/old/playerdata')/'sample.dat'
        save.parent.mkdir(parents=True,exist_ok=True)
        save.write_bytes(b'keep')
        for attempt in range(3):
            result=subprocess.run(['cmd.exe','/d','/c',bat.name],cwd=folder,input=b'1\r\nY\r\nX\r\n',
                stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=420)
            print(result.stdout[-2200:])
            if b'Hoan tat v3.7.6' in result.stdout:break
            time.sleep(10)
        assert bat.read_bytes()==(folder/'v3.7.6'/name).read_bytes()
        if bat.read_bytes()!=old.read_bytes():
            assert any(p.read_bytes()==old.read_bytes() for p in (Path.home()/".isekai/backups"/side.lower()).glob("updater-*.bak"))
        assert (game/'mods/Isekai-3.7.6.jar').exists() and not (game/'mods/Isekai-3.7.5.jar').exists()
        assert save.read_bytes()==b'keep'
        print(side,'3.7.5 -> 3.7.6 LIVE PASS')
