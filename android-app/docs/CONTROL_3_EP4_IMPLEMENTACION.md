# Control 3 / EP4 (6%) — Implementación y comprobación

Proyecto: **Aprendo IA Jugando en Santiago**. Mantiene las pantallas anteriores:
registro/selección, perfiles, mapa, QR, cápsulas, selfies, puntos, colección,
historial y personal administrativo. El nuevo módulo está disponible desde
**Inicio del jugador** y **Panel Admin / GenCont**.

## Alcance nuevo

- **Vista:** `ui/screen/RetosOnlineScreen.kt`: listar/crear/editar/eliminar retos,
  formulario validado, confirmación de eliminación, carga/error/reintento, clima.
- **Estado MVVM:** `ui/viewmodel/RetosOnlineViewModel.kt`, sin Retrofit en Compose.
- **Acceso a datos:** `data/repository/RetosOnlineRepository.kt`; interfaces
  inyectadas (posibilidad de MockK y pruebas sin conexión real).
- **REST y DTO:** `data/remote/` con dos clientes: `RetosApi` y `ClimaApi`.
- **Servidor:** `backend-retos/` es el servicio Spring Boot + JPA + H2 en disco.
- **Persistencia local previa:** Room y migraciones 1→9 se mantienen sin cambios.
- **Seguridad de demostración:** HTTP sólo para la red local; no usar esta
  configuración de red ni backend abierto en producción.

### Flujo del CRUD

1. El jugador entra a «Retos en línea» desde Inicio, o el docente lo abre como Admin.
2. Compose comunica acciones al `RetosOnlineViewModel`.
3. El ViewModel llama a la interfaz `RetosOnlineRepository`.
4. `RetosOnlineRepositoryImpl` utiliza `RetosApi` (Retrofit/Gson).
5. Spring Boot `RetoController` → `RetoService` → `RetoRepository` → H2.
6. El ViewModel recarga la lista desde el servidor y Compose refleja el cambio.

### API externa (independiente)

- Servicio público: `https://api.open-meteo.com/v1/forecast`
- Parámetros: `latitude=-33.4489`, `longitude=-70.6693`,
  `current=temperature_2m,weather_code`, `timezone=America/Santiago`.
- Se muestra la temperatura de Santiago, contextual para visitar los lugares.
- Si falla la API externa, el CRUD de retos se mantiene disponible.

## Procedimiento para demostración en el laboratorio

1. Abrir `backend-retos` y ejecutar `mvn spring-boot:run` con JDK 17+.
2. Comprobar `http://localhost:8080/api/salud` y `http://localhost:8080/api/retos`.
3. Android Studio: abrir la **raíz del proyecto** (la carpeta con `settings.gradle.kts`).
4. Sincronizar Gradle (JDK 17 recomendado, Android SDK 35 instalado).
5. Para **emulador Android estándar** usar en `gradle.properties`:
   `aprendoApiBaseUrl=http://10.0.2.2:8080/` (ya viene configurado).
6. Para **teléfono físico**, obtener la IPv4 del PC (Windows `ipconfig`),
   cambiar a `aprendoApiBaseUrl=http://IP_DEL_PC:8080/`, sincronizar/recompilar,
   conectar ambos a la misma Wi-Fi y permitir puerto 8080 en el firewall.
   **No usar `localhost` en el teléfono** (apunta al teléfono, no al PC).
7. Ejecutar la app. Entrar como un usuario existente o Admin `Admin / 123`.
8. Abrir «Retos en línea». Crear un reto y verificar su `id` en el GET REST.
9. Editar título y marcarlo como completado; comprobar PUT y persistencia.
10. Eliminar un reto; comprobar DELETE y que no aparece al volver a cargar.
11. Cerrar y reiniciar el servidor: la base H2 debe conservar las operaciones.
12. Mostrar el bloque de clima; desconectar Internet para demostrar el error
    independiente de la API externa y volver a conectar.

## Pruebas y medición de cobertura

- **JVM**, sin teléfono: `./gradlew testDebugUnitTest`.
- **Instrumentadas**, con emulador/teléfono: `./gradlew connectedDebugAndroidTest`.
- **Cobertura**: en `app/build.gradle.kts`, `debug.enableUnitTestCoverage = true`.
  Después de la ejecución revisar `app/build/reports/` y la información JaCoCo;
  sumar pruebas hasta demostrar **al menos 80% de la lógica de negocio**.
- Nuevas suites: `RetoValidatorTest`, `RetosOnlineRepositoryTest`,
  `RetosOnlineViewModelTest` y `RetosOnlineScreenTest`.
- Backend: `cd backend-retos && mvn test` (controlador + CRUD + validación).

**Estado de verificación en esta entrega:** los archivos de código y pruebas están
implementados, pero no se ha podido compilar una APK ni ejecutar las pruebas
completas en esta sesión, que no dispone de Android SDK y Maven. El mínimo
80% de cobertura debe verificarse con las tareas y un reporte real;
**no se declara obtenido** sin ejecutar mediciones.

## Firmado

1. Descomprimir el paquete **privado** `EP4_Firma_Privada.zip` en la raíz
   del proyecto local (no subir esas credenciales a GitHub).
2. Con la clave privada y `keystore.properties` presentes, Gradle puede
   firmar una compilación `release` con el alias `aprendoiaep4`.
3. Android Studio → **Build → Generate Signed Bundle / APK → APK**.
4. Elegir el archivo `.jks`, ingresar contraseña y alias según
   `keystore.properties`; seleccionar variante **release** y generar.
5. Validar instalación en teléfono y comprobar el certificado con `apksigner`.
6. Guardar capturas reales de APK generado, firma, resultados y Gradle.

**No se incluye un APK precompilado** ni capturas fingidas. La clave del
paquete privado es sólo académica, nueva e independiente de publicaciones reales.

## GitHub, Trello y entrega AVA (acciones humanas obligatorias)

- GitHub público con código Android, backend, tests, README y documentación.
- Comprobar **commits reales de cada estudiante** y su autoría antes del cierre;
  no inventar historial de trabajo.
- Trello con tareas reales distribuidas y capturas del tablero, fechas y responsables.
- Subir el **mismo código** por un integrante en AVA grupal.
- **Cada estudiante activa AVA individual** con nombre, apellido, número de equipo
  y contexto. Sin activación individual se pierde derecho a defensa.
- No efectuar commits después de la fecha límite: la pauta advierte calificación 1.0.
- La llave privada debe protegerse; coordinar con el docente cómo acreditar el `.jks`
  sin exponer contraseñas y claves secretas en el repositorio público.

## Elementos por comprobar antes de marcar la rúbrica al 100%

| Indicador | Implementado | Por verificar |
| --- | --- | --- |
| IE 3.1.1 pantallas/formularios | Vista y rutas conectadas | Ejecutar app y validar en dispositivo |
| IE 3.1.2 Spring Boot + BD | Código fuente + H2 persistente | `mvn test`, arrancar servidor, BD |
| IE 3.1.3 CRUD | GET/POST/PUT/DELETE desde Compose | Operaciones desde dispositivo real |
| IE 3.1.4 API externa | Open-Meteo + Retrofit + UI | Respuesta real de Internet |
| IE 3.2.1 pruebas 80% | Unitarias + UI instrumentadas | Ejecutar y calcular cobertura real |
| IE 3.3.1 APK firmado | Configuración y llave privada académica | Compilar, firmar y verificar APK |
| IE 3.3.2 colaboración | Plan de trabajo documentado | Commits por persona + Trello real |
