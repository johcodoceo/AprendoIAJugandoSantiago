# Etapa 9 — Centro de notificaciones y avisos locales (pantalla 14)

## Qué se incorporó

Se continúa la Etapa 8, sin eliminar funciones previas.

- Pantalla **Notificaciones** para Cliente, Administrador y Generador de Contenido.
- Avisos persistidos por cuenta en **Room/SQLite**, con fecha y estado leído/no leído.
- Acceso desde **Dashboard** y desde el panel del personal, con contador de pendientes.
- Acciones **Solo no leídas**, **Marcar todas como leídas** y **Limpiar leídas**.
- Aviso de bienvenida para cada cuenta la primera vez que accede; sin duplicar el mensaje en siguientes entradas.
- Avisos locales cuando un cliente descubre un **QR por primera vez (+10)**, registra un **video visto por primera vez** o recibe una **selfie premiada (+100)**.
- Avisos de prueba en el centro y, cuando está autorizado, en la bandeja de notificaciones Android.
- Al tocar una notificación, abre la pantalla de mapa, detalle o video correspondiente; una notificación del sistema solicita iniciar sesión si no hay una sesión compatible.
- Permiso **POST_NOTIFICATIONS** para Android 13+; canal Android 8+; se respeta la preferencia de la Etapa 8.
- Migración **Room 6 → 7**; versiones anteriores permanecen encadenadas.

**Aclaración técnica importante:** son notificaciones **locales** que genera este mismo celular, no push remotas desde un servidor. Para implementar push remotas de nuevos puntos o eventos desde Internet se requerirá integrar Firebase Cloud Messaging o un proveedor equivalente, configurar el proyecto remoto y un emisor autorizado. Este ZIP no finge tener esa infraestructura.

## Instalación en Android Studio

1. Descomprime `AprendoIA_Jugando_Santiago_Etapa9_Notificaciones_Compose.zip`.
2. Abre la carpeta `AprendoIA_Etapa9` desde **File → Open**.
3. Si falta `gradle/wrapper/gradle-wrapper.jar`, copia ese archivo desde el proyecto anterior que ya ejecutaste correctamente.
4. Usa Android SDK 35, JDK 17 y conexión a Internet para descargar dependencias Gradle.
5. Ejecuta en el **mismo teléfono o emulador**, sin desinstalar la aplicación antigua y con la misma firma de compilación. La migración mantiene los datos existentes.

### Prueba A — Bandeja

1. Entra con un jugador de prueba.
2. Abre **Notificaciones** desde Dashboard; debe aparecer bienvenida, solo una vez para ese jugador.
3. Presiona **Enviar notificación de prueba**; debe agregarse una tarjeta con hora y estado sin leer.
4. Toca una tarjeta: se marca como leída y navega al mapa.
5. Regresa, prueba el filtro **Solo no leídas**, **Marcar todas como leídas** y **Limpiar leídas**.
6. Cierra la aplicación y ábrela; la bandeja permanece guardada.

### Prueba B — Notificación nativa del teléfono

1. En Perfil activa las preferencias de notificaciones.
2. Abre Notificaciones y concede **POST_NOTIFICATIONS** cuando la app lo solicite en Android 13 o superior. En Android 12 o inferior no se pide ese permiso.
3. Pulsa **Enviar notificación de prueba**, baja la cortina de Android y verifica que exista un aviso de Aprendo IA.
4. Tócalo. Si estás autenticado con esa misma cuenta, se abrirá el mapa. Si no hay sesión o es otro usuario, debes autenticarte como el destinatario antes de abrir su aviso.
5. Desactiva los avisos en Perfil; la siguiente prueba **seguirá apareciendo en la bandeja de la app**, pero no debe generarse un aviso nuevo en la cortina del sistema.

> Nota: si el sistema bloquea permisos o el canal está desactivado desde Ajustes de Android, no se verá el aviso externo. Comprueba en Ajustes → Aplicaciones → Aprendo IA → Notificaciones.

### Prueba C — Eventos automáticos

1. Usa un jugador que no haya descubierto todavía el QR 01.
2. Escanéalo: recibirá **10 puntos** y un aviso "Nuevo QR descubierto". Repite la lectura: debe dar **+0** y **no** enviar otro aviso por ese escaneo repetido.
3. Marca el video como revisado por primera vez: recibirá un aviso. Repite: no se crea un segundo aviso de completado.
4. Realiza una selfie turística válida por primera vez: registra +100 y aparece un aviso.
5. Abre las tarjetas y comprueba navegación segura al detalle/video del punto.

### Prueba D — Perfiles aislados

1. Usa Jugador A, envía un aviso de prueba y marca uno como leído.
2. Cierra sesión e ingresa con Jugador B: no debe aparecer ningún aviso de Jugador A.
3. Ingresa con Admin/123 o GenCont/123: ambas cuentas disponen de su propia bandeja.
4. Al borrar un perfil de jugador desde Admin, se eliminan también sus notificaciones mediante la FK `ON DELETE CASCADE`.

## Organización MVVM

| Capa | Clase/archivo | Responsabilidad |
|---|---|---|
| Room | `NotificationEntity`, `NotificationDao` | Tablas y consultas, orden, lectura y eliminación |
| Room | `MIGRATION_6_7` y `AppDatabase` | Actualización de SQLite sin borrar datos |
| Repository | `NotificationsRepository` | Operaciones por propietario, reglas de persistencia |
| Lógica | `NotificationDestination` | Lista blanca de pantallas autorizadas |
| ViewModel | `NotificationsViewModel` | Estado, generación de avisos y filtros por cuenta |
| UI | `NotificationsScreen` | Bandeja Compose y solicitud de permiso |
| Plataforma | `LocalNotificationPublisher` | Canal nativo y presentación de avisos locales |
| Navegación | `MainActivity`, `AprendoIaNavigation` | Entradas desde avisos del sistema y rutas protegidas |

## Validación incluida

`COMPROBACION_ETAPA9.py` valida migración con SQLite, propiedad por jugador, lectura, orden, borrado en cascada y cableado básico. Se incluye `NotificationRoutesTest.kt` como prueba unitaria JUnit. Estas comprobaciones no reemplazan **Build → Make Project**, ni la prueba de permisos y de intentos `PendingIntent` en Android Studio.

## GitHub / Trello (pareja)

- Tarjeta 1: modelar tabla y migración Room 6→7.
- Tarjeta 2: implementar NotificationRepository y ViewModel.
- Tarjeta 3: pantalla Compose, permiso y notificaciones del sistema.
- Tarjeta 4: navegación por avisos, pruebas de cuentas, documentación.

Ejemplos de mensajes de commit técnicos (registrarlos de forma gradual, según el trabajo real):

- `feat(db): agregar tabla de notificaciones y migracion 6 a 7`
- `feat(notifications): crear bandeja por cuenta y estados de lectura`
- `feat(android): publicar avisos locales con permiso Android 13`
- `test(notifications): validar aislamiento de cuentas y rutas seguras`

**Pendiente para futuras etapas:** configuración de FCM real para push remotas, gestión completa de puntos QR por Administrador y carga de cápsulas del Generador de Contenido. La evaluación parcial 2 prioriza interfaz, navegación, validaciones, estado, persistencia, nativos y trabajo colaborativo.
