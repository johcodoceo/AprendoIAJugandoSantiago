# Aprendo IA Jugando en Santiago — Etapa 11 (auditoría EP2 + corrección GPS)

Aplicación Android nativa desarrollada con **Kotlin, Jetpack Compose, MVVM, Room (SQLite)** para el proyecto académico de **Triskeledu SpA**. Es la continuidad de las Etapas 1–10; integra roles **Administrador**, **Creador de Contenido** y **Cliente/Jugador**.

**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles (EP2).  
**Sección / equipo:** 006D / Selección Chilena 2014.  
**Integrante 1:** Johan Codoceo Carvajal 
**Repositorio GitHub:** https://github.com/johcodoceo/AprendoIAJugandoSantiago.git  
**Tablero Trello:** https://trello.com/invite/b/6ad58e1411b90b4fb004417b/ATTI51d79994286a02c110f72b99cc46d1f2FCE131BB/aprendo-ia-jugando-en-santiago-ep2

## Funcionalidades

- Bienvenida y selección/registro de varios jugadores locales; login por contraseña.
- Cuentas fijas académicas: **Admin / 123** y **GenCont / 123**.
- Dashboard, mapa OpenStreetMap de Santiago, GPS y detalles de lugares.
- Escáner QR CameraX/ML Kit, verificación de contenido del catálogo, recompensa **+10** única por jugador/lugar.
- Reproductor de cápsulas YouTube o MP4 HTTPS dentro de la aplicación; videos vistos sin contador duplicado.
- Selfie turística con fotografía en galería, detección de rostro + QR y recompensa académica **+100** única por jugador/lugar.
- Colección de QR, historial de actividades, puntajes, progreso hacia una meta referencial de 10.000 puntos.
- Perfil del jugador, avatar, contraseña, preferencias y cambio de usuario.
- Centro de **notificaciones locales Android** (no Firebase push remoto).
- Admin: crear y editar lugares, gestionar jugadores, publicar/retirar cápsulas y generar QR PNG.
- GenCont: crear/editar cápsulas de IA en borrador; sólo Admin puede publicarlas.
- **Corrección E11:** los borradores no aparecen como desafíos para jugadores; los lugares previamente descubiertos siguen visibles tras su retiro; las seis cápsulas iniciales quedan protegidas frente a borrado y resembrado automático.

- **Corrección GPS posterior a E11:** búsqueda de ubicación más fiable con Fused Location, recuperación mediante red/GPS, mensajes diagnósticos y cancelación segura. Véase [`GUIA_CORRECCION_GPS_ETAPA11.md`](GUIA_CORRECCION_GPS_ETAPA11.md).

## Arquitectura del proyecto

```text
app/src/main/java/cl/triskeledu/aprendoia/
├── data/local/            # Entidades, DAOs, Room 8, migraciones 1→8
├── data/repository/       # Acceso a datos, puntos, control de duplicados
├── domain/                # Validadores, cálculo de progreso, reglas de QR
├── platform/              # GPS, cámara/fotos, notificaciones locales, QR PNG
└── ui/
    ├── navigation/       # Rutas Compose por rol
    ├── screen/           # Pantallas Jetpack Compose
    ├── components/       # UI reutilizable
    ├── viewmodel/        # StateFlows, lógica de presentación
    └── theme/
```

## Ejecución en Android Studio

1. Descomprime el ZIP, abre `AprendoIA_Etapa11` mediante **File → Open**.
2. Si falta `gradle/wrapper/gradle-wrapper.jar`, cópialo del proyecto de la **Etapa 10** que ya te funcionaba. El ZIP contiene scripts Gradle y propiedades, pero no el archivo JAR oficial.
3. Configura **JDK 17** y **Android SDK 35**, sincroniza Gradle y ejecuta en Android 8+ (`minSdk 26`).
4. Conserva el mismo `applicationId` y firma de depuración, sin desinstalar, para mantener los datos de Etapa 10. **Room sigue en versión 8; no hay migración nueva.**
5. Para pruebas de código: `./gradlew testDebugUnitTest` y `./gradlew assembleDebug` con wrapper completo; para pruebas SQL locales: `python COMPROBACION_ETAPA11.py`.
6. La aplicación necesita Internet para mapa y video, y permisos de cámara/ubicación/notificaciones para algunas funciones. Recomendada en teléfono físico para selfies.

**El paquete corregido conserva Room 8 y usa `versionCode 16` para actualizar sobre Etapa 11 sin desinstalar.**

**Estado de validación:** se verificaron scripts SQLite y pruebas de regresión locales. **No se generó ni ejecutó un APK en este entorno** por falta de SDK Android. El equipo debe validar la compilación, el comportamiento y permisos en un dispositivo/emulador.

