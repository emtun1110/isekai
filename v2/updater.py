"""Build a standalone Windows launcher with the Java 17 updater embedded."""
import base64
from pathlib import Path
import subprocess
import tempfile


def compile_updater():
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run(['java','-jar',str(Path(__file__).resolve().parents[1]/'work/ecj.jar'),'-17','-encoding','UTF-8','-proc:none','-d',tmp,str(Path(__file__).resolve().with_name('Update.java'))],check=True)
        return base64.b64encode((Path(tmp)/'Update.class').read_bytes())


def launcher(side, payload):
    header = r'''@echo off
::ISEKAI SIDE 4.3
setlocal EnableExtensions DisableDelayedExpansion
pushd "%~dp0" || exit /b 1
title ISEKAI Celestial Forge - Smart Updater 4.3 - SIDE
color 0B
echo  +--------------------------------------------------------------+
echo      I S E K A I     //     C E L E S T I A L   F O R G E
echo  +--------------------------------------------------------------+
echo      SMART UPDATER 4.3                 MODE: SIDE
echo      SHA-256  /  SMART DELTA  /  BACKUP  /  RESTORE
echo  +--------------------------------------------------------------+
echo.
echo  [!] Dong Minecraft va dung server bang stop truoc khi cap nhat.
echo  [i] Co the chay voi /preview de xem giao dien, khong sua file.
echo.
echo  [i] /check  : chi kiem tra phien ban BAT va game tren GitHub.
if /i "%~1"=="/check" set "ISEKAI_CHECK=1"
if /i "%~1"=="/preview" set "ISEKAI_PREVIEW=1"
set "J=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "J=%JAVA_HOME%\bin\java.exe"
if /i "%~1"=="/reset" set "PAIR_RESET=1"
set "SELF=%~f0"
set "UD="
for /f %%G in ('powershell.exe -NoProfile -NonInteractive -Command "[guid]::NewGuid().ToString()"') do set "UD=%TEMP%\isekai-%%G"
if not defined UD exit /b 1
mkdir "%UD%" || exit /b 1
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop';$b=(Get-Content -LiteralPath $env:SELF | Where-Object {$_.StartsWith('::DATA ')} | ForEach-Object {$_.Substring(7)}) -join ''; [IO.File]::WriteAllBytes((Join-Path $env:UD 'Update.class'),[Convert]::FromBase64String($b))"
if errorlevel 1 (del "%UD%\Update.class" 2>nul & rmdir "%UD%" & pause & exit /b 1)
(
 "%J%" -cp "%UD%" Update SIDE
 if errorlevel 42 (
  del "%UD%\Update.class"
  rmdir "%UD%"
  popd
  exit /b 0
 )
 if errorlevel 1 (
  echo Cap nhat that bai. Kiem tra Java 17+ va thong bao tren.
  echo Nhat ky neu co: "%USERPROFILE%\.isekai\updater.log"
  del "%UD%\Update.class"
  rmdir "%UD%"
  popd
  pause
  exit /b 1
 )
 del "%UD%\Update.class"
 rmdir "%UD%"
 popd
 pause
 exit /b 0
)
'''
    return header.replace('SIDE',side).replace('\n','\r\n').encode()+b''.join(
        b'::DATA '+payload[i:i+120]+b'\r\n' for i in range(0,len(payload),120))


def bootstrap():
    payload = compile_updater()
    for side in ('client','server'):
        Path(f'CAP-NHAT-{side.upper()}.bat').write_bytes(launcher(side,payload))


if __name__ == '__main__':
    bootstrap()
