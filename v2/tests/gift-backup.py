"""Exercise the packaged backup helper without touching an existing save."""
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import subprocess,sys

with TemporaryDirectory() as tmp:
    root=Path(tmp)/'Server'
    (root/'world').mkdir(parents=True)
    with ZipFile(sys.argv[1]) as server:
        assert 'Server/giftcode.txt' not in server.namelist()
        server.extract('Server/backup/Backup.class',tmp)
    data={'world/level.dat':b'world','world/isekai-giftcode.log':b'receipt','world/isekai-giftcode-v3.log':b'gift3-receipt',
          'server.properties':b'level-name=world','giftcode.txt':b'# private\r\n'}
    for name,content in data.items():
        (root/name).write_bytes(content)
    subprocess.run(['java','-cp','backup','Backup'],cwd=root,check=True)
    with ZipFile(next((Path(tmp)/'ISEKAI-backups').glob('*.zip'))) as backup:
        assert backup.testzip() is None
        for name,content in data.items():
            assert backup.read(name)==content
print('GIFT BACKUP PASS')

with TemporaryDirectory() as tmp:
    root=Path(tmp)/'Server'
    with ZipFile(sys.argv[1]) as archive:
        assert b'Backup --rpg' in archive.read('CHAY-SERVER.bat')
        archive.extract('Server/backup/Backup.class',tmp)
        archive.extract('Server/config/rpgleveling/player.toml',tmp)
    cfg=root/'config/rpgleveling/player.toml'
    original=cfg.read_bytes()
    (root/'server.properties').write_text('level-name=world')
    (root/'world').mkdir()
    dest=Path(tmp)/'ISEKAI-backups'
    dest.mkdir()
    legacy=dest/'world-20000101-000000-000.zip'
    with ZipFile(legacy,'w') as z:z.writestr('world/level.dat','manual')
    def launch(ok=True):
        r=subprocess.run(['java','-cp','backup','Backup','--rpg'],cwd=root,capture_output=True)
        assert (r.returncode==0)==ok,r.stderr
    file=root/'world/level.dat'
    # Existing configuration in Windows CRLF form must also pass.
    cfg.write_bytes(original.replace(b'\r\n',b'\n').replace(b'\n',b'\r\n'))
    for i in range(5):
        file.write_text(str(i))
        launch()
    def contents():
        with ZipFile(legacy) as z:assert z.read('world/level.dat')==b'manual'
        return [ZipFile(z).read('world/level.dat') for z in sorted(dest.glob('*.zip')) if z!=legacy]
    assert contents()==[b'2',b'3',b'4']
    cfg.unlink()
    launch(False)
    cfg.write_bytes(original.replace(b'maxLevel = 500',b'maxLevel = 100'))
    launch(False)
    cfg.write_bytes(original)
    # Reject links to configuration outside its expected location where supported.
    outside=root/'outside-player.toml'
    outside.write_bytes(original)
    cfg.unlink()
    try:
        cfg.symlink_to(outside)
    except OSError:
        pass
    else:
        launch(False)
        cfg.unlink()
    cfg.write_bytes(original)
    file.unlink()
    launch(False)
    assert contents()==[b'2',b'3',b'4']
print('ROTATION AND STARTUP GUARD PASS')
