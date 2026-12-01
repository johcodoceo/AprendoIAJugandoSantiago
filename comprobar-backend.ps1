param([ValidateRange(1,1800)][int]$EsperaSegundos = 180)
$ErrorActionPreference = 'Stop'
$gateway = 'http://127.0.0.1:8083'
$expected = @('APRENDO-IA-RETOS','APRENDO-IA-SELFIES','APRENDO-IA-PROGRESO','APRENDO-IA-GATEWAY')
$deadline = (Get-Date).AddSeconds($EsperaSegundos)
$lastError = ''
do {
    try {
        $registry = Invoke-RestMethod 'http://127.0.0.1:8761/eureka/apps' -Headers @{Accept='application/json'} -TimeoutSec 5
        $apps = @($registry.applications.application)
        foreach ($name in $expected) {
            $app = $apps | Where-Object { $_.name -eq $name }
            if (-not ($app.instance | Where-Object { $_.status -eq 'UP' })) { throw "Sin instancia UP: $name" }
        }
        foreach ($path in @('/api/salud','/api/salud/retos','/api/salud/selfies','/api/salud/progreso')) {
            $response = Invoke-RestMethod ($gateway + $path) -TimeoutSec 8
            if ($response.estado -ne 'ok') { throw "Respuesta no valida: $path" }
        }
        Write-Host 'OK: cuatro clientes UP en Eureka y cuatro rutas de salud disponibles.'
        Write-Host 'Panel: http://localhost:8761/ | Gateway: http://localhost:8083/api/salud'
        return
    } catch { $lastError = $_.Exception.Message; Start-Sleep -Seconds 3 }
} while ((Get-Date) -lt $deadline)
throw "Backend aun no disponible: $lastError. Revise las cinco consolas y ejecute este script otra vez."
