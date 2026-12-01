# Revisión de cierre 1.17 — comprobaciones y pendientes

Por solicitud del usuario, las pruebas de ejecución se realizarán después. Esta revisión añadió herramientas de preparación, una prueba de Eureka y documentación. No se ejecutaron los scripts PowerShell ni las suites de Maven/Gradle. Tampoco se arrancaron los servicios ni se creó un APK.

Comprobaciones realizadas: comparación de archivos con la versión 1.17 anterior; se preservaron los 274 archivos anteriores y no se modificó el código Android ni el código de negocio. Se analizaron sintácticamente los archivos Java del backend mediante JavacTask con gramática Java 17 sin errores y se analizaron los XML, incluyendo cinco POM. Se inspeccionó la consistencia de configuración de Eureka y URL Gateway y se comprobó la integridad CRC del ZIP. Estas verificaciones no son pruebas de ejecución ni garantizan compilación con dependencias. Los scripts PowerShell quedan pendientes de prueba en Windows.

Consultar EMPEZAR_AQUI.md y documentacion/07_CHECKLIST_ENTREGA.md para realizar la validación y registrar evidencias reales.

---

# Informe de verificación — versión 1.17 Eureka y Gateway

## Comprobaciones realizadas en esta actualización
- Se conservaron los 265 archivos de la entrega 1.16; 22 fueron modificados para la integración y documentación. Se añadieron 9 archivos de código/configuración/pruebas antes de generar el ZIP.
- Cinco POM Maven y todos los XML analizados correctamente.
- 33 archivos Java analizados por JavacTask, código de salida 0. Errores sintácticos: 0
- Se inspeccionaron las rutas explícitas `lb://` y sus nombres coincidentes con `spring.application.name`, la URL única Android, los cinco puertos y el arranque Eureka primero.
- Se preservó la migración Room 9→10 y el código de reglas de premios.
- Se comprobó la integridad CRC del ZIP al finalizar su creación.

## No ejecutado
No hay Maven, Gradle, SDK Android ni PowerShell en el entorno de generación. No se ha compilado ni ejecutado el Gateway, Eureka, las suites Maven/Gradle ni la prueba PowerShell, ni se ha generado APK. El análisis sintáctico Java no verifica tipos o dependencias. La configuración Kotlin se inspeccionó, no se compiló. Los informes anteriores no representan resultados de esta versión. Ejecutar `documentacion/03_PRUEBAS.md` antes de la defensa.

## Historial de la versión anterior (1.16; no son resultados de 1.17)
# Informe de verificación de esta entrega

## Comprobaciones realmente ejecutadas
- Se abrió el ZIP original y se extrajo una copia filtrando cachés y binarios; se conservaron los 133 archivos originales de `app/src` (16 de ellos fueron editados) y se añadieron nuevos archivos. Ninguno de los 133 desapareció.
- Los 14 archivos originales del servicio retos, excluyendo `target`, son idénticos byte a byte (incluye H2 original y pruebas).
- Se analizaron sintácticamente 28 archivos Java de los tres servicios mediante JavacTask con gramática Java 17: 0 errores de sintaxis. Esto NO equivale a compilación con dependencias.
- Se analizaron sintácticamente 128 archivos Kotlin/KTS mediante Kotlin PSI, normalizando CRLF/BOM para el análisis: 0 errores de sintaxis. Esto NO equivale a compilación Gradle, resolución de tipos ni validación de Compose/Room.
- Los 8 XML del proyecto se pudieron analizar correctamente; se verificó la existencia de los tres POM y del Gradle Wrapper.
- Se comprobó la estructura de carpetas, los puertos y el contrato de rutas del nuevo código por inspección.

## Intentos bloqueados
- `bash ./gradlew :app:compileDebugKotlin --offline`: el Wrapper intentó descargar Gradle 8.9; falló con `java.net.UnknownHostException: services.gradle.org`. No hay SDK Android instalado en este entorno.
- Maven no está instalado (`mvn` no está disponible en PATH) y la resolución DNS de Maven Central falló (`Could not resolve host: repo.maven.apache.org`). No se ejecutó `mvn test` ni `mvn package`.
- Por lo anterior no se ejecutaron las pruebas de Android (JVM/instrumentadas), MockMvc, integración real entre servicios, migración Room en dispositivo, CameraX, ni JaCoCo. Tampoco se generó un APK.

Los informes históricos del ZIP original mostraban 152 casos Android y 4 backend sin fallos; no son resultados de esta versión. La cobertura anterior tampoco puede atribuirse a este código.

## Pendientes de aceptación
Ejecutar todos los pasos de `documentacion/03_PRUEBAS.md` con JDK 17, Maven, SDK 35 y conexión para descargar dependencias. Primero backend, luego Android. La entrega es código fuente candidato a validación, no una versión certificada como lista para producción.


## Actualización de cobertura
Se comprobó la sintaxis de los archivos Java mediante JavacTask y se analizaron los XML. Se añadieron tareas y pruebas para el mínimo 80 %, manteniendo el alcance Android anterior. No se ejecutó Maven, Gradle, PowerShell ni pruebas instrumentadas; no hay cobertura real nueva. Ver documento 11.
