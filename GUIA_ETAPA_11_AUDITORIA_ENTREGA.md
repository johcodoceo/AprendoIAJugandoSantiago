# Guía paso a paso — Etapa 11 (auditoría y preparación EP2)

## Objetivo

Cerrar la **Evaluación Parcial 2** con evidencia de navegación, validaciones, estado, animaciones, persistencia, dos recursos nativos y actividad colaborativa. Esta versión se basa en la Etapa 10, no reemplaza tu trabajo ni borra tus jugadores.

## A. Instalación en Android Studio

1. **Respalda** la carpeta Etapa 10 y conserva el mismo emulador/teléfono.
2. Descomprime el ZIP y abre `AprendoIA_Etapa11` con **File → Open**.
3. Si falta `gradle/wrapper/gradle-wrapper.jar`, copia ese archivo **del proyecto Etapa 10 que te funciona** a `AprendoIA_Etapa11/gradle/wrapper/`.
4. Espera la sincronización de Gradle. Configuración de referencia: JDK 17, `compileSdk 35`, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.9.
5. Prueba en el **mismo dispositivo** con la **misma firma de depuración** y **sin desinstalar** la versión anterior. `applicationId` continúa `cl.triskeledu.aprendoia`.
6. **No se requiere migración nueva**: Room sigue en **versión 8**. El cambio funcional es sólo la visibilidad del catálogo y protección de demos.
7. En Android Studio: **Build → Make Project**. En terminal, con wrapper ya completo:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

En Windows PowerShell usa `./gradlew.bat testDebugUnitTest` y `./gradlew.bat assembleDebug` (o `gradlew.bat`). Si hay errores, revisa la ventana **Build** y guarda el mensaje completo para corregirlo.

## B. Prueba de la corrección de visibilidad (E11)

1. Entra como **GenCont / 123**.
2. En gestión de contenidos crea una cápsula en un lugar nuevo, pero déjala como **BORRADOR**. Si no existe el lugar, créalo previamente con **Admin / 123**.
3. Ingresa como **jugador**. Confirma que ese nuevo lugar **no aparezca todavía como QR disponible en el mapa** y que no aumente el denominador del progreso.
4. Ingresa como **Admin / 123** y publícala. El jugador ahora debe ver ese punto, y el total de lugares disponibles debe actualizarse.
5. Si el jugador descubre ese QR, retíralo desde Admin: el lugar debe permanecer visible para ese jugador como **ya descubierto**. Un jugador distinto, que nunca lo descubrió, no debería verlo como desafío nuevo.
6. Comprueba que Admin y GenCont pueden revisar los datos que les corresponden aunque estén en borrador.
7. Retira una de las **seis cápsulas iniciales**. Debe quedar disponible para editarla sin botón de eliminación definitiva; al reiniciar no debe reaparecer automáticamente como publicada. Publica de nuevo al finalizar la prueba si necesitas el catálogo demo.

## C. Pruebas para presentar ante el docente (capturas sugeridas)

| Prueba | Pasos | Resultado esperado | Evidencia a guardar |
| --- | --- | --- | --- |
| Registro válido | Crear un jugador | Se muestra en selección | Captura usuario registrado |
| Registro inválido | Nombre corto, alias prohibido, clave corta | Mensaje por campo, sin guardar | Captura errores |
| Ingreso incorrecto | Clave equivocada | Mensaje de error | Captura login |
| Roles | Entrar como Admin/GenCont/jugador | Herramientas diferentes | 3 capturas |
| Persistencia | Crear jugador, reiniciar app | Continúa en SQLite | Antes/después |
| Navegación | Inicio → Mapa → Detalle → Inicio | Funciona sin pantallas bloqueadas | Video breve |
| GPS | Permiso aceptado/denegado | Mensajes y ubicación apropiada | Capturas GPS y permisos |
| QR | Escanear por primera vez | +10 puntos | Foto o video |
| QR repetido | Escanear el mismo QR | +0 puntos | Foto o video |
| Dos jugadores | Descubrir QR con usuario A, entrar con B | Sin puntajes ni historial compartidos | Capturas A/B |
| Video | Reproducir y marcar visto | Contador aumenta una sola vez | Captura colección/historial |
| Selfie válida | Capturar rostro + QR del punto | +100 y foto en galería | Capturas, con permiso de participantes |
| Selfie repetida | Intentar mismo punto | +0, sin duplicar | Captura estado |
| Animación | Escaneo y barra de progreso | Retroalimentación fluida | Video breve |
| Notificaciones | QR/video/selfie y permiso | Avisos locales y navegación | Capturas bandeja/sistema |
| Borrador/publicado | GenCont crea, Admin publica, jugador escanea | Respeta roles y visibilidad | Capturas de ambos paneles |

**Nota:** no presentes como realizadas pruebas sin capturas ni ejecución. Conservar los QR demo incluidos en `QR_PRUEBA/` como material de apoyo.

## D. Cómo leer los archivos de auditoría

- `AUDITORIA_RUBRICA_EP2.md`: matriz que cruza los siete indicadores con archivos concretos y lo que falta demostrar.
- `PLAN_GITHUB_TRELLO.md`: propuesta de repositorio, tareas compartidas, ejemplos de commits y condiciones de entrega.
- `COMPROBACION_ETAPA11.py`: verifica rutas/estructura, comportamiento SQL análogo y ejecuta pruebas de regresión existentes.
- `app/src/test/.../CatalogVisibilityTest.kt`: pruebas unitarias puras del filtro de contenidos disponibles.

## E. Condiciones de entrega EP2 para no olvidar

- La rúbrica tiene **20% GitHub/Trello**: un ZIP por sí solo no cubre esa dimensión.
- Repositorio **público** con acceso para docente e integrantes, carpeta del proyecto y `README.md` completo con nombres y pasos; commits técnicos reales de ambos.
- Tablero Trello con actividades repartidas y avance demostrable.
- Entrega **grupal de código fuente en AVA** por un integrante y **activación individual en AVA** con nombre, equipo y aplicación por cada integrante.
- La rúbrica advierte sanción por commits o cambios en el repositorio después del plazo de entrega y antes de la evaluación. Congelen el repositorio en esa ventana.

## F. Pendientes del caso más amplio / EFT

- Integrar notificaciones **push remotas** con Firebase Cloud Messaging y emisor backend si el docente las exige ya, porque hoy sólo hay notificaciones locales.
- Completar y entregar los **dos videos asignados por estudiante** con logo y frase inicial, según el documento de caso; los videos actualmente incluidos como demos no certifican la producción académica.
- Sincronizar ubicaciones y cápsulas entre teléfonos mediante backend cuando corresponda; hoy los datos nuevos son **locales**.
- Considerar autenticación de roles más segura sólo para escenarios distintos de la evaluación, manteniendo las credenciales de demostración pedidas por el docente.
