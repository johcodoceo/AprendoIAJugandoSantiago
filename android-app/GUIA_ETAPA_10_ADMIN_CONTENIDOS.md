# Etapa 10 — Gestión de lugares, cápsulas y códigos QR

## Objetivo y alcance del caso

El Administrador gestiona ubicaciones georreferenciadas y autoriza contenido QR; el Creador de Contenido prepara cápsulas de IA para publicación; el Cliente las desbloquea con el escáner. Conservamos las funcionalidades de Etapas 1–9 y respetamos las cuentas académicas `Admin/123` y `GenCont/123`.

**Nota:** el enunciado también exige que los alumnos preparen dos videos cortos por estudiante, incluyan el logo de Triskeledu y comiencen con «Soy [nombre] y te enseñaré a [tema]», y entreguen sus videos en carpetas compartidas. Estos archivos y su difusión son **obligaciones académicas externas a este ZIP**; el formulario permite asociar sus URL una vez disponibles. Los videos de demostración no sustituyen la entrega académica.

## Acciones y permisos

| Función | Administrador | GenCont | Cliente |
|---|---|---|---|
| Crear/editar lugares | Sí | No | No |
| Eliminar lugar personalizado sin actividad | Sí | No | No |
| Crear/editar cápsula en borrador | Sí | Sí | No |
| Publicar/retirar contenido | Sí | No | No |
| Eliminar cápsula sin actividad | Sí | No | No |
| Generar/guardar QR de cápsula publicada | Sí | No | No |
| Consultar mapa | Sí | Sí | Sí |
| Escanear y ganar puntos | No | No | Sí |

## Pasos de instalación

1. Descomprimir `AprendoIA_Jugando_Santiago_Etapa10_Admin_Contenido_Compose.zip`.
2. Android Studio → **File → Open** → seleccionar carpeta `AprendoIA_Etapa10`.
3. Si falta `gradle/wrapper/gradle-wrapper.jar`, cópialo del proyecto funcional de la Etapa 9 (misma versión Gradle).
4. Sincronizar con Internet: se añade biblioteca ZXing Core para generar QR totalmente offline al usar la app.
5. Ejecutar con Android SDK 35 y JDK 17 en **el mismo teléfono/emulador que Etapa 9**. Conservar la firma. No reinstalar desde cero si se quieren mantener los datos anteriores.

## Prueba A: Administrador crea ubicación

1. Inicia sesión con `Admin` y `123`.
2. Pulsa **Administrar lugares de Santiago** → **+ Registrar lugar**.
3. Completa, por ejemplo:
   - Nombre: `Centro Cultural IA`.
   - Descripción: `Lugar de práctica para aprender inteligencia artificial en Santiago`.
   - Latitud: `-33.4489`.
   - Longitud: `-70.6693`.
   - Hito turístico: sí.
4. Guarda. Debe figurar en la lista y mapa sin reiniciar la app.
5. Introduce latitud `99` o descripción demasiado corta: deben aparecer errores por campo.
6. Edita descripción. Verifica que se actualice sin perder los demás puntos.

## Prueba B: GenCont crea cápsula y Admin la aprueba

1. Cierra sesión de Admin y entra con `GenCont` / `123`.
2. Selecciona **Crear y editar cápsulas educativas**.
3. Busca el nuevo lugar y pulsa **Crear cápsula**.
4. Ejemplo: nombre `Introducción a redes neuronales`; URL `https://www.youtube.com/watch?v=aircAruvnKk`; tema `Redes neuronales`; autor `Nombre del estudiante`.
5. Guarda. Debe mostrar `BORRADOR`. GenCont **no** debe tener botón de publicación ni exportación de QR.
6. Inicia sesión como Admin → **Gestionar y publicar cápsulas QR**.
7. En el lugar nuevo pulsa **Publicar y habilitar QR**.
8. Pulsa **Ver / guardar código QR** y **Guardar PNG en galería**.

## Prueba C: Cliente descubre QR y protege el puntaje

1. Muestra el QR desde otra pantalla o imprímelo; la cámara no puede escanear su propia pantalla al mismo tiempo.
2. Cambia al jugador que tengas registrado en la misma aplicación local.
3. Abre Escáner QR y apunta al PNG; debe entregar `+10` la primera vez y desbloquear el video.
4. Repite ese mismo QR: resultado `+0` y sin descubrimiento duplicado.
5. Inicia sesión con otro jugador y escanea: recibe su propio `+10`.
6. Abre colección/historial para verificar que cada jugador tiene registros aislados.

**Limitación local:** si transfieres el PNG a otro dispositivo que tiene una instalación distinta, ese equipo no tendrá el nuevo catálogo SQLite y rechazará el código. Para que varios teléfonos compartan catálogo hace falta backend/sincronización, pendiente del proyecto final.

## Prueba D: retiro, conservación y borrado

1. Admin retira la cápsula. El lector QR ya no debe otorgar puntos nuevos mientras esté en borrador.
2. GenCont puede editar el borrador, pero el QR anterior ya no garantiza coincidencia. Admin debe volver a publicarlo y **exportar un nuevo QR**.
3. Si un jugador ya había descubierto el lugar, Admin debe recibir un error al intentar borrarlo; nunca debe desaparecer el historial ni perderse los puntos.
4. Intenta borrar una cápsula previamente usada: debe rechazarse (se puede retirar).
5. Borra un lugar de prueba nuevo sin registros de jugadores: sí debe permitirlo.
6. Los seis lugares base están protegidos contra borrado, aunque son editables.

## Arquitectura y migración

- `CatalogRules.kt`: validación de campos, coordenadas de Santiago y enlaces reproducibles.
- `CatalogManagementRepository.kt`: operaciones SQLite transaccionales, permisos aplicados en `CatalogManagementViewModel`, reglas para impedir perder historial.
- `CatalogManagementViewModel.kt`: estado y mensajes; no contiene composables.
- `ManagePlacesScreen.kt` y `ManageCapsulesScreen.kt`: formularios y gestión por rol.
- `StaffQrScreen.kt` y `QrImageStore.kt`: QR JSON compatible con `QrPayloadParser`, imagen PNG y MediaStore.
- `MIGRATION_7_8`: agrega columna `published INTEGER NOT NULL DEFAULT 1` para conservar estado de las cápsulas anteriores. No cambia las tablas ni el puntaje de los jugadores.

## Comprobaciones realizadas y pendientes

Pruebas locales incluidas: validación de borradores, consulta SQLite, migración que conserva videos vistos y puntos, integridad de rutas, y protecciones de eliminación. `CatalogRulesTest.kt` ofrece cuatro pruebas unitarias adicionales para Android Studio.

**Pendiente:** sincronizar Gradle, compilar APK y probar publicación/QR/galería/emulador en Android Studio; no fue posible realizar estas pruebas Android aquí.

## GitHub y Trello (trabajo real de dos integrantes)

Repartan las tareas y documenten en Trello los resultados verificados en el dispositivo. Sugerencias de commits para cambios reales, en varias etapas:

- `feat(db): agregar estado de publicacion a catalogo QR y migracion 7 a 8`
- `feat(admin): agregar gestion transaccional de lugares`
- `feat(content): formularios de capsulas y publicacion por roles`
- `feat(qr): generar codigos compatibles con escaner y exportar PNG`
- `test(catalog): validar campos y preservacion de historial`

No creen commits retrospectivos falsos ni hagan cambios después de la fecha de entrega indicada por la evaluación.
