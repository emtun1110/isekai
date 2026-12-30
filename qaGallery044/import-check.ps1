$ErrorActionPreference='Stop'
function SafeDir($p){$f=Get-Item -LiteralPath $p -Force;if(!$f.PSIsContainer){throw "Not a directory: $p"};while($null -ne $f){if($f.Attributes -band 1024){throw "Unsafe directory: $($f.FullName)"};$f=$f.Parent}}
function SHA($p){$f=Get-Item -LiteralPath $p -Force;if($f.PSIsContainer -or ($f.Attributes -band 1024)){throw "Unsafe file: $p"};SafeDir $f.DirectoryName;return (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function CheckFolder($p,$map,$ext){
 SafeDir $p
 if(@(Get-ChildItem -LiteralPath $p -File -Filter "*.$ext").Count -ne $map.Count){throw "Unexpected file count: $p"}
 foreach($k in $map.Keys){if((SHA (Join-Path $p "$k.$ext")) -ne $map[$k]){throw "Checksum mismatch: $p / $k.$ext"}}
}
function GalleryOK($p){try{CheckFolder (Join-Path $p 'isekai-previews') $png 'png';CheckFolder (Join-Path $p 'isekai-motion') $motion 'igm';return $true}catch{return $false}}


function Invoke-Import {
 $token=[guid]::NewGuid().ToString('N')
 
$changes=New-Object 'System.Collections.Generic.List[object]'
foreach($g in @($server,$client)){
 $cfg=Join-Path $g 'config';SafeDir $cfg
 if(GalleryOK $cfg){Write-Host "Gallery already verified: $g";continue}
 $bak=Join-Path $g ("ISEKAI-Gallery-Backup-"+$token)
 [void][IO.Directory]::CreateDirectory($bak)
 foreach($kind in @('isekai-previews','isekai-motion')){
  $src=Join-Path $source $kind;$dest=Join-Path $cfg $kind
  $stage=Join-Path $bak ($kind+'-new');$old=Join-Path $bak ($kind+'-old')
  if(Test-Path -LiteralPath $dest){SafeDir $dest}
  [void][IO.Directory]::CreateDirectory($stage)
  if($kind -eq 'isekai-previews'){$map=$png;$ext='png'}else{$map=$motion;$ext='igm'}
  foreach($k in $map.Keys){[IO.File]::Copy((Join-Path $src "$k.$ext"),(Join-Path $stage "$k.$ext"))}
  CheckFolder $stage $map $ext
  $changes.Add([pscustomobject]@{Dest=$dest;Stage=$stage;Old=$old;OldMoved=$false;Installed=$false})
 }
}
try{
 foreach($c in $changes){
  if([IO.Directory]::Exists($c.Dest)){[IO.Directory]::Move($c.Dest,$c.Old);$c.OldMoved=$true}
  [IO.Directory]::Move($c.Stage,$c.Dest);$c.Installed=$true
 }
 foreach($g in @($server,$client)){if(!(GalleryOK (Join-Path $g 'config'))){throw 'Installed gallery verification failed'}}
}catch{
 for($i=$changes.Count-1;$i -ge 0;$i--){
  $c=$changes[$i]
  if($c.Installed){[IO.Directory]::Move($c.Dest,$c.Stage)}
  if($c.OldMoved){[IO.Directory]::Move($c.Old,$c.Dest)}
 }
 throw
}


}
$root=Join-Path $env:RUNNER_TEMP ('gallery-import-'+[guid]::NewGuid().ToString('N'))
$source=Join-Path $root 'backup'
$server=Join-Path $root 'server'
$client=Join-Path $root 'client'
foreach($g in @($server,$client)){[void][IO.Directory]::CreateDirectory((Join-Path $g 'config'));[void][IO.Directory]::CreateDirectory((Join-Path $g 'world/playerdata'));[IO.File]::WriteAllText((Join-Path $g 'world/playerdata/fixture.dat'),'player fixture')}
$png=@{};$motion=@{}
$ids=@(1,2,3,5,6,8,9,10,12,13,14,15,16,17,18,19,20,21,22,24,26,27,28,29,31,32,33,35,36,37,38,39,40,41,42,43,45,46,48,49,50,53,54,55,58,59,60,61,62,63,64,65,66,68,69,70,71,72)
foreach($kind in @('isekai-previews','isekai-motion')){[void][IO.Directory]::CreateDirectory((Join-Path $source $kind))}
foreach($i in $ids){
 $f=Join-Path $source "isekai-previews/$i.png";[IO.File]::WriteAllText($f,"Synthetic image fixture $i");$png["$i"]=SHA $f
 if($i -ne 1){$f=Join-Path $source "isekai-motion/$i.igm";[IO.File]::WriteAllText($f,"Synthetic motion fixture $i");$motion["$i"]=SHA $f}
}
if(!(GalleryOK $source)){throw 'Fixture invalid'}
function Verify-Import {
 foreach($g in @($server,$client)){
  if(!(GalleryOK (Join-Path $g 'config'))){throw 'Gallery absent or corrupt'}
  if([IO.File]::ReadAllText((Join-Path $g 'world/playerdata/fixture.dat')) -ne 'player fixture'){throw 'Data changed'}
  if([IO.File]::Exists((Join-Path $g 'config/isekai-motion/1.igm'))){throw 'Unexpected motion ID 1'}
 }
 if(!(GalleryOK $source)){throw 'Source changed'}
}
Invoke-Import
Verify-Import
Write-Host 'FRESH GALLERY 58 PNG / 57 IGM IMPORT PASS'
Invoke-Import
Verify-Import
Write-Host 'REPEATED IMPORT PASS'
$legacy=Join-Path $server 'config/isekai-previews/legacy-private.txt'
[IO.File]::WriteAllText($legacy,'untouched extra')
$bad=Join-Path $server 'config/isekai-previews/2.png'
[IO.File]::WriteAllText($bad,'prior custom image')
Invoke-Import
Verify-Import
if(!(@(Get-ChildItem -LiteralPath $server -Directory -Filter 'ISEKAI-Gallery-Backup-*' | ForEach-Object {Join-Path $_.FullName 'isekai-previews-old/legacy-private.txt'} | Where-Object {[IO.File]::Exists($_) -and [IO.File]::ReadAllText($_) -eq 'untouched extra'}).Count)){throw 'Prior gallery not backed up'}
Write-Host 'EXISTING PRIVATE GALLERY BACKUP PASS'
$bad=Join-Path $client 'config/isekai-motion/2.igm';[IO.File]::WriteAllText($bad,'prior clip')
$before=SHA $bad
$corrupt=Join-Path $source 'isekai-motion/3.igm';[IO.File]::WriteAllText($corrupt,'corrupt')
$rejected=$false
try{Invoke-Import}catch{$rejected=$true}
if(!$rejected -or (SHA $bad) -ne $before -or !(GalleryOK (Join-Path $server 'config'))){throw 'Invalid import changed live files'}
Write-Host 'CORRUPT SOURCE REJECTED BEFORE CHANGES PASS'
