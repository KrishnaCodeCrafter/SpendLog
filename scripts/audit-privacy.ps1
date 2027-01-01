param(
    [string]$MergedManifest,
    [switch]$Release
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$android = 'http://schemas.android.com/apk/res/android'
$tools = 'http://schemas.android.com/tools'
function Assert-True([bool]$condition, [string]$message) {
    if (-not $condition) { throw $message }
}
$source = [xml](Get-Content -Raw (Join-Path $root 'app/src/main/AndroidManifest.xml'))
function Assert-BackupManifest($application) {
    Assert-True ($application.GetAttribute('allowBackup', $android) -eq 'false') 'Automatic backup must be disabled.'
    Assert-True ($application.GetAttribute('fullBackupContent', $android) -eq '@xml/backup_rules') 'Legacy backup rules must be attached.'
    Assert-True ($application.GetAttribute('dataExtractionRules', $android) -eq '@xml/data_extraction_rules') 'Modern extraction rules must be attached.'
    foreach ($attr in @('backupAgent','restoreAnyVersion')) {
        Assert-True (-not $application.HasAttribute($attr, $android)) "Unexpected backup override: $attr."
    }
}
Assert-BackupManifest $source.manifest.application
foreach ($permission in @('android.permission.INTERNET', 'android.permission.ACCESS_NETWORK_STATE')) {
    $decls = @($source.manifest.'uses-permission' | Where-Object { $_.GetAttribute('name', $android) -eq $permission })
    Assert-True ($decls.Count -eq 1 -and $decls[0].GetAttribute('node', $tools) -eq 'remove') "Missing removal marker for $permission."
}
$domains = @('root','file','database','sharedpref','external','device_root','device_file','device_database','device_sharedpref')
$legacy = [xml](Get-Content -Raw (Join-Path $root 'app/src/main/res/xml/backup_rules.xml'))
$modern = [xml](Get-Content -Raw (Join-Path $root 'app/src/main/res/xml/data_extraction_rules.xml'))
$sections = @($modern.'data-extraction-rules'.ChildNodes | Where-Object { $_.NodeType -eq [System.Xml.XmlNodeType]::Element } | ForEach-Object { $_.LocalName })
Assert-True ($sections.Count -eq 2 -and 'cloud-backup' -in $sections -and 'device-transfer' -in $sections) 'Unexpected or missing extraction mode (cross-platform transfers must not be opted into).'
foreach ($rules in @($legacy.'full-backup-content', $modern.'data-extraction-rules'.'cloud-backup', $modern.'data-extraction-rules'.'device-transfer')) {
    $elements = @($rules.ChildNodes | Where-Object { $_.NodeType -eq [System.Xml.XmlNodeType]::Element })
    Assert-True ($elements.Count -eq $domains.Count -and @($elements | Where-Object { $_.LocalName -ne 'exclude' }).Count -eq 0) 'Backup rules contain unexpected entries.'
}
foreach ($domain in $domains) {
    foreach ($rules in @($legacy.'full-backup-content', $modern.'data-extraction-rules'.'cloud-backup', $modern.'data-extraction-rules'.'device-transfer')) {
        Assert-True (@($rules.exclude | Where-Object { $_.domain -eq $domain -and $_.path -eq '.' }).Count -eq 1) "Missing exclusion for $domain."
        Assert-True (@($rules.include | Where-Object { $_ }).Count -eq 0) 'Backup rules must not explicitly include files.'
    }
}
Write-Output 'PASS: source manifest and all backup domains'
if ($MergedManifest) {
    $merged = [xml](Get-Content -Raw $MergedManifest)
    Assert-BackupManifest $merged.manifest.application
    if ($Release) {
        foreach ($attr in @('debuggable','testOnly')) {
            Assert-True ($merged.manifest.application.GetAttribute($attr, $android) -in @('','false')) "Release app must not be $attr."
        }
    }
    $networkPermissions = @($merged.manifest.ChildNodes | Where-Object {
        $_.LocalName -like 'uses-permission*' -and $_.GetAttribute('name', $android) -in @('android.permission.INTERNET','android.permission.ACCESS_NETWORK_STATE')
    })
    Assert-True ($networkPermissions.Count -eq 0) 'Merged app requests network permission.'
    $components = @($merged.manifest.application.ChildNodes | Where-Object {
        $_.NodeType -eq [System.Xml.XmlNodeType]::Element -and $_.LocalName -in @('activity','activity-alias','service','receiver','provider')
    })
    foreach ($component in $components) {
        Assert-True ($component.GetAttribute('exported', $android) -in @('true','false')) "Implicit exported state: $($component.GetAttribute('name', $android))."
    }
    $exported = @($components | Where-Object { $_.GetAttribute('exported', $android) -eq 'true' })
    Assert-True ($exported.Count -eq 1 -and $exported[0].LocalName -eq 'activity' -and $exported[0].GetAttribute('name', $android) -eq 'com.example.spendlog.MainActivity') 'Unexpected exported Android component.'
    Write-Output 'PASS: merged manifest disables backup, requests no network access, and exports only the launcher'
} else {
    Write-Output 'Merged manifest not supplied; packaged permission and component audit remains pending.'
}
