# Guía de defensa técnica
## Explicación de 3 microservicios reales
Cada servicio es una aplicación Spring Boot ejecutable de forma independiente, con puerto, dependencias, código, pruebas y base de datos propios. No son tres controladores de la misma aplicación. Android tiene tres interfaces Retrofit para negocio que comparten una instancia Retrofit apuntando al Gateway; Open-Meteo usa otra instancia.

| Servicio | Puerto | Persistencia | Responsabilidad |
|---|---:|---|---|
| Retos | 8080 | H2 retosdb | CRUD original de retos, validación y salud |
| Selfies | 8081 | H2 selfies | Archivo JPEG BLOB, identificador UUID, propietario, lugar, fecha, confirmación y borrado |
| Progreso | 8082 | H2 progreso | Eventos QR, VIDEO, SELFIE; historial y puntaje calculado |

| Eureka Server | 8761 | Registro en memoria | Descubrimiento de instancias |
| API Gateway | 8083 | Sin base de negocio | Entrada única, enrutamiento y balanceo |

## Endpoints
Retos (sin modificar): GET/POST `/api/retos`, GET/PUT/DELETE `/api/retos/{id}`, GET `/api/salud`.
Selfies: POST multipart `/api/selfies` (pointId, photo); GET `/api/selfies` (solo propias); GET `/api/selfies/{id}` (metadatos); GET `/api/selfies/{id}/foto` (JPEG); DELETE `/api/selfies/{id}` (elimina bytes, conserva tombstone); GET `/api/salud`.
Progreso: POST `/api/progreso/qr` y `/api/progreso/video` (pointId, code), GET `/api/progreso` (resumen e historial), GET `/api/salud`. Internos solo con `X-Internal-Key`: GET `/internal/qr/{owner}/{point}`, POST `/internal/selfies`.

## Explicar código
Android: `SelfieViewModel` coordina captura y validación; `SelfiePhotoValidator` usa ML Kit; `SelfiePhotoStore` mantiene galería y caché privada; `SelfieRepository` solo suma nuevo bono después de confirmación; `RemoteProgressRepository` reenvía QR/videos y transmite multipart; `RedCliente` crea clientes; `AppDatabase` y migración 9→10 preservan datos. `ProgressScreen` muestra datos remotos, recuperación y eliminación.
Backend: Controller recibe HTTP y aplica control de acceso, Service contiene reglas, Repository ejecuta SQL parametrizado. `PhotoValidator` decodifica la imagen, busca el QR con ZXing y vuelve a codificar JPEG. `ProgressClient` consulta y registra eventos internos; la clave única evita la duplicación incluso ante reintentos.

## Preguntas probables
**¿Por qué no confiar en los puntos de Android?** El cliente nunca manda cantidad de puntos. El servicio calcula 10 para QR, 0 para video y 100 para selfie, verifica lugar y QR previo, y el endpoint de selfie se reserva al otro servicio.
**¿Qué pasa si se cae progreso?** Selfies puede haber guardado la foto con `awarded=false` antes de una caída. Devuelve 503. El usuario reintenta; si el bono ya existe, el servicio lo deduplica; Room confirma una sola vez. No hay transacción distribuida; el diseño usa reintentos idempotentes.
**¿Cómo protegen la foto?** No hay ruta estática pública; el token identifica el propietario, el servidor no acepta un id de jugador arbitrario para acceder a sus datos. Se elimina EXIF. El entorno académico usa HTTP privado; no es seguridad de producción.
**¿Por qué Room se mantiene?** Para permitir consulta offline, conservar estadísticas existentes y no romper la EP4. El servidor es autoridad de los nuevos bonos; QR y videos se sincronizan como eventos. No se reemplaza la base local.
**¿Cómo verificar la mejora?** Mostrar cinco consolas, panel Eureka con cuatro aplicaciones UP, salud Gateway y tres rutas de salud, foto real con QR en teléfono, el progreso remoto, recuperar foto y demostrar que el duplicado no altera puntaje.

## Eureka y API Gateway en la defensa
- Eureka Server usa `@EnableEurekaServer`; los otros cuatro procesos se registran como clientes con su `spring.application.name`. No es una base de datos de negocio ni un cuarto servicio funcional.
- Gateway es Spring Cloud Gateway WebFlux. Las rutas `lb://aprendo-ia-retos`, `lb://aprendo-ia-selfies`, `lb://aprendo-ia-progreso` consultan el registro para ubicar una instancia. No se usan puertos fijos en las URIs de destino. Se mantienen rutas y métodos REST, cuerpos multipart y autorización de las fotos.
- Selfies llama a Progreso con RestClient `@LoadBalanced`, usando `http://aprendo-ia-progreso` y clave interna. No pasa por la ruta pública Gateway. El Gateway no publica `/internal/**` y elimina `X-Internal-Key` de las solicitudes externas.
- Mostrar `RedCliente.kt` y `GATEWAY_BASE_URL`, luego `application.properties` del Gateway, panel Eureka y una selfie recuperada. La evidencia debe provenir de una ejecución real.
