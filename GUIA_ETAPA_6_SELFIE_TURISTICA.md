# Etapa 6 — Selfie turística y +100 puntos

Proyecto: **Aprendo IA Jugando en Santiago** — DSY1105, Android Studio, Kotlin, Jetpack Compose, MVVM, Room.

## 1. Qué se implementó

- Pantalla **10. Selfie Turística**, accesible desde **Resultado QR**, **Detalle del Punto** y **Colección**.
- La cámara nativa del dispositivo se abre mediante `ActivityResultContracts.TakePicture`.
- Se reserva una imagen JPG en `MediaStore`, ruta `Pictures/AprendoIA` en Android 10+.
- **Validación local con ML Kit**: detecta al menos un rostro y **el QR de ese mismo lugar**, comparando su contenido con el catálogo de QR de Room. No reconoce la identidad de la persona ni prueba presencia geográfica.
- **100 puntos adicionales** por primera selfie verificada de un lugar turístico cuyo QR ya descubrió el jugador activo.
- La foto **válida** queda en la galería y su URI/fecha en Room. Una foto inválida o cancelada no otorga puntos y se elimina de `MediaStore`.
- Un mismo jugador **no puede** recibir 100 puntos más de una vez por ese lugar. Jugadores diferentes tienen bonificaciones independientes.
- Actualización automática del Dashboard, la Colección (etiqueta selfie validada) y el Historial (evento de +100 puntos y filtro Selfies).
- El código de las cuatro etapas anteriores se conserva; no se requiere cambiar ni borrar jugadores, QR ni videos.

## 2. Instalación/actualización de Android Studio

1. Extrae el ZIP y abre `AprendoIA_Etapa6` con **File → Open**.
2. Si falta `gradle/wrapper/gradle-wrapper.jar`, cópialo desde la Etapa 5 (como hiciste en las etapas anteriores).
3. Asegúrate de tener **JDK 17**, SDK Android 35 y conexión a Internet durante la primera sincronización para descargar las nuevas dependencias de ML Kit.
4. Ejecuta **Sync Project with Gradle Files** y luego **Run** en el mismo teléfono o emulador donde tengas la Etapa 5.
5. **No desinstales la app**, no borres el almacenamiento ni cambies `applicationId`. La nueva migración pasa la base de Room de versión **4 a 5**; no es destructiva. `versionCode` ahora es **6**.

## 3. Prueba funcional con la lámina QR incluida

1. Inicia sesión como un **jugador** con puntos iniciales conocidos (ejemplo: 0).
2. Abre el **Escáner QR** y escanea `QR_01_Plaza_de_Armas.png` desde otro dispositivo o una impresión (deberías ganar 10 puntos si es nuevo).
3. Pulsa **Tomar selfie (+100 puntos)** en la pantalla de resultado; también está disponible desde **Colección** y **Detalle de punto**.
4. Concede permisos de cámara cuando Android los solicite. En Android 8 y 9 también se pide permiso de escritura al guardar la foto.
5. Abre la cámara y encuadra **tu rostro y el mismo QR 01** juntos (puedes sujetar la impresión o usar una segunda pantalla). Deben verse ambos completos, legibles y enfocados.
6. Confirma la foto y espera el reconocimiento local. Si el detector de cara o QR no encuentra lo requerido, muestra un error y ofrece reintentar.
7. Si la comprobación es exitosa, el puntaje debe subir **100 puntos adicionales** (por ejemplo, de 10 a 110). En el Dashboard verás `1 selfie`; en Colección figurará `Selfie validada`; en Historial habrá un evento `+100 puntos`.
8. Regresa a la pantalla de selfie de ese mismo lugar. Solo ofrece **Ver foto guardada**; no vuelve a otorgar la bonificación.
9. Cambia de jugador, descubre su QR y repite. Ese jugador podrá obtener su propio premio y su registro será independiente.
10. Cierra y abre la aplicación: puntos y registro de selfie deben persistir.

### Casos negativos importantes

| Prueba | Resultado esperado |
|---|---|
| QR de otro lugar visible en la fotografía | No obtiene 100 puntos |
| Selfie sin rostro detectable | No obtiene 100 puntos |
| Rostro visible pero QR borroso/ausente | No obtiene 100 puntos |
| Intentar premio sin haber descubierto el QR | No permite acceder normalmente; repositorio tampoco otorga puntos |
| Repetir foto para lugar ya premiado | No vuelve a sumar puntos |
| Escanear otro punto no turístico | No muestra opción de selfie turística |
| Cancelar cámara | No suma puntos y descarta la foto pendiente |

