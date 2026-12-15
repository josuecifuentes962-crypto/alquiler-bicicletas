# Elige el JDK solo para este proceso, sin cambiar la configuracion del equipo.
$ErrorActionPreference = 'Stop'
$anterior = $env:JAVA_HOME
Push-Location $PSScriptRoot
try {
    $rutas = @($env:JAVA_HOME)
    $rutas += Get-ChildItem -Directory -Path @(
        "$env:LOCALAPPDATA\Programs\Microsoft OpenJDK\jdk-*",
        "$env:ProgramFiles\Java\jdk-*",
        "$env:ProgramFiles\Eclipse Adoptium\jdk-*",
        "$env:ProgramFiles\Android\openjdk\jdk-*"
    ) -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName

    $compilador = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($compilador) { $rutas += Split-Path (Split-Path $compilador.Source) }
    $jdk = $rutas | Where-Object {
        $_ -and (Test-Path "$_\bin\javac.exe") -and
        (Get-Item "$_\bin\javac.exe").VersionInfo.FileMajorPart -ge 17
    } | Select-Object -First 1
    if (-not $jdk) { throw 'Configura JAVA_HOME con un JDK 17 o 21.' }
    $env:JAVA_HOME = $jdk
    Write-Host "JDK: $jdk"
    & mvn.cmd spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Maven no pudo iniciar el backend.' }
} finally {
    $env:JAVA_HOME = $anterior
    Pop-Location
}
