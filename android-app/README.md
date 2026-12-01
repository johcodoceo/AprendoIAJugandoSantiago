# Nota de actualización 1.17
Las instrucciones vigentes de red y arranque están en `../README.md` y `../documentacion/02_ANDROID.md`. Android consume únicamente el Gateway en el puerto 8083. El texto restante corresponde al historial del proyecto anterior.

# Aprendo IA Jugando en Santiago

> **Ampliación Control 3 / Evaluación Parcial 4 (6%) – noviembre de 2026.**
> Se mantiene la app EP2 y se agrega **Retos en línea**: CRUD desde Compose,
> microservicio propio Spring Boot + persistencia H2 y API pública Open-Meteo
> mediante Retrofit. El proyecto incluye pruebas unitarias, instrumentadas y
> configuración de firma release **pendiente de compilar y validar en Android Studio**.
>
> **EMPEZAR AQUÍ:** [`docs/CONTROL_3_EP4_IMPLEMENTACION.md`](docs/CONTROL_3_EP4_IMPLEMENTACION.md)
> para el paso a paso de instalación, arranque y rúbrica.
> Para estudiar la defensa: [`docs/DEFENSA_EP5_PREPARACION.md`](docs/DEFENSA_EP5_PREPARACION.md).
> Microservicio: [`backend-retos/README.md`](backend-retos/README.md).


Aplicación móvil educativa del caso de **Triskeledu SpA**. Permite descubrir lugares de Santiago mediante QR, acceder a cápsulas de IA y obtener puntos por actividades turísticas. Proyecto académico de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles, Evaluación Parcial 2 (EP2)**.

## Integrantes y entrega

Asignatura: DSY1105 — Desarrollo de Aplicaciones Móviles (EP2).
Sección / equipo: 006D / Selección Chilena 2014.
Integrante 1: Johan Codoceo Carvajal Repositorio GitHub: https://github.com/johcodoceo/AprendoIAJugandoSantiago.git
Tablero Trello: https://trello.com/invite/b/6ad58e1411b90b4fb004417b/ATTI51d79994286a02c110f72b99cc46d1f2FCE131BB/aprendo-ia-jugando-en-santiago-ep2

> **Etapa 12**: preparación de entrega y colaboración. No se alteró la lógica de la aplicación probada con GPS y selfie CameraX en teléfonos Samsung. `applicationId`, `versionCode` y **Room v8** se mantienen.

## Tecnologías

Kotlin, Jetpack Compose, MVVM, Room sobre SQLite, StateFlow, Navigation Compose, CameraX, ML Kit (QR y rostro), OpenStreetMap/osmdroid, Fused Location Provider y notificaciones locales de Android.

## Funcionalidades principales

1. Bienvenida, registro, selección e ingreso de varios jugadores con datos separados.
2. Roles de demostración: **Admin / 123**, **GenCont / 123** y Clientes registrados.
3. Dashboard, mapa de Santiago, ubicación GPS y detalle de puntos.
4. Cámara integrada para QR: **+10 puntos una sola vez por QR/jugador**.
5. Reproducción de videos YouTube/MP4 y registro de visualizaciones.
6. Selfie turística con CameraX integrada: requiere **rostro y QR correcto en la misma foto**, guarda foto válida y otorga **+100 puntos una vez por lugar/jugador**.
7. Colección, historial, progreso de lugares y meta visual de 10.000 puntos.
8. Perfil, preferencias y centro de notificaciones **locales**.
9. Administración de lugares y publicación de cápsulas; GenCont edita borradores, Admin publica y genera QR.

## Abrir en Android Studio

1. Clonar el repositorio (o descomprimir el ZIP) y abrir la carpeta raíz del proyecto que contiene `settings.gradle.kts`.
2. **Verificar la presencia de** `gradle/wrapper/gradle-wrapper.jar`. No venía en el ZIP original de las etapas; se debe copiar desde el **proyecto Android Studio ya funcional**, conservando su `gradle-wrapper.properties` y **subiendo el JAR oficial al repositorio**.
3. Usar Android Studio con **JDK 17**, **SDK 35**; sincronizar Gradle con conexión a Internet.
4. Ejecutar `app` en un dispositivo Android 8.0+ (`minSdk 26`). En Windows se puede usar `gradlew.bat`; en macOS/Linux, `./gradlew`.
5. Si actualizas la aplicación existente, usar el mismo teléfono y la misma firma de depuración. **No desinstalar ni borrar datos** si se quiere conservar la BD local de etapas anteriores.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Si el proyecto no sincroniza, verificar primero JDK, SDK y `gradle-wrapper.jar`. Un compilado correcto en el equipo debe verificarse; este ZIP no contiene un APK validado aquí.

