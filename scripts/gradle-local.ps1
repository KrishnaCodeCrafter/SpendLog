# Run the checked-in Gradle wrapper on Windows using Android Studio's JBR when
# JAVA_HOME is not already suitable. No machine/user environment changes.
$ErrorActionPreference = 'Stop'
$gradleArguments = $args
$savedJavaHome = $env:JAVA_HOME
$projectRoot = Split-Path -Parent $PSScriptRoot
$exitCode = 1
try {
    if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        $studio = Get-Process -Name studio64 -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $studio -or -not $studio.Path) {
            throw 'Open Android Studio or set JAVA_HOME to the IDE bundled JDK.'
        }
        $jbr = Join-Path (Split-Path (Split-Path $studio.Path -Parent) -Parent) 'jbr'
        if (-not (Test-Path (Join-Path $jbr 'bin\java.exe'))) {
            throw 'Android Studio bundled JDK not found. Set JAVA_HOME to the configured JDK.'
        }
        $env:JAVA_HOME = $jbr
    }
    Push-Location $projectRoot
    try {
        & (Join-Path $projectRoot 'gradlew.bat') @gradleArguments
        $exitCode = $LASTEXITCODE
    } finally {
        Pop-Location
    }
} finally {
    $env:JAVA_HOME = $savedJavaHome
}
exit $exitCode
