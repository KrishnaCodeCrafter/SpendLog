param([Parameter(Mandatory=$true)][string]$Apk)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$sdk = $env:ANDROID_HOME
if (-not $sdk) { $sdk = $env:ANDROID_SDK_ROOT }
if (-not $sdk) {
    $properties = Get-Content (Join-Path $root 'local.properties') -ErrorAction SilentlyContinue
    $line = $properties | Where-Object { $_ -like 'sdk.dir=*' } | Select-Object -First 1
    if ($line) { $sdk = $line.Substring(8).Replace('\:', ':').Replace('\\', '\') }
}
if (-not $sdk) { throw 'Android SDK path unavailable.' }
$tools = Join-Path $sdk 'build-tools/36.0.0'
$apkPath = (Resolve-Path $Apk).Path
$dump = & (Join-Path $tools 'aapt.exe') dump permissions $apkPath
if ($LASTEXITCODE -ne 0) { throw 'aapt failed' }
$allowed = @('android.permission.USE_BIOMETRIC', 'com.example.spendlog.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION')
$actual = @($dump | ForEach-Object { if ($_ -match "^\s*uses-permission[^:]*:\s*name='([^']+)'") { $Matches[1] } })
if ($actual.Count -ne $allowed.Count -or @(Compare-Object ($allowed | Sort-Object) ($actual | Sort-Object)).Count -ne 0) {
    throw "Unexpected APK permissions: $($actual -join ', ')"
}
& (Join-Path $tools 'zipalign.exe') -c -P 16 4 $apkPath
if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed' }
Write-Output "PASS: APK permissions and 16 KB ZIP alignment: $apkPath"
