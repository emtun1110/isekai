# Windows PowerShell 5.1+. Creates new packages only. Does not edit existing saves.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$base = 'https://github.com/emtun1110/isekai/releases/download/v1.1.2-beta.6.5'
$old = '1.1.2-beta.6.5'
$new = '2.0.0-alpha.1'
$oldHash = 'd504330f3c5bba47e0e8b1b0438d3dd6e5127b2d0644dd2bb0986c85db95bbfe'
$newHash = 'bfad0ddfff832cab79d5d81666a49bc8834fed6f7637f926043c196b64c77fe3'
$folder = Join-Path $PSScriptRoot ('Isekai-' + $new + '-' + [guid]::NewGuid().ToString('N').Substring(0,6))
New-Item -ItemType Directory -Path $folder | Out-Null
function Get-VerifiedPackage($url,$name,$sha) {
    $file = Join-Path $folder $name
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $file
    if ((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ne $sha) { throw "SHA256 mismatch $name" }
    return $file
}
$mod = Get-VerifiedPackage "https://raw.githubusercontent.com/emtun1110/isekai/isekai-2.0/v2/Isekai-$new.jar" "Isekai-$new.jar" $newHash
function New-IsekaiPack($name,$sha,$prefix,$metadata) {
    $dest = Get-VerifiedPackage "$base/$name" $name.Replace($old,$new) $sha
    $zip = [IO.Compression.ZipFile]::Open($dest,[IO.Compression.ZipArchiveMode]::Update)
    try {
        $zip.GetEntry("$prefix/mods/Isekai-$old.jar").Delete()
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,$mod,"$prefix/mods/Isekai-$new.jar") | Out-Null
        foreach ($key in $metadata) {
            $entry = $zip.GetEntry($key)
            $inputStream = $entry.Open()
            $memory = New-Object IO.MemoryStream
            $inputStream.CopyTo($memory)
            $inputStream.Dispose()
            $encoding = [Text.Encoding]::GetEncoding(28591)
            $text = $encoding.GetString($memory.ToArray()).Replace($old,$new).Replace($oldHash,$newHash)
            $bytes = $encoding.GetBytes($text)
            $entry.Delete()
            $stream = $zip.CreateEntry($key).Open()
            $stream.Write($bytes,0,$bytes.Length)
            $stream.Dispose()
        }
    } finally { $zip.Dispose() }
    Write-Host "OK $dest"
}
New-IsekaiPack "ISEKAI-$old-Client.mrpack" 'bd56bb3abd0a8b33ce0a74c86ca147a8bc4bec75bbf764a600d3e95258765e03' 'overrides' @('modrinth.index.json')
New-IsekaiPack "Isekai-$old-Server-local.zip" '556fe3e95546b967f4f4b6354284ca90728832a9a53ccba19cc59f3c2b69b2b2' 'Server' @('CHAY-SERVER.bat','Server/SHA256.txt','Server/HUONG-DAN.txt')
