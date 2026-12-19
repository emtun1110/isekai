from pathlib import Path
from base64 import b64encode
from textwrap import wrap
import subprocess, tempfile
root=Path(__file__).resolve().parent
def bootstrap():
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run(['java','-jar',str(root.parent/'work/ecj.jar'),'-17','-proc:none','-d',tmp,str(root/'Update.java')],check=True)
        code=b64encode((Path(tmp)/'Update.class').read_bytes()).decode()
    for side in ('client','server'):
        template=r'''@echo off
setlocal EnableExtensions DisableDelayedExpansion
cd /d "%~dp0" || exit /b 1
title ISEKAI - Cap nhat SIDE
echo Dong Minecraft va dung server bang stop truoc khi cap nhat.
echo Cac mod rieng se chuyen sang thu muc sao luu.
set "J=java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "J=%JAVA_HOME%\bin\java.exe"
set "SELF=%~f0"
set "UD=%TEMP%\isekai-%RANDOM%-%RANDOM%"
mkdir "%UD%" || exit /b 1
powershell.exe -NoProfile -NonInteractive -Command "$ErrorActionPreference='Stop';$b=(Get-Content -LiteralPath $env:SELF | Where-Object {$_.StartsWith('::DATA ')} | ForEach-Object {$_.Substring(7)}) -join ''; [IO.File]::WriteAllBytes((Join-Path $env:UD 'Update.class'),[Convert]::FromBase64String($b))"
if errorlevel 1 (pause & exit /b 1)
(
 "%J%" -cp "%UD%" Update SIDE
 if errorlevel 1 echo Cap nhat that bai. Kiem tra Java 17, mang va thong bao tren.
 del "%UD%\Update.class"
 rmdir "%UD%"
 pause
 exit /b
)
'''
        data=template.replace('SIDE',side)+''.join('::DATA '+line+'\n' for line in wrap(code,120))
        Path('CAP-NHAT-'+side.upper()+'.bat').write_bytes(data.replace('\n','\r\n').encode('ascii'))
