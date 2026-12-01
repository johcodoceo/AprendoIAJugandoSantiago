# Guía de Evidencias y Defensa Técnica

**Proyecto:** Aprendo IA Jugando en Santiago  
**Asignatura:** DSY1105  
**Evaluaciones:** Parcial 4 y Parcial 5

## 1. Objetivo

Organizar las evidencias técnicas del proyecto y preparar la explicación individual de su funcionamiento, arquitectura, integración de datos, pruebas y modificaciones de código.

## 2. Evidencias necesarias

| Código | Evidencia | Qué demuestra |
|---|---|---|
| E01 | App ejecutándose | Interfaz funcional y navegación |
| E02 | Spring Boot iniciado | Microservicio disponible |
| E03 | CRUD remoto | Crear, consultar, actualizar y eliminar |
| E04 | Base de datos backend | Persistencia de los cambios |
| E05 | Open-Meteo | Consumo de API externa con Retrofit |
| E06 | Pruebas JVM | Ejecución sin fallos |
| E07 | Pruebas instrumentadas | Ejecución en emulador |
| E08 | JaCoCo | 84 % de cobertura de instrucciones de lógica |
| E09 | APK firmado | Archivo release y proceso de firma |
| E10 | GitHub | Commits y colaboración |
| E11 | Trello | Planificación, tareas y responsables |

## 3. Cobertura JaCoCo

Resultado registrado del informe combinado:

- Dominio: 90 %.
- ViewModels: 85 %.
- Repositorios: 76 %.
- **Total de instrucciones: 84 %.**
- **Total de ramas: 65 %.**

La medición corresponde a los paquetes `domain`, `ui.viewmodel` y `data.repository`, combinando pruebas JVM e instrumentadas.

El resultado no debe presentarse como cobertura del 84 % de toda la aplicación.

**Evidencia a conservar:**

`app/build/reports/jacoco/logicaCombinada/html/index.html`

También conservar el archivo XML:

`app/build/reports/jacoco/logicaCombinada/report.xml`

## 4. Preparación previa

1. Abrir el proyecto Android en Android Studio.
2. Verificar que Gradle sincronice correctamente.
3. Iniciar el emulador Android API 37.
4. Mantener la pantalla del emulador desbloqueada.
5. Iniciar Spring Boot.
6. Verificar la comunicación con el backend.
7. Probar una operación CRUD completa.
8. Comprobar la consulta de Open-Meteo.
9. Abrir los archivos de arquitectura y pruebas.
10. Verificar las evidencias del APK, GitHub y Trello.

## 5. Plan de defensa de 15 minutos

| Tiempo orientativo | Actividad |
|---|---|
| 0–2 minutos | Presentación e inicio de aplicación |
| 2–4 minutos | Arquitectura MVVM y persistencia |
| 4–6 minutos | Demostración del CRUD |
| 6–7 minutos | Consumo de Open-Meteo |
| 7–9 minutos | Ejecución y explicación de pruebas |
| 9–10 minutos | Informe JaCoCo |
| 10–11 minutos | APK firmado y colaboración |
| 11–15 minutos | Modificación técnica solicitada |

El orden real depende de las indicaciones del docente.

## 6. Preguntas técnicas y respuestas

### ¿Qué es MVVM?

Es una arquitectura que separa la interfaz, la gestión de estado y el acceso a datos. Facilita las pruebas y el mantenimiento del proyecto.

### ¿Cómo funciona el CRUD?

La pantalla Compose utiliza `RetosOnlineViewModel`, que llama al repositorio. El repositorio se comunica mediante Retrofit con Spring Boot, que procesa las operaciones sobre la persistencia del backend.

### ¿Qué diferencia existe entre Room y Spring Boot?

Room administra datos locales del dispositivo. Spring Boot proporciona un servicio REST para gestionar datos remotos.

### ¿Por qué se utiliza Retrofit?

Permite definir peticiones HTTP mediante interfaces Kotlin y convertir las respuestas del servicio a modelos que utiliza la aplicación.

### ¿Para qué se utiliza MockK?

Permite simular dependencias como repositorios y comprobar el comportamiento de los ViewModels sin ejecutar todos los servicios reales.

### ¿Qué mide JaCoCo?

Mide qué instrucciones y ramas del código instrumentado fueron ejecutadas durante las pruebas.

El 84 % obtenido corresponde a instrucciones de los paquetes de lógica incluidos en el informe.

### ¿Qué es una prueba instrumentada?

Es una prueba que utiliza un dispositivo o emulador Android para verificar componentes que requieren el entorno de Android, como Room y las interfaces Compose.

### ¿Qué es un APK firmado?

Es un paquete Android asociado criptográficamente a una clave de firma. Se utiliza para distribuir e instalar una versión de la aplicación.

## 7. Comandos importantes

### Pruebas JVM

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

### Pruebas instrumentadas

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Cobertura combinada

```powershell
.\gradlew.bat :app:informeLogicaCombinada
```

### Compilación

```powershell
.\gradlew.bat :app:assembleDebug
```

## 8. Modificación de código en vivo

Procedimiento recomendado:

1. Identificar qué funcionalidad pide modificar el docente.
2. Ubicar la pantalla Compose.
3. Revisar su ViewModel.
4. Identificar el Repository y el servicio correspondiente.
5. Realizar el cambio sin alterar funcionalidades no relacionadas.
6. Compilar.
7. Ejecutar.
8. Demostrar el cambio.
9. Explicar qué archivo y método fueron modificados.

Practicar cambios pequeños antes de la defensa, como validaciones, mensajes de error y comportamiento de botones.

## 9. Checklist final

- [ ] Sé iniciar Android Studio y Spring Boot.
- [ ] Sé demostrar el CRUD.
- [ ] Puedo explicar Retrofit.
- [ ] Comprendo la diferencia entre Room y el backend.
- [ ] Sé ejecutar pruebas unitarias.
- [ ] Sé ejecutar pruebas instrumentadas.
- [ ] Sé explicar la cobertura del 84 %.
- [ ] Puedo encontrar los principales ViewModels.
- [ ] Sé dónde se encuentra el APK firmado.
- [ ] Puedo demostrar mis commits y tareas de Trello.
- [ ] He practicado una modificación funcional.

## 10. Observaciones

La defensa es individual. Esta guía debe utilizarse para estudiar y ensayar previamente; durante la defensa se deben respetar las restricciones establecidas por el docente.
