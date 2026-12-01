# EP5 – Preparación defensa individual (24%)

**Duración:** 15 minutos por estudiante. El profesor puede pedir modificaciones
funcionales en la app y backend en tiempo real. Según la rúbrica, **40%** de la
nota de esta evaluación corresponde precisamente a esas modificaciones.

## Guion sugerido para ensayar (no usar apuntes ni IA durante la defensa)

| Tiempo orientativo | Demostración |
| --- | --- |
| 0–2 min | Arrancar Spring Boot, `GET /api/salud`, abrir app en emulador |
| 2–4 min | MVVM: pantallas, ViewModel, repository, Retrofit, REST, JPA, H2 |
| 4–7 min | CRUD de retos: crear/editar/completar/eliminar desde el teléfono |
| 7–8 min | API externa Open-Meteo: estructura `ClimaApi`, temperatura |
| 8–10 min | Pruebas ViewModel/Repository, MockK, resultado JVM/instrumentado |
| 10–11 min | Keystore `.jks`, alias y firma, evidencia de APK real |
| 11–12 min | Repositorio GitHub y Trello, aportes técnicos personales |
| 12–15 min | Modificación en vivo solicitada por docente y nueva ejecución |

### Preguntas técnicas que debes dominar

- **¿Por qué MVVM?** La UI sólo dibuja estado; ViewModel resuelve la lógica;
  repository abstrae Retrofit, de modo que las dependencias se simulan en tests.
- **¿Qué datos quedan en Room y cuáles en H2?** Room: progreso QR, usuarios,
  actividades locales ya existentes. H2: retos compartidos vía Spring Boot.
- **¿Cuál es la diferencia API externa/microservicio?** Open-Meteo es ajena y
  sólo lectura; Spring Boot es del equipo y expone CRUD sobre su base.
- **¿Qué se mockea?** En ViewModel los repositorios, en Repository el servicio
  Retrofit; en Compose se inyectan estados sin red real.
- **¿Qué protege la firma?** Autenticidad del APK y continuidad de las futuras
  actualizaciones firmadas con el mismo certificado; no sustituye HTTPS.
- **¿Cómo modificar un endpoint?** Cambiar controller/service, probar con
  GET/POST, adaptar interface Retrofit si cambió contrato y ejecutar de nuevo.

### Prácticas para modificaciones reales

1. Añadir un campo opcional al DTO de retos, vista y entidad JPA (comprobar
   migración/compatibilidad y pruebas).
2. Cambiar una validación (p.ej. mínimo de caracteres) en móvil y servidor,
   escribir test antes de ejecutar.
3. Implementar un filtro por estado o lugar en GET, consumirlo con Retrofit,
   mostrarlo en Compose y probarlo.

**Importante:** no utilizar IA ni recursos de apoyo durante la evaluación
presencial, conforme al documento de defensa. Esta guía es exclusivamente
para estudiar y ensayar **antes** de la presentación.
