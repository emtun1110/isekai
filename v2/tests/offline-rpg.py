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
    if version in ('0.3.32','0.3.33','0.3.34','0.3.35','0.3.36','0.3.37','0.3.38','0.3.39','0.3.40','0.3.41','0.3.42','0.3.43','0.3.44','0.3.45','0.3.46','0.3.47','0.3.48','0.3.49','0.3.50','0.3.51','0.3.52','0.3.53','0.3.54','0.3.55','0.3.56'):
        wrong.touch()
        file.write_bytes(custom)
        run(False)
        assert file.read_bytes()==custom
        wrong.unlink()
        for raw in [
            '[player]\nitems = [\n [1,2]\n]\nmaxLevel = 120\n',
            '[player]\nnote = """\nmaxLevel = 100\n"""\n"maxLevel" = 120 # keep\n',
            "['player']\r\nnote = '''\r\n[player]\r\nmaxLevel = 99\r\n'''\r\n'maxLevel' = 120\r\n",
            '[player]\n"maxLevel" = 120\n[other]\nmaxLevel = 99\n']:
            file.write_bytes(raw.encode())
            run()
            assert file.read_bytes()==raw.replace('120','500').encode()
        for raw in ['[player]\nmaxLevel=99\n"maxLevel"=90','[player]\nnote="""\nmaxLevel=99\n"""','[player]\nmaxLevel=120\na=[']:
            file.write_bytes(raw.encode())
            run(False)
            assert file.read_bytes()==raw.encode()
        print('RPG 0332 PASS')


