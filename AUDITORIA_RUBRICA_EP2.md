# Etapa 11 — Auditoría técnica contra EP2 (DSY1105)

**Fuente:** `057 Control 2 Grupal Caso Semestral.pdf`, rúbrica, páginas 4–6. **Caso:** `058 SEC006D Pantallas Caso Aprendo IA Jugando en Santiago.pdf`, páginas 1–6.

La ponderación corresponde a los indicadores publicados. La columna «Evidencia» identifica **implementación revisada en el código**, no una nota garantizada. En este entorno no hay Android SDK: falta confirmar la compilación y el comportamiento en hardware real. No se puede certificar 100% de la rúbrica sin esas verificaciones y sin el repositorio/Trello reales.

| Indicador oficial | Peso | Evidencia localizada en el proyecto | Evaluación de auditoría | Acción necesaria antes de entregar |
| --- | ---: | --- | --- | --- |
| IE 2.1.1 Interfaz coherente, jerarquía y navegación | 15% | `ui/navigation/AprendoIaNavigation.kt`, `ui/screen/`, `ui/components/PlayerBottomNavigation.kt` | Estructura presente; fluidez y responsive **no comprobados en Android** | Probar pantalla pequeña/grande, teclado, rotación si aplica, botones de retroceso y navegación por rol. Adjuntar capturas. |
| IE 2.1.2 Formularios completos con validaciones visuales e íconos | 15% | `RegisterScreen`, `ProfileScreen`, `ManagePlacesScreen`, `ManageCapsulesScreen`, `domain/PlayerValidator.kt`, `domain/CatalogRules.kt` | Formularios y validaciones presentes; validar cobertura visual campo a campo | Probar vacíos, rangos, URL inválidas, alias repetido, contraseñas y coordenadas. Capturar cada error. |
| IE 2.2.1 Validaciones centralizadas y estado desacoplado | 10% | `domain/*Rules.kt`, `domain/*Validator.kt`, `ui/viewmodel/*ViewModel.kt` | Separación de responsabilidades en código; verificar actualizaciones reactivas | Ejecutar pruebas unitarias y cambiar perfiles con distintos estados. |
| IE 2.2.2 Animaciones útiles y retroalimentación | 10% | `WelcomeScreen`, `QrResultScreen`, `DashboardScreen`, `ProgressScreen`, `ProfileScreen` | Animaciones declaradas en código | Mostrar animación de bienvenida, éxito QR y barra de progreso en ejecución. |
| IE 2.3.1 Modularidad y persistencia local | 15% | Carpetas `data/local`, `data/repository`, `domain`, `ui/viewmodel`, `ui/screen`; Room v8 y migraciones 1→8 | Estructura y migraciones presentes; persistencia real por confirmar | Probar cierre/reinicio, cambiar de jugador, datos previos y actualización E10→E11 sin borrar SQLite. |
| IE 2.3.2 GitHub, Trello y colaboración activa | 20% | `README.md` y `PLAN_GITHUB_TRELLO.md` (preparación) | **Evidencia externa pendiente**: no se ha publicado nada ni verificado commits/Trello | Subir repositorio público, repartir tareas, realizar commits REALES por ambos integrantes, mostrar tarjetas y actividad. |
| IE 2.4.1 Acceso seguro a al menos 2 recursos nativos | 15% | `QrCameraPreview`, `SelfieTouristScreen`, `DeviceLocation`, `AndroidManifest.xml`; notificaciones locales | Cámara y ubicación implementadas; faltan pruebas de permisos/dispositivos | Demostrar QR, selfie con detección, GPS y gestión de permisos denegados. Preferir teléfono físico. |
| **Total** | **100%** | | | |

## Revisión del caso de 15 pantallas

