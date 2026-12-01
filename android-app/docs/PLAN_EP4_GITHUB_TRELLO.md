# Plan sugerido de colaboración EP4 (registrar trabajo real)

No se ha creado ningún commit ni cambiado el tablero Trello automáticamente.
Cada integrante debe ser autor real de los cambios que trabaja.

| Tarjeta Trello | Entregable | Responsable | Evidencia |
| --- | --- | --- | --- |
| Levantar microservicio de retos | Spring Boot, JPA, H2 y endpoints | Asignar en equipo | commit + respuesta GET |
| Integrar Retrofit | DTO, cliente, repository | Asignar en equipo | commit + captura Android |
| Pantalla CRUD | Compose, validaciones y estados | Asignar en equipo | commit + captura UI |
| API pública | Open-Meteo y estados error | Asignar en equipo | commit + captura |
| Tests + cobertura | Unit, MockK, instrumentados | Asignar en equipo | logs + porcentaje real |
| APK y firma | .jks privada, APK release | Asignar en equipo | captura firma real |
| Entrega AVA | README + ZIP + tablero | Ambos revisan | comprobantes |

Columnas recomendadas: Pendiente → En curso → En revisión → Terminado.
No subir documentación que atribuya tareas ficticias al compañero/a.

```bash
git status
git add app backend-retos docs README.md gradle.properties .gitignore
git commit -m "EP4: integrar retos remotos con Spring Boot y Retrofit"
git push origin main
```

Son **comandos de ejemplo**: ejecutar solo cuando la autoría coincida con quien
realizó el trabajo, y siempre antes del cierre indicado por el docente.