## Demostración para la EP2

- Registrar dos jugadores y comprobar validaciones.
- Entrar como Admin, GenCont y Cliente y verificar permisos por rol.
- Abrir mapa y usar **Mi ubicación** en un Samsung físico con permiso preciso.
- Escanear QR: primer escaneo **+10**, repetido **+0**; cambiar de jugador.
- Reproducir una cápsula, revisar colección e historial.
- Tomar selfie con rostro + QR: primera válida **+100**, repetida **+0**.
- Cambiar perfil, revisar persistencia y notificación local.

Los códigos académicos están en [`QR_PRUEBA/`](QR_PRUEBA/). La evidencia de estas pruebas, con fecha/dispositivo, debe adjuntarse **solo después de ejecutarlas**.

## Arquitectura

```text
app/src/main/java/cl/triskeledu/aprendoia/
  data/local/        # Room: entidades, DAOs y migraciones hasta v8
  data/repository/   # Acceso a datos y reglas de persistencia
  domain/            # Validaciones y reglas de negocio
  platform/          # CameraX, GPS, notificaciones, fotos, QR
  ui/screen/         # Pantallas Compose
  ui/viewmodel/      # MVVM, estado y lógica visual
  ui/navigation/     # Rutas y navegación por roles
```

## Colaboración y entrega

Consulta [`docs/GUIA_GITHUB_PASO_A_PASO.md`](docs/GUIA_GITHUB_PASO_A_PASO.md), [`docs/TABLERO_TRELLO.md`](docs/TABLERO_TRELLO.md), [`docs/CONTROL_EP2.md`](docs/CONTROL_EP2.md) y [`docs/REGISTRO_PRUEBAS.md`](docs/REGISTRO_PRUEBAS.md).

Los commits, revisiones y estados del tablero tienen que reflejar **trabajo real** de cada integrante. La rúbrica asigna **20%** a colaboración GitHub + Trello. El equipo debe verificar la fecha del docente, entregar código fuente en AVA grupal y **activar AVA individual por persona**. Evitar cualquier cambio de repositorio después del cierre y antes de la defensa, según la pauta.

## Limitaciones y requisitos futuros

- El contenido creado se guarda en SQLite local; no se sincroniza entre teléfonos.
- Las notificaciones son **locales**, no push remotas de Firebase (requisito del caso ampliado pendiente).
- Los videos de ejemplo no sustituyen las **dos cápsulas asignadas por estudiante**, que requieren logo Triskeledu e introducción estipulada en el caso.
- Las credenciales `123` existen **sólo por exigencia del caso académico**; no deben reutilizarse en producción.
- La selfie comprueba rostro + QR, pero no identidad ni ubicación física.
- Nunca subir a GitHub `local.properties`, llaves de firma ni secretos.

---

## Actualización visual solicitada por el docente (octubre 2026)

- Registro de jugador con **correo**, **teléfono** y **dirección opcional**; guardado local mediante Room v9 con migración para usuarios existentes.
- Diseño actualizado, botones principales degradados, celebración animada de recompensa QR y mapa limitado al área de Santiago.
- **Fotografías locales** de seis lugares, incluidas en la app y disponibles sin internet. Portada del usuario en Bienvenida y Dashboard. Ver [`CREDITOS_FOTOGRAFIAS.md`](CREDITOS_FOTOGRAFIAS.md).
- Guía de cambios y pruebas: [`MEJORAS_DOCENTE_OCTUBRE_2026.md`](MEJORAS_DOCENTE_OCTUBRE_2026.md).

> Este proyecto aún requiere sincronización Gradle, compilación y pruebas de integración en Android Studio. No desinstalar la versión anterior antes de comprobar la migración de Room 8 a 9.


## Diseño y recursos visuales offline (versión 1.13)

Incluye seis fotografías locales de monumentos de Santiago (no fotografías documentales), accesos con botones unificados y Dashboard renovado. No necesitan internet para mostrarse. Ver `MEJORAS_VISUALES_FINAL.md` y `CREDITOS_FOTOGRAFIAS.md`.