| Nº del documento | Pantalla | Archivo/punto de entrada principal | Observación |
| ---: | --- | --- | --- |
| 1 | Bienvenida | `WelcomeScreen.kt` | Implementada en código. |
| 2 | Registro | `RegisterScreen.kt` | Datos en Room, múltiples jugadores. |
| 3 | Selección | `SelectionScreen.kt` | Admin/GenCont fijos y jugadores locales. |
| 4 | Dashboard | `DashboardScreen.kt` | Indicadores y menú. |
| 5 | Mapa Santiago | `SantiagoMapScreen.kt` | OSM + GPS; no requiere API remota por ausencia de backend. |
| 6 | Detalle del punto | `MapPointDetailScreen.kt` | Datos de lugar, QR y accesos. |
| 7 | Escáner QR | `QrScannerScreen.kt`, `QrCameraPreview.kt` | CameraX/ML Kit, código de prueba. |
| 8 | Resultado QR | `QrResultScreen.kt` | +10 una vez por jugador y punto. |
| 9 | Video | `VideoEducationalScreen.kt` | Video YouTube/MP4; demos externos, no necesariamente cápsulas académicas finales. |
| 10 | Selfie | `SelfieTouristScreen.kt` | Detección rostro+QR, galería, recompensa única +100. |
| 11 | Colección | `CollectionScreen.kt` | Filtros, videos, descubrimientos. |
| 12 | Puntaje y progreso | `ProgressScreen.kt` | Meta referencial 10.000; progreso de lugares según catálogo visible. |
| 13 | Historial | `HistoryScreen.kt` | Eventos persistentes por jugador. |
| 14 | Notificaciones | `NotificationsScreen.kt` | **Sólo locales**; **push remotas (FCM) pendientes**, requeridas por el caso general. |
| 15 | Perfil/configuración | `ProfileScreen.kt` | Edición, preferencias, permisos, logout. |

## Cambios técnicos de Etapa 11

1. **Catálogo visible por jugador:** el mapa y el cálculo del progreso dejan fuera los lugares cuyo QR todavía no se ha publicado. Los lugares **ya descubiertos** siguen visibles aunque el Admin retire el contenido, para conservar continuidad del historial.
2. **Acceso al detalle:** impide navegar a un borrador oculto mediante rutas residuales para un jugador, sin restringir el acceso del personal.
3. **Protección de los seis QR iniciales:** una cápsula demo ya no puede eliminarse para reaparecer automáticamente con el sembrado del siguiente inicio. Puede retirarse de publicación o editarse después de retirarla.
4. **Sin migración de base de datos adicional:** Room continúa en v8; se conserva el mismo `applicationId`, permitiendo instalar sobre Etapa 10.
5. **Pruebas agregadas:** `CatalogVisibilityTest.kt` y `COMPROBACION_ETAPA11.py`.

## Límites reales y pendientes

- No se ejecutó una compilación APK ni emulador Android en este entorno. **Resultado de QA local ≠ aplicación Android verificada.**
- No se añadieron Firebase Cloud Messaging ni un backend: sólo notificaciones **locales**. La EP2 evalúa principalmente componentes visuales, almacenamiento y 2 recursos nativos, pero el anexo del caso menciona notificaciones push.
- Videos de producción: la consigna del caso exige **dos cápsulas por estudiante**, logo Triskeledu, frase inicial y entrega en carpeta docente. Esto debe hacerse por los alumnos; la app tiene videos de ejemplo y metadatos, pero no certifica haber producido las cápsulas.
- GitHub/Trello, enlaces, participantes y commits distribuidos deben ser reales: no se pueden sustituir por un archivo local.
- Cuenta Admin/GenCont con clave `123`: se mantiene únicamente por exigencia de la consigna, **no apropiado para producción**.
- Los nuevos lugares y videos son locales en SQLite: sólo se sincronizarán entre dispositivos si se construye backend en una etapa posterior.
- La validación de rostro+QR es una comprobación académica; no certifica la identidad ni la presencia física en el monumento.
- **Entrega AVA:** entrega grupal de código fuente por un miembro; activación individual con nombre, equipo y aplicación. La rúbrica advierte expresamente que cambios tras la fecha de entrega y antes de defensa pueden implicar nota 1.0. Verificar fechas con docente.
