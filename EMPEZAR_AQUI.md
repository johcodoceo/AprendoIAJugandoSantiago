# Inicio rápido — entrega candidata 1.17

Esta es la copia de trabajo con tres microservicios de negocio, Eureka y Gateway. Los pasos de ejecución y pruebas se dejan preparados para realizarlos en tu PC. No se ha generado un APK de esta versión ni se ha validado una ejecución completa.

## 1. Preparar el computador
Descomprime el ZIP en una carpeta nueva. Instala JDK 17, Maven 3.9+, Android Studio y SDK 35. Usa PowerShell de Windows en la carpeta que contiene este documento. No ejecutes los comandos en el ZIP comprimido.

```powershell
powershell -ExecutionPolicy Bypass -File .\comprobar-entorno.ps1
```

## 2. Validar y compilar backend (cuando decidas hacer las pruebas)
Con las instancias anteriores detenidas:
```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1
```
Ejecuta `mvn clean verify` por separado en las cinco aplicaciones. Para compilar sin ejecutar pruebas, añade `-SoloCompilar`. No reemplaza la validación posterior.

## 3. Encender las cinco aplicaciones
```powershell
powershell -ExecutionPolicy Bypass -File .\iniciar-backend.ps1
```
Mantén las consolas abiertas. El script comprueba puertos, inicia Eureka primero, genera una clave interna de sesión y espera que las rutas estén disponibles. Si la primera descarga Maven demora más del límite, revisa las consolas, no abras instancias duplicadas y ejecuta el comprobador cuando terminen.

```powershell
powershell -ExecutionPolicy Bypass -File .\comprobar-backend.ps1
```

Abre http://localhost:8761/ y comprueba cuatro registros UP (RETOS, SELFIES, PROGRESO y GATEWAY). Comprueba http://localhost:8083/api/salud y http://localhost:8083/api/retos.

## 4. Android
Abre `android-app` en Android Studio (no la raíz del ZIP). Sincroniza Gradle y selecciona emulador. La URL por defecto es `http://10.0.2.2:8083/`. Para un teléfono físico en la misma red, cambia `aprendoApiHost` en `android-app/gradle.properties` a la IPv4 del PC. Permite únicamente TCP 8083 en el firewall para la red privada. Vuelve a sincronizar y ejecutar.

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-android.ps1
```
Puedes añadir `-Instrumentadas` con el emulador o teléfono conectado para ejecutar instrumentadas y cobertura, o `-SoloCompilar` para compilar debug sin pruebas JVM.

## 5. Integración y aceptación
```powershell
powershell -ExecutionPolicy Bypass -File .\pruebas\prueba-integracion.ps1
```
La prueba usa datos sintéticos y modifica temporalmente las bases locales (conserva un histórico de progreso de prueba). Ejecutarla en una instalación de laboratorio sin datos personales. Después prueba cámara/ML Kit, QR, sincronización, recuperación y eliminación de fotos desde Android.

Usa `documentacion/07_CHECKLIST_ENTREGA.md` para registrar tus resultados reales. Para problemas consulta `documentacion/08_SOLUCION_ERRORES.md`. Para defensa consulta `documentacion/09_GUION_DEFENSA.md` y `04_DEFENSA.md`.

## 6. APK y entrega
Solo después de aprobar los casos críticos, genera un APK firmado desde Build > Generate Signed Bundle / APK. Conserva la firma original si actualizas una instalación anterior. No desinstales una app con datos importantes ni compartas la clave privada. Esta entrega no contiene una clave de firma ni un APK nuevo. No se han hecho cambios en GitHub.


## Requisito adicional: JaCoCo 80 %
Ver `documentacion/11_COBERTURA_JACOCO_80.md` desde la raíz del proyecto. En `android-app`, ejecutar `.\gradlew.bat clean` y `.\gradlew.bat :app:verificarCobertura80` con un dispositivo disponible. Se conserva el alcance de lógica de la EP4 y se exige un mínimo de instrucciones cubiertas del 80 %. Los cinco proyectos Maven generan informes separados; `preparar-backend.ps1 -Cobertura80` activa además el umbral en los tres servicios de negocio. La cobertura real de la versión nueva aún no se ha medido.
