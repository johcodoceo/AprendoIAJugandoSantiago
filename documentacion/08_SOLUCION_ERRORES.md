# Solución de problemas (Windows)

| Síntoma | Qué revisar / hacer |
|---|---|
| `mvn` no se reconoce | Instalar Maven y añadir su carpeta bin a PATH. Abrir terminal nueva y ejecutar `mvn -v`. |
| Error de Java | `java -version`, `mvn -v`, Gradle JDK de Android Studio; usar JDK 17. |
| Error de descarga | Comprobar conexión, proxy autorizado y acceso Maven Central, Gradle y Google Maven. No desactivar TLS. |
| Puerto ocupado | `Get-NetTCPConnection -State Listen -LocalPort 8761,8080,8081,8082,8083` y revisar OwningProcess. Detener solo consolas propias antiguas. |
| Eureka no carga | Revisar consola de eureka-server; http://localhost:8761/ debe abrir en el PC. |
| Falta servicio en Eureka | Revisar su consola y nombre de aplicación. Comprobar EUREKA_URL, puertos y que las cinco apps estén en el mismo PC. Esperar registro y caché. |
| Gateway 503 | No hay instancia disponible o no se resolvió el servicio. Revisar Eureka, estado UP y logs; si aparece UP pero está caído, esperar actualización del registro. |
| Gateway 404 | Revisar ruta exacta `/api/retos`, `/api/selfies`, `/api/progreso`; `/internal/**` se bloquea intencionalmente. |
| Selfies devuelve 503 | Progreso no disponible o clave interna distinta. Reiniciar ambos con la misma clave de sesión; recuperar/reintentar la foto. |
| 401 o 404 de selfie | Token ausente/inválido o evidencia ajena/eliminada. No copiar credenciales de otro jugador. |
| 409 selfie | Registrar primero el QR; comprobar sincronización del descubrimiento. |
| 413 / 415 / 422 | Tamaño excesivo, imagen inválida o QR/catálogo incorrecto. Usar JPEG/PNG válido, QR del lugar, foto de hasta 8 MiB y catálogo configurado. |
| H2 bloqueado | Otra instancia usa el mismo archivo. Cerrar la instancia antigua correctamente; no borrar los archivos de datos. |
| Emulador no conecta | `aprendoApiHost=10.0.2.2` y Gateway 8083; sincronizar/recompilar. Desde el PC comprobar primero las rutas. |
| Celular no conecta | IPv4 real del PC, misma LAN, puerto 8083 permitido en firewall privado; alternativa `adb reverse tcp:8083 tcp:8083`. |
| Gradle no encuentra SDK | Abrir android-app en Android Studio, instalar SDK 35 y permitir que genere local.properties. |
| APK no actualiza app | Firma distinta. Usar clave original y versionCode superior; no desinstalar sin respaldo. |

No abrir 8761 ni 8080–8082 a la red, no publicar tokens ni claves, no borrar Room o H2 como primer recurso. Para pedir ayuda guarda mensaje completo, servicio/terminal, operación realizada y código HTTP, ocultando credenciales y datos de terceros.
