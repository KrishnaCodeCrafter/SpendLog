param([string]$OutputPath)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $OutputPath) { $OutputPath = Join-Path $root 'specification/dependencies/runtime-license-inventory.tsv' }
$gradleHome = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { Join-Path $HOME '.gradle' }
$cache = Join-Path $gradleHome 'caches/modules-2/files-2.1'
$rows = @(@('Coordinate','Declared or inherited POM license','License URL','POM source') -join [char]9)
function Get-PomLicenses([string]$Group, [string]$Artifact, [string]$Version, [int]$Depth = 0) {
    if ($Depth -gt 5) { return }
    $poms = @(Get-ChildItem (Join-Path $cache "$Group/$Artifact/$Version") -Recurse -Filter '*.pom' -ErrorAction SilentlyContinue)
    foreach ($pom in $poms) {
        [xml]$doc = Get-Content -Raw $pom.FullName
        $licenses = @($doc.SelectNodes("/*[local-name()='project']/*[local-name()='licenses']/*[local-name()='license']"))
        if ($licenses.Count -gt 0) {
            foreach ($license in $licenses) {
                [pscustomobject]@{ Name = [string]$license.name; Url = [string]$license.url; Source = "$($Group):$($Artifact):$Version" }
            }
        } else {
            $parent = $doc.SelectSingleNode("/*[local-name()='project']/*[local-name()='parent']")
            if ($parent -and $parent.groupId -and $parent.artifactId -and $parent.version) {
                Get-PomLicenses ([string]$parent.groupId) ([string]$parent.artifactId) ([string]$parent.version) ($Depth + 1)
            }
        }
    }
}
foreach ($line in Get-Content (Join-Path $root 'app/gradle.lockfile')) {
    if ($line -notmatch '^([^:]+):([^:]+):([^=]+)=(.*)$') { continue }
    $group, $artifact, $version, $configs = $Matches[1], $Matches[2], $Matches[3], $Matches[4]
    if ('releaseRuntimeClasspath' -notin $configs.Split(',')) { continue }
    $coordinate = "$($group):$($artifact):$version"
    $licenses = @(Get-PomLicenses $group $artifact $version)
    $names = @($licenses | ForEach-Object { $_.Name })
    $urls = @($licenses | ForEach-Object { $_.Url })
    $sources = @($licenses | ForEach-Object { $_.Source })
    if (-not ($names | Where-Object { $_ })) { $names = @('REVIEW: missing POM declaration') }
    $rows += @($coordinate, ((($names | Sort-Object -Unique) -join '; ') -replace '[\r\n\t]+',' '), ((($urls | Sort-Object -Unique) -join '; ') -replace '[\r\n\t]+',' '), (($sources | Sort-Object -Unique) -join '; ')) -join [char]9
}
if ($rows.Count -lt 2) { throw 'No release runtime coordinates found' }
$parent = Split-Path -Parent $OutputPath
New-Item -ItemType Directory -Force $parent | Out-Null
[System.IO.File]::WriteAllLines($OutputPath, [string[]]$rows, (New-Object System.Text.UTF8Encoding($false)))
Write-Output "Inventoried $($rows.Count - 1) release runtime components; review missing and bundled licenses separately."
