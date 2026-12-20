"""Build standalone Windows updater. Run from project root."""
from pathlib import Path
import base64, io, tempfile, zipfile, subprocess, sys
from updater import launcher

with tempfile.TemporaryDirectory() as d:
    subprocess.run(['java','-jar','work/ecj.jar','-17','-proc:none','-d',d,'v2/Update.java','v2/Pair.java'],check=True)
    data=io.BytesIO()
    with zipfile.ZipFile(data,'w') as jar:
        for path in sorted(Path(d).glob('*.class')):
            jar.writestr(zipfile.ZipInfo(path.name),path.read_bytes(),zipfile.ZIP_DEFLATED)
bat=launcher('both',base64.b64encode(data.getvalue()))
bat=bat.replace(b'Update.class',b'pair.jar').replace(b'"%UD%" Update both',b'"%UD%\\pair.jar" Pair')
bat=bat.replace(b'set "SELF=',b'if /i "%~1"=="/reset" set "PAIR_RESET=1"\r\nset "SELF=')
bat=bat.replace(b' - both',b' - CLIENT + SERVER')
Path(sys.argv[1]).write_bytes(bat)
