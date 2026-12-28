param(
    [string]$DeviceId = "",
    [switch]$InstallRelease
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adb)) {
    throw "adb not found at $adb"
}

$devices = & $adb devices
$online = @($devices | Select-String -Pattern "^\S+\s+device$")
if ($online.Count -eq 0) {
    throw "No Android device is connected. Enable USB debugging and reconnect the device."
}
if (-not $DeviceId) {
    $DeviceId = ($online[0].Line -split "\s+")[0]
}

$serial = $DeviceId
$package = "org.dekimu.scholar"
$activity = "$package/.activities.MainActivity"
$outputDir = Join-Path $root "store\screenshots"
New-Item -ItemType Directory -Force $outputDir | Out-Null
$remoteDir = "/sdcard/Download"

if ($InstallRelease) {
    $apk = Join-Path $root "app\build\outputs\apk\release\app-release.apk"
    if (-not (Test-Path $apk)) {
        throw "Signed release APK not found at $apk. Run .\gradlew assembleRelease first."
    }
    & $adb -s $serial uninstall $package 2>$null | Out-Null
    & $adb -s $serial install $apk | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "Release APK install failed." }
}

$screens = @(
    @{ Id = "nav_home"; Name = "01-home" },
    @{ Id = "nav_opportunities"; Name = "02-opportunities" },
    @{ Id = "nav_scholarships"; Name = "03-scholarships" },
    @{ Id = "nav_explore"; Name = "04-explore" },
    @{ Id = "nav_about"; Name = "05-about" }
)

function Fit-NineBySixteen {
    param([string]$SourcePath, [string]$TargetPath)
    $source = [System.Drawing.Image]::FromFile($SourcePath)
    $targetWidth = 1080
    $targetHeight = 1920
    $scale = [Math]::Min($targetWidth / $source.Width, $targetHeight / $source.Height)
    $drawWidth = [int][Math]::Round($source.Width * $scale)
    $drawHeight = [int][Math]::Round($source.Height * $scale)
    $x = [int](($targetWidth - $drawWidth) / 2)
    $y = [int](($targetHeight - $drawHeight) / 2)
    # Play requires 24-bit PNG (no alpha channel) or JPEG for screenshots.
    $target = [System.Drawing.Bitmap]::new($targetWidth, $targetHeight, [System.Drawing.Imaging.PixelFormat]::Format24bppRgb)
    $graphics = [System.Drawing.Graphics]::FromImage($target)
    $graphics.Clear([System.Drawing.Color]::FromArgb(245, 247, 250))
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $graphics.DrawImage($source, $x, $y, $drawWidth, $drawHeight)
    $graphics.Dispose()
    $target.Save($TargetPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $target.Dispose()
    $source.Dispose()
}

foreach ($screen in $screens) {
    & $adb -s $serial shell am force-stop $package | Out-Null
    & $adb -s $serial shell am start -n $activity --es goto $screen.Id | Out-Null
    Start-Sleep -Seconds 3
    $remote = "$remoteDir/$($screen.Name).png"
    $localRaw = Join-Path $outputDir "$($screen.Name)-raw.png"
    $localFinal = Join-Path $outputDir "$($screen.Name).png"
    & $adb -s $serial shell screencap -p $remote | Out-Null
    & $adb -s $serial pull $remote $localRaw | Out-Null
    if (-not (Test-Path $localRaw)) {
        throw "Screenshot capture failed for $($screen.Id)"
    }
    Fit-NineBySixteen -SourcePath $localRaw -TargetPath $localFinal
    Remove-Item $localRaw -Force
    & $adb -s $serial shell rm $remote | Out-Null
    Write-Host "Wrote $localFinal"
}

Write-Host ""
Write-Host "Play Store screenshots are in $outputDir"
Write-Host "Check each image before uploading. Use a signed release build for store screenshots."
