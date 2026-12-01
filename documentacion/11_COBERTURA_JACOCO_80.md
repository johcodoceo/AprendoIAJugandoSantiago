# Cobertura JaCoCo — requisito mínimo 80 %

## Alcance y criterio
Se mantiene el criterio usado en la evaluación anterior: cobertura de instrucciones (INSTRUCTION) de los paquetes Android `domain`, `data/repository` y `ui/viewmodel`, combinando JVM e instrumentadas. No se quitaron clases ni se añadieron exclusiones para subir artificialmente el porcentaje. Si el profesor exige el 80 % del proyecto Android completo, cobertura de líneas/ramas u otro alcance, hay que medir ese alcance y adaptar el control; este documento no afirma que se haya alcanzado.

El porcentaje es instrucciones ejecutadas / instrucciones totales × 100. Aprobar todos los tests no equivale a cubrir el 80 % del código. La cobertura anterior (84 %) es histórica; se incorporó lógica nueva desde entonces.

## Android — medición y verificación
Iniciar un emulador o conectar un dispositivo autorizado, abrir PowerShell en la raíz y ejecutar:

```powershell
cd android-app
.\gradlew.bat clean
.\gradlew.bat :app:verificarCobertura80
```

El task depende de `informeLogicaCombinada`, que a su vez ejecuta los reportes JVM e instrumentados. Se requieren datos `.exec` y `.ec`. La comprobación lee exclusivamente el contador INSTRUCTION del nodo raíz del XML combinado, no suma porcentajes de reportes separados. Un resultado inferior al 80 % provoca fallo de Gradle, sin redondear el valor para aprobar. Si las pruebas fallan, hay que corregirlas primero.

Alternativa desde la raíz: `powershell -ExecutionPolicy Bypass -File .\preparar-android.ps1 -Instrumentadas`.

Informe HTML: `android-app/app/build/reports/jacoco/logicaCombinada/html/index.html`.
Informe XML: `android-app/app/build/reports/jacoco/logicaCombinada/report.xml`.

Para generar solamente el informe (sin exigir el umbral), ejecutar ` .\gradlew.bat :app:informeLogicaCombinada` en android-app. Abrir el HTML, ordenar por instrucciones no cubiertas y entrar en cada clase. Agregar casos que comprueben resultados y errores, no tests vacíos. Repetir la ejecución limpia y guardar una captura del porcentaje TOTAL, los paquetes incluidos y la salida de Gradle. El HTML permite consultar también LINE y BRANCH; no son el criterio automático aquí.

## Backend — informes por aplicación
Se configuró JaCoCo 0.8.12 en las cinco aplicaciones Maven. Desde la raíz:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1
```

Cada aplicación genera su propio `target/site/jacoco/index.html` y `jacoco.xml` al ejecutar `mvn clean verify`. Se instrumentan las clases propias sin exclusiones nuevas; no se mezclan los porcentajes de módulos ni se cuentan los frameworks como código propio. Los informes de Eureka y Gateway se mantienen separados.

Control adicional opcional de 80 % de instrucciones en **cada uno** de los tres microservicios de negocio:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1 -Cobertura80
```

Equivale a `mvn clean verify -Pcobertura80` dentro de cada servicio de negocio. Eureka y Gateway generan reporte sin umbral obligatorio. La opción no sustituye la verificación Android ni la prueba de integración real del sistema.

## Pruebas nuevas
- Android: 8 casos del repositorio remoto (sincronización, catálogo inválido, conflictos, red, descarga, tamaño y jugador ausente) y 3 casos del ViewModel (estado remoto, error, recuperación/eliminación fallidas).
- Backend: metadatos y autorización de selfies, validación de parámetros, requisitos del QR, comunicación HTTP interna y tratamiento de errores. Se conservan los tests anteriores.

## Estado real
Se incorporaron pruebas y controles, pero no se ejecutaron Maven/Gradle ni la suite instrumentada en el entorno de generación. No hay un porcentaje nuevo comprobado. La aceptación queda pendiente hasta obtener un informe real de al menos 80 % de instrucciones en el alcance Android acordado y comprobar que las pruebas pasan.
