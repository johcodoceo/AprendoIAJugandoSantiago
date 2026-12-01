param([switch]$SinAndroid)
$ErrorActionPreference = 'Stop'
$problems = @()
function Check-Command([string]$name) {
    if (Get-Command $name -ErrorAction SilentlyContinue) { Write-Host "OK: $name"; return $true }
    Write-Host "FALTA: $name"; return $false
}
if (Check-Command java) {
    $javaVersion = & cmd.exe /d /c 'java -version 2>&1'
    $javaVersion | ForEach-Object { Write-Host $_ }
    if (($javaVersion -join ' ') -notmatch 'version "17(?:[.\"])') { $problems += 'Configure JDK 17 en PATH y JAVA_HOME.' }
} else { $problems += 'Java no encontrado.' }
if (Check-Command mvn) {
    & mvn -v
    if ($LASTEXITCODE -ne 0) { $problems += 'Maven no pudo iniciar.' }
} else { $problems += 'Maven no encontrado.' }
if (-not (Check-Command curl.exe)) { $problems += 'curl.exe necesario para pruebas de integracion.' }
if (-not $SinAndroid) {
    $sdk = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, (Join-Path $env:LOCALAPPDATA 'Android\Sdk')) | Where-Object { $_ -and (Test-Path (Join-Path $_ 'platforms\android-35\android.jar')) } | Select-Object -First 1
    if ($sdk) { Write-Host 'OK: Android SDK 35 detectado.' }
    else { Write-Warning 'SDK 35 no detectado en rutas habituales. Si usa otra ruta, configure Android Studio y local.properties.' }
    if (-not (Test-Path (Join-Path $PSScriptRoot 'android-app\gradle\wrapper\gradle-wrapper.jar'))) { $problems += 'Falta Gradle Wrapper.' }
}
$ports = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in @(8761,8080,8081,8082,8083) })
if ($ports.Count -gt 0) {
    Write-Warning 'Hay puertos del proyecto ocupados. No se cerrara ningun proceso.'
    $ports | Select-Object LocalAddress,LocalPort,OwningProcess | Format-Table -AutoSize
}
if ($problems.Count) { throw ($problems -join "`n") }
Write-Host 'Revision de herramientas terminada. No equivale a compilacion ni prueba funcional.'
