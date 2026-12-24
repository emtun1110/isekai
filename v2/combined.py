"""Compatibility entry point for the combined Windows BAT."""
from pathlib import Path
import tempfile, shutil, sys
from build5 import build
if __name__=='__main__':
    with tempfile.TemporaryDirectory() as tmp:
        build(Path(tmp))
        shutil.copyfile(Path(tmp)/'CAP-NHAT-BOTH.bat',sys.argv[1])
