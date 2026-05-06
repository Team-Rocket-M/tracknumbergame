param(
    [string]$AvdName = "Evony_API34_Pixel6",
    [switch]$SkipInstall,
    [switch]$ColdBoot
)

$ErrorActionPreference = "Stop"

function Resolve-SdkRoot {
    if ($env:ANDROID_SDK_ROOT -and (Test-Path $env:ANDROID_SDK_ROOT)) {
        return $env:ANDROID_SDK_ROOT
    }
    if ($env:ANDROID_HOME -and (Test-Path $env:ANDROID_HOME)) {
        return $env:ANDROID_HOME
    }

    $repoRoot = Split-Path $PSScriptRoot -Parent
    $localProps = Join-Path $repoRoot "local.properties"
    if (Test-Path $localProps) {
        $sdkLine = Get-Content $localProps | Where-Object { $_ -like "sdk.dir=*" } | Select-Object -First 1
        if ($sdkLine) {
            $raw = ($sdkLine -split "=", 2)[1].Trim()
            $decoded = $raw.Replace("\:", ":").Replace("\\", "\")
            if (Test-Path $decoded) {
                return $decoded
            }
        }
    }

    throw "Android SDK not found. Set ANDROID_SDK_ROOT or update local.properties sdk.dir."
}

function Get-OnlineEmulatorSerials {
    param([string]$AdbPath)
    $rows = & $AdbPath devices | Select-Object -Skip 1
    $serials = @()
    foreach ($row in $rows) {
        if ([string]::IsNullOrWhiteSpace($row)) { continue }
        $parts = ($row -split "\s+")
        if ($parts.Count -ge 2 -and $parts[0] -like "emulator-*" -and $parts[1] -eq "device") {
            $serials += $parts[0]
        }
    }
    return $serials
}

function Get-AvdNameForSerial {
    param(
        [string]$AdbPath,
        [string]$Serial
    )

    try {
        return (& $AdbPath -s $Serial emu avd name 2>$null | Select-Object -First 1).Trim()
    } catch {
        return $null
    }
}

function Get-SerialForAvd {
    param(
        [string]$AdbPath,
        [string]$RequestedAvdName
    )

    foreach ($serial in (Get-OnlineEmulatorSerials -AdbPath $AdbPath)) {
        $currentAvdName = Get-AvdNameForSerial -AdbPath $AdbPath -Serial $serial
        if ($currentAvdName -eq $RequestedAvdName) {
            return $serial
        }
    }

    return $null
}

$sdk = Resolve-SdkRoot
$emulator = Join-Path $sdk "emulator\emulator.exe"
$adb = Join-Path $sdk "platform-tools\adb.exe"

if (!(Test-Path $emulator)) { throw "emulator.exe not found at $emulator" }
if (!(Test-Path $adb)) { throw "adb.exe not found at $adb" }

$avdList = & $emulator -list-avds
if ($avdList -notcontains $AvdName) {
    throw "AVD '$AvdName' not found. Available: $($avdList -join ', ')"
}

$serial = Get-SerialForAvd -AdbPath $adb -RequestedAvdName $AvdName
if (-not $serial) {
    $args = "-avd $AvdName -no-boot-anim -netfast"
    if ($ColdBoot) {
        $args += " -no-snapshot-load"
    }

    Start-Process -FilePath $emulator -ArgumentList $args | Out-Null

    $deadline = (Get-Date).AddMinutes(4)
    do {
        Start-Sleep -Seconds 2
        $serial = Get-SerialForAvd -AdbPath $adb -RequestedAvdName $AvdName
    } until ($serial -or (Get-Date) -gt $deadline)

    if (-not $serial) {
        throw "Emulator launched but no online adb emulator device appeared in time."
    }
}

$bootDeadline = (Get-Date).AddMinutes(3)
while ((Get-Date) -lt $bootDeadline) {
    $boot = (& $adb -s $serial shell getprop sys.boot_completed).Trim()
    if ($boot -eq "1") { break }
    Start-Sleep -Seconds 2
}

if ((& $adb -s $serial shell getprop sys.boot_completed).Trim() -ne "1") {
    throw "Emulator is connected but Android boot is not complete yet."
}

if (-not $SkipInstall) {
    $repoRoot = Split-Path $PSScriptRoot -Parent
    Push-Location $repoRoot
    try {
        & "$repoRoot\gradlew.bat" assembleDebug
    } finally {
        Pop-Location
    }

    $apkPath = Join-Path $repoRoot "app\build\outputs\apk\debug\app-debug.apk"
    if (!(Test-Path $apkPath)) {
        throw "Debug APK not found at $apkPath"
    }

    & $adb -s $serial install -r $apkPath | Out-Null
    & $adb -s $serial shell am start -n "com.example.tracknumbergame/.MainActivity" | Out-Null
}

Write-Host "Ready on $serial (AVD: $AvdName)."
if ($SkipInstall) {
    Write-Host "App install/launch skipped by -SkipInstall."
}