### Si el emulador no permite tomar la foto

La cámara virtual de algunos emuladores no entrega fotos de calidad suficiente para reconocer simultáneamente un rostro y un QR. Para esta etapa es preferible un **teléfono Android físico** con cámara y una lámina impresa o una segunda pantalla. Esto prueba realmente los recursos nativos solicitados en la rúbrica.

## 4. Archivos nuevos/actualizados principales

- `data/local/SelfieRewardEntity.kt`: foto, fecha y recompensa con llave compuesta jugador+lugar.
- `data/local/SelfieRewardDao.kt`: consultas Room e inserción sin duplicados.
- `data/local/Migrations.kt`: `MIGRATION_4_5`.
- `data/local/AppDatabase.kt`: versión 5.
- `data/repository/SelfieRepository.kt`: autorización transaccional de la recompensa.
- `platform/SelfiePhotoStore.kt`: grabación con MediaStore y limpieza de imágenes fallidas.
- `platform/SelfiePhotoValidator.kt`: rostro + comparación del QR con el catálogo mediante ML Kit.
- `ui/viewmodel/SelfieViewModel.kt`: gestión de estado y secuencia validar/publicar/registrar.
- `ui/screen/SelfieTouristScreen.kt`: pantalla Compose y permisos mediante Activity Result API.
- `domain/LearningJourney.kt`: incorporación de selfies verificadas en la cronología.
- `data/repository/LearningRepository.kt`: combina los registros del jugador activo.
- `ui/navigation/AprendoIaNavigation.kt`: acceso y protección de la nueva ruta.
- `ui/screen/{DashboardScreen,CollectionScreen,HistoryScreen,MapPointDetailScreen,QrResultScreen}.kt`.

## 5. Seguridad, limitaciones y privacidad

- **Rostro detectado NO es validación de identidad ni prueba de vida.** La etapa realiza una verificación automática básica apropiada para la evaluación, no un sistema antifraude.
- Las imágenes **no se envían a servidores** por el código implementado en esta etapa; se procesan localmente y se guardan en la galería del dispositivo. La configuración propia de respaldo/sincronización de la galería (por ejemplo, un servicio externo) depende del teléfono.
- Al eliminar un jugador se eliminan los registros SQLite asociados por cascada. Las **fotos ya guardadas en la galería permanecen allí** y deben borrarse desde la galería si es necesario.
- Esta etapa no confirma que existan QR reales físicamente en Santiago: se utilizan los seis QR académicos incluidos en `QR_PRUEBA`.
- Las validaciones de rostro/QR pueden fallar si la imagen tiene baja iluminación, rostro pequeño, reflejos, QR mal enfocado o cámara limitada.
- Para producción, el flujo de prueba y las cuentas académicas en duro tendrían que evolucionar; no es un sistema de autenticación seguro para una app pública.

## 6. Validación técnica en este entorno

- `python COMPROBACION_ETAPA6.py`: prueba la estructura SQL de la migración, la unicidad, la separación por jugador, los contadores, los lugares turísticos y el borrado en cascada.
- `app/src/test/.../SelfieRulesTest.kt`: pruebas Kotlin para requisitos de selfie y cronología; ejecútalas con **Run Tests** en Android Studio.
- La lógica Kotlin independiente de Android se compiló y probó localmente.
- **No se generó APK ni se verificó la captura/ML Kit en un dispositivo**, porque este entorno no dispone de Android SDK/emulador.

## 7. GitHub / Trello

Propuesta de commits técnicos, en el orden real de trabajo de cada integrante:

- `feat(db): crear entidad y migracion Room para selfies turisticas`
- `feat(camera): integrar TakePicture y guardado en MediaStore`
- `feat(selfie): validar rostro y QR con ML Kit`
- `feat(rewards): registrar bono unico de 100 puntos por jugador`
- `feat(ui): conectar selfie con mapa, coleccion, dashboard e historial`
- `test(selfie): cubrir reglas y persistencia SQL de recompensas`

Distribuyan tareas en Trello y hagan commits reales desde sus cuentas. Recuerden respetar la fecha de cierre de la evaluación: no editar el repositorio después de entregar.

## 8. Próxima etapa sugerida

Pantalla 12: **Puntaje y Progreso** (vista independiente con bonificaciones separadas) y luego Perfil/Configuración y Notificaciones (pantallas 15 y 14), de acuerdo con prioridades de la rúbrica.
