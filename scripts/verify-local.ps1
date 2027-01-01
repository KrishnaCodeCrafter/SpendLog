param([switch]$Online, [string]$EmulatorSerial)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    foreach ($file in @('app/gradle.lockfile', 'gradle/verification-metadata.xml')) {
        if (-not (Test-Path $file)) { throw "Missing dependency control: $file" }
    }
    $options = @('--no-configuration-cache', '--console=plain', '--dependency-verification', 'strict', '--max-workers=2')
    if (-not $Online) { $options += '--offline' }
    $tasks = @(':app:testDebugUnitTest', ':app:lintDebug', ':app:lintRelease', ':app:assembleDebug', ':app:assembleDebugAndroidTest', ':app:assembleRelease')
    & "$PSScriptRoot/gradle-local.ps1" @tasks @options
    if ($LASTEXITCODE -ne 0) { throw 'Gradle foundation verification failed' }
    foreach ($variant in @('debug', 'release')) {
        $variantName = $variant.Substring(0,1).ToUpperInvariant() + $variant.Substring(1)
        & "$PSScriptRoot/audit-privacy.ps1" -MergedManifest "app/build/intermediates/merged_manifests/$variant/process$($variantName)Manifest/AndroidManifest.xml" -Release:($variant -eq 'release')
        $apk = if ($variant -eq 'debug') { 'app-debug.apk' } else { 'app-release-unsigned.apk' }
        & "$PSScriptRoot/audit-apk.ps1" -Apk "app/build/outputs/apk/$variant/$apk" -Release:($variant -eq 'release')
    }
    & "$PSScriptRoot/test-privacy-audit.ps1" -ReleaseManifest app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml -DebugApk app/build/outputs/apk/debug/app-debug.apk
    if ($EmulatorSerial) {
        & "$PSScriptRoot/test-emulator.ps1" -Serial $EmulatorSerial
        if ($LASTEXITCODE -ne 0) { throw 'Emulator tests failed' }
    }
    Write-Output 'PASS: SpendLog foundation verification'
} finally {
    Pop-Location
}
