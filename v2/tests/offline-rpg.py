from tempfile import TemporaryDirectory
from pathlib import Path
from zipfile import ZipFile
import subprocess,sys

d=Path(sys.argv[1]);version=sys.argv[2] if len(sys.argv)>2 else "0.3.20"
with TemporaryDirectory() as tmp:
    root=Path(tmp)
    with ZipFile(d/'SUA-RPG.zip') as z:z.extractall(root)
    with ZipFile(d/f'Isekai-{version}-Server.zip') as z:
        for name in ('CHAY-SERVER.bat',f'Server/mods/Isekai-{version}.jar'):z.extract(name,root)
        default=z.read('Server/config/rpgleveling/player.toml')
    def run(ok=True):
        proc=subprocess.run(['java','-jar','SUA-RPG.jar'],cwd=root,capture_output=True)
        assert (proc.returncode==0)==ok,proc.stderr
    file=root/'Server/config/rpgleveling/player.toml'
    # A mismatched ISEKAI version must not repair or create the config.
    expected=root/f'Server/mods/Isekai-{version}.jar'
    wrong=expected.with_name('Isekai-0.0.0.jar')
    expected.rename(wrong)
    run(False)
    assert not file.exists()
    wrong.rename(expected)
    run()
    assert file.read_bytes()==default
    custom=b'[player]\r\nmaxLevel = 100 # keep\r\npointsPerLevel = 9\r\n'
    file.write_bytes(custom)
    run()
    run()
    assert file.read_bytes()==custom.replace(b'100',b'500')
    assert [p.read_bytes() for p in root.glob('ISEKAI-RPG-*/player.toml')]==[custom]
    file.write_bytes(b'[player]\nmaxLevel = bad')
    run(False)
    assert file.read_bytes().endswith(b'bad')
    print('OFFLINE RPG PASS')
