# Etapa 4 — Pantalla 9: Video Educativo

**Proyecto:** Aprendo IA Jugando en Santiago  
**Tecnologías:** Kotlin, Jetpack Compose, MVVM, Room (SQLite) y YouTube IFrame Player (reproductor embebido).  
**Continuación de:** Etapa 3 (Escáner QR). Esta entrega incluye el **proyecto completo**, no solo archivos de cambio.

## 1. Qué cambia y qué se conserva

No se reemplaza la navegación, mapa, escáner QR, cuentas predefinidas, jugadores ni puntajes anteriores.

Novedades:

- Pantalla **Video Educativo (9)** con título, tema y autor/fuente.
- Reproductor YouTube integrado en la aplicación con los controles del proveedor (reproducir, pausar y desplazarse por el video). No intenta descargar la transmisión de YouTube.
- Reproductor Android `VideoView` para **archivos MP4 directos por HTTPS**, para facilitar la incorporación posterior de cápsulas de los alumnos.
- Apertura **Resultado QR → Video Educativo**.
- Apertura **Mapa → Detalle del lugar → Ver cápsula**, disponible para el jugador cuando ya descubrió ese QR.
- Administrador y Creador de Contenido pueden abrir las cápsulas desde el detalle del mapa como vista previa. No ganan puntos ni registran videos de jugadores.
- Tabla nueva `video_watches` con clave compuesta `playerId + pointId` y fecha `watchedAtMillis`.
- Al **terminar el video**, se intenta registrar como visto automáticamente. Alternativamente, después de iniciarlo, el jugador puede usar **Confirmar que vi el video**.
- `players.videosSeen` incrementa **solo la primera vez** que ese jugador registra la cápsula de ese lugar. Nunca suma puntos adicionales por ver o repetir el video.
- Metadatos `topic` y `author` en la tabla `qr_contents`.

Nota: para los seis puntos iniciales, se reutilizan dos videos públicos de **demostración**. No son necesariamente las cápsulas finales de Triskeledu ni incluyen la introducción/logo académico exigido para la entrega de videos. Reemplaza esos recursos cuando se asignen los temas por el docente.

## 2. Cómo abrir la etapa nueva

1. Cierra el proyecto anterior en Android Studio (no borres la app del teléfono ni del emulador).
2. Descomprime `AprendoIA_Jugando_Santiago_Etapa4_Video_Compose.zip`.
3. Copia `gradle/wrapper/gradle-wrapper.jar` desde tu Etapa 3, ya funcional, hasta la carpeta con la misma ruta dentro de `AprendoIA_Etapa4`. **Este archivo binario no se incluye en el ZIP**, igual que en las etapas anteriores.
4. Android Studio → **File → Open** → selecciona `AprendoIA_Etapa4`.
5. Espera la sincronización de Gradle. Se agregará la dependencia del reproductor de YouTube `com.pierfrancescosoffritti.androidyoutubeplayer:core:12.1.2`.
6. Conecta el mismo dispositivo o emulador y pulsa **Run ▶**. Debes mantener `applicationId=cl.triskeledu.aprendoia` y la misma firma de depuración para actualizar los datos en el dispositivo existente.

**No uses Clear storage ni desinstales la aplicación anterior** si deseas conservar las cuentas, los QR encontrados y los puntos.

## 3. Prueba principal: QR → Video

1. Inicia sesión como un jugador registrado.
2. Abre **Escáner QR** y escanea `QR_PRUEBA/QR_01_Plaza_de_Armas.png` desde otra pantalla/impresión.
3. La pantalla de resultado muestra +10 puntos **si es el primer escaneo** o +0 **si ya lo habías descubierto**.
4. Pulsa **Ver video en la aplicación**.
5. Aparecerá **Video Educativo** con el título «¿Qué es una red neuronal? (video de ejemplo)», tema «Redes neuronales», fuente «Recurso educativo externo» y el reproductor YouTube embebido.
6. Presiona Play. Al concluir, el registro se hará automáticamente; puedes pulsar **Confirmar que vi el video** después de iniciarlo.
7. Regresa al Dashboard: `Videos` debe incrementarse de 0 a 1 para ese jugador al guardar la primera visualización.
8. Repite el video: el contador **no** debe aumentar otra vez.
9. Entra a **Mapa → Plaza de Armas → Ver cápsula educativa** para volver a verlo sin volver a escanear el QR.

**Importante:** YouTube requiere internet y puede bloquear la reproducción embebida por configuración del propio video, de la red o del servicio. En ese caso pulsa **Abrir original (opcional)**, reproduce el material allí, regresa a la app y confirma su visualización. La app no puede detectar que un video abierto fuera de ella ha terminado; por eso la confirmación es manual.

