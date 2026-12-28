from pathlib import Path
from zipfile import ZipFile,ZipInfo
import io,base64,hashlib,subprocess,tempfile
header=r'''@echo off
::ISEKAI SIDE 7.7
setlocal EnableExtensions DisableDelayedExpansion
pushd "%~dp0" || exit /b 1
set "SELF=%~f0"
set "UD="
set "JPATH="
set "J=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "J=%JAVA_HOME%\bin\java.exe"
if "%J%"=="java.exe" for /f "delims=" %%J in ('where java.exe 2^>nul') do if not defined JPATH set "JPATH=%%J"
if "%J%"=="java.exe" if defined JPATH set "J=%JPATH%"
for %%J in ("%J%") do set "JW=%%~dpJjavaw.exe"
if /i "%~1"=="/preview" set "ISEKAI_PREVIEW=1"
if /i "%~1"=="/check" set "ISEKAI_CHECK=1"
if /i "%~1"=="/reset" set "PAIR_RESET=1"
if /i "%~1"=="/plain" set "ISEKAI_UI=plain"
if defined ISEKAI_CHECK goto interactive
if /i "%ISEKAI_UI%"=="plain" goto interactive
if defined ISEKAI_PREVIEW if defined CI goto interactive
if defined ISEKAI_RESTART goto interactive
if not exist "%JW%" goto interactive
start "" /min powershell.exe -NoLogo -NoProfile -NonInteractive -WindowStyle Hidden -Command "$ErrorActionPreference='Stop';try{$env:UD=Join-Path $env:TEMP ('isekai-'+[guid]::NewGuid().ToString());[void][IO.Directory]::CreateDirectory($env:UD);$b=([IO.File]::ReadAllLines($env:SELF) | Where-Object {$_.StartsWith('::DATA ')} | ForEach-Object {$_.Substring(7)}) -join ''; $a=[Convert]::FromBase64String($b); if(([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($a))).Replace('-','') -ne 'DIGEST'){throw 'BAT integrity error'};Add-Type -AssemblyName System.IO.Compression.FileSystem;$z=Join-Path $env:UD 'app.zip';[IO.File]::WriteAllBytes($z,$a);[IO.Compression.ZipFile]::ExtractToDirectory($z,$env:UD);[IO.File]::Delete($z); $proc=Start-Process -FilePath $env:JW -ArgumentList ('-cp '+[char]34+$env:UD+[char]34+' Launcher SIDE') -Wait -PassThru;if($proc.ExitCode -ne 0 -and $proc.ExitCode -ne 42){throw 'Java 17+ required'}}catch{Add-Type -AssemblyName System.Windows.Forms;[void][Windows.Forms.MessageBox]::Show(('ISEKAI 7.7 - '+$_.Exception.Message+' | Run BAT /plain for diagnostics'),'ISEKAI')}"
if errorlevel 1 goto failed
popd
exit /b 0
:interactive
for /f %%G in ('powershell.exe -NoProfile -NonInteractive -Command "[guid]::NewGuid().ToString()"') do set "UD=%TEMP%\isekai-%%G"
if not defined UD goto failed
mkdir "%UD%" || goto failed
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop';$b=([IO.File]::ReadAllLines($env:SELF) | Where-Object {$_.StartsWith('::DATA ')} | ForEach-Object {$_.Substring(7)}) -join ''; $a=[Convert]::FromBase64String($b); if(([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($a))).Replace('-','') -ne 'DIGEST'){throw 'BAT integrity error'};Add-Type -AssemblyName System.IO.Compression.FileSystem;$z=Join-Path $env:UD 'app.zip';[IO.File]::WriteAllBytes($z,$a);[IO.Compression.ZipFile]::ExtractToDirectory($z,$env:UD);[IO.File]::Delete($z)"
if errorlevel 1 goto failed
if defined ISEKAI_CHECK goto console
if defined ISEKAI_PREVIEW if defined CI goto console
if /i "%ISEKAI_UI%"=="plain" goto console
if not exist "%JW%" set "JW=%J%"
(
 if defined ISEKAI_RESTART (
  set "ISEKAI_RESTART_ASYNC=1"
  powershell.exe -NoLogo -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop'; if([IO.File]::Exists($env:ISEKAI_RESTART)){throw 'Stale BAT handoff'}; $p=Start-Process -FilePath $env:JW -ArgumentList ('-cp '+[char]34+$env:UD+[char]34+' Launcher SIDE') -PassThru; $until=[DateTime]::UtcNow.AddMinutes(5); while([DateTime]::UtcNow -lt $until){if([IO.File]::Exists($env:ISEKAI_RESTART)){exit 0}; $p.Refresh(); if($p.HasExited){exit 1}; Start-Sleep -Milliseconds 100}; try{if(!$p.HasExited){$p.Kill()}}catch{}; exit 1"
  if errorlevel 1 exit /b 1
 ) else (
  start "" "%JW%" -cp "%UD%" Launcher SIDE
  if errorlevel 1 goto failed
 )
 popd
 exit /b 0
)
:console
(
 set "ISEKAI_UI=plain"
 "%J%" -cp "%UD%" Launcher SIDE
 if errorlevel 42 exit /b 0
 if errorlevel 1 goto failed
 popd
 if not defined CI pause
 exit /b 0
)
:failed
echo Loi ISEKAI 7.7 - Kiem tra Java 17+, Windows PowerShell va BAT. Dung /plain de chan doan.
popd
if not defined CI pause
exit /b 1
'''
def build(out=Path('out')):
 root=Path(__file__).resolve().parents[1]
 out.mkdir(exist_ok=True)
 with tempfile.TemporaryDirectory() as d:
  sources=['v2/'+n+'.java' for n in ['Update','Pair','Launcher','Sky','PrivateAssetSync','ApprovedModelSync']]+['v2/private037/'+n+'.java' for n in ['OfflineAccess','PrivateTunnel','PrivateAccessConfig','OfflineSetup']]
  subprocess.run(['java','-jar','work/ecj.jar','-17','-encoding','UTF-8','-proc:none','-d',d,*sources],cwd=root,check=True)
  buf=io.BytesIO()
  with ZipFile(buf,'w') as z:
   for p in sorted(Path(d).rglob('*.class')):
    info=ZipInfo(p.relative_to(d).as_posix());info.create_system=0;z.writestr(info,p.read_bytes())
   for cfg in sorted((root/'v2/client-defaults').glob('isekai-*.properties')):
    z.writestr(ZipInfo(cfg.name),cfg.read_bytes())
   info=ZipInfo('private-model-catalog.tsv');info.create_system=0;z.writestr(info,(root/'v2/private035/catalog.tsv').read_bytes())
   info=ZipInfo('approved-model-catalog.tsv');info.create_system=0;z.writestr(info,(root/'v2/approved-model-catalog.tsv').read_bytes())
   info=ZipInfo('hub7-banner.jpg');info.create_system=0;z.writestr(info,base64.b64decode((root/'v2/hub7-banner.jpg.b64').read_text().strip(),validate=True))
  raw=buf.getvalue();payload=base64.b64encode(raw)
  body=b''.join(b'::DATA '+payload[i:i+120]+b'\r\n' for i in range(0,len(payload),120))
  for side in ['client','server','both']:
   text=header.replace('SIDE',side).replace('DIGEST',hashlib.sha256(raw).hexdigest().upper()).replace('\n','\r\n')
   (out/('CAP-NHAT-'+side.upper()+'.bat')).write_bytes(text.encode()+body)
 (out/'SHA256.txt').write_bytes(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in sorted(out.glob('CAP-NHAT-*.bat'))).encode())
if __name__=='__main__':build()

