# Corrección de Selfie Turística — Samsung S22 y S25

## Causa probable del error

En la versión anterior se entregaba a la aplicación de cámara externa un URI de MediaStore
con `IS_PENDING=1`. En Android, los elementos pendientes son accesibles para el propietario,
pero no necesariamente para la aplicación de cámara externa, de modo que pueden fallar al
guardar la imagen. No es posible confirmar la causa del cierre de Samsung Cámara sin Logcat.

## Qué se ha modificado

1. `SelfiePhotoStore.kt`: fotografía temporal en `cacheDir` y URI de FileProvider; al
   terminar la validación, copia a MediaStore/Galería y obtiene URI final.
2. `AndroidManifest.xml`: configuración FileProvider para compartir el archivo temporal.
3. `res/xml/selfie_file_paths.xml`: ruta temporal exacta.
4. `SelfieTouristScreen.kt`: permisos explícitos de lectura/escritura para la cámara externa,
   reintentos y selector de fotografía desde galería usando Photo Picker.
5. `SelfieViewModel.kt`: validación ML Kit antes de publicar; si se rechaza una fotografía
   no borra la foto original que se haya seleccionado desde la galería; limpieza de temporales.
6. `versionCode` incrementado para instalarse sobre la versión GPS v2.

## Cómo instalar y probar en Samsung

1. Abrir `AprendoIA_Etapa11` en Android Studio; copiar `gradle-wrapper.jar` de la anterior
   si hiciera falta. Ejecutar sobre la aplicación instalada; **no desinstalar ni borrar datos**.
2. Abrir la app Cámara de Samsung de forma independiente y verificar que tome fotos normalmente.
3. En la aplicación: entrar con un jugador, descubrir QR de un lugar turístico y abrir
   **Tomar selfie turística**.
4. Intentar **Tomar selfie turística**, mostrando rostro y el QR físico correspondiente
   completo, enfocado e iluminado en la misma foto. Si se valida, obtiene +100 puntos una sola vez.
5. Si la app Cámara se cierra de nuevo, abre la cámara del teléfono por separado, toma
   la foto y regresa a la aplicación. Usa **Elegir fotografía de la galería**. Así el
   reconocimiento ML Kit puede comprobar la imagen sin depender de abrir la cámara externa.
6. Un QR distinto, girado en espejo, borroso o muy pequeño no entrega recompensa; no se
   pueden conceder los 100 puntos manualmente sin rostro y QR válido.

## Si todavía falla

Conecta el Samsung a Android Studio, abre **Logcat**, filtra por `SelfieTourist` y busca
`FATAL EXCEPTION`, `SecurityException`, `FileProvider` o `Camera`.
Envía la traza del error (ocultando datos personales y rutas privadas). Si aparece una
ventana del sistema "La cámara dejó de funcionar" antes de volver a la app, también
puede ser relevante la traza del proceso **com.sec.android.app.camera**.

## Seguridad y persistencia

- Room sigue en versión 8: no hay migraciones ni datos de usuarios alterados.
- No se agregan permisos de lectura general de fotos. Photo Picker entrega acceso
  temporal a la imagen seleccionada.
- No se elimina la foto elegida por el usuario si ML Kit rechaza la validación.
- Se mantiene el módulo GPS v2 y las funciones de las etapas 1–11.

## Estado de validación

Pruebas locales de SQLite/Kotlin y controles estructurales superados. **No se ha
compilado ni ejecutado esta versión en Samsung/Android Studio en este entorno.**
