from pathlib import Path
import zipfile,hashlib,base64
p=Path('out/CHAY-HOST-RC1.bat')
with zipfile.ZipFile('game/Isekai-0.3.55-Server.zip') as z:s=z.read('CHAY-SERVER.bat').decode('ascii').replace('\r\n','\n')
b=Path('host/Backup.class').read_bytes()
cmd='''set "RCSELF=%~f0"
set "RCDIR=%TEMP%\\isekai-backup-%RANDOM%-%RANDOM%-%RANDOM%"
mkdir "%RCDIR%" || goto fail
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop';$lines=[IO.File]::ReadAllLines($env:RCSELF);$a=($lines | Where-Object {$_.StartsWith('::RC ')} | ForEach-Object {$_.Substring(5)}) -join '';$b=[Convert]::FromBase64String($a);if([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($b)).Replace('-','') -ne 'HASH'){throw 'Backup verification failed'};[IO.File]::WriteAllBytes((Join-Path $env:RCDIR 'Backup.class'),$b)"
if errorlevel 1 goto damaged
"%JAVA%" -cp "%RCDIR%" Backup --rpg
set "RCCODE=%ERRORLEVEL%"
del "%RCDIR%\\Backup.class"
rmdir "%RCDIR%"
if not "%RCCODE%"=="0" goto fail
if /i "%~1"=="/backup-only" exit /b 0'''.replace('HASH',hashlib.sha256(b).hexdigest().upper())
old='"%JAVA%" -cp backup Backup --rpg'
assert old in s
s=s.replace(old,cmd).replace('title ISEKAI','title RC1 - ISEKAI')
data=base64.b64encode(b).decode()
s+='\n'+''.join('::RC '+data[i:i+110]+'\n' for i in range(0,len(data),110))
p.write_bytes(s.replace('\n','\r\n').encode('ascii'))
