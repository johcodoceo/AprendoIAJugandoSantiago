# Preparación de entrega: GitHub y Trello

La rúbrica EP2 destina **20%** a trabajo colaborativo. Esta guía no crea evidencias artificiales: ambos integrantes deben hacer actividad genuina en el repositorio y tablero.

## Repositorio público

Desde una terminal **en la carpeta `AprendoIA_Etapa11`**, con repositorio vacío previamente creado en GitHub:

```bash
git init
git branch -M main
git add .
git commit -m "chore: incorpora base Android y auditoria EP2"
git remote add origin https://github.com/USUARIO/REPOSITORIO.git
git push -u origin main
```

Reemplaza `USUARIO/REPOSITORIO` por los valores reales. **No copies `local.properties`, secretos, `.gradle/`, `build/` ni credenciales personales**; `.gitignore` ya contiene exclusiones. El archivo `gradle-wrapper.jar` oficial no está en este ZIP: cópialo desde un proyecto Android Studio que ya compile, antes de publicar, y **inclúyelo en el repositorio** para una compilación reproducible. Conserva el `gradle-wrapper.properties` existente.

## Reparto real de trabajo (propuesta)

Tablero Trello con columnas `Pendiente`, `En desarrollo`, `En revisión`, `Terminado`. Ejemplos de tarjetas, asignadas entre ambos integrantes según trabajo que efectivamente realicen:

| Tarjeta | Responsable sugerido | Criterio de cierre |
| --- | --- | --- |
| Revisar formulario de registro/errores | Integrante A | Capturas de los errores requeridos y issue cerrado |
| Validar GPS, mapa y permisos | Integrante B | Evidencia de GPS real o simulado y permiso denegado |
| Probar QR +10 y repetición +0 | Integrante A | Captura y tabla SQLite verificadas |
| Probar video, historial y colección | Integrante B | Video marcado visto e historial comprobado |
| Selfie +100, sin duplicados | Integrante A | Prueba en teléfono con QR y rostro |
| Probar Admin/GenCont y QR publicado | Integrante B | Flujo completo con contenido personalizado |
| Test migración, restart y sesiones | Ambos | Room conserva perfiles anteriores y la separación |
| Elaborar README y preparar defensa | Ambos | README final, video/capturas, tablero actualizado |

## Commits técnicos posteriores (hacer sólo cuando haya cambios reales)

- `test: verifica validaciones de formularios de registro`
- `fix: ajusta retroalimentacion al denegar permiso de ubicacion`
- `test: agrega evidencia de bonificacion selfie sin duplicados`
- `docs: documenta instalacion y casos de prueba de EP2`

**No simules ni inventes commits antiguos.** Cada participante debe clonar el repositorio, editar, probar y publicar sus propios cambios con su identidad de Git configurada. Verifica el historial con `git log --oneline --all --decorate`.

## Antes de cerrar la entrega

1. Revisar URL pública y acceso al docente y compañeros.
2. Ejecutar en Android Studio `testDebugUnitTest` y `assembleDebug` y probar en teléfono o emulador.
3. Comprobar que el proyecto se puede descargar/clonar y abrir SIN rutas locales ni archivos ignorados indispensables.
4. Subir **el mismo código fuente** a AVA grupal por un integrante, dentro del plazo.
5. Cada integrante debe activar la entrega AVA individual (nombre, equipo, aplicación).
6. **No hacer cambios en GitHub después del plazo de entrega y antes de la evaluación**, según la instrucción de la rúbrica. Congelar código y comprobar hora de cierre.
