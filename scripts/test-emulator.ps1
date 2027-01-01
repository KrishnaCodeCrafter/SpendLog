param(
    [Parameter(Mandatory=$true)]
    [ValidatePattern('^emulator-[0-9]+$')]
    [string]$Serial
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$sdk = $env:ANDROID_HOME
if (-not $sdk) { $sdk = $env:ANDROID_SDK_ROOT }
if (-not $sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$adb = Join-Path $sdk 'platform-tools\adb.exe'
if (-not (Test-Path $adb)) { throw "adb not found: $adb" }
function Invoke-Adb {
    $result = & $adb -s $Serial @args
    if ($LASTEXITCODE -ne 0) { throw "ADB command failed: $($args[0])" }
    $result
}
if ((Invoke-Adb shell getprop sys.boot_completed).Trim() -ne '1') { throw 'Emulator is not booted.' }
if ((Invoke-Adb shell getprop ro.build.version.sdk).Trim() -ne '37') { throw 'Expected API 37 emulator.' }
$app = Join-Path $root 'app/build/outputs/apk/debug/app-debug.apk'
$test = Join-Path $root 'app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'
if (-not (Test-Path $app) -or -not (Test-Path $test)) { throw 'Assemble both APKs first.' }
Invoke-Adb install -r -t $app
Invoke-Adb install -r -t $test
$before = (Invoke-Adb shell settings get global airplane_mode_on).Trim()
if ($before -notin @('0','1')) { throw 'Unable to identify existing airplane-mode state.' }
function Get-WifiState {
    $status = (Invoke-Adb shell cmd wifi status) -join [Environment]::NewLine
    if ($status -match '(?m)^Wifi is enabled\s*$') { return 'enabled' }
    if ($status -match '(?m)^Wifi is disabled\s*$') { return 'disabled' }
    throw 'Unable to identify Wi-Fi state.'
}
function Wait-WifiState([string]$Expected) {
    for ($i = 0; $i -lt 20; $i++) {
        if ((Get-WifiState) -eq $Expected) { return }
        Start-Sleep -Milliseconds 500
    }
    throw "Wi-Fi did not reach $Expected."
}
function Assert-NoDefaultNetwork {
    for ($i = 0; $i -lt 20; $i++) {
        $connectivity = (Invoke-Adb shell dumpsys connectivity) -join [Environment]::NewLine
        if ($connectivity -match '(?mi)^\s*Active default network:\s*(none|null)\s*$') { return }
        Start-Sleep -Milliseconds 500
    }
    throw 'Emulator still has an active default network (or its state could not be verified).'
}
$wifiBefore = Get-WifiState
try {
    Invoke-Adb shell cmd connectivity airplane-mode enable
    if ((Invoke-Adb shell settings get global airplane_mode_on).Trim() -ne '1') { throw 'Unable to enable airplane mode.' }
    Invoke-Adb shell svc wifi disable
    Wait-WifiState 'disabled'
    Assert-NoDefaultNetwork
    Write-Output 'PASS: airplane mode enabled, Wi-Fi disabled, no active default network'
    Invoke-Adb shell am force-stop com.example.spendlog
    $launchOutput = Invoke-Adb shell am start -W -n com.example.spendlog/.MainActivity
    $launchOutput | Write-Output
    if (($launchOutput -join [Environment]::NewLine) -notmatch '(?m)^Status: ok\s*$') { throw 'Offline cold launch did not succeed.' }
    Write-Output 'PASS: cold launcher start while disconnected'
    $output = Invoke-Adb shell am instrument -w -r -e spendlogOfflineGate true com.example.spendlog.test/androidx.test.runner.AndroidJUnitRunner
    $output | Write-Output
    $joined = $output -join "`n"
    if ($joined -notmatch 'OK \([1-9][0-9]* tests?\)' -or $joined -match 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_STATUS_CODE: -[12]') {
        throw 'Instrumentation tests did not pass.'
    }
    if ((Invoke-Adb shell settings get global airplane_mode_on).Trim() -ne '1' -or (Get-WifiState) -ne 'disabled') { throw 'Offline setting changed during tests.' }
    Assert-NoDefaultNetwork
} finally {
    if ($before -eq '0') { Invoke-Adb shell cmd connectivity airplane-mode disable } else { Invoke-Adb shell cmd connectivity airplane-mode enable }
    if ($wifiBefore -eq 'enabled') { Invoke-Adb shell svc wifi enable } else { Invoke-Adb shell svc wifi disable }
    Wait-WifiState $wifiBefore
    $after = (Invoke-Adb shell settings get global airplane_mode_on).Trim()
    if ($after -ne $before) { throw 'Failed to restore prior emulator airplane-mode state.' }
    Write-Output "Restored prior airplane mode: $after"
    Write-Output "Restored prior Wi-Fi state: $wifiBefore"
}
