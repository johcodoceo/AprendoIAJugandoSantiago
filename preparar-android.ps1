param([switch]$SoloCompilar, [switch]$Instrumentadas)
$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot 'android-app')
try {
    if ($Instrumentadas -and -not $SoloCompilar) {
        & .\gradlew.bat clean
        if ($LASTEXITCODE -ne 0) { throw 'Fallo limpieza de informes anteriores.' }
    }
    if (-not $SoloCompilar) {
        & .\gradlew.bat testDebugUnitTest
        if ($LASTEXITCODE -ne 0) { throw 'Fallaron pruebas JVM Android.' }
    }
    & .\gradlew.bat assembleDebug
    if ($LASTEXITCODE -ne 0) { throw 'Fallo compilacion debug.' }
    if ($Instrumentadas -and -not $SoloCompilar) {
        & .\gradlew.bat connectedDebugAndroidTest
        if ($LASTEXITCODE -ne 0) { throw 'Fallaron pruebas instrumentadas.' }
        if (-not $SoloCompilar) {
            & .\gradlew.bat verificarCobertura80
            if ($LASTEXITCODE -ne 0) { throw 'No se genero el informe o no se alcanzo el 80% de JaCoCo.' }
        }
    }
    Write-Host 'APK debug: android-app/app/build/outputs/apk/debug/app-debug.apk'
    Write-Host 'Para APK release firmado use Android Studio y la clave original privada.'
} finally { Pop-Location }
