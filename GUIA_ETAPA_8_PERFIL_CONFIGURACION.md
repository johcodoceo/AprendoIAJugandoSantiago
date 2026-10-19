# Etapa 8 — Perfil y Configuración (pantalla 15)

## Objetivo académico

Continuar el proyecto de la Etapa 7 en **Kotlin + Jetpack Compose + MVVM + Room/SQLite**, cumpliendo el caso *Aprendo IA Jugando en Santiago*: cada usuario debe consultar y modificar sus datos, cambiar de avatar, revisar estadísticas, configurar preferencias de notificaciones, consultar permisos y cambiar de cuenta.

## Funciones incorporadas

- **Jugador**: pantalla «Mi perfil y configuración» en el Dashboard y el quinto ítem «Perfil» de la barra inferior; edición de nombre, alias y avatar (4 alternativas), con validaciones del dominio y mensajes por campo.
- **Cambio de contraseña local**: confirma contraseña actual, longitud de la nueva y coincidencia con su confirmación. Conserva puntos, QR y fotografías.
- **Estadísticas del usuario activo**: QR encontrados, puntos, videos y selfies, leídos desde Room.
- **Preferencia por cuenta**: interruptor para futuros avisos de «novedades y desafíos». Persiste en SQLite; funciona por jugador, Administrador y Creador de Contenido.
- **Permisos nativos**: presenta el estado actual de cámara y ubicación, permite solicitar permisos manualmente y acceder a la pantalla de ajustes de Android para revocarlos o cambiarlos.
- **Cerrar sesión** con confirmación: regresa a Selección de Jugador sin borrar los datos.
- **Staff (Admin y GenCont)**: su propia pantalla de perfil con alias fijo, preferencia persistente, revisión de permisos y cierre de sesión. Sus credenciales académicas no se editan.

**Importante:** esta etapa **no envía notificaciones push**; únicamente almacena la preferencia que utilizará una futura etapa de notificaciones. No se implementa aún un gestor de notificaciones remotas.

## Archivos nuevos

| Archivo | Responsabilidad |
|---|---|
| `data/local/PlayerPreferencesEntity.kt` | Tablas Room `player_preferences` y `staff_preferences` |
| `data/local/PreferencesDao.kt` | Consultas Flow y persistencia de preferencias |
| `data/repository/PreferencesRepository.kt` | Acceso a SQLite, valor predeterminado y cuentas válidas |
| `domain/PasswordChangeValidator.kt` | Validaciones desacopladas para cambio de contraseña |
| `ui/viewmodel/ProfileViewModel.kt` | Manejo del estado de preferencias independiente de Compose |
| `ui/screen/ProfileScreen.kt` | Pantallas de perfil de jugador y personal + controles de permisos |

Se actualizaron también `PlayerRepository`, `AppViewModel`, `AprendoIaApplication`, `MainActivity`, `AppDatabase`, `Migrations`, las rutas de navegación y las pantallas con barra inferior.

## Room: migración 5 → 6

La Etapa 7 usa Room versión **5**. La Etapa 8 registra la migración `MIGRATION_5_6` que agrega dos tablas sin modificar ni borrar las anteriores:

- `player_preferences`: clave primaria `playerId`, clave foránea a `players.id` con `ON DELETE CASCADE`, y `notificationsEnabled`.
- `staff_preferences`: `roleKey` (`admin` o `gencont`) y `notificationsEnabled`.

La migración genera filas iniciales habilitadas para jugadores ya registrados y para ambas cuentas predefinidas. Los nuevos jugadores reciben valor predeterminado `true` cuando aún no hay fila; se crea su fila al guardar el primer cambio.

No se utiliza `fallbackToDestructiveMigration`. Permanece el paquete `cl.triskeledu.aprendoia`, el nombre de base de datos `aprendo_ia.sqlite` y el resto del proyecto.

## Instalación en Android Studio

1. Descomprime `AprendoIA_Jugando_Santiago_Etapa8_Perfil_Configuracion_Compose.zip`.
2. Abre la carpeta `AprendoIA_Etapa8` en **File → Open**.
3. Si no está `gradle/wrapper/gradle-wrapper.jar`, cópialo desde la Etapa 7 funcionando, a `AprendoIA_Etapa8/gradle/wrapper/`.
4. Usa **JDK 17** y **Android SDK 35**, y sincroniza Gradle.
5. Instala/ejecuta en el **mismo dispositivo y con la misma firma de depuración** que las etapas anteriores. **No desinstales** ni uses «Clear storage» si quieres conservar registros de SQLite.

## Pruebas manuales sugeridas

1. Accede como jugador: Dashboard → **Mi perfil y configuración**, o pestaña **Perfil**.
2. Cambia nombre y avatar; pulsa **Guardar cambios**. Comprueba el nuevo nombre en Dashboard y al cerrar/reabrir la aplicación.
3. Escribe alias inválido (`ab`), uno reservado (`Admin`) y el alias de otro jugador; deben aparecer errores visibles. Luego elige uno válido.
4. Abre **Cambiar contraseña**: escribe una contraseña actual incorrecta; luego una confirmación diferente; verifica los mensajes. Con los datos correctos, guarda, cierra sesión y entra con la nueva contraseña.
5. Desactiva **Recibir novedades y desafíos**. Cierra sesión, entra con otro jugador y confirma que su preferencia es independiente. Vuelve al primero y comprueba el valor anterior.
6. Revisa cámara y ubicación. Si no están autorizados, pulsa **Revisar**; Android solicitará el permiso si corresponde. Después, abre **Ajustes de esta aplicación** para cambiar o revocar permisos; al volver, la pantalla debe reflejar el estado.
7. Verifica que QR, videos, selfies, fotografías y puntos se mantengan tras la actualización.
8. Accede como `Admin / 123` y `GenCont / 123`, abre «Mi perfil y configuración» y prueba preferencias independientes. Las credenciales siguen siendo fijas.
9. Prueba **Cerrar sesión** y su confirmación. Debería regresar a Selección de Jugador sin eliminar información.
10. Desde Administrador, elimina un jugador de prueba y confirma que sus preferencias relacionadas se eliminan con la clave foránea.

## Comprobaciones que sí se ejecutaron aquí

- **12 aserciones Kotlin** sobre validación de perfiles/contraseñas y verificación de hashes académicos.
- **7 pruebas SQLite** en `COMPROBACION_ETAPA8.py` sobre migración, aislamiento por cuenta, eliminación en cascada y conservación de datos previos.
- Revisión estática de navegación y creación del ZIP.

**Pendiente de comprobar en Android Studio:** compilación del proyecto con el SDK, ejecución de Compose, interacción con el permiso de Android y migración real de Room en el dispositivo. Las comprobaciones locales usan SQLite y compilación Kotlin de dominio, no sustituyen las pruebas instrumentadas Android.

## Sugerencias para GitHub y Trello

Commits de ejemplo (realízalos como trabajo real por integrante):

- `feat(profile): add editable player profile and avatar selection`
- `feat(settings): persist per-account notification preferences with Room migration`
- `feat(profile): integrate permission status and password-change validation`
- `test(profile): cover local SQLite migration and domain validation`

Actualiza en Trello las tarjetas con responsables, evidencias de implementación y capturas de pruebas.
