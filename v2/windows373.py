"""Exercise both standalone BATs from an unrelated Downloads folder on Windows."""
from pathlib import Path
import subprocess
import tempfile
import zipfile
from updater import bootstrap

with tempfile.TemporaryDirectory() as tmp:
    base = Path(tmp)/'Downloads & Games'
    base.mkdir()
    import os
    previous = Path.cwd()
    os.chdir(base)
    try:
        bootstrap()
        for side in ['CLIENT','SERVER']:
            for i in range(2):
                root = base/f'{side} pack {i}'
                game = root/'Server' if side=='SERVER' else root
                (game/'mods').mkdir(parents=True)
                if side=='SERVER':
                    (root/'CHAY-SERVER.bat').touch()
                with zipfile.ZipFile(game/'mods/Isekai-3.7.2.jar','w') as z:
                    z.writestr('META-INF/mods.toml','modId="isekai"\nversion="3.7.2"')
            result = subprocess.run(['cmd.exe','/d','/c',f'CAP-NHAT-{side}.bat'],
                input=b'1\r\n\r\nX\r\n',stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=150)
            print(result.stdout)
            assert result.returncode==0 and b'Ban moi nhat:' in result.stdout
            for i in range(2):
                assert f'{side} pack {i}'.encode() in result.stdout
                assert f'{"CLIENT" if side=="SERVER" else "SERVER"} pack {i}'.encode() not in result.stdout
    finally:
        os.chdir(previous)
