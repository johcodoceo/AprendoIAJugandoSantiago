# Etapa 7 — Pantalla 12: Puntaje y Progreso

**Proyecto:** Aprendo IA Jugando en Santiago  
**Tecnologías:** Kotlin + Jetpack Compose + MVVM + Room/SQLite  
**Punto de partida:** ZIP Etapa 6 (Selfie Turística). El nuevo ZIP contiene **todo el proyecto acumulado**, no solo archivos aislados.

## 1. ¿Qué se implementó?

La pantalla **Mi puntaje y progreso** muestra los puntos del jugador activo; anillo animado respecto de la **meta académica de 10.000 puntos**; cuatro métricas: QR descubiertos, videos vistos, lugares del catálogo descubiertos y selfies turísticas premiadas; barra de lugares (número descubierto / número disponible); barra de videos vistos (vistos / videos desbloqueados); y desglose de recompensas QR (10) y selfie turística (100). Además, incorpora accesos a Mapa, Colección e Historial.

El Dashboard y la Colección tienen ahora **Ver puntaje y progreso**. No hay cambios en la pantalla de personal ni en las tablas de Room.

Los datos reales provienen de:
- `players.score`: puntaje consolidado del usuario activo.
- `qr_discoveries`: descubrimientos registrados por usuario (vía LearningRepository / LearningJourney).
- `video_watches`: cápsulas vistas una vez por usuario y lugar (vía LearningRepository / LearningJourney).
- `selfie_rewards`: bonificaciones por jugador/lugar, solo las turísticas válidas (vía LearningRepository / LearningJourney).
- `map_points`: catálogo local de ubicaciones. No se supone que los QR estén físicamente instalados en Santiago.

La lógica matemática está aislada de Compose en `domain/ProgressSummary.kt`, con pruebas unitarias en `ProgressCalculatorTest.kt`. La UI no almacena estadísticas duplicadas: **consulta lo que ya existe y se actualiza cuando los Flow de Room emiten cambios**.

## 2. Abrir e instalar en Android Studio

1. Descarga el ZIP de la Etapa 7 y descomprímelo.
2. Si falta `gradle/wrapper/gradle-wrapper.jar`, cópialo desde tu **Etapa 6** ya funcional a la misma ubicación en `AprendoIA_Etapa7`.
3. En Android Studio usa **File → Open** y selecciona la carpeta raíz `AprendoIA_Etapa7` (la que contiene `settings.gradle.kts`).
4. Abre con JDK 17 y SDK Android 35, sincroniza Gradle y ejecuta con Run.
5. En la pestaña **Terminal** de Android Studio, ejecuta `./gradlew testDebugUnitTest` (en Windows: `.\gradlew.bat testDebugUnitTest`) para correr las pruebas de unidad.
6. Para conservar tus cuentas y recompensas, **no desinstales la aplicación** ni borres sus datos, y usa el mismo `applicationId` y firma de depuración de siempre.

**No se necesita migración SQLite:** el esquema Room permanece en **versión 5**. El `versionCode` subió de 6 a **7**, para identificar correctamente esta entrega.

> Si Android Studio no instala sobre tu versión previa debido a firmas distintas, compárteme el error antes de desinstalar: reinstalar desde cero borraría los datos locales de esa instalación.

## 3. Comprobaciones en el dispositivo

| Prueba | Procedimiento | Resultado esperado |
|---|---|---|
| Jugador nuevo | Registrar e ingresar | 0 puntos, 0 QR, 0 videos, 0 selfies; progreso 0% |
| Un QR conocido | Escanear QR 01 de Plaza de Armas | 10 puntos; 1 QR; con seis lugares almacenados, 1/6 = 16,7% de lugares; 0,1% de la meta de puntaje |
| QR duplicado | Escanear nuevamente QR 01 | Sin aumento del puntaje ni del número de QR |
| Ver cápsula | Abrir video y registrarlo como visto | Videos vistos pasa de 0 a 1; puntos sin cambio |
| Selfie turística | Capturar y aprobar rostro + QR del lugar turístico | +100 puntos; contadores y desglose se actualizan |
| Selfie duplicada | Intentar bonificación del mismo jugador/lugar | No recibe otros 100 puntos |
| Perfil independiente | Ingresar con otro jugador | Se muestran **solo sus registros**, sin datos del perfil anterior |
| Reinicio | Cerrar y abrir la app | Room conserva los datos y las cifras reaparecen |
| Faltan datos | Entrar antes de que Room haya cargado | Indicador de carga: nunca se muestran los registros del jugador anterior |
| Meta de referencia | Superar 10.000 puntos en una prueba controlada | La cantidad real puede superar 10.000; el anillo se limita visualmente a 100% |

**Nota sobre el porcentaje de videos:** el denominador son los videos desbloqueados por el jugador (QR que ha descubierto), no el total de videos en internet.

## 4. Organización de los archivos nuevos / editados

```text
AprendoIA_Etapa7/
├── app/build.gradle.kts                  # versionCode 7; versión Room sigue en 5
└── app/src/
    ├── main/java/cl/triskeledu/aprendoia/
    │   ├── domain/ProgressSummary.kt      # métricas, porcentajes, reglas 10/100/10000
    │   └── ui/
    │       ├── screen/ProgressScreen.kt   # pantalla 12 y animaciones Compose
    │       ├── screen/DashboardScreen.kt  # acceso a Progreso
    │       ├── screen/CollectionScreen.kt # acceso a Progreso
    │       └── navigation/AprendoIaNavigation.kt # nueva ruta protegida por jugador
    └── test/java/cl/triskeledu/aprendoia/domain/
        └── ProgressCalculatorTest.kt
```

## 5. Relación con la rúbrica

- **IL 2.1 / IE 2.1.1:** pantalla jerárquica, tarjetas y navegación funcional.
- **IL 2.2 / IE 2.2.1:** cálculos en `ProgressCalculator` desacoplados de la UI.
- **IE 2.2.2:** anillo y barras animados que reaccionan a cambios de datos.
- **IL 2.3 / IE 2.3.1:** reuso de Room, StateFlow, Repository y ViewModel, sin una migración innecesaria.
- **IL 2.4 / IE 2.4.1:** los recursos nativos (cámara / GPS) siguen incorporados desde etapas anteriores; esta etapa no introduce otros nuevos.
- **IE 2.3.2:** registra commits en GitHub con la distribución real del equipo y mueve las tareas del tablero Trello.

**Sugerencias de commits** (cada uno tras verificar el cambio):
- `feat(progress): calcular métricas por jugador desde los descubrimientos Room`
- `feat(ui): incorporar pantalla de puntaje con anillo y barras animadas`
- `feat(navigation): acceder a progreso desde inicio y colección`
- `test(progress): validar metas, puntos y separación de jugadores`
- `docs(etapa7): agregar guía y pruebas de aceptación`

## 6. Advertencias reales de la entrega

Se ejecutaron comprobaciones **locales de lógica Kotlin** y controles de estructura de archivos. No se pudo compilar el APK ni abrir un emulador Android en este entorno (falta SDK y wrapper JAR); por ello, los enlaces, el estado UI y las animaciones requieren verificación en tu Android Studio. Tampoco se publicaron commits GitHub ni tareas de Trello automáticamente. 
