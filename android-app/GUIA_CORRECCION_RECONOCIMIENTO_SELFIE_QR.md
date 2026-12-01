# Corrección: QR en selfie — Aprendo IA Etapa 11

## Qué ocurría

En la selfie, la aplicación debía leer **rostro y QR del mismo lugar en una sola foto**. A diferencia del escáner QR dedicado, donde el código ocupa gran parte de la cámara, en una selfie queda pequeño y puede verse invertido (efecto espejo de la cámara frontal). El QR académico incluye título y URL, por lo que necesita estar nítido.

El validador anterior intentaba decodificar el QR una sola vez sobre toda la imagen. Eso no demostraba que el QR fuera incorrecto: a menudo significaba que el detector no había podido leerlo.

## Mejoras de esta versión

- Se conserva la detección de rostro en ML Kit.
- Se intenta leer el QR en toda la fotografía.
- Si no hay coincidencia, se leen cinco recortes solapados, la fotografía espejo y dos recortes espejo (máximo ocho intentos adicionales).
- Las imágenes grandes se reducen para limitar memoria; se respeta la orientación EXIF de la fotografía.
- La validación distingue: **rostro ausente**, **QR ilegible** y **QR de otro lugar**.
- El QR sigue debiendo coincidir con `pointId`, título, URL y código guardados en Room.
- Los puntos se asignan **solo después** de validar y guardar una fotografía; se mantiene la protección contra duplicados.
- No se modifica Room 8 ni la localización GPS v2.

## Instalación sobre tu versión actual

1. Descomprime el ZIP y abre `AprendoIA_Etapa11` en Android Studio.
2. Copia `gradle/wrapper/gradle-wrapper.jar` desde tu proyecto anterior si aún no se encuentra en esta carpeta.
3. Sincroniza Gradle con internet. Se añadió `androidx.exifinterface:exifinterface:1.3.7`.
4. Ejecuta la app en el Samsung **sin desinstalar** la anterior. Se usa el mismo `applicationId` y `versionCode = 15`.
5. Ingresa con el jugador que haya descubierto un QR turístico y abre su selfie.

## Cómo conseguir una foto que permita detectar ambos elementos

1. Imprime el QR del lugar en papel de tamaño grande, idealmente de **10 a 15 cm de lado**, y mantenlo plano; como alternativa, úsalo en otra pantalla sin reflejos.
2. Sostén el QR al lado de tu rostro, aproximadamente a la **misma distancia** que tu cara de la cámara.
3. Asegúrate de que el QR se vea completo y ocupe una zona grande (idealmente alrededor de un cuarto del ancho de la foto), sin tapar la cara.
4. Usa buena luz, evita movimiento, desenfoque y reflejos. Si usas la cámara frontal en espejo, esta versión también intentará la orientación invertida.
5. Prueba **Elegir fotografía de la galería** después de tomar una foto de alta calidad con la cámara Samsung.

## Interpretar los resultados

| Mensaje | Significado y próximo paso |
|---|---|
| Rostro reconocido, QR no legible | Agranda el QR y asegúrate de que ambas cosas estén enfocadas. |
| Rostro y QR detectados, pero QR no coincide | Vuelve a generar/imprimir el QR publicado de ese lugar desde Admin; podría ser un QR distinto o anterior a una edición del video. |
| QR correcto, sin rostro | Enfoca el rostro de frente y procura que se vea completo. |
| Selfie válida | La aplicación guarda la foto, otorga +100 puntos y registra la bonificación una sola vez. |

## Validaciones hechas / pendientes

La lógica de la aplicación, las migraciones existentes y las verificaciones estructurales pueden comprobarse con `python COMPROBACION_ETAPA11.py`, `python COMPROBACION_GPS_V2.py`, `python COMPROBACION_SELFIE_SAMSUNG.py` y `python COMPROBACION_SELFIE_QR_V2.py`.

**Pendiente de verificar:** compilación completa en Android Studio y reconocimiento real de fotos de los Samsung S22/S25. Las verificaciones locales de código no reemplazan esas pruebas.
