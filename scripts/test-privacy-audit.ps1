# Negative regression fixtures: mutate temporary copies, never the project manifest or APK.
param(
    [Parameter(Mandatory=$true)][string]$ReleaseManifest,
    [Parameter(Mandatory=$true)][string]$DebugApk
)
$ErrorActionPreference = 'Stop'
$android = 'http://schemas.android.com/apk/res/android'
$temp = Join-Path ([System.IO.Path]::GetTempPath()) ('spendlog-audit-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $temp | Out-Null
function Expect-Rejected([string]$Name, [string]$Expected, [scriptblock]$Run) {
    $message = $null
    try { & $Run | Out-Null } catch { $message = $_.Exception.Message }
    if (-not $message -or $message -notlike "*$Expected*") {
        throw "Negative fixture $Name did not fail for the expected reason: $message"
    }
    Write-Output "PASS: rejected $Name"
}
function Test-ManifestMutation([string]$Name, [string]$Expected, [scriptblock]$Mutate) {
    [xml]$fixture = Get-Content -Raw $ReleaseManifest
    & $Mutate $fixture
    $path = Join-Path $temp "$Name.xml"
    $fixture.Save($path)
    Expect-Rejected $Name $Expected { & "$PSScriptRoot/audit-privacy.ps1" -MergedManifest $path -Release }
}
try {
    Test-ManifestMutation 'backup-enabled' 'Automatic backup must be disabled' {
        param($doc)
        $doc.manifest.application.SetAttribute('allowBackup', $android, 'true')
    }
    Test-ManifestMutation 'missing-rules' 'Modern extraction rules must be attached' {
        param($doc)
        $doc.manifest.application.RemoveAttribute('dataExtractionRules', $android)
    }
    Test-ManifestMutation 'network-permission' 'Merged app requests network permission' {
        param($doc)
        $element = $doc.CreateElement('uses-permission')
        $element.SetAttribute('name', $android, 'android.permission.INTERNET')
        [void]$doc.manifest.AppendChild($element)
    }
    Test-ManifestMutation 'implicit-export' 'Implicit exported state' {
        param($doc)
        $doc.manifest.application.activity.RemoveAttribute('exported', $android)
    }
    Test-ManifestMutation 'extra-export' 'Unexpected exported Android component' {
        param($doc)
        $element = $doc.CreateElement('receiver')
        $element.SetAttribute('name', $android, 'com.example.spendlog.TestFixtureReceiver')
        $element.SetAttribute('exported', $android, 'true')
        [void]$doc.manifest.application.AppendChild($element)
    }
    Test-ManifestMutation 'debuggable-release' 'Release app must not be debuggable' {
        param($doc)
        $doc.manifest.application.SetAttribute('debuggable', $android, 'true')
    }
    Expect-Rejected 'debug-APK-as-release' 'Release APK is debuggable or test-only' {
        & "$PSScriptRoot/audit-apk.ps1" -Apk $DebugApk -Release
    }
    Write-Output 'PASS: seven negative privacy audit fixtures'
} finally {
    Remove-Item -LiteralPath $temp -Force -Recurse
}
