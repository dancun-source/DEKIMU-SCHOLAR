$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$sdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$aapt2 = Join-Path $sdk "build-tools\36.0.0\aapt2.exe"
$apksigner = Join-Path $sdk "build-tools\36.0.0\apksigner.bat"
$jarsigner = Join-Path $env:JAVA_HOME "bin\jarsigner.exe"
$apk = Join-Path $root "app\build\outputs\apk\release\app-release.apk"
$aab = Join-Path $root "app\build\outputs\bundle\release\app-release.aab"

foreach ($path in @($apk, $aab, $aapt2, $apksigner, $jarsigner)) {
    if (-not (Test-Path $path)) {
        throw "Missing required file: $path"
    }
}

$package = (& $aapt2 dump packagename $apk).Trim()
Write-Host "Package:        $package"
if ($package -ne "org.dekimu.scholar") {
    throw "Unexpected package name: $package"
}

$manifest = & $aapt2 dump xmltree --file AndroidManifest.xml $apk
$versionCode = ($manifest | Select-String -Pattern 'versionCode\(.*\)=(\d+)' | Select-Object -First 1).Matches.Groups[1].Value
$versionName = ($manifest | Select-String -Pattern 'versionName\(.*\)="([^"]+)"' | Select-Object -First 1).Matches.Groups[1].Value
Write-Host "Version:        $versionName ($versionCode)"

$previousErrorAction = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$signature = & $apksigner verify --verbose --print-certs $apk 2>&1
$apksignerExit = $LASTEXITCODE
$ErrorActionPreference = $previousErrorAction
if ($apksignerExit -ne 0) {
    throw "APK signature verification failed."
}
$cert = $signature | Select-String -Pattern "Signer #1 certificate DN:|Signer #1 certificate SHA-256 digest:" |
    ForEach-Object { $_.Line.Trim() }
Write-Host "APK signature:  verified"
$cert | ForEach-Object { Write-Host "  $_" }

& $jarsigner -verify $aab *> $null
if ($LASTEXITCODE -ne 0) {
    throw "AAB signature verification failed."
}
Write-Host "AAB signature:  verified"

Write-Host ""
Write-Host "APK: $apk"
Write-Host "AAB: $aab"
Write-Host "Upload using the AAB. Keep app/upload-keystore.jks and keystore.properties private."
