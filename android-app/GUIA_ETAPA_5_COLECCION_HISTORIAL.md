# Etapa 5 — Colección de Descubrimientos e Historial de Actividades

## Objetivo

Implementar la **pantalla 11 (Colección)** y la **pantalla 13 (Historial)** descritas en el documento «Aprendo IA Jugando en Santiago». Ambas consultan los registros que ya escriben el escáner y el reproductor de la Etapa 4; no suman puntos ni alteran las tablas.

## 1. Abrir el proyecto

1. Extrae `AprendoIA_Jugando_Santiago_Etapa5_Coleccion_Historial_Compose.zip`.
2. Copia `gradle/wrapper/gradle-wrapper.jar` desde la Etapa 4 que funciona hasta `AprendoIA_Etapa5/gradle/wrapper/`. Este binario oficial no se incluye en el ZIP.
3. En Android Studio selecciona **File → Open → AprendoIA_Etapa5**.
4. Sincroniza Gradle. Usa JDK 17 y SDK 35.
5. Ejecuta sobre **el mismo teléfono/emulador y firma** de la Etapa 4; no desinstales la app ni borres datos.
6. Mantuvimos **Room en versión 4**, porque esta etapa solo lee `qr_discoveries`, `video_watches`, `map_points` y `qr_contents`. No necesita una nueva migración de esquema. `versionCode` sí subió a 5 para identificar la nueva entrega.

## 2. Probar la colección (pantalla 11)

1. Inicia sesión como jugador A.
2. Si aún no hay descubrimientos, escanea uno de los 6 QR de `QR_PRUEBA/` y vuelve al Dashboard.
3. Toca **Colección** en la barra inferior o **Mis descubrimientos** en el Dashboard.
4. Comprueba que aparece una tarjeta con lugar, ilustración de marcador como miniatura, título y tema del video, fecha de escaneo y `+10 puntos`.
5. Toca **Ver video**; debe abrir el reproductor de la Etapa 4. Registra el contenido como visto cuando corresponda y vuelve a Colección.
6. Comprueba que ahora aparece «Video visto». Prueba los filtros **Todos**, **Vistos** y **Turísticos**.
7. Con **Ver lugar** se debe abrir el detalle del punto en el mapa.
8. Sin descubrimientos, debe mostrarse un mensaje y un botón para abrir el escáner.

**Nota:** las miniaturas son ilustraciones locales con ícono, no fotografías tomadas en los puntos. No se afirma que existan QR instalados físicamente.

## 3. Probar el historial (pantalla 13)

1. Desde Colección toca el ícono de historial o **Ver mi historial de actividades**. También se puede acceder desde el Dashboard.
2. Debe haber un evento **QR descubierto** por primer escaneo válido y un evento **Video visto** por cada cápsula registrada como vista.
3. Ambos muestran nombre del lugar, video y fecha/hora local. Los eventos deben aparecer del más reciente al más antiguo.
4. Solo **QR descubierto** muestra `+10 puntos`; un video visto no suma puntos.
5. Prueba los filtros **Todos**, **QR** y **Videos**.
6. Abre un evento QR: debe ir al detalle del lugar. Abre un evento Video: debe ir al reproductor.
7. Repite un QR y un video: no deben aparecer nuevas entradas duplicadas.

## 4. Verificar aislamiento y persistencia

1. Crea dos jugadores A y B. Escanea un QR con A y, opcionalmente, ve su video.
2. Cambia al jugador B: su Colección e Historial deben estar vacíos hasta que descubra sus propios QR.
3. Escanea el mismo QR con B: debe ganar sus 10 puntos de manera independiente.
4. Cierra y vuelve a abrir la aplicación. Los registros de ambos jugadores deben permanecer.
5. Inicia sesión como Administrador y elimina un jugador de prueba: Room eliminará sus descubrimientos y visualizaciones mediante sus claves foráneas con `onDelete = CASCADE`.

## 5. Arquitectura y archivos principales

- `domain/LearningJourney.kt`: modelos puros, unión cronológica y ordenamiento comprobables con pruebas unitarias.
- `data/repository/LearningRepository.kt`: combina cuatro `Flow` de Room filtrados por jugador.
- `ui/viewmodel/LearningViewModel.kt`: sigue el usuario activo y expone `LearningUiState`; cancela observaciones anteriores con `flatMapLatest`.
- `ui/screen/CollectionScreen.kt`: filtros, tarjetas y navegación a videos/lugares.
- `ui/screen/HistoryScreen.kt`: filtros, cronología y navegación contextual.
- `ui/components/PlayerBottomNavigation.kt`: navegación inferior reutilizable.
- `ui/navigation/AprendoIaNavigation.kt`: destinos y callbacks conectados.
- `app/src/test/java/.../LearningJourneyBuilderTest.kt`: pruebas de lógica Kotlin.

## 6. Qué sigue pendiente según el caso

Todavía no existen las **selfies turísticas**, sus bonificaciones de 100 puntos, un registro de fotografía real, ni las notificaciones push. El historial no inventa eventos de estas categorías hasta que se implementen. Tampoco integra aún las 15 pantallas definitivas. Las capturas de QR y reproducción siguen siendo responsabilidad de las etapas anteriores.

## 7. Propuesta de GitHub y Trello

Si trabajan en pareja, creen tarjetas Trello con responsables y evidencia de ambas personas: «Modelo de colección/historial», «Pantallas y navegación», «Pruebas de usuarios múltiples», «Documentación y revisión». Creen commits reales y distribuidos, por ejemplo:

```bash
# Haz el commit cuando tus cambios estén listos y verificados:
git add .
git commit -m "feat(journey): implementar coleccion e historial por jugador"

# En futuros cambios, crea commits separados para pruebas y ajustes de interfaz,
# agregando primero los archivos efectivamente modificados.
```

Los commits anteriores son **ejemplos**; no se han realizado en tu repositorio. No publiques una entrega fuera de plazo ni hagas cambios luego del cierre establecido en la evaluación.

## 8. Validación disponible

`python COMPROBACION_ETAPA5.py` ejecuta reglas SQLite portables; también se compiló y ejecutó el constructor puro de la cronología con `kotlinc`. Esto **no equivale a una compilación Android**. Se debe ejecutar **Build → Make Project** y probar en teléfono/emulador antes de considerar terminada la etapa.
