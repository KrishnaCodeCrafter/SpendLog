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
try {
    Invoke-Adb shell cmd connectivity airplane-mode enable
    if ((Invoke-Adb shell settings get global airplane_mode_on).Trim() -ne '1') { throw 'Unable to enable airplane mode.' }
    $output = Invoke-Adb shell am instrument -w -r com.example.spendlog.test/androidx.test.runner.AndroidJUnitRunner
    $output | Write-Output
    $joined = $output -join "`n"
    if ($joined -notmatch 'OK \([1-9][0-9]* tests?\)' -or $joined -match 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_STATUS_CODE: -[12]') {
        throw 'Instrumentation tests did not pass.'
    }
} finally {
    if ($before -eq '0') { Invoke-Adb shell cmd connectivity airplane-mode disable }
    $after = (Invoke-Adb shell settings get global airplane_mode_on).Trim()
    if ($after -ne $before) { throw 'Failed to restore prior emulator airplane-mode state.' }
    Write-Output "Restored prior airplane mode: $after"
}
