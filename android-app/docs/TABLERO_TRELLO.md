# Etapa 12 — Tablero Trello para la EP2

La planificación de la rúbrica debe ser **real**, con tareas compartidas y participación visible. Este archivo es un **modelo para copiar**, no un tablero creado ni un historial de trabajo realizado.

## Crear tablero

1. Entra a https://trello.com y crea un tablero nuevo con el nombre **Aprendo IA Jugando en Santiago — EP2**.
2. Invita al otro integrante y, si el docente lo solicita, dale acceso a su cuenta.
3. Crea las listas: **Pendiente → En desarrollo → En revisión → Terminado**.
4. Crea las tarjetas siguientes, asigna un responsable real, agrega fecha según plazo del docente y una checklist de aceptación.
5. Mueve tarjetas y adjunta evidencias **cuando realmente se realicen**, no antes.
6. Agrega el enlace real del tablero en `README.md` y asegúrate de que el docente tenga acceso. Si el tablero no es público, invitación al docente es necesaria.

## Tarjetas propuestas (copiar manualmente)

| Nombre de tarjeta | Responsable sugerido | Criterio de finalización y evidencia |
| --- | --- | --- |
| Verificar compilación de la versión CameraX + GPS v2 | Integrante A | Gradle Sync y `assembleDebug` ejecutados, resultado/fecha registrados |
| Probar registro y validaciones de formularios | Integrante A | Capturas de errores por campo y alta correcta |
| Validar mapa y GPS en Samsung S22/S25 | Integrante B | Ubicación precisa/permiso rechazado; captura sin mostrar ubicación privada |
| Verificar QR original +10 y repetido +0 | Integrante B | Video/captura de ambas lecturas y jugador activo |
| Comprobar selfie CameraX rostro + QR, +100 | Integrante A | Foto de prueba **con consentimiento**; captura de recompensa y repetición |
| Probar video, colección e historial por jugador | Integrante B | Visto una vez y separación de usuarios verificados |
| Probar Admin y GenCont: borrador → publicación → QR | Integrante A | Capturas por rol y lectura como jugador |
| Revisar notificaciones y permisos del dispositivo | Integrante B | Aviso local y comportamiento sin permiso documentados |
| Revisar README, rutas, licencia de assets, .gitignore | Ambos | Correcciones concretas y PR revisado |
| Preparar evidencia audiovisual y explicación MVVM | Ambos | Guion y capturas reales validadas |
| Revisar GitHub, AVA grupal e individual | Ambos | Enlaces y comprobación previa al cierre |

Sugerencia: cada tarjeta debe incluir una descripción del caso, miembro asignado, checklist (`reproducir`, `capturar`, `revisar`, `documentar`), enlace a issue/PR/commit y fecha de avance. No asignar retroactivamente trabajo que alguien no hizo.

## Etiquetas opcionales

- `UI / Compose`
- `MVVM / Estado`
- `Room / Persistencia`
- `Cámara / QR`
- `GPS / Mapa`
- `Entrega / Documentación`

## Vista de evaluación (20% GitHub + Trello)

Ante el docente, mostrar tablero con ambos miembros, distribución real, tarjetas completadas, revisiones/comentarios y sus vínculos a commits o PR. El tablero sin actividad o con tarjetas completadas artificialmente **no demuestra participación**.
