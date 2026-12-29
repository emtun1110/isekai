@echo off
setlocal
set "QA_FILE=%~f0"
powershell.exe -NoProfile -STA -Command "try{$ErrorActionPreference='Stop'; & ([ScriptBlock]::Create(([IO.File]::ReadAllText($env:QA_FILE) -split '#BEGIN_PS#')[-1]))}catch{Write-Host $_ -ForegroundColor Red; Write-Host $_.ScriptStackTrace;exit 1}"
set "rc=%errorlevel%"
if not defined GITHUB_ACTIONS pause
exit /b %rc%
#BEGIN_PS#
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms
$ids=@(1,2,3,5,6,8,9,10,12,13,14,15,16,17,18,19,20,21,22,24,26,27,28,29,31,32,33,35,36,37,38,39,40,41,42,43,45,46,48,49,50,53,54,55,58,59,60,61,62,63,64,65,66,68,69,70,71,72)
function CheckDir($d){
 $item=Get-Item -LiteralPath $d -Force
 if(!$item.PSIsContainer -or ($item.Attributes -band 1024)){throw "Thu muc khong an toan: $d"}
}
function Pick($label){
 $dialog=New-Object Windows.Forms.FolderBrowserDialog
 $dialog.Description=$label
 if($dialog.ShowDialog() -ne 'OK'){throw 'Da huy'}
 return $dialog.SelectedPath
}
function PublishGallery($src,$cfg){
 CheckDir $src
 CheckDir $cfg
 $dest=Join-Path $cfg 'isekai-previews'
 $old="$dest.bak-$([guid]::NewGuid())"
 $tmp="$dest.stage-$([guid]::NewGuid())"
 $seen=@{}
 if((Get-ChildItem -LiteralPath $src -File -Filter '*.png').Count -ne 58){throw 'Can dung 58 PNG'}
 [void][IO.Directory]::CreateDirectory($tmp)
 foreach($n in $ids){
  $path=Join-Path $src "$n.png"
  $f=Get-Item -LiteralPath $path
  if(($f.Attributes -band 1024) -or $f.Length -gt 524288){throw "Sai file $n"}
  $copy=Join-Path $tmp "$n.png"
  [IO.File]::Copy($path,$copy)
  $sha=(Get-FileHash -LiteralPath $copy).Hash
  if($seen[$sha] -or $sha -ne (Get-FileHash -LiteralPath $path).Hash){throw "Trung hoac loi $n"}
  $seen[$sha]=1
  $im=[Drawing.Bitmap]::FromFile($copy)
  try{
   if($im.RawFormat.Guid -ne [Drawing.Imaging.ImageFormat]::Png.Guid -or $im.Width -ne 256 -or $im.Height -ne 256){throw "Sai PNG $n"}
   [void]$im.GetPixel(255,255)
  }finally{$im.Dispose()}
 }
 if(Test-Path -LiteralPath $dest){
  CheckDir $dest
  [IO.Directory]::Move($dest,$old)
  Write-Host "Backup: $old"
 }
 try{[IO.Directory]::Move($tmp,$dest)}
 catch{if([IO.Directory]::Exists($old) -and ![IO.Directory]::Exists($dest)){[IO.Directory]::Move($old,$dest)};throw}
 Write-Host "OK 58/58: $dest" -ForegroundColor Green
}
#END_FUNCTIONS
$sv=Split-Path $env:QA_FILE
if(!(Test-Path -LiteralPath "$sv\server.properties")){$sv=Pick 'Chon Server co server.properties'}
$jar='Isekai-0.3.42.jar'
foreach($p in @('server.properties',"mods\$jar",'config\isekai58-consent.txt','config\yes_steve_model')){
 if(!(Test-Path -LiteralPath "$sv\$p")){throw "Server thieu $p"}
}
$cfg="$sv\config"
CheckDir $cfg
$locks=@(Get-ChildItem -LiteralPath $sv -Directory | ForEach-Object {
 $p=Join-Path $_.FullName 'serverconfig\yes_steve_model-server.toml'
 if([IO.File]::Exists($p) -and [IO.File]::ReadAllText($p) -match '(?m)^\s*CanSwitchModel\s*=\s*false\s*(#.*)?$'){$p}
})
if(!$locks.Count){throw 'Can serverconfig\yes_steve_model-server.toml voi CanSwitchModel = false'}
$zipName='ISEKAI-042-Preview-QA.zip'
$z=@("$sv\$zipName","$env:USERPROFILE\Downloads\$zipName") | Where-Object {[IO.File]::Exists($_)} | Select-Object -First 1
if(!$z){
 Start-Process 'https://github.com/emtun1110/isekai/actions/runs/52582025113/artifacts/18170617545'
 $dlg=New-Object Windows.Forms.OpenFileDialog
 $dlg.Filter='Preview QA|*.zip'
 if($dlg.ShowDialog() -ne 'OK'){throw 'Can goi ZIP QA'}
 $z=$dlg.FileName
}
if((Get-FileHash -LiteralPath $z).Hash -ne 'cbdd29d9c9bdfcbfc2b299de64d13dd3bced0d5b3dc2b09fc07edb540b446f57'){throw 'Sai SHA256 goi QA'}
$tag='PortraitQA-'+[guid]::NewGuid().ToString('N').Substring(0,10)
$kit=Join-Path $env:TEMP $tag
Expand-Archive -LiteralPath $z -DestinationPath $kit
$root="$env:APPDATA\PrismLauncher\instances"
$candidates=@(Get-ChildItem -LiteralPath $root -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -notlike 'PortraitQA-*' -and ([IO.File]::Exists("$($_.FullName)\minecraft\mods\$jar") -or [IO.File]::Exists("$($_.FullName)\.minecraft\mods\$jar")) })
if($candidates.Count -eq 1){$inst=$candidates[0].FullName}else{$inst=Pick 'Chon instance Prism 0.3.42 co mmc-pack.json'}
$base=Split-Path $inst
$clone=Join-Path $base $tag
$sub='minecraft'
if(![IO.File]::Exists("$inst\$sub\mods\$jar")){$sub='.minecraft'}
$from="$inst\$sub"
$game="$clone\$sub"
if(![IO.File]::Exists("$from\mods\$jar") -or ![IO.File]::Exists("$inst\mmc-pack.json")){throw 'Sai instance'}
if(Test-Path -LiteralPath $clone){throw 'Trung instance'}
[void][IO.Directory]::CreateDirectory("$game\mods")
[void][IO.Directory]::CreateDirectory("$game\defaultconfigs")
[void][IO.Directory]::CreateDirectory("$game\config")
[IO.File]::Copy("$inst\mmc-pack.json","$clone\mmc-pack.json")
[IO.File]::WriteAllLines("$clone\instance.cfg",@('[General]','InstanceType=OneSix',"name=$tag",'OverrideCommands=true','PreLaunchCommand=','PostExitCommand=','WrapperCommand='))
function MirrorNew($a,$b){
 CheckDir $a
 & robocopy.exe $a $b /E /XJ /R:1 /W:1 /NFL /NDL /NJH /NJS /NP
 if($LASTEXITCODE -ge 8){throw "Copy loi: $a"}
 $global:LASTEXITCODE=0
}
if([IO.Directory]::Exists("$inst\patches")){MirrorNew "$inst\patches" "$clone\patches"}
Get-ChildItem -LiteralPath "$from\mods" -Filter '*.jar' -File | Where-Object {$_.Name -ne $jar} | ForEach-Object {[IO.File]::Copy($_.FullName,"$game\mods\$($_.Name)")}
[IO.File]::Copy("$kit\Studio.jar","$game\mods\$jar")
MirrorNew "$cfg\yes_steve_model" "$game\config\yes_steve_model"
[IO.File]::Copy("$cfg\isekai58-consent.txt","$game\config\isekai58-consent.txt")
[IO.File]::Copy($locks[0],"$game\defaultconfigs\yes_steve_model-server.toml")
[IO.File]::WriteAllText("$game\ISEKAI-PORTRAIT-QA",'QA')
[IO.File]::WriteAllLines("$game\options.txt",@('version:3465','pauseOnLostFocus:false','guiScale:2','onboardAccessibility:false','tutorialStep:none'))
$exe=@("$env:LOCALAPPDATA\Programs\PrismLauncher\prismlauncher.exe","$env:ProgramFiles\PrismLauncher\prismlauncher.exe","$(Split-Path $base)\prismlauncher.exe") | Where-Object {[IO.File]::Exists($_)} | Select-Object -First 1
Write-Host "Mo $tag. Singleplayer > Create New World > Creative, Peaceful, Superflat. KHONG mo LAN."
Write-Host 'Ten world (da copy): ISEKAI-Portrait-QA' -ForegroundColor Cyan
[Windows.Forms.Clipboard]::SetText('ISEKAI-Portrait-QA')
if($exe -and $base -eq $root){Start-Process -FilePath $exe -ArgumentList @('--launch',$tag)}
else{Write-Host "Mo Prism thu cong: $tag"}
$out="$game\portraits-out"
Write-Host "Anh: $out"
$limit=(Get-Date).AddMinutes(45)
$prev=''
while((Get-Date) -lt $limit){
 Start-Sleep 3
 if(![IO.File]::Exists("$out\progress.txt")){continue}
 $line=Get-Content -LiteralPath "$out\progress.txt" -Tail 1
 if($prev -ne $line){Write-Host $line;$prev=$line}
 if($line -like 'Stopped*'){throw $line}
 if($line -like 'Review images:*'){break}
}
if($prev -ne 'Review images: 58/58 accepted'){throw 'Chua du 58 anh. Khong thay doi server.'}
PublishGallery $out $cfg
Write-Host "Xem lai anh truoc khi khoi dong lai. Mod dong bo QA cho server va client: $kit\$jar"
Start-Process explorer.exe -ArgumentList ('"'+$cfg+'\isekai-previews"')
