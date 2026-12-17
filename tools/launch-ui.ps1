param(
    [ValidateRange(1, 65535)][int]$Port = 8081,
    [switch]$NoBrowser
)
$ErrorActionPreference = 'Stop'
$repository = Split-Path -Parent $PSScriptRoot
Push-Location $repository
try {
    if (!(Get-Command mvn -ErrorAction SilentlyContinue)) {
        throw 'Maven is required. Install Maven and a JDK 17 or later, then run this launcher again.'
    }
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' }
    # Check before building, to avoid waiting for a build when another server is running.
    $listener = [System.Net.Sockets.TcpListener]::new([System.Net.IPAddress]::Loopback, $Port)
    try { $listener.Start() }
    catch { throw "Port $Port is already in use. Open http://127.0.0.1:$Port/lonestar/development.html for an existing LoneStar server, or use -Port 8082." }
    finally { $listener.Stop() }

    Write-Host 'Building the local UI (first launch may download Maven dependencies)...'
    & mvn -q -pl lonestar-core,lonestar-test-support -am -DskipTests install
    if ($LASTEXITCODE -ne 0) { throw 'Build failed. Check the Maven output above. JDK 17 or later is required.' }
    & mvn -q -pl lonestar-web -DskipTests test-compile dependency:build-classpath '-Dmdep.includeScope=test' '-Dmdep.outputFile=target/ui-classpath.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Unable to prepare the UI classpath. Check the Maven output above.' }
    $dependencies = (Get-Content -LiteralPath 'lonestar-web/target/ui-classpath.txt' -Raw).Trim()
    $classpath = @(
        (Join-Path $repository 'lonestar-web/target/test-classes'),
        (Join-Path $repository 'lonestar-web/target/classes'),
        $dependencies
    ) -join [IO.Path]::PathSeparator
    $serverArgs = @("$Port")
    if (!$NoBrowser) { $serverArgs += '--open' }
    Write-Host 'Starting the UI. Keep this window open; press Ctrl+C to stop.'
    & $java -cp $classpath org.immregistries.lonestar.DevelopmentServer @serverArgs
    if ($LASTEXITCODE -ne 0) { throw 'The development server stopped with an error.' }
}
finally { Pop-Location }
