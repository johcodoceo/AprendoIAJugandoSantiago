# Aprendo IA Jugando en Santiago

**Asignatura:** DSY1105 - Desarrollo de Aplicaciones Móviles
**Evaluación:** Control 3 - Evaluación Parcial 4
**Tecnologías:** Kotlin, Jetpack Compose, Room, Retrofit y Spring Boot
**Integrantes:** [Completar integrantes]
**GitHub Android:** [Agregar enlace]
**GitHub Backend:** [Agregar enlace]
**Trello:** [Agregar enlace]

## 1. Descripción

Aprendo IA Jugando en Santiago es una aplicación móvil educativa que combina aprendizaje sobre inteligencia artificial, exploración urbana y actividades interactivas en lugares de Santiago de Chile.

Los usuarios pueden recorrer un mapa, descubrir códigos QR, consultar cápsulas educativas, registrar actividades, obtener puntos y revisar su progreso.

La aplicación también integra retos remotos mediante un microservicio REST desarrollado con Spring Boot y datos meteorológicos de Open-Meteo.

## 2. Objetivo

Desarrollar una aplicación Android funcional que integre interfaz moderna, persistencia de datos, consumo de servicios REST, arquitectura MVVM, pruebas automatizadas y un APK firmado digitalmente.

## 3. Funcionalidades

- Registro e inicio de sesión de usuarios.
- Edición de perfiles y cambio de contraseña.
- Roles de administrador y creador de contenido.
- Mapa interactivo de Santiago.
- Escaneo de códigos QR.
- Cápsulas educativas en video.
- Selfies turísticas y bonificaciones.
- Puntajes, colección e historial de aprendizaje.
- Notificaciones locales.
- Administración de lugares y cápsulas.
- CRUD de retos remotos.
- Consulta meteorológica mediante Open-Meteo.

## 4. Tecnologías

| Tecnología | Función |
|---|---|
| Kotlin | Lenguaje principal |
| Jetpack Compose | Interfaz de usuario |
| MVVM | Arquitectura de aplicación |
| Room / SQLite | Persistencia local |
| Retrofit | Consumo de APIs REST |
| Spring Boot | Microservicio de retos |
| Open-Meteo | Datos meteorológicos |
| CameraX / ML Kit | Cámara, QR y validación de imágenes |
| osmdroid | Mapa interactivo |
| JUnit / MockK | Pruebas unitarias |
| AndroidX Test | Pruebas instrumentadas |
| JaCoCo | Cobertura de código |
| GitHub / Trello | Control de versiones y planificación |

## 5. Arquitectura

El proyecto organiza sus principales componentes en:

- `ui/screen`: pantallas Compose.
- `ui/viewmodel`: estados y lógica de presentación.
- `domain`: reglas y validaciones de negocio.
- `data/repository`: coordinación del acceso a datos.
- `data/local`: entidades, DAO y Room.
- `data/remote`: interfaces y modelos REST.
- `platform`: servicios del dispositivo.

**Flujo de operaciones remotas:**

Compose → ViewModel → Repository → Retrofit → Spring Boot → Base de datos

## 6. Servicios REST

### Microservicio Spring Boot

La aplicación administra retos mediante las siguientes operaciones:

| Método | Operación |
|---|---|
| GET | Consultar retos |
| POST | Crear reto |
| PUT | Actualizar reto |
| DELETE | Eliminar reto |

**URL base para el emulador:** `http://10.0.2.2:8080/`

Las rutas específicas deben comprobarse en las anotaciones Retrofit de `RetosApi`.

### API externa Open-Meteo

La aplicación utiliza Retrofit para consultar información meteorológica.

**Sitio oficial:** https://open-meteo.com/

La ruta y los parámetros concretos están definidos en la interfaz `ClimaApi`.

## 7. Requisitos

- Android Studio.
- JDK 17.
- Android SDK 35 para compilación.
- Dispositivo Android API 26 o superior.
- Conexión a Internet.
- Backend Spring Boot en ejecución para utilizar el CRUD.

Las pruebas instrumentadas fueron ejecutadas en un emulador Android API 37.

## 8. Ejecución de la aplicación

1. Abrir el proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Iniciar Spring Boot.
4. Encender el emulador.
5. Ejecutar el módulo `app`.
6. Verificar navegación, CRUD y API externa.

Para compilar:

```powershell
.\gradlew.bat :app:assembleDebug
```

Para instalar el APK de depuración:

```powershell
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

La dirección `10.0.2.2` corresponde al computador anfitrión desde un emulador Android. En un dispositivo físico debe configurarse una dirección de red accesible.

## 9. Ejecución del backend

Abrir el proyecto Spring Boot e iniciar su clase principal.

Si contiene Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Verificar que el servicio y su base de datos se encuentren disponibles antes de ejecutar las operaciones CRUD.

## 10. Pruebas automatizadas

### Pruebas JVM

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

### Pruebas instrumentadas

Requieren un emulador encendido y desbloqueado.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Cobertura combinada

```powershell
.\gradlew.bat :app:informeLogicaCombinada
```

**Informe HTML:**

`app/build/reports/jacoco/logicaCombinada/html/index.html`

**Informe XML:**

`app/build/reports/jacoco/logicaCombinada/report.xml`

### Resultados de cobertura

| Paquete | Instrucciones | Ramas |
|---|---:|---:|
| `domain` | 90 % | 69 % |
| `ui.viewmodel` | 85 % | 72 % |
| `data.repository` | 76 % | 54 % |
| **Total combinado** | **84 %** | **65 %** |

**Resultado:** 84 % de instrucciones cubiertas en los paquetes de lógica seleccionados.

El resultado combina pruebas JVM e instrumentadas. No representa la cobertura global de toda la aplicación, porque no incluye pantallas Compose, navegación y otras clases fuera del alcance definido.

## 11. APK firmado

Se generó un APK release firmado digitalmente.

**Nombre del archivo:** `app-release.apk`

Procedimiento general:

1. Build → Generate Signed Bundle / APK.
2. Seleccionar APK.
3. Elegir el archivo de firma `.jks`.
4. Configurar el alias y sus credenciales.
5. Seleccionar `release`.
6. Generar y verificar el APK.

La clave privada de firma y las contraseñas deben mantenerse seguras. No publicar secretos en repositorios públicos.

**Evidencia:** agregar una captura de la generación del APK y de los archivos necesarios, sin revelar contraseñas.

## 12. GitHub y Trello

El proyecto debe contar con evidencia de colaboración real:

- Commits realizados por los integrantes.
- Repositorios de Android y backend.
- Tareas asignadas en Trello.
- Avance y responsables de las actividades.
- Documentación del proceso de desarrollo.

Agregar los enlaces reales en el encabezado del documento.

## 13. Checklist de entrega

- [ ] Aplicación Android funcional.
- [ ] Backend Spring Boot operativo.
- [ ] CRUD remoto comprobado.
- [ ] API externa funcionando.
- [ ] Pruebas JVM exitosas.
- [ ] Pruebas instrumentadas exitosas.
- [ ] Informe combinado JaCoCo del 84 %.
- [ ] APK firmado.
- [ ] Evidencias de GitHub y Trello.
- [ ] README actualizado.
- [ ] Entrega realizada dentro del plazo.

## 14. Estado del proyecto

El proyecto se encuentra preparado como avance funcional de la Evaluación Parcial 4 y como base para la defensa técnica individual de la Evaluación Parcial 5.
