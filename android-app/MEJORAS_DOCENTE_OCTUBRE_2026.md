> NOTA HISTÓRICA: Este documento describe una entrega previa. La versión actual integra las fotografías facilitadas por el usuario y mejora colores, animaciones y botones. Ver `MEJORAS_FOTOS_USUARIO_Y_UI.md`.

# Mejoras solicitadas por el profesor — octubre de 2026

Versión de origen: `AprendoIAJugandoSantiago-master(1).zip`, suministrada por el equipo.

## Cambios realizados

1. **Mayor atractivo visual:** actualización de la paleta Material 3, tarjetas redondeadas, imagen destacada, mensajes de progreso y botones principales con degradado. Se mantienen los tres roles.
2. **Registro ampliado:** nombre, alias, email (obligatorio), teléfono (obligatorio), contraseña, dirección opcional y avatar. Validaciones en `domain/PlayerValidator.kt`. El perfil del jugador también permite editar los datos de contacto.
3. **Mapa acotado:** `SantiagoMapScreen.kt` encierra la vista nativa en un contenedor con bordes redondeados y restringe el desplazamiento a Santiago mediante `BoundingBox`. Zoom entre 12 y 18.5. El GPS continúa detectando la ubicación real; si está fuera de la zona del mapa se muestra un aviso sin engañar al usuario.
4. **Botones:** `AdventureButton.kt` reutilizable, mayor tamaño táctil, gradiente y bordes redondeados. Se usó en los llamados principales del registro, inicio, dashboard, detalle y recompensa QR.
5. **Celebración QR:** `QrResultScreen.kt` muestra un trofeo animado, confeti y recompensa al obtener puntos **nuevos**. No reproduce la celebración al repetir un QR.
6. **Fotografías de Santiago:** `PlacePhoto.kt` vincula seis fotografías reales licenciadas de Wikimedia Commons a lugar, mapa, colección y portada del Dashboard. Requieren red al primer uso; créditos en `CREDITOS_FOTOGRAFIAS.md`.

## Integridad de datos

- Room cambia de **versión 8 a 9** mediante `MIGRATION_8_9`.
- Se agregan `email`, `phone` y `address` a `players` con valores predeterminados vacíos para conservar los registros anteriores.
- No se tocan las tablas QR, videos, selfies, lugares, recompensas ni notificaciones.
- Las cuentas predefinidas Admin y GenCont se conservan.
- El teléfono y el correo se guardan **solo en SQLite local**, no se envían a un servidor.

## Pruebas recomendadas en Android Studio

1. Ejecutar la nueva versión sobre la anterior **sin desinstalar**. Ingresar con jugador existente y comprobar que sus QR y puntos se conservan.
2. Crear un jugador nuevo; probar correo vacío / incorrecto, teléfono inválido, dirección vacía válida y registro exitoso.
3. Editar correo, teléfono y dirección en Perfil; cerrar sesión y abrirla de nuevo para comprobar persistencia.
4. En Mapa, ampliar, reducir y desplazar hacia extremos: la vista no debe invadir barra, buscador ni tarjetas.
5. En Mapa, probar Mi ubicación dentro y fuera de Santiago (fuera debe mostrar la coordenada, sin mover artificialmente el centro).
6. Abrir cada uno de los seis lugares, comprobar fotografía con conexión. Probar sin conexión y comprobar el reemplazo visual.
7. Escanear un QR nuevo: trofeo, confeti y +10. Escanearlo de nuevo: +0, sin nuevo premio.
8. Probar selfie turística y +100 como antes; cámara CameraX y GPS no se modificaron.

## Estado de verificación

Se verificaron las validaciones de registro compilándolas y ejecutándolas mediante `kotlinc` (5 comprobaciones) y se inspeccionó la estructura del proyecto. No se pudo descargar Gradle ni compilar el APK en este entorno, por falta de acceso a servicios.gradle.org y Android SDK; debe compilarse y probarse en Android Studio del equipo.
