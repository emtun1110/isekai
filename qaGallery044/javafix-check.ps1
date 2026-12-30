$ErrorActionPreference='Stop'
$flag='-XX:CompileCommand=exclude,net/minecraft/world/level/BlockCollisions.computeNext'
function SafeDir($p){$f=Get-Item -LiteralPath $p -Force;if(!$f.PSIsContainer){throw "Not a directory: $p"};while($null -ne $f){if($f.Attributes -band 1024){throw "Unsafe directory: $($f.FullName)"};$f=$f.Parent}}
function SafeFile($p){$f=Get-Item -LiteralPath $p -Force;if($f.PSIsContainer -or ($f.Attributes -band 1024)){throw "Unsafe file: $p"};SafeDir $f.DirectoryName}
function SHA($p){SafeFile $p;return (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function ReadConfig($p){
 SafeFile $p
 $bytes=[IO.File]::ReadAllBytes($p)
 if($bytes.Length -gt 2MB){throw 'Unexpected config size'}
 $bom=$bytes.Length -ge 3 -and $bytes[0] -eq 239 -and $bytes[1] -eq 187 -and $bytes[2] -eq 191
 $enc=New-Object System.Text.UTF8Encoding($bom,$true)
 $off=0;if($bom){$off=3}
 $str=$enc.GetString($bytes,$off,$bytes.Length-$off)
 if($str.Contains([char]0)){throw 'Unexpected config encoding'}
 return [pscustomobject]@{Text=$str;Encoding=$enc}
}
function Entry($s,$key){
 $m=[regex]::Matches($s,('(?m)^'+[regex]::Escape($key)+'=([^\r\n]*)'))
 if($m.Count -gt 1){throw "Duplicate config key: $key"}
 if($m.Count -eq 1){return $m[0].Groups[1].Value}
 return $null
}
function SetEntry($s,$key,$val){
 if($val -match '[\r\n]'){throw 'Multiline JVM value is unsafe'}
 $m=[regex]::Matches($s,('(?m)^'+[regex]::Escape($key)+'=([^\r\n]*)'))
 if($m.Count -gt 1){throw "Duplicate config key: $key"}
 if($m.Count -eq 1){return $s.Substring(0,$m[0].Index)+$key+'='+$val+$s.Substring($m[0].Index+$m[0].Length)}
 $nl="`n";if($s.Contains("`r`n")){$nl="`r`n"}
 # Prism instance.cfg stores settings in General (or flat legacy format).
 $h=[regex]::Matches($s,'(?m)^\[General\][ \t]*(?:\r?\n|$)')
 if($h.Count -gt 1){throw 'Duplicate General section'}
 if($h.Count -eq 1){$i=$h[0].Index+$h[0].Length;$prefix=$s.Substring(0,$i);if(!$prefix.EndsWith("`n")){$prefix+=$nl};return $prefix+$key+'='+$val+$nl+$s.Substring($i)}
 if($s -match '(?m)^\['){throw 'Unknown INI sections'}
 if($s.Length -gt 0 -and !$s.EndsWith("`n")){$s+=$nl}
 return $s+$key+'='+$val+$nl
}
function PatchConfig($s,$global){
 $override=Entry $s 'OverrideJavaArgs'
 if($null -ne $override -and $override -notin @('true','false','1','0')){throw 'Unknown JVM override value'}
 if($override -in @('true','1')){$effective=Entry $s 'JvmArgs'}else{$effective=Entry $global 'JvmArgs'}
 if($null -eq $effective){$effective=''}
 if($effective -match '^@(?:Variant|ByteArray)\('){throw 'Unsupported JVM argument serialization'}
 if($effective.Contains($flag)){$newArgs=$effective}else{$newArgs=($effective.TrimEnd()+' '+$flag).TrimStart()}
 $v=SetEntry $s 'JvmArgs' $newArgs
 return (SetEntry $v 'OverrideJavaArgs' 'true')
}


function Assert($ok,$why){if(!$ok){throw $why}}
$nl="`r`n"
$global="[General]"+$nl+'JvmArgs=-XX:+UnlockDiagnosticVMOptions -XX:-UseBASE64Intrinsics -Dother="a b"'+$nl
$orig="[General]"+$nl+'name=Test'+$nl+'OverrideJavaArgs=false'+$nl+'JvmArgs=ignored'+$nl+'MaxMemAlloc=4096'+$nl
$p=PatchConfig $orig $global
Assert ((Entry $p 'OverrideJavaArgs') -eq 'true') 'override not set'
Assert ((Entry $p 'JvmArgs') -eq ((Entry $global 'JvmArgs')+' '+$flag)) 'global args lost'
Assert ($p.Contains('name=Test'+$nl) -and $p.Contains('MaxMemAlloc=4096'+$nl)) 'unrelated changes'
Assert ((PatchConfig $p $global) -ceq $p) 'not idempotent'
$q="[General]`nOverrideJavaArgs=true`nJvmArgs=-Dinstance=true`n"
$r=PatchConfig $q $global
Assert ((Entry $r 'JvmArgs') -eq ('-Dinstance=true '+$flag)) 'instance args lost'
$empty=PatchConfig "[General]`nname=Test`n" "[General]`n"
Assert ((Entry $empty 'JvmArgs') -eq $flag) 'empty settings'
$root=Join-Path $env:RUNNER_TEMP ('javafix-'+[guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($root)
$f=Join-Path $root 'instance.cfg'
[IO.File]::WriteAllText($f,$orig,(New-Object System.Text.UTF8Encoding($true)))
$c=ReadConfig $f
Assert ($c.Text -ceq $orig) 'read BOM'
[IO.File]::WriteAllText($f,$p,$c.Encoding)
Assert ((ReadConfig $f).Text -ceq $p) 'UTF8 roundtrip'
Write-Host 'PRISM ARG PRESERVATION AND IDEMPOTENCE PASS'
$java=Join-Path $env:JAVA_HOME_17_X64 'bin/java.exe'
$ErrorActionPreference='Continue'
$probe=@(& $java $flag -version 2>&1 | ForEach-Object {$_.ToString()})
$rc=$LASTEXITCODE
$ErrorActionPreference='Stop'
Assert ($rc -eq 0 -and ($probe -join "`n") -match 'CompileCommand: exclude net/minecraft/world/level/BlockCollisions.computeNext' -and ($probe -join "`n") -match '(?i)version "17\.') 'Java17 exclude argument rejected'
Write-Host 'WINDOWS JAVA 17 TARGETED EXCLUSION PASS'
