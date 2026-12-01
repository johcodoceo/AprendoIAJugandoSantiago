# Etapa 3 — Escáner QR con CameraX, ML Kit y Room (SQLite)

Este ZIP es **un proyecto completo actualizado**, no solo archivos nuevos. Mantiene las Etapas 1 y 2 e implementa:

- **Pantalla 7: Escáner QR** mediante cámara, CameraX + ML Kit (lector QR integrado, no necesita descargar el modelo de escaneo).
- **Pantalla 8: Resultado del QR**, animación, video asociado y puntos obtenidos.
- Acceso desde el Dashboard (barra inferior y botón) y desde cada detalle del mapa.
- Identificación de contenido QR con **punto, título de video, URL HTTPS y código de demostración**.
- Rechazo visual de códigos desconocidos, manipulados o provenientes de otro punto seleccionado.
- SQLite/Room 3: `qr_contents` (catálogo local), `qr_discoveries` (descubrimientos únicos por jugador).
- Transacción: guardar QR y sumar **10 puntos solo en el primer escaneo**. El mismo jugador nunca vuelve a ganar esos puntos por ese lugar, aunque cierre la app; otro jugador sí puede ganarlos en su propio perfil.
- Dashboard actualizado (puntos, cantidad QR, lugares visitados) y mapa/detalle con estado de descubrimiento.
- GPS corregido: obtiene una ubicación actual en vez de devolver de inmediato cualquier posición histórica y señala si es simulada. Botón **Volver a Santiago**.
- 6 QR de práctica, con imágenes PNG separadas y una lámina para imprimir o mostrar en otra pantalla.

## 1. Abrir en Android Studio

1. **No desinstales la aplicación anterior** ni borres los datos. Conservamos `applicationId = cl.triskeledu.aprendoia`.
2. Descomprime el ZIP, carpeta raíz **`AprendoIA_Etapa3`**.
3. Copia **`gradle/wrapper/gradle-wrapper.jar`** de tu proyecto de Etapa 2 (el que ya te funciona) a `AprendoIA_Etapa3/gradle/wrapper/`. No se incluye ese binario en el ZIP.
4. Android Studio → **File → Open** → selecciona `AprendoIA_Etapa3`.
5. Sincroniza Gradle con internet. Se descargarán CameraX `1.4.2`, ML Kit barcode `17.3.0` y las bibliotecas anteriores.
6. Presiona **Run** sobre el mismo emulador o teléfono para actualizar la instalación existente. Se ejecutan `MIGRATION_1_2` (si hace falta) y `MIGRATION_2_3`; **no hay migración destructiva**.

**Atención:** para mantener los datos se debe usar el mismo dispositivo, `applicationId` y firma de depuración. En ciertos emuladores al regenerar o cambiar de equipo cambia la firma; si Android rechaza la actualización, NO desinstales sin antes respaldar los datos de la aplicación.

## 2. Probar escaneo QR

1. Inicia sesión como un jugador real registrado (no Admin ni GenCont, ya que el escáner pertenece al rol Cliente).
2. Pulsa **QR** en la barra inferior del Dashboard o ingresa al mapa → selecciona Plaza de Armas → **Ir al escáner QR**.
3. En otro monitor, pantalla o papel abre `QR_PRUEBA/LAMINA_6_QR_PARA_IMPRIMIR.png`.
4. Autoriza la cámara y enfoca el primer código. La primera lectura debe mostrar **+10 puntos**. Puedes abrir el video externo de ejemplo.
5. Vuelve al mapa: Plaza de Armas debe mostrar **QR completado**, y el Dashboard debe mostrar **10 puntos, 1 QR, 1 lugar**.
6. Escanea de nuevo el mismo QR: la pantalla debe mostrar **+0 puntos** y el total debe seguir igual.
7. Escanea un QR diferente: suma otros **10 puntos**.
8. Cierra la app, vuelve a abrirla, inicia sesión y verifica que el puntaje se conservó.
9. Inicia otro jugador: los primeros escaneos deben dar puntos en ese perfil **sin modificar el anterior**.
10. Prueba escanear otro QR público (distinto al conjunto de práctica): debe mostrar **código no compatible** y permitir reintentar.

**Prueba del QR de un lugar concreto:** si entraste al escáner desde *Plaza de Armas*, escanear el código de *La Moneda* será rechazado, para evitar que se registre un punto distinto al elegido. Desde Dashboard → QR se admite cualquiera de los seis.

