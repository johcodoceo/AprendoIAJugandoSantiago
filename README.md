# Aprendo IA Jugando en Santiago

Aplicación móvil educativa y turística que permite descubrir lugares de Santiago de Chile, aprender sobre inteligencia artificial mediante códigos QR y cápsulas educativas, registrar selfies turísticas y obtener recompensas por los avances del jugador.

Proyecto académico de **DSY1105 — Desarrollo de Aplicaciones Móviles**, caso **Triskeledu SpA**. Esta versión amplía la entrega de la EP4 con tres microservicios de negocio, Eureka Server, API Gateway, almacenamiento de evidencias fotográficas en el servidor y verificación automática de cobertura JaCoCo del 80 %.

![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F)
![JaCoCo](https://img.shields.io/badge/JaCoCo-objetivo%2080%25-blue)

## Índice

- [Información del proyecto](#información-del-proyecto)
- [Objetivos y funcionalidades](#objetivos-y-funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Configuración de Android y conexión al backend](#configuración-de-android-y-conexión-al-backend)
- [API REST](#api-rest)
- [Selfies, persistencia y recompensas](#selfies-persistencia-y-recompensas)
- [Pruebas y cobertura JaCoCo](#pruebas-y-cobertura-jacoco)
- [Generación del APK firmado](#generación-del-apk-firmado)
- [Seguridad y limitaciones](#seguridad-y-limitaciones)
- [Gestión del proyecto y evidencias](#gestión-del-proyecto-y-evidencias)
- [Solución de problemas](#solución-de-problemas)
- [Documentación complementaria](#documentación-complementaria)
- [Estado de validación](#estado-de-validación)

## Información del proyecto

| Campo | Información |
|---|---|
| Asignatura | DSY1105 — Desarrollo de Aplicaciones Móviles |
| Caso académico | Triskeledu SpA |
| Sección / equipo | 006D / Selección Chilena 2014 |
| Integrante registrado en el proyecto original | Johan Codoceo Carvajal |
| RUT | 19.826.090-8 |
| Versión Android configurada | `1.17-eureka-gateway` (`versionCode 22`) |
| Identificador Android | `cl.triskeledu.aprendoia` |
| Repositorio Android original | [GitHub](https://github.com/johcodoceo/AprendoIAJugandoSantiago) |
| Repositorio backend original | [GitHub](https://github.com/johcodoceo/AprendoIAJugandoSantiago-Backend) |
| Gestión de tareas | [Tablero Trello — Aprendo IA Jugando en Santiago](https://trello.com/b/24KyexRk/aprendo-ia-jugando-en-santiago) |

Los enlaces a GitHub corresponden a los repositorios originales. Las instrucciones siguientes describen la copia integrada con `android-app/` y `backend/`; para reproducirlas se necesita esa versión del código, no una rama antigua de los repositorios.

## Objetivos y funcionalidades

### Objetivo general

Combinar aprendizaje de inteligencia artificial, exploración turística y gamificación mediante una aplicación Android conectada a servicios REST, conservando la persistencia local y separando las responsabilidades del backend.

### Objetivos específicos

- Mantener las funcionalidades de las evaluaciones anteriores y su arquitectura MVVM.
- Separar el backend en tres aplicaciones independientes con bases de datos propias.
- Centralizar el acceso de Android mediante un API Gateway y descubrir servicios con Eureka.
- Almacenar fotografías completas en el backend y permitir su recuperación autorizada.
- Gestionar los eventos de progreso y prevenir recompensas duplicadas.
- Validar el sistema mediante pruebas JVM, instrumentadas y de integración, con un objetivo mínimo de cobertura del 80 %.

### Funcionalidades de la aplicación

| Módulo | Descripción |
|---|---|
| Usuarios | Registro, inicio y cierre de sesión, selección de jugadores, perfiles y preferencias locales. |
| Roles | Jugador, administrador y generador de contenido; administración de lugares y cápsulas según rol. |
| Mapa | Lugares turísticos de Santiago mediante OpenStreetMap/osmdroid, ubicación GPS y detalle del lugar. |
| QR | Escaneo con ML Kit, desbloqueo de contenido y registro de descubrimientos. |
| Aprendizaje | Cápsulas educativas, videos, colección e historial. |
| Selfies turísticas | Captura con CameraX o selección desde galería, detección de rostro y QR, carga al servidor y consulta de evidencia. |
| Progreso | Puntaje, recompensas, avances y consulta del historial remoto. |
| Retos en línea | CRUD de retos educativos mediante Retrofit y API Gateway. |
| Clima | Consulta de temperatura a través de Open-Meteo. |
| Notificaciones | Centro de notificaciones locales de Android. |

## Tecnologías

| Área | Tecnologías |
|---|---|
| Android | Kotlin 2.0.21, Jetpack Compose, Material 3, Navigation Compose, MVVM, StateFlow y coroutines |
| Persistencia local | Room 2.6.1 / SQLite, migraciones hasta la versión 10 |
| Red | Retrofit 2.11.0, OkHttp 4.12.0, Gson |
| Cámara y reconocimiento | CameraX 1.4.2, ML Kit (QR y detección facial), ZXing |
| Ubicación | osmdroid 6.1.20, OpenStreetMap, Google Play Services Location |
| Backend | Java 17, Spring Boot 3.4.5, Spring Web, Spring Data JPA (retos), Spring JDBC (selfies y progreso), H2 |
| Infraestructura | Spring Cloud 2024.0.1, Netflix Eureka, Spring Cloud Gateway WebFlux, Spring Cloud LoadBalancer |
| Compilación | Android Gradle Plugin 8.7.3, Gradle Wrapper 8.9, Maven |
| Calidad | JUnit, MockK, MockWebServer, Compose UI Test, Espresso, MockMvc, JaCoCo (backend 0.8.12) |
| Colaboración | Git, GitHub y Trello |

## Arquitectura

La solución consta de **tres microservicios de negocio y dos componentes de infraestructura**, cada uno ejecutado como una aplicación Spring Boot independiente. Android se comunica con los servicios de negocio exclusivamente mediante el Gateway; Eureka proporciona el registro y descubrimiento de instancias, no transporta las solicitudes REST de Android.

```mermaid
flowchart TD
    A[Android - Kotlin / Compose / MVVM] -->|Retrofit HTTP| G[API Gateway :8083]
    A <--> L[(Room / SQLite v10)]
    A -->|HTTPS| W[Open-Meteo]
    G -->|lb://aprendo-ia-retos| R[Retos :8080]
    G -->|lb://aprendo-ia-selfies| S[Selfies :8081]
    G -->|lb://aprendo-ia-progreso| P[Progreso :8082]
    R --> RD[(H2 retosdb)]
    S --> SD[(H2 selfies - BLOB)]
    P --> PD[(H2 progreso)]
    S -->|RestClient / clave interna| P
    G -.->|Registro y descubrimiento| E[Eureka Server :8761]
    R -.->|Registro| E
    S -.->|Registro y descubrimiento| E
    P -.->|Registro| E
```

### Componentes del backend

| Componente | Nombre de aplicación | Puerto | Responsabilidad |
|---|---|---:|---|
| Retos Service | `aprendo-ia-retos` | 8080 | CRUD, validación y persistencia de retos educativos. |
| Selfies Service | `aprendo-ia-selfies` | 8081 | Recepción multipart, validación, almacenamiento, consulta y eliminación de fotografías. |
| Progreso Service | `aprendo-ia-progreso` | 8082 | Eventos QR, videos, recompensas, historial e idempotencia. |
| API Gateway | `aprendo-ia-gateway` | 8083 | Entrada única, enrutamiento y resolución de instancias por nombre. |
| Eureka Server | `aprendo-ia-eureka` | 8761 | Registro de los cuatro clientes y descubrimiento de servicios. |

### Enrutamiento y comunicación interna

El archivo `backend/api-gateway/src/main/resources/application.properties` define rutas explícitas mediante Spring Cloud Gateway:

| Ruta externa | Destino lógico |
|---|---|
| `/api/retos` y `/api/retos/**` | `lb://aprendo-ia-retos` |
| `/api/selfies` y `/api/selfies/**` | `lb://aprendo-ia-selfies` |
| `/api/progreso` y `/api/progreso/**` | `lb://aprendo-ia-progreso` |

Las rutas `lb://` permiten resolver las instancias con Eureka y LoadBalancer, en lugar de codificar direcciones IP de destino en el Gateway. El servicio de selfies consulta al de progreso internamente mediante un `RestClient.Builder` con `@LoadBalanced`. Esta llamada no necesita atravesar el Gateway público.

### Arquitectura Android (MVVM)

- **View:** pantallas Jetpack Compose y navegación; capturan acciones del usuario y representan estados.
- **ViewModel:** administra el estado de pantalla y coordina operaciones asíncronas.
- **Repository:** organiza el acceso local mediante Room y remoto mediante Retrofit.
- **Domain:** reglas de validación, progreso, QR y recompensas.
- **Platform:** integración con cámara, ubicación, archivos, ML Kit y funciones Android.

En backend se conserva la separación `Controller → Service → Repository → H2`. El Gateway y Eureka no necesitan bases de datos de negocio propias.

## Estructura del repositorio

```text
AprendoIAJugandoSantiago/
├── android-app/
│   ├── app/
│   │   ├── src/main/java/cl/triskeledu/aprendoia/
│   │   │   ├── data/local/
│   │   │   ├── data/remote/
│   │   │   ├── data/repository/
│   │   │   ├── domain/
│   │   │   ├── platform/
│   │   │   └── ui/
│   │   │       ├── screen/
│   │   │       ├── viewmodel/
│   │   │       └── navigation/
│   │   ├── src/test/              # Pruebas JVM
│   │   ├── src/androidTest/       # Pruebas instrumentadas
│   │   └── build.gradle.kts
│   ├── QR_PRUEBA/
│   ├── gradle/
│   ├── gradle.properties
│   ├── gradlew.bat
│   └── settings.gradle.kts
├── backend/
│   ├── retos-service/
│   ├── selfies-service/
│   ├── progreso-service/
│   ├── eureka-server/
│   └── api-gateway/
├── documentacion/
├── pruebas/
│   └── prueba-integracion.ps1
├── comprobar-entorno.ps1
├── preparar-backend.ps1
├── iniciar-backend.ps1
├── comprobar-backend.ps1
├── preparar-android.ps1
├── EMPEZAR_AQUI.md
└── README.md
```

Cada componente del backend contiene su propio `pom.xml` y sus fuentes y configuración en `src/main/`.

## Instalación y ejecución

### 1. Requisitos

- JDK 17 y Maven 3.9+ disponibles en el PATH.
- Android Studio con SDK 35, herramientas de plataforma (ADB) y dispositivo Android 8.0 o superior (`minSdk 26`).
- Windows PowerShell para los scripts incluidos.
- Conexión a Internet para la primera descarga de dependencias y para las APIs externas.
- Puertos locales 8761, 8080, 8081, 8082 y 8083 disponibles.
- No se requiere instalar PostgreSQL ni MySQL: los tres servicios de negocio utilizan H2.

Descomprimir la versión integrada en una carpeta nueva. Abrir PowerShell en la raíz, donde se encuentra este README. Comprobar los requisitos:

```powershell
java -version
mvn -v
powershell -ExecutionPolicy Bypass -File .\comprobar-entorno.ps1
```

### 2. Compilar y probar el backend

Con las instancias anteriores detenidas, ejecutar:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1
```

El script ejecuta `mvn clean verify` individualmente en las cinco aplicaciones, genera los paquetes y los informes JaCoCo. Para compilar sin pruebas se puede utilizar `-SoloCompilar`, pero no se debe presentar esa ejecución como una validación de calidad.

### 3. Iniciar las cinco aplicaciones

```powershell
powershell -ExecutionPolicy Bypass -File .\iniciar-backend.ps1
```

El script inicia Eureka primero, genera o reutiliza una clave interna de sesión (`APP_INTERNAL_SECRET`) y abre consolas para progreso, selfies, retos y Gateway. Mantener las ventanas abiertas mientras se utiliza Android. No ejecutar una segunda instancia en los mismos puertos.

```powershell
powershell -ExecutionPolicy Bypass -File .\comprobar-backend.ps1
```

Si el registro de instancias no aparece inmediatamente, revisar los logs y repetir el comprobador cuando se haya actualizado Eureka y la caché de descubrimiento.

### 4. Comprobar Eureka y Gateway

En [http://localhost:8761/](http://localhost:8761/) deben aparecer cuatro aplicaciones en estado `UP`:

- `APRENDO-IA-RETOS`
- `APRENDO-IA-SELFIES`
- `APRENDO-IA-PROGRESO`
- `APRENDO-IA-GATEWAY`

Eureka no se registra a sí mismo en la configuración de esta aplicación.

| Comprobación desde el PC | URL |
|---|---|
| Salud Gateway | [http://localhost:8083/api/salud](http://localhost:8083/api/salud) |
| Salud Retos | [http://localhost:8083/api/salud/retos](http://localhost:8083/api/salud/retos) |
| Salud Selfies | [http://localhost:8083/api/salud/selfies](http://localhost:8083/api/salud/selfies) |
| Salud Progreso | [http://localhost:8083/api/salud/progreso](http://localhost:8083/api/salud/progreso) |
| Listado de retos | [http://localhost:8083/api/retos](http://localhost:8083/api/retos) |

Las cuatro rutas de salud deben devolver `estado: ok`. El listado de retos devuelve JSON. Los endpoints privados de selfies y progreso necesitan una credencial de propietario.

### 5. Detener o reiniciar servicios

Detener cada proceso mediante `Ctrl + C` en su consola. Para reiniciar un servicio individual, ejecutar en su misma ventana:

```powershell
mvn spring-boot:run
```

En selfies y progreso es importante conservar la misma clave interna durante la sesión. No borrar los archivos de H2 al reiniciar.

## Configuración de Android y conexión al backend

Abrir **solo la carpeta `android-app/`** desde `File → Open` en Android Studio. No abrir la raíz que contiene el backend, pues Android Studio no reconocerá el módulo `app` como proyecto Gradle Android. Seleccionar JDK 17, instalar SDK 35 y sincronizar Gradle.

La propiedad `aprendoApiHost` se encuentra en `android-app/gradle.properties`. El valor se compila como `BuildConfig.GATEWAY_BASE_URL`; Android comparte una instancia Retrofit para los tres servicios propios. Open-Meteo mantiene su URL HTTPS independiente.

### Emulador

```properties
aprendoApiHost=10.0.2.2
```

Gateway: `http://10.0.2.2:8083/`. Seleccionar el emulador y presionar Run.

### Celular físico mediante Wi-Fi

1. Conectar el computador y el teléfono a la misma red privada.
2. Ejecutar `ipconfig` y localizar la IPv4 del adaptador activo.
3. Cambiar `aprendoApiHost` por la IPv4 real del computador (no fijar una IP de ejemplo permanentemente).
4. Si es necesario y se cuenta con autorización, permitir TCP 8083 para la red privada en el firewall de Windows, desde PowerShell como administrador:

```powershell
New-NetFirewallRule -DisplayName "Aprendo IA Gateway" -Direction Inbound -Protocol TCP -LocalPort 8083 -Action Allow -Profile Private -RemoteAddress LocalSubnet
```

5. Comprobar en el navegador del teléfono `http://IP_DEL_PC:8083/api/salud`.
6. Activar depuración USB para instalar desde Android Studio, autorizar el PC, sincronizar Gradle y ejecutar en el dispositivo físico.

No abrir los puertos 8080–8082 ni 8761 al teléfono; solo se necesita el Gateway. No habilitar redirección de puertos en el router.

### Celular físico mediante USB (ADB Reverse)

Alternativa útil para la defensa técnica, cuando la red Wi-Fi restringe la comunicación entre dispositivos:

```powershell
adb devices
adb reverse tcp:8083 tcp:8083
```

Si hay varios dispositivos conectados, seleccionar el teléfono con `adb -s SERIAL reverse tcp:8083 tcp:8083`.

```properties
aprendoApiHost=127.0.0.1
```

Sincronizar y reinstalar la aplicación. Mantener el túnel activo y el backend encendido. Se puede usar opcionalmente `aprendoGatewayBaseUrl` para definir la URL completa, terminada en `/`. Esta configuración no cambia en caliente; requiere recompilar.

## API REST

Base de las solicitudes desde el computador: `http://localhost:8083`. Las rutas de negocio conservan sus métodos y cuerpos al pasar por el Gateway.

### Retos educativos

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/retos` | Listar retos. |
| GET | `/api/retos/{id}` | Obtener un reto. |
| POST | `/api/retos` | Crear un reto. |
| PUT | `/api/retos/{id}` | Actualizar un reto. |
| DELETE | `/api/retos/{id}` | Eliminar un reto. |

Ejemplo de creación mediante PowerShell (solo sobre datos de prueba):

```powershell
$body = @{
    titulo = 'Aprender IA'
    descripcion = 'Descubrir una cápsula mediante QR'
    lugar = 'Plaza de Armas'
    completado = $false
} | ConvertTo-Json

Invoke-RestMethod 'http://localhost:8083/api/retos' -Method Post -ContentType 'application/json' -Body $body
```

### Evidencias fotográficas

Estas operaciones requieren `Authorization: Bearer <token>` del propietario.

| Método | Endpoint | Función |
|---|---|---|
| POST | `/api/selfies` | Cargar una fotografía mediante `multipart/form-data` con campos `pointId` y `photo`. |
| GET | `/api/selfies` | Listar las evidencias del propietario autenticado. |
| GET | `/api/selfies/{id}` | Consultar metadatos por UUID. |
| GET | `/api/selfies/{id}/foto` | Descargar la imagen JPEG. |
| DELETE | `/api/selfies/{id}` | Eliminar los bytes de la evidencia, conservando el registro histórico necesario para deduplicación. |

Conocer el UUID no autoriza el acceso a una fotografía. La recuperación se puede realizar desde la pantalla de progreso en Android sin extraer ni compartir la credencial.

### Progreso y recompensas

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/progreso` | Consultar resumen e historial del propietario. |
| POST | `/api/progreso/qr` | Registrar descubrimiento válido (`pointId`, `code`). |
| POST | `/api/progreso/video` | Registrar visualización (`pointId`, `code`). |

La API de progreso requiere la credencial del propietario. Android no decide ni envía la cantidad de puntos a conceder.

### Endpoints internos (no publicados en Gateway)

| Método | Endpoint en Progreso Service | Función |
|---|---|---|
| GET | `/internal/qr/{owner}/{point}` | Comprobar descubrimiento QR previo. |
| POST | `/internal/selfies` | Registrar el bono de selfie por evidencia. |

Solo se utilizan entre servicios con `X-Internal-Key`. El Gateway elimina esa cabecera de solicitudes externas y no define rutas para `/internal/**`.

## Selfies, persistencia y recompensas

### Flujo de la fotografía

```mermaid
sequenceDiagram
    actor J as Jugador
    participant A as Android
    participant G as Gateway
    participant S as Selfies Service
    participant D as H2 selfies
    participant P as Progreso Service
    participant H as H2 progreso
    J->>A: Captura rostro y QR
    A->>A: Valida con ML Kit
    A->>G: POST /api/selfies (multipart + Bearer)
    G->>S: Enruta por Eureka
    S->>S: Valida formato, tamaño y QR
    S->>P: Verifica descubrimiento previo
    P->>H: Consulta evento QR
    P-->>S: Elegibilidad confirmada
    S->>D: Persiste UUID, metadatos y JPEG BLOB
    S->>P: Solicita recompensa (clave interna)
    P->>H: Registra premio idempotente
    P-->>S: Confirmación
    S->>D: Marca evidencia premiada
    S-->>G: Evidencia y confirmación
    G-->>A: Respuesta
    A->>A: Actualiza Room una sola vez
    A-->>J: Resultado y puntaje
```

### Reglas de recompensa

| Actividad | Puntos | Condición |
|---|---:|---|
| Primer descubrimiento QR | 10 | Código y lugar válidos, una vez por propietario/lugar. |
| Video | 0 | Registra visualización sin puntos adicionales. |
| Selfie válida | 100 | Lugar turístico, QR previo y evidencia aceptada por el servidor; una vez por propietario/lugar. |
| Repetir QR o selfie | 0 adicionales | Los registros únicos evitan duplicaciones. |

Un jugador nuevo que descubre un único QR y obtiene su primera selfie válida debe acumular **110 puntos**, sin otras actividades. El servidor calcula los puntos y las restricciones únicas de `progress_event` y `selfie` respaldan la idempotencia. Room confirma el nuevo bono solo después de la respuesta de servidor; una caída puede dejar una evidencia remota pendiente que se recupera al reintentar. No existe una transacción distribuida entre servicios.

### Bases de datos

| Servicio | Archivo persistente (generado al ejecutar desde su carpeta) | Información |
|---|---|---|
| Retos | `backend/retos-service/data/retosdb.mv.db` | Retos educativos. |
| Selfies | `backend/selfies-service/data/selfies.mv.db` | Metadatos y fotografía JPEG en una columna BLOB. |
| Progreso | `backend/progreso-service/data/progreso.mv.db` | Eventos de progreso y recompensas. |
| Android | `aprendo_ia.sqlite` en el almacenamiento privado de la aplicación | Perfiles, descubrimientos, preferencias, historial y recompensas locales. |

La migración Room `9 → 10` añade el vínculo remoto `remoteId` a las recompensas de selfies y conserva las migraciones anteriores. Las fotografías antiguas no se suben automáticamente: requieren una acción del jugador. Su sincronización no debe volver a sumar un bono que ya estaba en Room.

### Consultar el UUID y almacenamiento de una selfie en H2

El servicio de selfies almacena la imagen completa, no solamente su ruta. Para comprobarlo en una demostración local, abrir `backend/selfies-service/src/main/resources/application.properties` y habilitar temporalmente:

```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.h2.console.settings.web-allow-others=false
```

Reiniciar exclusivamente el servicio de selfies en su consola. Desde el PC acceder a [http://localhost:8081/h2-console](http://localhost:8081/h2-console) con:

| Campo | Valor |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/selfies;DB_CLOSE_ON_EXIT=FALSE` |
| User Name | `sa` |
| Password | Vacía por defecto; si se configuró `DB_PASSWORD`, usar ese valor. |

La tabla `SELFIE` tiene las columnas `ID`, `OWNER`, `POINT_ID`, `MIME`, `PHOTO`, `CREATED_AT`, `AWARDED` y `DELETED`. Para demostrar el almacenamiento sin volcar imágenes ni identificadores de propietarios, ejecutar:

```sql
SELECT ID, POINT_ID, MIME,
       OCTET_LENGTH(PHOTO) AS TAMANO_BYTES,
       CREATED_AT, AWARDED
FROM SELFIE
WHERE DELETED = FALSE;
```

Un tamaño positivo indica que hay bytes almacenados. El UUID se puede relacionar con el registro en la API; para demostrar que el contenido es una fotografía recuperable, utilizar **Mi puntaje y progreso → Sincronizar y consultar servidor → Ver foto del servidor**. Reiniciar el backend y repetir la consulta permite comprobar persistencia.

Al terminar, devolver `spring.h2.console.enabled=false` y reiniciar. Mantener las bases de datos y fotografías fuera del repositorio público.

## Pruebas y cobertura JaCoCo

### Backend

Desde la raíz, con los servicios detenidos:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1
```

Cada aplicación ejecuta Maven de forma independiente. Informes de pruebas: `target/surefire-reports/`; informe de cobertura: `target/site/jacoco/index.html` dentro de cada componente. No sumar porcentajes de módulos.

### Integración real

Con Eureka, Gateway y los tres microservicios funcionando:

```powershell
powershell -ExecutionPolicy Bypass -File .\pruebas\prueba-integracion.ps1
```

El script comprueba registro de clientes, salud, CRUD, eventos QR/video, carga y descarga multipart a través del Gateway, duplicados, archivo inválido, autorización y eliminación de la evidencia. Utiliza un QR sintético sin rostro; no reemplaza la prueba manual de ML Kit. Ejecutarlo sobre datos de laboratorio: deja historial de progreso de prueba.

### Android: pruebas JVM e instrumentadas

Abrir la terminal dentro de `android-app/`:

```powershell
.\gradlew.bat testDebugUnitTest
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Las instrumentadas requieren un emulador o celular autorizado. Informes:

| Suite | Ubicación relativa a `android-app/` |
|---|---|
| Unitarias | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Instrumentadas | `app/build/reports/androidTests/connected/` |

El proyecto incluye pruebas de reglas de negocio, ViewModels, repositorios, validación, persistencia, sincronización, errores de red, recuperación de fotos y UI.

### Requisito obligatorio: mínimo 80 % de cobertura Android

El criterio configurado es **cobertura de instrucciones (`INSTRUCTION`)** en los paquetes `domain`, `data/repository` y `ui/viewmodel`, combinando pruebas JVM e instrumentadas. Se conserva el alcance de lógica utilizado anteriormente. Si la rúbrica exige todo el código, líneas o ramas, adaptar la medición a ese criterio.

Con el dispositivo conectado:

```powershell
.\gradlew.bat clean
.\gradlew.bat :app:verificarCobertura80
```

La tarea depende del informe combinado, requiere datos `.exec` y `.ec`, lee el contador de instrucciones del XML y falla si el valor real es inferior al 80 % (sin redondear para aprobar). Alternativa desde la raíz:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-android.ps1 -Instrumentadas
```

Informes generados:

- HTML: `android-app/app/build/reports/jacoco/logicaCombinada/html/index.html`
- XML: `android-app/app/build/reports/jacoco/logicaCombinada/report.xml`

**Cobertura = instrucciones ejecutadas / instrucciones totales × 100.** El porcentaje de tests aprobados no equivale al porcentaje de código cubierto. Revisar la fila `Total` del informe. Si no se alcanza el objetivo, agregar pruebas con aserciones relevantes a las clases con mayor número de instrucciones sin cubrir y repetir la medición limpia.

Para exigir adicionalmente el 80 % de instrucciones en cada microservicio de negocio (si lo solicita el docente), desde la raíz y con los servicios detenidos:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-backend.ps1 -Cobertura80
```

Eureka y Gateway generan sus propios informes sin umbral obligatorio configurado. Los informes históricos de la EP4 no acreditan esta versión.

### Pruebas funcionales de aceptación

| Caso | Resultado esperado |
|---|---|
| Registro, inicio de sesión y roles | Acceso y permisos locales conservados. |
| Mapa, ubicación, QR, videos y clima | Funcionalidades anteriores disponibles. |
| CRUD de retos desde Android | Cambios consultables a través de Gateway. |
| QR válido y selfie con rostro | 10 + 100 puntos para un jugador nuevo. |
| Selfie sin rostro o QR incorrecto | Rechazo antes de conceder el premio. |
| Selfie duplicada | Sin recompensa adicional. |
| Corte de conexión durante una nueva selfie | Sin nuevo bono local antes de confirmación; posibilidad de reintento. |
| Recuperación autorizada de foto | Imagen JPEG disponible desde el servidor. |
| Acceso anónimo / otro propietario | Rechazo (401 / 404 según el caso). |
| Eliminación de evidencia | Foto remota inaccesible; premio histórico conservado. |
| Reinicio de backend | Datos persistentes disponibles. |
| Ejecución en celular físico | Comunicación de negocio por el puerto 8083. |

## Generación del APK firmado

Generar el APK de distribución después de corregir los defectos críticos y ejecutar las pruebas. Verificar primero la URL del Gateway: quedará incorporada al APK.

1. Abrir `android-app/` en Android Studio y sincronizar Gradle.
2. Seleccionar **Build → Generate Signed Bundle / APK** (el nombre puede variar ligeramente según la versión).
3. Elegir **APK**, módulo `app` y continuar.
4. Usar `Choose existing` para seleccionar la clave anterior o `Create new` para generar una nueva clave `.jks` con alias y contraseña propios. Guardar la clave fuera del repositorio.
5. Seleccionar `release` y las opciones de firma disponibles; generar el APK.
6. Usar `Locate` para encontrarlo. Rutas habituales: `android-app/app/release/app-release.apk` o `android-app/app/build/outputs/apk/release/app-release.apk`.
7. Verificar la firma con `apksigner` de Android SDK Build Tools e instalar en el dispositivo de prueba:

```powershell
apksigner verify --verbose --print-certs "RUTA_DEL_APK"
adb install -r "RUTA_DEL_APK"
```

Si las herramientas no están en PATH, utilizar sus rutas completas dentro del SDK. Una firma nueva es válida para la entrega académica, pero no permite actualizar una instalación firmada con otra clave (incluida la firma debug). No desinstalar sin considerar la pérdida de Room y las credenciales locales: los datos remotos pueden permanecer sin posibilidad de acceso desde la nueva instalación.

El APK firmado **no contiene los microservicios**. El computador debe ejecutar el backend y estar accesible desde la dirección configurada al compilar. Probar también la variante release, no solo debug.

## Seguridad y limitaciones

- La credencial de acceso a selfies y progreso es aleatoria por jugador e instalación; el backend deriva el propietario mediante SHA-256. No se envía la contraseña local ni se utiliza un sistema centralizado de identidad.
- Las operaciones de fotografía se filtran por propietario. No se exponen archivos estáticos públicos ni se utilizan nombres de archivo suministrados por el cliente para almacenar imágenes.
- Se admite JPEG/PNG válido de hasta 8 MiB, con límites de dimensiones; ZXing comprueba el QR en el servidor y la imagen se recodifica a JPEG sin EXIF. Android utiliza ML Kit para verificar rostro y QR.
- La detección facial no se ejecuta independientemente en el backend. Los QR académicos se pueden reproducir; el sistema no verifica identidad ni presencia física real. No es un mecanismo antifraude de producción.
- Los endpoints internos requieren una clave compartida de sesión. Por defecto los servicios de negocio y Eureka escuchan en loopback; Gateway escucha en la LAN. No se debe publicar el sistema a Internet.
- Las solicitudes del entorno académico utilizan HTTP. Para producción se necesitarían HTTPS, autenticación de cuentas, autorización por rol, protección de credenciales, políticas de retención, cifrado y controles antiabuso. El CRUD de retos original no incorpora autenticación de backend.
- No subir `.jks`, `keystore.properties`, `.env`, tokens, contraseñas, archivos de bases de datos H2, fotografías de usuarios, logs privados ni artefactos de compilación a GitHub. El `.gitignore` incluido excluye estas categorías de archivos locales comunes. Revisar `git status` antes de cada commit.
- La eliminación remota de una imagen no elimina automáticamente la copia local ni la recompensa histórica, y no garantiza borrado forense de copias de seguridad. El acceso a evidencias antiguas depende de conservar las credenciales locales.

## Gestión del proyecto y evidencias

La planificación y seguimiento se realizan mediante Kanban en Trello: [**Aprendo IA Jugando en Santiago**](https://trello.com/b/24KyexRk/aprendo-ia-jugando-en-santiago).

Organización propuesta: Pendientes, En proceso, En pruebas y Completado. Las tarjetas deben reflejar el trabajo real: arquitectura, microservicios, Eureka, Gateway, integración Android, persistencia de selfies, JaCoCo, APK y documentación. Cada tarjeta puede incluir responsables, checklist, commits vinculados, fecha y evidencia de aceptación. Separar implementación de validación.

### Evidencias para la defensa

| Evidencia | Qué demuestra |
|---|---|
| Terminal Maven `BUILD SUCCESS` | Compilación y pruebas de los cinco proyectos. |
| Eureka con cuatro registros UP | Registro y descubrimiento de instancias. |
| Gateway y listado de retos en 8083 | Enrutamiento de las solicitudes. |
| CRUD desde Android | Comunicación Retrofit y persistencia. |
| Selfie y UUID/tamaño en H2 | Almacenamiento de bytes en el backend. |
| Recuperación de fotografía en Android | Consulta remota autorizada. |
| Puntajes antes/después y reintento | Prevención de duplicados. |
| Informes JVM e instrumentados | Ejecución real de las pruebas. |
| Fila Total JaCoCo y salida de Gradle | Cumplimiento del umbral de cobertura. |
| APK release instalado y verificación de firma | Distribución de la aplicación firmada. |
| Trello y GitHub | Gestión de tareas y trazabilidad de cambios. |

Utilizar datos de prueba y ocultar credenciales y fotografías personales en evidencias públicas. No publicar resultados simulados como resultados de ejecución.

### Evidencia Firma APK
<img width="667" height="761" alt="image" src="https://github.com/user-attachments/assets/15214849-36dd-41f7-add1-38e813d3299d" />
<img width="688" height="665" alt="image" src="https://github.com/user-attachments/assets/1fe1b9dd-c536-49cb-ae3e-35406668d0dd" />
<img width="522" height="255" alt="image" src="https://github.com/user-attachments/assets/18266714-eca1-422d-93bc-353ba87525cd" />


### Control de versiones

Usar `git status`, revisar cambios y realizar commits descriptivos. Ejemplos de mensajes de commits: `feat: integrar Eureka y API Gateway`, `feat: persistir selfies en H2`, `test: ampliar cobertura de sincronización`, `fix: corregir estado de error en RetosOnlineViewModel`, `docs: actualizar README y guía de instalación`. Son ejemplos, no commits que se afirme haber publicado.

## Solución de problemas

| Problema | Acción recomendada |
|---|---|
| No se reconoce `mvn` o Java | Comprobar JDK 17, Maven, JAVA_HOME y PATH. |
| Puerto ocupado | Ejecutar `Get-NetTCPConnection -LocalPort 8080,8081,8082,8083,8761 -State Listen` y revisar el proceso antes de detenerlo. |
| Eureka no muestra una aplicación | Revisar logs, puerto 8761, nombre de servicio y configuración `EUREKA_URL`. |
| Gateway devuelve 503 | Verificar que el destino esté iniciado y registrado; esperar actualización del registro/caché. |
| Gateway responde pero Android no conecta | Revisar `aprendoApiHost`, sincronización, instalación, firewall y red LAN/ADB. |
| GET de selfies devuelve 401 o 404 | Usar la credencial del propietario; el UUID por sí solo no otorga acceso. |
| Selfie rechazada | Revisar rostro, QR correcto, calidad, lugar turístico, QR previo y tamaño. |
| La opción de APK aparece deshabilitada | Abrir `android-app/`, no la raíz de la copia integrada; sincronizar Gradle. |
| `ProgressScreen` no reconoce parámetros de recuperación | Usar la versión corregida con `linkedPoints`, `recovering` y `onRecoverPhoto` en la firma del composable. |
| `falloServidorMuestraError` falla en JVM | Aplicar la corrección de `RetosOnlineViewModel.kt`: reemplazar el `android.util.Log.e` del manejo de error por `java.util.logging.Logger` compatible con JVM y ejecutar nuevamente la prueba. |
| JaCoCo no encuentra `.ec` | Iniciar un dispositivo autorizado y ejecutar las instrumentadas mediante la tarea combinada. |
| Cobertura menor que 80 % | Consultar clases no cubiertas, ampliar casos útiles y repetir la verificación limpia. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Comprobar la firma del APK anterior; no desinstalar sin considerar los datos locales. |

## Documentación complementaria

| Documento | Contenido |
|---|---|
| [EMPEZAR_AQUI.md](EMPEZAR_AQUI.md) | Inicio rápido. |
| [01_INSTALACION.md](documentacion/01_INSTALACION.md) | Requisitos y arranque backend. |
| [02_ANDROID.md](documentacion/02_ANDROID.md) | Manual Android y configuración de red. |
| [03_PRUEBAS.md](documentacion/03_PRUEBAS.md) | Procedimientos de prueba. |
| [04_DEFENSA.md](documentacion/04_DEFENSA.md) | Explicación técnica del proyecto. |
| [05_SEGURIDAD.md](documentacion/05_SEGURIDAD.md) | Seguridad y limitaciones. |
| [06_CAMBIOS.md](documentacion/06_CAMBIOS.md) | Registro de modificaciones. |
| [07_CHECKLIST_ENTREGA.md](documentacion/07_CHECKLIST_ENTREGA.md) | Casos de aceptación y evidencias. |
| [08_SOLUCION_ERRORES.md](documentacion/08_SOLUCION_ERRORES.md) | Diagnóstico de errores. |
| [09_GUION_DEFENSA.md](documentacion/09_GUION_DEFENSA.md) | Guion de exposición. |
| [10_ARQUITECTURA.md](documentacion/10_ARQUITECTURA.md) | Diagramas de componentes y flujo. |
| [11_COBERTURA_JACOCO_80.md](documentacion/11_COBERTURA_JACOCO_80.md) | Medición y exigencia de cobertura. |

## Estado de validación

Esta documentación describe la implementación de la versión integrada corregida y el requisito adicional JaCoCo. El estado de pruebas debe actualizarse con las evidencias de la ejecución final.

| Actividad | Estado de referencia |
|---|---|
| Tres microservicios, Eureka y Gateway | Implementados. |
| Retrofit, fotografías remotas y progreso | Implementados. |
| Migración Room y control de duplicados | Implementados. |
| Maven verify de las cinco aplicaciones | Ejecución exitosa mostrada en terminal durante las comprobaciones. |
| Pruebas unitarias Android | Último resultado cuantificado comunicado: 165 de 166 aprobadas; se preparó la corrección del test fallido. Registrar el nuevo resultado tras repetirlas. |
| Pruebas instrumentadas | Registrar informe final. |
| Cobertura JaCoCo ≥ 80 % | Umbral configurado; registrar porcentaje real de la versión actual. |
| APK firmado | Registrar generación, certificado y validación de instalación. |
| Validación funcional completa | Completar checklist con resultados y evidencias. |

La meta del 80 % no debe presentarse como cumplida hasta contar con el informe correspondiente de la versión final. Las pruebas ejecutadas y los cambios publicados deben coincidir con la versión entregada.

---

**Aprendo IA Jugando en Santiago** — Proyecto académico DSY1105. Aprendizaje, turismo y tecnología mediante una arquitectura móvil y de microservicios.
