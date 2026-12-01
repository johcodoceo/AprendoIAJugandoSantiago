# Control de cumplimiento de la rúbrica — EP2

**Uso:** Marcar únicamente cuando exista evidencia real. Esta lista es el control del equipo, **no una certificación automática**. Fuente: PDF entregado «057 Control 2 Grupal Caso Semestral», pp. 3 a 6.

| Indicador | Peso | Qué demostrar en vivo | Evidencia / verificado (completar) |
| --- | ---: | --- | --- |
| IE 2.1.1 Interfaz coherente y navegación | 15% | Cambiar entre bienvenida, selección, mapa, detalle, QR, colección, historial y perfil | [ ] |
| IE 2.1.2 Formularios validados | 15% | Registro/edición con iconos y mensajes por campo | [ ] |
| IE 2.2.1 Validaciones desacopladas | 10% | Enseñar clases `domain/`, ViewModel y respuesta Compose al estado | [ ] |
| IE 2.2.2 Animaciones funcionales | 10% | Animación de bienvenida/QR/progreso (no decoraciones inertes) | [ ] |
| IE 2.3.1 Modularidad + persistencia local | 15% | Enseñar paquetes MVVM, Room y datos luego de reiniciar | [ ] |
| IE 2.3.2 GitHub + Trello | 20% | Commits técnicos reales de ambos, tarjetas asignadas y revisadas | [ ] |
| IE 2.4.1 Al menos 2 recursos nativos | 15% | Cámara (QR/selfie) y GPS/ubicación con permisos correctos | [ ] |

## Prueba funcional en un Samsung físico

- [ ] Compila (`assembleDebug`) y ejecuta sin cierre inesperado.
- [ ] No pierde los usuarios al actualizar desde versión anterior.
- [ ] Admin (`Admin/123`) y GenCont (`GenCont/123`) muestran privilegios distintos.
- [ ] Registro inválido da mensajes por campo; válido se guarda.
- [ ] Mapa con 6 lugares demo y GPS preciso en teléfono, errores controlados con permisos denegados.
- [ ] QR nuevo suma +10; repetir +0.
- [ ] Dos jugadores tienen hallazgos y puntos independientes.
- [ ] Video educativo reproduce y puede marcarse visto sin duplicar.
- [ ] Selfie CameraX + rostro + QR correcto da +100; repetición no vuelve a premiar.
- [ ] Se guarda foto válida en galería y registro en historial.
- [ ] Perfil guarda cambios y preferencias por usuario.
- [ ] Notificaciones locales se visualizan; sin permiso quedan en el centro de avisos.
- [ ] Admin puede publicar un borrador de GenCont y generar QR compatible.

## Entrega

- [ ] README contiene nombres, sección, equipo, enlace GitHub y enlace Trello reales.
- [ ] Repositorio GitHub **público** con código fuente completo y wrapper JAR legítimo.
- [ ] Acceso otorgado a docente e integrantes; ambos muestran actividad real en commits/issues/PR.
- [ ] Tablero Trello con tareas distribuidas, registros de avances y acceso docente.
- [ ] Guardar evidencia de las pruebas y corregir fallos ANTES del cierre.
- [ ] **Un integrante** envía código fuente al AVA grupal.
- [ ] **Cada integrante** activa AVA individual con nombre y apellido, número de equipo y nombre de aplicación.
- [ ] No modificar el repositorio después de la fecha/hora límite y antes de evaluación (sanción explícita en pauta).

## Pendientes del caso semestral fuera de la validación mínima EP2

- Notificaciones **push remotas** (la app hoy usa notificaciones locales).
- Producción de **dos cápsulas asignadas por estudiante**, logo Triskeledu e introducción exigida en el caso.
- Backend y sincronización entre teléfonos (ahora el catálogo es SQLite local).

Estos puntos deben aclararse con el docente para determinar en qué evaluación se exigen; no presentarlos como completados.
