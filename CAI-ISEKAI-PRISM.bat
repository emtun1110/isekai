@echo off
setlocal
title ISEKAI - Prism Launcher
echo ISEKAI 0.3.32 - Windows x64
echo Neu da co Prism, chon N de chi tai goi game.
choice /C YN /M "Cai va mo Prism Portable rieng cho ISEKAI?"
set "INSTALL_PRISM=%errorlevel%"
if not "%INSTALL_PRISM%"=="1" if not "%INSTALL_PRISM%"=="2" exit /b 1
set "ISEKAI_BAT=%~f0"
powershell.exe -NoLogo -NoProfile -Command "$s=[IO.File]::ReadAllText($env:ISEKAI_BAT); & ([scriptblock]::Create($s.Substring($s.LastIndexOf('#PS-BEGIN')+9)))"
if errorlevel 1 (
 echo Cai dat khong hoan tat. Kiem tra loi ben tren.
 pause
 exit /b 1
)
pause
exit /b 0
#PS-BEGIN
$ErrorActionPreference='Stop'
[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12
$root=Join-Path $env:LOCALAPPDATA 'ISEKAI'
$prism=Join-Path $root 'Prism-12.0.0'
$exe=Join-Path $prism 'prismlauncher.exe'
$pack=Join-Path $root 'ISEKAI-0.3.32-Client.mrpack'
$tmp=Join-Path $root ([guid]::NewGuid().ToString())
function CheckFile($file,$hash) {
 if ((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ne $hash) { throw "Sai SHA256: $file" }
}
function Fetch($url,$file,$hash) {
 Write-Host "Dang tai $url"
 $ProgressPreference='SilentlyContinue'
 Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $file
 CheckFile $file $hash
}
try {
 [IO.Directory]::CreateDirectory($tmp) | Out-Null
 if ($env:INSTALL_PRISM -eq '1') {
  if (!(Test-Path -LiteralPath $prism)) {
   $zip=Join-Path $tmp 'prism.zip'
   Fetch 'https://github.com/PrismLauncher/PrismLauncher/releases/download/12.0.0/PrismLauncher-Windows-MinGW-w64-Portable-12.0.0.zip' $zip '5bbcca31731ec5e267e8492899f51f983b4ee2ba79e220d1ba467c651073e593'
   $stage=Join-Path $tmp 'stage'
   Expand-Archive -LiteralPath $zip -DestinationPath $stage
   foreach ($f in 'portable.txt','prismlauncher.exe') {
    if (!(Test-Path -LiteralPath (Join-Path $stage $f) -PathType Leaf)) { throw "Thieu $f" }
   }
   [IO.File]::WriteAllText((Join-Path $stage '.isekai-install'),'12.0.0')
   [IO.Directory]::Move($stage,$prism)
  }
  foreach ($f in '.isekai-install','portable.txt','prismlauncher.exe') {
   if (!(Test-Path -LiteralPath (Join-Path $prism $f) -PathType Leaf)) { throw "Thu muc da ton tai hoac thieu tep. Khong ghi de $prism" }
  }
 }
 $hash='bea67f67b708aece7d6da3b25689b1b7079d7cca1377317643c524191e5f0697'
 if (!(Test-Path -LiteralPath $pack)) {
  $new=Join-Path $tmp 'game.mrpack'
  Fetch 'https://github.com/emtun1110/isekai/releases/download/v0.3.32/ISEKAI-0.3.32-Client.mrpack' $new $hash
  [IO.File]::Move($new,$pack)
 }
 CheckFile $pack $hash
 Write-Host "Trong Prism: Add Instance > Import > $pack"
 Write-Host 'Dang nhap Microsoft, chon Java 17. Neu da co instance, dung CAP-NHAT-CLIENT.bat.'
 Start-Process explorer.exe -ArgumentList ('/select,"'+$pack+'"')
 if ($env:INSTALL_PRISM -eq '1') { Start-Process -FilePath $exe -WorkingDirectory $prism }
} catch { Write-Host $_.Exception.Message; exit 1 }
finally { if (Test-Path -LiteralPath $tmp) { Remove-Item -LiteralPath $tmp -Recurse -Force } }
