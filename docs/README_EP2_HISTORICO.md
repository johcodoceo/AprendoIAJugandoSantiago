# Aprendo IA Jugando en Santiago

Aplicaci├│n m├│vil educativa del caso de **Triskeledu SpA**. Permite descubrir lugares de Santiago mediante QR, acceder a c├ípsulas de IA y obtener puntos por actividades tur├¡sticas. Proyecto acad├®mico de la asignatura **DSY1105 ÔÇô Desarrollo de Aplicaciones M├│viles, Evaluaci├│n Parcial 2 (EP2)**.

## Integrantes y entrega

Asignatura: DSY1105 ÔÇö Desarrollo de Aplicaciones M├│viles (EP2).
Secci├│n / equipo: 006D / Selecci├│n Chilena 2014.
Integrante 1: Johan Codoceo Carvajal Repositorio GitHub: https://github.com/johcodoceo/AprendoIAJugandoSantiago.git
Tablero Trello: https://trello.com/invite/b/6ad58e1411b90b4fb004417b/ATTI51d79994286a02c110f72b99cc46d1f2FCE131BB/aprendo-ia-jugando-en-santiago-ep2

> **Etapa 12**: preparaci├│n de entrega y colaboraci├│n. No se alter├│ la l├│gica de la aplicaci├│n probada con GPS y selfie CameraX en tel├®fonos Samsung. `applicationId`, `versionCode` y **Room v8** se mantienen.

## Tecnolog├¡as

Kotlin, Jetpack Compose, MVVM, Room sobre SQLite, StateFlow, Navigation Compose, CameraX, ML Kit (QR y rostro), OpenStreetMap/osmdroid, Fused Location Provider y notificaciones locales de Android.

## Funcionalidades principales

1. Bienvenida, registro, selecci├│n e ingreso de varios jugadores con datos separados.
2. Roles de demostraci├│n: **Admin / 123**, **GenCont / 123** y Clientes registrados.
3. Dashboard, mapa de Santiago, ubicaci├│n GPS y detalle de puntos.
4. C├ímara integrada para QR: **+10 puntos una sola vez por QR/jugador**.
5. Reproducci├│n de videos YouTube/MP4 y registro de visualizaciones.
6. Selfie tur├¡stica con CameraX integrada: requiere **rostro y QR correcto en la misma foto**, guarda foto v├ílida y otorga **+100 puntos una vez por lugar/jugador**.
7. Colecci├│n, historial, progreso de lugares y meta visual de 10.000 puntos.
8. Perfil, preferencias y centro de notificaciones **locales**.
9. Administraci├│n de lugares y publicaci├│n de c├ípsulas; GenCont edita borradores, Admin publica y genera QR.

## Abrir en Android Studio

1. Clonar el repositorio (o descomprimir el ZIP) y abrir la carpeta ra├¡z del proyecto que contiene `settings.gradle.kts`.
2. **Verificar la presencia de** `gradle/wrapper/gradle-wrapper.jar`. No ven├¡a en el ZIP original de las etapas; se debe copiar desde el **proyecto Android Studio ya funcional**, conservando su `gradle-wrapper.properties` y **subiendo el JAR oficial al repositorio**.
3. Usar Android Studio con **JDK 17**, **SDK 35**; sincronizar Gradle con conexi├│n a Internet.
4. Ejecutar `app` en un dispositivo Android 8.0+ (`minSdk 26`). En Windows se puede usar `gradlew.bat`; en macOS/Linux, `./gradlew`.
5. Si actualizas la aplicaci├│n existente, usar el mismo tel├®fono y la misma firma de depuraci├│n. **No desinstalar ni borrar datos** si se quiere conservar la BD local de etapas anteriores.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Si el proyecto no sincroniza, verificar primero JDK, SDK y `gradle-wrapper.jar`. Un compilado correcto en el equipo debe verificarse; este ZIP no contiene un APK validado aqu├¡.

## Demostraci├│n para la EP2

