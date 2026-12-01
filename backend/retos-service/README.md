# Microservicio propio: retos educativos (Spring Boot)

Este **backend original** de la Evaluación Parcial 4 administra los retos educativos
que aparecen en la pantalla **Retos en línea** de la app. Sus datos NO se guardan en Room,
sino en una base H2 sobre disco (`backend-retos/data/retosdb.mv.db`).

## Requisitos y ejecución

- **JDK 17 o superior** y **Apache Maven** instalados.
- Abrir `backend-retos` como proyecto Maven en IntelliJ, VS Code o terminal.
- Ejecutar `mvn spring-boot:run` en `backend-retos`.
- Se publica el puerto `8080` en la red local, no en un hosting público.
- Probar en el navegador: `http://localhost:8080/api/salud` → `{"estado":"ok", ...}`.
- Pruebas integradas: `mvn test`.
- La base de datos se crea sola al iniciar (en `backend-retos/data/`).
- Hay tres registros semilla únicamente cuando la base está vacía.

## Endpoints

| Método | Ruta | Resultado |
| --- | --- | --- |
| GET | `/api/salud` | Estado del microservicio |
| GET | `/api/retos` | Lista completa |
| GET | `/api/retos/{id}` | Registro por id (404 si no existe) |
| POST | `/api/retos` | Crea y responde 201 |
| PUT | `/api/retos/{id}` | Reemplaza campos de un reto |
| DELETE | `/api/retos/{id}` | Borra y responde 204 |

Ejemplo de body POST/PUT:

```json
{
  "titulo": "Conocer el Palacio de La Moneda",
  "descripcion": "Aprende un uso de la inteligencia artificial en turismo.",
  "lugar": "Palacio de La Moneda",
  "completado": false
}
```

Validación con `@NotBlank`, `@Size` y `@Valid` (400 para entradas inválidas).
La persistencia es JPA/Hibernate con H2 **en archivo**, por lo tanto los cambios
sobreviven a reinicios y son visibles en otra instalación con la misma API.

**Seguridad / alcance:** es un backend académico demostrativo sin login, CORS web ni HTTPS;
los retos son compartidos, no incluyen información personal. Sólo usar en red local
controlada. Para producción se requiere autenticación/autorización, HTTPS, respaldos,
control de concurrencia y un motor de base de datos administrado.
