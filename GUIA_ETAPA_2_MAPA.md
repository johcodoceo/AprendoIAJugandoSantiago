# Guía de uso y estudio — Etapa 2: mapa de Santiago

## Objetivo del caso

Se implementan la **pantalla 5 (Mapa de Santiago)** y la **pantalla 6 (Detalle del Punto)** del documento *Aprendo IA Jugando en Santiago*. Los tres roles pueden consultar los lugares. Los puntos y coordenadas se consultan a **Room/SQLite**; no hay backend en esta etapa. Los códigos QR físicos y el puntaje por escaneo corresponden a la etapa siguiente.

## 1. Abrir el proyecto en Android Studio

1. Descomprimir el ZIP en otra carpeta; **no es necesario borrar el anterior**.
2. Copiar `gradle/wrapper/gradle-wrapper.jar` desde el proyecto de Etapa 1 que YA ABRISTE correctamente a `AprendoIA_Etapa2/gradle/wrapper/gradle-wrapper.jar`. Este ZIP no incluye el binario del wrapper.
3. Android Studio → **File → Open** → selecciona `AprendoIA_Etapa2` (carpeta raíz).
4. Sincronizar Gradle con internet, porque se incluye una biblioteca nueva: **osmdroid 6.1.20**.
5. Asegurarse de que el emulador o el teléfono tenga **conexión a internet**, necesaria para descargar las imágenes del mapa de OpenStreetMap.
6. Ejecutar **Run ▶**. Conserva el mismo `applicationId` de la etapa anterior, de modo que Android actualiza la app y ejecuta la migración de la base de datos en la instalación existente.

**Muy importante para conservar jugadores:** no desinstales la app, no pulses *Clear Storage / Borrar almacenamiento*, no cambies `applicationId` ni hagas una migración destructiva. Si usas el mismo dispositivo, la misma configuración de firma y el mismo `applicationId`, Room migra de v1 a v2 conservando la tabla `players`.

## 2. Funcionalidades implementadas

- Dashboard → **Mapa** en navegación inferior o **Explorar mapa de Santiago**.
- Admin/GenCont → **Consultar mapa de Santiago**.
- Mapa interactivo OpenStreetMap (pellizcar para zoom, desplazar para explorar).
- Seis ubicaciones de **demostración** en Santiago, almacenadas localmente en SQLite.
- Buscar por nombre o descripción y seleccionar marcador o tarjeta de la lista.
- Detalle del punto, clasificación turística, coordenadas y estado **QR pendiente de publicación**.
- Solicitud de permiso de ubicación **solo cuando se pulse “Mi ubicación”**.
- Centrado opcional y distancia aproximada al punto cuando se obtiene ubicación GPS/red.
- Acceso de vuelta a mapa desde el detalle y al Dashboard/panel según rol.
- Atribución visible `© OpenStreetMap contributors`.

## 3. MVVM y persistencia

`SantiagoMapScreen → MapViewModel → MapPointRepository → MapPointDao → Room/SQLite`

Nuevos archivos importantes:

- `data/local/MapPointEntity.kt`: tabla `map_points`.
- `data/local/MapPointDao.kt`: consultas reactivas e inserción con `IGNORE` para datos de muestra.
- `data/local/Migrations.kt`: migración **1 → 2** sin eliminar jugadores.
- `data/repository/MapPointRepository.kt`: seis puntos de demostración; insertados en primer arranque.
- `ui/viewmodel/MapViewModel.kt`: estado del listado mediante `StateFlow`.
- `ui/screen/SantiagoMapScreen.kt`: vista Compose con `AndroidView(MapView)`.
- `ui/screen/MapPointDetailScreen.kt`: detalle de un marcador.
- `platform/DeviceLocation.kt`: permiso y obtención de posición, sin guardarla en base de datos.
- `domain/GeoDistance.kt`: cálculo de distancia Haversine, independiente de la vista.

`AprendoIaApplication` registra la migración, inicializa repositorios y carga marcadores. Se mantiene intacto el módulo de registro, login y jugadores de Etapa 1.

## 4. Pruebas sugeridas

- [ ] Abrir sesión de un jugador existente: perfil y puntaje se mantienen tras la actualización.
- [ ] Dashboard → Mapa muestra calles e hitos de Santiago (el internet debe funcionar).
- [ ] Se ven seis marcadores con seis lugares listados.
- [ ] Tocar *Plaza de Armas* abre Detalle y Volver regresa al mapa.
- [ ] Buscar *Museo* reduce los marcadores y las tarjetas.
- [ ] Tocar *Mi ubicación*: se solicita permiso, centra el mapa cuando recibe posición.
- [ ] Rechazar permiso: se sigue viendo el mapa sin GPS ni errores.
- [ ] Emulador sin GPS: si es necesario configura posición simulada en **Extended Controls → Location**.
- [ ] Cerrar y abrir: los datos de los jugadores se conservan.
- [ ] Iniciar Admin y GenCont: ambos pueden consultar el mapa.
- [ ] Ejecutar `gradlew.bat testDebugUnitTest` en la carpeta raíz (Windows) para los tests de validación y distancia.

## 5. Limitaciones expresas

- **No se ha implementado escáner QR, selfies, videos, puntaje nuevo, ni marcador “completado”**: toda ubicación se muestra pendiente. La pantalla de detalle presenta el botón Escáner desactivado, a propósito.
- **No se afirma que los QR existan físicamente**: son ubicaciones de prueba para demostración académica.
- Los mapas usan teselas de OpenStreetMap: no necesitan clave de Google Maps, sí requieren internet, y deben respetar la política de uso del proveedor. La ubicación queda en memoria del dispositivo, no se almacena ni se comparte.
- Este proyecto no pudo ejecutarse en un emulador en el entorno de generación. Verifica la compilación y pruebas en tu Android Studio.

## 6. Ejemplo de tarea para Trello y commit

- Trello: “Implementar Mapa de Santiago con SQLite y navegación a detalles” (asigna integrante y registra avance real).
- Commit sugerido después de probarlo: `feat: agrega mapa de Santiago y detalle de puntos desde Room`.
- Commit separado sugerido para el otro integrante: `feat: incorpora ubicación opcional y cálculo de distancias`.

No inventes commits: la rúbrica exige participación auténtica y commits distribuidos.