**En Android Emulator:** abre Device Manager → Edit AVD → Camera (elige Webcam0 u otra cámara disponible). Para escanear la lámina, es más sencillo probar con **un teléfono físico** apuntando a una pantalla. Un emulador sin cámara operativa puede mostrar vista negra.

## 3. Resolver “Mi ubicación” lejos de Santiago

1. En **Android Emulator → Extended Controls (⋮) → Location**, busca Santiago o escribe: latitud `-33.4489`, longitud `-70.6693`.
2. Aplica la ubicación virtual, regresa a Mapa y pulsa **Mi ubicación**. El mapa centra el lugar reportado por Android, no presupone que estés en Santiago.
3. La app ahora muestra coordenadas y precisión aproximada (y texto **simulada** cuando Android marca el GPS como mock).
4. Si llegas a otro país o quieres volver a ver la ciudad, pulsa **Volver a Santiago**.
5. Si aún da posición equivocada, confirma que en el emulador quedó aplicada la ubicación. En teléfono real activa ubicación precisa y verifica el GPS con otra app; no uses un punto simulado si deseas conocer la ubicación real.

## 4. Base de datos y arquitectura

```text
QrScannerScreen / QrResultScreen (Compose)
         ↓
QrViewModel (ViewModel + StateFlow)
         ↓
QrRepository (validación, Room.withTransaction)
         ↓
QrDao + AppDatabase (Room/SQLite v3)
         ↓
qr_contents  /  qr_discoveries  /  players
```

- `data/local/Migrations.kt`: la migración 2→3 agrega 2 tablas **sin borrar `players` ni `map_points`**.
- `QrDiscoveryEntity`: PK compuesta `(playerId, pointId)` e índices. Evita códigos duplicados por jugador incluso si se escanean simultáneamente.
- El puntaje de 10 se actualiza *dentro de la misma transacción* que guarda el QR. Si falla la actualización, se deshace el registro.
- Las claves foráneas aseguran que al eliminar un jugador se eliminen sus QR, no los de otros.
- `domain/QrPayloadParser.kt`: validación de estructura JSON de código QR.
- `domain/QrContentRules.kt`: la coincidencia debe ser exacta con el catálogo local (no se aceptan URLs arbitrarias).
- `platform/DeviceLocation.kt`: solicita posición reciente solo con permiso y sin rastreo en segundo plano.
- El QR JSON incluye: `type`, `version`, `pointId`, `videoTitle`, `videoUrl`, `code`.

## 5. Límites de esta etapa

- Los **códigos QR son ficticios de práctica**: no se han instalado físicamente en Santiago ni se verifica cercanía GPS. La bonificación de selfie (+100) sigue pendiente.
- Los **videos externos** provienen del canal educativo 3Blue1Brown como **referencias de demostración**, no son los 2 Shorts producidos por el alumnado ni sustituyen los temas asignados por el docente.
- El botón de video los abre temporalmente en navegador/YouTube; **la pantalla 9 con reproducción dentro de la aplicación está pendiente**.
- Los códigos estáticos locales son solo para una evaluación offline; **no son seguros contra copia/falsificación avanzada**. Para producción haría falta firma de códigos o validación del servidor.
- Es necesario realizar pruebas de compilación y cámara en Android Studio: este entorno no dispone de Android SDK/emulador.

## 6. Pruebas, GitHub y Trello

- Menú de Android Studio **Run → Run Tests** o terminal `gradlew.bat testDebugUnitTest` (Windows), si el wrapper fue copiado.
- Pruebas JUnit nuevas: parser y catálogo, junto a las pruebas de Etapas 1 y 2.
- Tras **probar realmente** los cambios, ejemplo de commit: `feat: integra escáner CameraX/ML Kit y lectura QR validada`.
- Segundo commit sugerido para cambios reales y separados: `feat: registra descubrimientos QR y puntajes únicos mediante Room`.
- Trello: registrar dos tarjetas, con integrante asignado y comprobaciones de aceptación (escaneo, duplicado, persistencia, separación por jugador, permisos).

## 7. Próximo bloque

Reproducción de video dentro de app, galería/colección e historial por jugador (pantallas 9 y 11-13), seguido de selfie turística.
