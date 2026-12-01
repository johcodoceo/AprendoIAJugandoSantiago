param([ValidateRange(1,1800)][int]$EsperaSegundos = 600, [switch]$SinComprobar)
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Instale Maven y configure PATH.' }
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Instale JDK 17 y configure JAVA_HOME.' }
$occupied = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in @(8761,8080,8081,8082,8083) })
if ($occupied.Count -gt 0) {
    $occupied | Select-Object LocalAddress,LocalPort,OwningProcess | Format-Table -AutoSize
    throw 'Puertos ocupados. Detenga solo las instancias anteriores del proyecto antes de iniciar.'
}
if (-not $env:APP_INTERNAL_SECRET -or $env:APP_INTERNAL_SECRET.Length -lt 32) {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    $env:APP_INTERNAL_SECRET = -join ($bytes | ForEach-Object { $_.ToString('x2') })
}

function Start-ServiceConsole($service) {
    $dir = Join-Path $root "backend\$service"
    Start-Process powershell.exe -WorkingDirectory $dir -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
}
Start-ServiceConsole 'eureka-server'
Write-Host 'Esperando Eureka en 8761 (primera descarga Maven puede tardar)...'
$ready = $false
$deadline = (Get-Date).AddSeconds($EsperaSegundos)
while ((Get-Date) -lt $deadline) {
    try {
        $null = Invoke-WebRequest 'http://127.0.0.1:8761/' -UseBasicParsing -TimeoutSec 3
        $ready = $true; break
    } catch { Start-Sleep -Seconds 2 }
}
if (-not $ready) { throw 'Eureka no respondio. Revise la consola y vuelva a iniciar los servicios manualmente.' }
foreach ($service in @('progreso-service','selfies-service','retos-service','api-gateway')) {
    Start-ServiceConsole $service
}
Write-Host 'Cinco aplicaciones iniciando. Eureka: 8761; Gateway: 8083; servicios: 8080,8081,8082.'
Write-Host 'Espere registro en Eureka y compruebe /api/salud/retos, /api/salud/selfies y /api/salud/progreso en 8083.'
Write-Host 'Reinicie selfies/progreso en sus mismas consolas para conservar la clave de sesion.'

if (-not $SinComprobar) {
    & (Join-Path $root 'comprobar-backend.ps1') -EsperaSegundos $EsperaSegundos
}
