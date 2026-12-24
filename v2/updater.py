"""Compatibility entry point for Client and Server pack builders."""
from pathlib import Path
import tempfile, shutil
if __package__:
    from .build5 import build
else:
    from build5 import build

def bootstrap():
    with tempfile.TemporaryDirectory() as tmp:
        build(Path(tmp))
        for side in ('CLIENT','SERVER'):
            name='CAP-NHAT-'+side+'.bat'
            shutil.copyfile(Path(tmp)/name,Path.cwd()/name)

if __name__=='__main__':bootstrap()
