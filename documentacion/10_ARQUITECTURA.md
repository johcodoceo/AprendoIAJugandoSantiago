# Arquitectura y flujo de datos

## Componentes
```mermaid
flowchart TD
    A[Android: Kotlin, Compose, MVVM] -->|Retrofit HTTP 8083| G[API Gateway]
    A --> R[(Room SQLite v10)]
    A -->|HTTPS| O[Open-Meteo]
    G -->|lb://aprendo-ia-retos| T[Retos 8080]
    G -->|lb://aprendo-ia-selfies| S[Selfies 8081]
    G -->|lb://aprendo-ia-progreso| P[Progreso 8082]
    G -. Registro y descubrimiento .-> E[Eureka 8761]
    T -. Registro .-> E
    S -. Registro .-> E
    P -. Registro .-> E
    S -->|RestClient LoadBalanced, clave interna| P
    T --> TD[(H2 retosdb)]
    S --> SD[(H2 selfies)]
    P --> PD[(H2 progreso)]
```

Eureka no transporta fotos ni solicitudes de negocio. El Gateway consulta la información de descubrimiento y enruta HTTP a la instancia encontrada. Los servicios de negocio no comparten base de datos. La llamada Selfies → Progreso utiliza descubrimiento interno, no atraviesa Gateway.

## Secuencia de una selfie
```mermaid
sequenceDiagram
    participant A as Android + Room
    participant G as Gateway
    participant S as Selfies
    participant P as Progreso
    A->>A: ML Kit valida rostro y QR
    A->>G: POST /api/progreso/qr
    G->>P: Registrar QR idempotente
    A->>G: POST /api/selfies (multipart)
    G->>S: Transferir foto y Authorization
    S->>S: Validar imagen, QR y lugar
    S->>P: GET /internal/qr/{owner}/{point}
    S->>S: Persistir evidencia en H2
    S->>P: POST /internal/selfies (clave interna)
    P->>P: Insertar evento único de 100 puntos
    P-->>S: Confirmar
    S->>S: Marcar awarded=true
    S-->>G: Evidencia confirmada
    G-->>A: JSON evidencia
    A->>A: Insertar recompensa local una sola vez
```

Ante un fallo antes de confirmación, no se concede un bono local nuevo. Los reintentos manuales y las restricciones únicas evitan duplicados; no existe transacción distribuida ni cola autónoma. El servicio valida QR y formato, no detecta rostro de manera independiente. Open-Meteo no pasa por el Gateway.
