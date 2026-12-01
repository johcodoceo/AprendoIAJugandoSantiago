param([switch]$SoloCompilar, [switch]$Cobertura80)
$ErrorActionPreference = 'Stop'
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Instale Maven y configure PATH.' }
$services = @('eureka-server','retos-service','progreso-service','selfies-service','api-gateway')
$goal = @('clean','verify')
if ($SoloCompilar) { $goal = @('clean','package','-DskipTests') }
foreach ($service in $services) {
    Write-Host "=== $service ==="
    Push-Location (Join-Path $PSScriptRoot "backend\$service")
    try {
        if ($Cobertura80 -and -not $SoloCompilar -and $service -in @('retos-service','selfies-service','progreso-service')) {
            & mvn @goal -Pcobertura80
        } else { & mvn @goal }
        if ($LASTEXITCODE -ne 0) { throw "Fallo Maven en $service. No se continua con los otros servicios." }
    } finally { Pop-Location }
}
if ($SoloCompilar) { Write-Host 'Cinco paquetes generados; pruebas omitidas por solicitud.' }
else { Write-Host 'Maven verify termino en los cinco proyectos. Revise reportes Surefire y target/site/jacoco/index.html.' }