## Documentación de entrega

- [`GUIA_ETAPA_11_AUDITORIA_ENTREGA.md`](GUIA_ETAPA_11_AUDITORIA_ENTREGA.md): instalación y pruebas guiadas.
- [`AUDITORIA_RUBRICA_EP2.md`](AUDITORIA_RUBRICA_EP2.md): indicadores 15/15/10/10/15/20/15 y evidencia pendiente.
- [`PLAN_GITHUB_TRELLO.md`](PLAN_GITHUB_TRELLO.md): instrucciones para colaboración y AVA.
- [`QR_PRUEBA/`](QR_PRUEBA/): códigos académicos de los seis lugares iniciales.

## Consideraciones importantes

- Los QR creados desde Admin se guardan en el **SQLite del mismo dispositivo**; la publicación no sincroniza otros teléfonos.
- El anexo general solicita cápsulas de dos temas por estudiante, logo Triskeledu y frase obligatoria: el equipo debe producir y entregar ese material según las asignaciones del docente.
- Las contraseñas de demostración `123` fueron exigidas por el caso; no son seguras para uso en producción.
- Antes de entrega, sustituir marcadores de nombres/URLs, y comprobar que **cada integrante** cumple los requisitos AVA y GitHub/Trello.


## Revisión GPS v2 para Samsung S22 / S25

Esta distribución añade solicitudes activas de localización, alternativa red/GPS, diagnóstico visible y acciones para abrir ajustes o copiar el error. La corrección GPS se introdujo inicialmente con `versionCode = 13`; la versión consolidada actual es **16**. Room sigue en versión 8. Consulta `GUIA_GPS_V2_SAMSUNG.md`.

**Importante:** la compilación Android y el resultado GPS deben verificarse en el dispositivo; las comprobaciones automatizadas disponibles no sustituyen esta prueba.


## Corrección de selfie Samsung (GPS v2 + Selfie v3)

Esta versión agrega una corrección a la captura de selfies: la cámara del dispositivo recibe
un URI temporal de `FileProvider` con permisos de lectura y escritura. **No recibe un URI
de MediaStore pendiente**, lo cual puede provocar errores en algunas aplicaciones de cámara.
Solo cuando ML Kit confirma rostro y QR del lugar se copia la imagen a la galería y se
registra la bonificación. Para diagnosticar cámara vs. validación existe el botón **Elegir
fotografía de la galería** con Android Photo Picker.

La base Room continúa en la **versión 8**, no se desinstala la versión anterior.
Revisa `GUIA_CORRECCION_SELFIE_SAMSUNG.md`. El GPS v2 se conserva.


## Mejora de reconocimiento de QR en selfie (actualización v4)

La validación requiere **rostro y QR del lugar en la misma fotografía**. Primero analiza la imagen completa y, cuando no puede confirmar el QR, prueba varias zonas de la fotografía con superposición y versiones en espejo para cámaras frontales. Se lee EXIF para corregir la orientación en los recortes. La validación devuelve mensajes diferentes si no detecta el rostro, si el QR es ilegible o si es un QR de otro lugar.

La aplicación NO suma puntos por una fotografía donde solamente aparece el rostro ni acepta un QR de otro lugar. No cambia el GPS corregido ni Room 8. Consulta `GUIA_CORRECCION_RECONOCIMIENTO_SELFIE_QR.md`.

**Validación pendiente:** compilar en Android Studio y probar fotografías reales en Samsung S22/S25.


## Revisión selfie CameraX interna (corrección de cierre de Cámara Samsung)

A partir de esta versión, **Selfie turística abre una cámara integrada en la aplicación**
(`SelfieCameraCapture.kt`), igual que el escáner QR, en lugar de llamar a la aplicación
**Cámara** de Samsung con `TakePicture`. Incluye vista previa, botón para alternar entre
cámara frontal y trasera, captura a archivo temporal, validación de rostro+QR por ML Kit,
y guardado en galería solamente si supera la validación. Se mantiene elegir fotografía desde
la galería. Mejora adicional: el validador redimensiona antes del primer análisis para
reducir consumo de RAM en fotografías grandes.

Prueba primero que la **cámara integrada abra y capture sin mostrar el diálogo de error
"Cámara continúa fallando"** y después el reconocimiento de QR+rostro. Si la Cámara de
Samsung también se cierra al abrirla fuera de Aprendo IA, existe además un problema del
sistema que debe diagnosticarse por separado.

Ver `GUIA_CORRECCION_CAMARA_INTERNA_SAMSUNG.md`. Versión Android 16, Room 8, misma
firma y `applicationId`. No desinstalar si se desea conservar datos. Sin SDK Android en
este entorno, el código **no se ha compilado ni ejecutado en un teléfono**.