- Registrar dos jugadores y comprobar validaciones.
- Entrar como Admin, GenCont y Cliente y verificar permisos por rol.
- Abrir mapa y usar **Mi ubicaci├│n** en un Samsung f├¡sico con permiso preciso.
- Escanear QR: primer escaneo **+10**, repetido **+0**; cambiar de jugador.
- Reproducir una c├ípsula, revisar colecci├│n e historial.
- Tomar selfie con rostro + QR: primera v├ílida **+100**, repetida **+0**.
- Cambiar perfil, revisar persistencia y notificaci├│n local.

Los c├│digos acad├®micos est├ín en [`QR_PRUEBA/`](QR_PRUEBA/). La evidencia de estas pruebas, con fecha/dispositivo, debe adjuntarse **solo despu├®s de ejecutarlas**.

## Arquitectura

```text
app/src/main/java/cl/triskeledu/aprendoia/
  data/local/        # Room: entidades, DAOs y migraciones hasta v8
  data/repository/   # Acceso a datos y reglas de persistencia
  domain/            # Validaciones y reglas de negocio
  platform/          # CameraX, GPS, notificaciones, fotos, QR
  ui/screen/         # Pantallas Compose
  ui/viewmodel/      # MVVM, estado y l├│gica visual
  ui/navigation/     # Rutas y navegaci├│n por roles
```

## Colaboraci├│n y entrega

Consulta [`docs/GUIA_GITHUB_PASO_A_PASO.md`](docs/GUIA_GITHUB_PASO_A_PASO.md), [`docs/TABLERO_TRELLO.md`](docs/TABLERO_TRELLO.md), [`docs/CONTROL_EP2.md`](docs/CONTROL_EP2.md) y [`docs/REGISTRO_PRUEBAS.md`](docs/REGISTRO_PRUEBAS.md).

Los commits, revisiones y estados del tablero tienen que reflejar **trabajo real** de cada integrante. La r├║brica asigna **20%** a colaboraci├│n GitHub + Trello. El equipo debe verificar la fecha del docente, entregar c├│digo fuente en AVA grupal y **activar AVA individual por persona**. Evitar cualquier cambio de repositorio despu├®s del cierre y antes de la defensa, seg├║n la pauta.

## Limitaciones y requisitos futuros

- El contenido creado se guarda en SQLite local; no se sincroniza entre tel├®fonos.
- Las notificaciones son **locales**, no push remotas de Firebase (requisito del caso ampliado pendiente).
- Los videos de ejemplo no sustituyen las **dos c├ípsulas asignadas por estudiante**, que requieren logo Triskeledu e introducci├│n estipulada en el caso.
- Las credenciales `123` existen **s├│lo por exigencia del caso acad├®mico**; no deben reutilizarse en producci├│n.
- La selfie comprueba rostro + QR, pero no identidad ni ubicaci├│n f├¡sica.
- Nunca subir a GitHub `local.properties`, llaves de firma ni secretos.

---

## Actualizaci├│n visual solicitada por el docente (octubre 2026)

- Registro de jugador con **correo**, **tel├®fono** y **direcci├│n opcional**; guardado local mediante Room v9 con migraci├│n para usuarios existentes.
- Dise├▒o actualizado, botones principales degradados, celebraci├│n animada de recompensa QR y mapa limitado al ├írea de Santiago.
- **Fotograf├¡as locales** de seis lugares, incluidas en la app y disponibles sin internet. Portada del usuario en Bienvenida y Dashboard. Ver [`CREDITOS_FOTOGRAFIAS.md`](CREDITOS_FOTOGRAFIAS.md).
- Gu├¡a de cambios y pruebas: [`MEJORAS_DOCENTE_OCTUBRE_2026.md`](MEJORAS_DOCENTE_OCTUBRE_2026.md).

> Este proyecto a├║n requiere sincronizaci├│n Gradle, compilaci├│n y pruebas de integraci├│n en Android Studio. No desinstalar la versi├│n anterior antes de comprobar la migraci├│n de Room 8 a 9.


## Dise├▒o y recursos visuales offline (versi├│n 1.13)

Incluye seis fotograf├¡as locales de monumentos de Santiago (no fotograf├¡as documentales), accesos con botones unificados y Dashboard renovado. No necesitan internet para mostrarse. Ver `MEJORAS_VISUALES_FINAL.md` y `CREDITOS_FOTOGRAFIAS.md`.
