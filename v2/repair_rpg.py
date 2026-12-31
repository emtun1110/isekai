"""Build the offline repair pair from a verified server archive. Run at repository root."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from tempfile import TemporaryDirectory
import subprocess, sys, hashlib

d=Path(sys.argv[1])
version=sys.argv[2] if len(sys.argv)>2 else '0.3.21'
ecj=sys.argv[3] if len(sys.argv)>3 else 'work/ecj.jar'
server=d/f'Isekai-{version}-Server.zip'
assert hashlib.sha256(server.read_bytes()).hexdigest()+'  '+server.name in (d/'SHA256.txt').read_text().splitlines()
with TemporaryDirectory() as tmp, ZipFile(server) as pack:
    subprocess.run(['java','-jar',ecj,'-17','-proc:none','-encoding','UTF-8','-d',tmp,
                    'v2/Update.java','v2/Launcher.java','v2/Sky.java','v2/Pair.java','v2/RepairRpg.java','v2/LauncherHealth.java','v2/Care.java'],check=True)
    jar=Path(tmp)/'SUA-RPG.jar'
    with ZipFile(jar,'w',ZIP_DEFLATED) as z:
        z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\r\nMain-Class: RepairRpg\r\n\r\n')
        z.writestr('player.toml',pack.read('Server/config/rpgleveling/player.toml'))
        for f in Path(tmp).glob('*.class'):z.write(f,f.name)
    with ZipFile(d/'SUA-RPG.zip','w',ZIP_DEFLATED) as z:
        z.write(jar,jar.name)
        z.writestr('SUA-RPG.bat',r'''@echo off
setlocal DisableDelayedExpansion
pushd "%~dp0" || exit /b 1
set "J=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "J=%JAVA_HOME%\bin\java.exe"
"%J%" -jar SUA-RPG.jar
set "RESULT=%ERRORLEVEL%"
popd
pause
exit /b %RESULT%
'''.replace('\n','\r\n'))

lines=[row for row in (d/'SHA256.txt').read_text().splitlines() if not row.endswith('  SUA-RPG.zip')]
lines.append(hashlib.sha256((d/'SUA-RPG.zip').read_bytes()).hexdigest()+'  SUA-RPG.zip')
(d/'SHA256.txt').write_text('\n'.join(lines)+'\n',encoding='ascii')
