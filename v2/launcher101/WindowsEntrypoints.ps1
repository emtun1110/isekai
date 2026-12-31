$ErrorActionPreference='Stop'
$oldCI=$env:CI
$env:JAVA_HOME=$env:JAVA_HOME_17_X64
if (-not (Test-Path "$env:JAVA_HOME/bin/javaw.exe")) { throw "Javaw missing" }
$isolated=Join-Path $PWD "work\bat-real-home"
New-Item -ItemType Directory -Force $isolated | Out-Null
$env:JAVA_TOOL_OPTIONS='-Duser.home="'+$isolated+'"'
$env:CI='true'
foreach ($side in @('CLIENT','SERVER','BOTH')) {
  & ".\out\CAP-NHAT-$side.bat" /preview
  if ($LASTEXITCODE -ne 0) {throw "preview failed: $side"}
  & ".\out\CAP-NHAT-$side.bat" /check
  if ($LASTEXITCODE -ne 0) {throw "check failed: $side"}
}
Remove-Item Env:CI -ErrorAction SilentlyContinue
Remove-Item Env:ISEKAI_PREVIEW -ErrorAction SilentlyContinue
Remove-Item Env:ISEKAI_CHECK -ErrorAction SilentlyContinue
Remove-Item Env:ISEKAI_UI -ErrorAction SilentlyContinue
function Test-RealWindow($Side, [bool]$Preview) {
  $before=@(Get-Process -Name javaw -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Id)
  $bat=".\out\CAP-NHAT-$Side.bat"
  if ($Preview) { & $bat /preview } else { & $bat }
  if ($LASTEXITCODE -ne 0) {throw "wrapper failed"}
  $found=$null; $until=[DateTime]::UtcNow.AddSeconds(60)
  try {
    while ([DateTime]::UtcNow -lt $until) {
      $found=Get-Process -Name javaw -ErrorAction SilentlyContinue | Where-Object { $_.Id -notin $before -and $_.MainWindowTitle -like '*ISEKAI Launcher 1.0.1*' } | Select-Object -First 1
      if($found) {break}
      Start-Sleep -Milliseconds 300
    }
    if(-not $found) {throw "No native graphical window: $Side preview=$Preview"}
    if(Test-Path (Join-Path $isolated '.isekai')) {throw 'Opening BAT changed updater state'}
    Write-Host "ACTUAL BAT GUI PASS $Side preview=$Preview"
  } finally {
    if($found) {Stop-Process -Id $found.Id -ErrorAction SilentlyContinue}
  }
}
# Exercise discovery failure without altering the runner's Java installation.
# Keep every changed environment variable process-local, and restore it before valid tests.
function Test-JavaFailure([bool]$Invalid) {
  $savedHome=$env:JAVA_HOME; $savedPath=$env:Path
  $fixture=Join-Path $PWD "work\bad-java-$Invalid"
  New-Item -ItemType Directory -Force (Join-Path $fixture 'bin') | Out-Null
  if($Invalid) {
    [IO.File]::WriteAllText((Join-Path $fixture 'bin\java.exe'),'not an executable')
    [IO.File]::WriteAllText((Join-Path $fixture 'bin\javaw.exe'),'not an executable')
  }
  $env:JAVA_HOME=$fixture
  $env:Path="$env:SystemRoot\System32;$env:SystemRoot;$env:SystemRoot\System32\WindowsPowerShell\v1.0"
  $before=@(Get-Process -Name powershell -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Id)
  $dialog=$null; $wrapper=$null
  try {
    # Prove the deliberately pruned PATH still contains the launcher dependency.
    $ps=(Get-Command powershell.exe -ErrorAction Stop).Source
    Write-Host "Isolated Java discovery invalid=$Invalid; PowerShell=$ps; interactive=$([Environment]::UserInteractive); session=$((Get-Process -Id $PID).SessionId)"
    if(Get-Command java.exe -ErrorAction SilentlyContinue){throw 'Unexpected Java on isolated PATH'}
    $bat=(Resolve-Path '.\out\CAP-NHAT-BOTH.bat').Path
    $wrapper=Start-Process -FilePath $env:ComSpec -ArgumentList ('/d /c ""'+$bat+'""') -PassThru
    $until=[DateTime]::UtcNow.AddSeconds(45)
    while([DateTime]::UtcNow -lt $until){
      $dialog=Get-Process -Name powershell -ErrorAction SilentlyContinue | Where-Object { $_.Id -notin $before -and $_.MainWindowTitle -like 'ISEKAI*' } | Select-Object -First 1
      if($dialog){break}
      Start-Sleep -Milliseconds 250
    }
    if(-not $dialog){
      Write-Host "Wrapper exited: $($wrapper.HasExited)"
      if($wrapper.HasExited){Write-Host "Wrapper exit: $($wrapper.ExitCode)"}
      Get-Process -Name powershell,javaw -ErrorAction SilentlyContinue | Where-Object { $_.Id -notin $before } | Select-Object Id,SessionId,MainWindowTitle | Format-Table | Out-String | Write-Host
      throw "No graphical Java error (invalid=$Invalid)"
    }
    if(Test-Path (Join-Path $isolated '.isekai')){throw 'Failed Java startup changed updater state'}
    Write-Host "JAVA GRAPHICAL ERROR PASS invalid=$Invalid title=$($dialog.MainWindowTitle)"
  } finally {
    if($dialog){Stop-Process -Id $dialog.Id -ErrorAction SilentlyContinue}
    if($wrapper -and -not $wrapper.HasExited){Stop-Process -Id $wrapper.Id -ErrorAction SilentlyContinue}
    $env:JAVA_HOME=$savedHome; $env:Path=$savedPath
  }
}
Test-JavaFailure $false
Test-JavaFailure $true
Test-RealWindow 'BOTH' $false
Test-RealWindow 'CLIENT' $true
Test-RealWindow 'SERVER' $true
$env:CI=$oldCI
