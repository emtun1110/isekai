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
    data={'world/level.dat':b'world','world/isekai-giftcode.log':b'receipt',
          'server.properties':b'level-name=world','giftcode.txt':b'# private\r\n'}
    for name,content in data.items():
        (root/name).write_bytes(content)
    subprocess.run(['java','-cp','backup','Backup'],cwd=root,check=True)
    with ZipFile(next((Path(tmp)/'ISEKAI-backups').glob('*.zip'))) as backup:
        assert backup.testzip() is None
        for name,content in data.items():
            assert backup.read(name)==content
print('GIFT BACKUP PASS')
