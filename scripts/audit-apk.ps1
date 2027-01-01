param([Parameter(Mandatory=$true)][string]$Apk, [switch]$Release)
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
$tree = & (Join-Path $tools 'aapt.exe') dump xmltree $apkPath AndroidManifest.xml
if ($LASTEXITCODE -ne 0) { throw 'aapt manifest inspection failed' }
$manifestText = $tree -join [Environment]::NewLine
if ($manifestText -notmatch '(?m)^\s+A: android:allowBackup\(0x[0-9a-f]+\)=\(type 0x12\)0x0\s*$') { throw 'Packaged backup flag must be explicitly false.' }
foreach ($attribute in @('fullBackupContent','dataExtractionRules')) {
    if ($manifestText -notmatch "(?m)^\s+A: android:$attribute\(0x[0-9a-f]+\)=@0x[0-9a-f]+\s*$") { throw "Packaged $attribute resource missing." }
}
if ($Release -and $manifestText -match '(?m)^\s+A: android:(debuggable|testOnly)\(0x[0-9a-f]+\)=\(type 0x12\)0x(?!0\s*$)[0-9a-f]+') {
    throw 'Release APK is debuggable or test-only.'
}
$components = @()
$component = $null
foreach ($line in $tree) {
    if ($line -match '^ {6}E: (\S+)') {
        $component = $null
        if ($Matches[1] -in @('activity','activity-alias','service','receiver','provider')) {
            $component = @{ Type=$Matches[1]; Name=''; Exported='' }
            $components += $component
        }
    } elseif ($null -ne $component -and $line -match '^ {8}A: android:name\(0x[0-9a-f]+\)="([^"]+)"') {
        $component.Name = $Matches[1]
    } elseif ($null -ne $component -and $line -match '^ {8}A: android:exported\(0x[0-9a-f]+\)=\(type 0x12\)(0x[0-9a-f]+)') {
        $component.Exported = $Matches[1]
    }
}
if (@($components | Where-Object { -not $_.Name -or $_.Exported -notin @('0x0','0xffffffff') }).Count -ne 0) { throw 'Missing explicit packaged component export state.' }
$exported = @($components | Where-Object { $_.Exported -eq '0xffffffff' })
if ($exported.Count -ne 1 -or $exported[0].Type -ne 'activity' -or $exported[0].Name -ne 'com.example.spendlog.MainActivity') {
    throw 'Unexpected packaged exported component.'
}
$badging = & (Join-Path $tools 'aapt.exe') dump badging $apkPath
if ($LASTEXITCODE -ne 0) { throw 'aapt badging failed' }
$badgingText = $badging -join [Environment]::NewLine
if ($badgingText -notmatch "(?m)^package: name='com.example.spendlog'" -or $badgingText -notmatch "(?m)^sdkVersion:'30'" -or $badgingText -notmatch "(?m)^targetSdkVersion:'37'" -or $badgingText -notmatch "(?m)^launchable-activity: name='com.example.spendlog.MainActivity'") {
    throw 'Unexpected APK identity, SDK, or launcher.'
}
& (Join-Path $tools 'zipalign.exe') -c -P 16 4 $apkPath
if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed' }
Write-Output "PASS: APK permissions, backup policy references, exported launcher, SDK identity and 16 KB ZIP alignment: $apkPath"
