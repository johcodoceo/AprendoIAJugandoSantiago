# Corrección de cierre de Cámara Samsung — Selfie turística (CameraX)

## Motivo de la intervención

El diálogo Android **«Cámara continúa fallando»** lo muestra la aplicación Cámara del
sistema cuando se cierra inesperadamente. En la versión anterior, la opción de selfie
usaba `ActivityResultContracts.TakePicture`, que delegaba la toma a la Cámara de Samsung.
Eso ocurre ANTES de que ML Kit compruebe si aparecen el rostro y el QR. Sin Logcat
no se puede asegurar la causa exacta del cierre, pero podemos evitar esta integración
externa problemática.

## Cambios

- `ui/screen/SelfieCameraCapture.kt`: cámara interna CameraX vinculada al ciclo de vida.
- `ui/screen/SelfieTouristScreen.kt`: deja de lanzar la Cámara externa, presenta vista previa,
  botón **Capturar foto** y opción **Cambiar cámara**; sigue disponible **Elegir fotografía de la galería**.
- `platform/SelfiePhotoStore.kt`: crea archivo temporal seguro para CameraX; publica en
  galería solo después de validar.
- `platform/SelfiePhotoValidator.kt`: usa una imagen escalada y orientada en su análisis
  principal, para reducir memoria sin omitir la comprobación rostro+QR del lugar.
- `app/build.gradle.kts`: `versionCode 16`. **Room sigue en 8**: no hay migración.

## Instalación

1. Descomprimir ZIP; copiar `gradle/wrapper/gradle-wrapper.jar` del proyecto anterior si
   hace falta.
2. Abrir `AprendoIA_Etapa11` desde **File → Open** en Android Studio.
3. Gradle Sync, compilar y ejecutar **sobre la app existente** (sin desinstalar).
4. Permitir Cámara; entrar con jugador que descubrió un QR de lugar turístico.
5. Abrir **Selfie turística → Abrir cámara integrada**. Aparecerá vista previa en la propia
   pantalla, sin abrir la Cámara externa de Samsung.
6. Mostrar rostro y QR completo dentro del encuadre; pulsar **Capturar foto**.
7. Verificar que ML Kit indique rostro/QR válido o un error específico de reconocimiento.
8. Confirmar que solo una selfie válida guarda foto en galería y suma +100 una única vez.
9. Comprobar que el GPS, mapa, escáner normal, historial y otros jugadores siguen intactos.

## Si todavía se cierra

- Abrir **Cámara de Samsung por separado**, fuera de la aplicación. Si también se cierra,
  es un problema del servicio/app Cámara de Android, no de la validación QR.
- En Android Studio abrir **Logcat** y filtrar por `FATAL EXCEPTION`, `CameraX`,
  `CameraService`, `Camera2CameraImpl` o `SelfieTourist`; copiar la excepción completa.
- Indicar si el cierre ocurre **al abrir la vista previa**, **al pulsar Capturar foto** o
  **durante Comprobando fotografía**. Son fallos distintos.
- Alternativa segura: tomar una foto en la Cámara del teléfono (si funciona) y usar
  **Elegir fotografía de la galería**; la foto deberá contener el rostro y el QR real.

## Alcance de la verificación

Las pruebas Python del proyecto verifican lógica, migraciones y presencia estructural del
código. **No sustituyen** Gradle Sync ni la ejecución real de CameraX y ML Kit en S22/S25.