## 4. Pruebas de roles y persistencia

- **Jugador A:** descubre el QR 01; revisa el video; `videosSeen` pasa a 1.
- **Jugador A:** repite el mismo video; `videosSeen` permanece en 1 y los puntos no cambian.
- **Jugador B:** debe escanear el QR con su propio perfil para habilitar ese video; una vez visto, su contador aumenta de manera independiente.
- **Admin / 123:** Mapa → un punto → Ver cápsula educativa. Puede previsualizar; no modifica las estadísticas de jugadores.
- **GenCont / 123:** mismo comportamiento de previsualización que Administrador.
- **Cierra y abre la aplicación:** las visualizaciones y los puntos deben persistir.
- **Elimina un jugador desde Administrador:** las visualizaciones de ese perfil se eliminan mediante `ON DELETE CASCADE`.

## 5. Migración SQLite

`AppDatabase`: versión **3 → 4**. Se conserva la cadena de migración `1→2`, `2→3` y se añade `3→4`.

- `qr_contents`: agrega `topic` y `author` sin cambiar los QR de prueba.
- `video_watches`: agrega `playerId`, `pointId`, `watchedAtMillis`; PK (`playerId`, `pointId`) y claves foráneas.
- Contador `players.videosSeen`: ya existía en Etapa 1; ahora se actualiza en una transacción, **solo al insertar una visualización nueva**.

NUNCA uses `fallbackToDestructiveMigration()` para esta evaluación: eliminaría datos del jugador si falla una migración.

## 6. Archivos relevantes

| Archivo | Función |
|---|---|
| `domain/VideoSource.kt` | Validación de direcciones HTTPS de YouTube y MP4 |
| `ui/screen/VideoEducationalScreen.kt` | Pantalla Compose y reproductores embebidos |
| `ui/viewmodel/VideoViewModel.kt` | Estado reactivo y guardado de visualizaciones |
| `data/repository/VideoRepository.kt` | Regla de negocio y transacción para marcar un video visto |
| `data/local/VideoWatchEntity.kt` | Tabla de reproducciones completadas/confirmadas |
| `data/local/VideoWatchDao.kt` | Consultas de visualizaciones y contador |
| `data/local/Migrations.kt` | Migración 3 a 4 |
| `ui/navigation/AprendoIaNavigation.kt` | Ruta `video/{pointId}` y control de acceso |
| `ui/screen/QrResultScreen.kt` | Botón que abre el reproductor embebido |
| `ui/screen/MapPointDetailScreen.kt` | Acceso a cápsulas ya descubiertas |

## 7. Indicadores de rúbrica que aporta esta etapa

- **IE 2.1.1 (15 %):** navegación coherente y pantalla de video funcional.
- **IE 2.2.1 (10 %):** regla para marcar visto en repositorio; UI separada de lógica.
- **IE 2.2.2 (10 %):** se mantienen animaciones implementadas en las etapas previas.
- **IE 2.3.1 (15 %):** persistencia real de progreso en Room, arquitectura MVVM y migración no destructiva.
- **IE 2.4.1 (15 %):** se conservan cámara y ubicación GPS de las etapas previas.
- **IE 2.3.2 (20 %):** debes seguir subiendo commits de **ambos integrantes** y documentar tareas en Trello.

### Commits recomendados para registrar trabajo real

Solo después de integrar y probar el código en el repositorio, crear commits como:

- `feat(video): integrar reproductor YouTube y MP4 en Compose`
- `feat(room): persistir videos vistos por jugador con migracion 3 a 4`
- `feat(navigation): conectar resultado QR y detalle al video educativo`
- `test(video): agregar pruebas del analizador de URLs y persistencia`

**No crees commits ficticios** ni alteres el repositorio después de la fecha límite indicada por el docente.

## 8. Validaciones realizadas y pendientes

Realizadas en este entorno:
- Compilación del parser Kotlin `VideoSource.kt` con `kotlinc` y ejecución de sus casos de uso.
- Emulación SQLite de los comandos de la migración 3→4, unicidad de visualizaciones, separación de jugadores, contador y cascada.
- Comprobación de archivos/rutas principales del proyecto.

Pendientes (requieren tu Android Studio y dispositivo):
- **Gradle Sync** y compilación Android completa.
- Reproducción real de YouTube en WebView y de MP4 nativo.
- Migración real Room sobre tu base existente y comprobación con Database Inspector.
- Flujos completos con cámara QR, navegación y cambios de jugador.

Cuando confirmes que esta etapa funciona, el siguiente bloque será **Colección de Descubrimientos (pantalla 11) + Historial de Actividades (pantalla 13)**, que usarán los registros persistidos de QR y videos.
