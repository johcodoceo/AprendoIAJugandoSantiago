# Guion de defensa técnica — aproximadamente 5 minutos

Guion sugerido; adaptar al tiempo de la pauta real. Demostrar solo funcionalidades que hayas verificado. Si alguna prueba falla, explicar el estado sin afirmar éxito.

## 0:00–0:45 | Contexto y mejoras
"Aprendo IA Jugando en Santiago es una aplicación educativa desarrollada en Kotlin con Jetpack Compose. La versión anterior tenía un servicio de retos y almacenaba las selfies localmente. En esta iteración separamos tres responsabilidades de negocio: retos, evidencias fotográficas y progreso. Incorporamos además Eureka y API Gateway. Room mantiene la información local y Retrofit conecta Android al backend."

Mostrar el esquema de `10_ARQUITECTURA.md`.

## 0:45–1:35 | Eureka y Gateway
"Eureka registra las instancias con sus nombres de aplicación. El Gateway es el punto de entrada único: Android utiliza el puerto 8083, y el Gateway resuelve los destinos con Spring Cloud LoadBalancer y las rutas lb://. Los tres servicios tienen puertos y bases independientes. Eureka y Gateway son infraestructura, no reemplazan los tres servicios de negocio."

Mostrar Eureka en 8761, cuatro registros UP, configuración del Gateway y `RedCliente.kt`. Abrir el listado de retos vía 8083.

## 1:35–2:30 | Tres microservicios y bases de datos
"Retos conserva el CRUD original con JPA y H2. Selfies recibe multipart, valida el archivo y el QR con ZXing, y almacena JPEG y metadatos en su propia H2. Progreso registra eventos QR, video y selfie y calcula el puntaje. La restricción única por propietario, lugar y tipo impide repetir la recompensa. Selfies invoca Progreso por su nombre Eureka con una clave interna; esos endpoints no se exponen en el Gateway."

Mostrar POM/configuraciones, Controller, Service y Repository de cada uno. Mostrar los endpoints de salud.

## 2:30–3:40 | Demostración de selfie y puntos
"Android valida rostro y QR mediante ML Kit. Envía la foto a Selfies usando Retrofit; el servidor vuelve a validar el QR, registra evidencia y solicita el premio a Progreso. Solo cuando confirma se suma el bono local de 100 puntos. Si falla la red, se informa el error y el reintento no debe duplicar el premio."

Con un jugador de prueba y foto propia: escanear QR válido, tomar selfie, mostrar progreso, consultar evidencia remota y demostrar que el mismo lugar no vuelve a sumar 100. No mostrar credenciales.

## 3:40–4:30 | Seguridad y pruebas
"La descarga y eliminación de imágenes exige una credencial por propietario. El servidor elimina metadatos de la foto y evita rutas de archivos aportadas por el usuario. Es un mecanismo académico, no un login remoto de producción; el servidor no detecta rostros de manera independiente. HTTP se limita a la red de laboratorio."

Mostrar reportes Maven, Gradle y JaCoCo que hayas generado, no los informes históricos como si fueran nuevos. Explicar pruebas de duplicación, autorización, archivo inválido y caída del servicio.

## 4:30–5:00 | Cierre
"Con esta arquitectura, la aplicación conserva sus funcionalidades locales y utiliza tres servicios independientes. Eureka facilita descubrir instancias y Gateway centraliza el acceso. Las evidencias y el progreso tienen persistencia en el servidor y se coordinan mediante reintentos idempotentes."

Mencionar cualquier pendiente real: compilación, pruebas en dispositivo, HTTPS o limitaciones del reconocimiento facial remoto. No prometer características que no existen.
