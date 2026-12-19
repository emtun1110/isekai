"""After publication, run unmodified public 3.7.4 launchers against GitHub Latest."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, subprocess, tempfile, time

def checked(path, digest):
    assert hashlib.sha256(path.read_bytes()).hexdigest()==digest, path

with tempfile.TemporaryDirectory() as temp:
    folder=Path(temp)/'Downloads & Desktop'
    folder.mkdir()
    for tag in ('v3.7.4','v3.7.5'):
        subprocess.run(['gh','release','download',tag,'-D',str(folder/tag)],check=True)
        for row in (folder/tag/'SHA256.txt').read_text().splitlines():
            digest,name=row.split()
            checked(folder/tag/name,digest)
    for side,pack,digest in [
        ('CLIENT','ISEKAI-3.7.4-Client.mrpack','e0d17c19c453fd80326014e7a7cd07d83c7347ce68e753552b777b1b86da54a3'),
        ('SERVER','Isekai-3.7.4-Server.zip','da23bdf2dd261dab5bf4627ab84cdba4b0a866b05616a6bf1ba6fc19aaa38c53')]:
        name=f'CAP-NHAT-{side}.bat'
        old=folder/'v3.7.4'/name
        checked(old,digest)
        bat=folder/f'My {side}.bat'
        bat.write_bytes(old.read_bytes())
        root=folder/f'{side} 374'
        with ZipFile(folder/'v3.7.4'/pack) as zipfile:
            zipfile.extractall(root)
        game=root/'Server' if side=='SERVER' else root/'overrides'
        save=game/('world/playerdata' if side=='SERVER' else 'saves/old/playerdata')/'sample.dat'
        save.parent.mkdir(parents=True,exist_ok=True)
        save.write_bytes(b'keep')
        for attempt in range(3):
            result=subprocess.run(['cmd.exe','/d','/c',bat.name],cwd=folder,input=b'1\r\nY\r\nX\r\n',
                stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=420)
            print(result.stdout[-2200:])
            if b'Hoan tat v3.7.5' in result.stdout:break
            time.sleep(10)
        assert bat.read_bytes()==(folder/'v3.7.5'/name).read_bytes()
        assert any(p.read_bytes()==old.read_bytes() for p in folder.glob(bat.name+'*.bak'))
        assert (game/'mods/Isekai-3.7.5.jar').exists() and not (game/'mods/Isekai-3.7.4.jar').exists()
        assert save.read_bytes()==b'keep'
        print(side,'3.7.4 -> 3.7.5 LIVE PASS')
