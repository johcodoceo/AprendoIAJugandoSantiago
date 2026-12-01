# Manual de instalación del backend
## Requisitos
- JDK 17 (Java 17 es el objetivo de compilación; `java -version`). Maven 3.9+ (`mvn -v`).
- Conexión a Internet la primera vez para Maven Central, Gradle y Google Maven.
- Puertos TCP 8080, 8081, 8082, 8083 y 8761 disponibles. No usar otra instancia de H2 con el mismo archivo abierto.
- Windows PowerShell. Cada servicio tiene su propio `pom.xml`, `application.properties`, código fuente, base y pruebas; no es necesario instalar PostgreSQL.

## Opción A: iniciar con el script
Desde la raíz del ZIP extraído, ejecutar `powershell -ExecutionPolicy Bypass -File .\iniciar-backend.ps1`. El script usa un secreto aleatorio de sesión o el que ya exista en `APP_INTERNAL_SECRET` y lo hereda en las consolas nuevas. No lo imprime. Las consolas deben permanecer abiertas. Cerrar con Ctrl+C.

## Opción B: ejecutar individualmente
En una consola PowerShell, generar un secreto compartido y abrir cinco consolas hijas para que hereden el ambiente:
```powershell
$b = New-Object byte[] 32
$r = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$r.GetBytes($b); $r.Dispose()
$env:APP_INTERNAL_SECRET = -join ($b | ForEach-Object { $_.ToString('x2') })
Start-Process powershell.exe -WorkingDirectory (Resolve-Path .\backend\eureka-server) -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
# Esperar que http://localhost:8761/ responda antes de ejecutar las siguientes líneas.
Start-Process powershell.exe -WorkingDirectory (Resolve-Path .\backend\progreso-service) -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
Start-Process powershell.exe -WorkingDirectory (Resolve-Path .\backend\selfies-service) -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
Start-Process powershell.exe -WorkingDirectory (Resolve-Path .\backend\retos-service) -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
Start-Process powershell.exe -WorkingDirectory (Resolve-Path .\backend\api-gateway) -ArgumentList '-NoExit','-Command','mvn spring-boot:run'
```
También es posible compilar `mvn clean package` en cada carpeta y ejecutar el JAR generado (`java -jar target/aprendo-ia-progreso-1.0.0.jar`, `aprendo-ia-selfies-1.0.0.jar`, `aprendo-ia-retos-1.0.0.jar`, `aprendo-ia-eureka-1.0.0.jar`, `aprendo-ia-gateway-1.0.0.jar`). Usar la misma clave de sesión para selfies y progreso. Retos no la necesita. Mantener el directorio de trabajo en la carpeta del servicio para no crear otras bases involuntariamente.

## Datos persistentes
- Retos: `backend/retos-service/data/retosdb.mv.db` (original conservado).
- Selfies: `backend/selfies-service/data/selfies.mv.db`, bytes JPEG y metadatos en una tabla H2. No hay directorio web de imágenes públicas.
- Progreso: `backend/progreso-service/data/progreso.mv.db`.
Cada servicio crea su archivo al iniciar si no existe. Copiar los archivos de datos con el servicio detenido si se requiere respaldo. No borrar solo una de las dos bases nuevas: la coordinación depende de conservar ambas. No incluir archivos de datos de usuarios ni fotos en GitHub.

## Configuración
Variables: `APP_INTERNAL_SECRET` (obligatoria, ≥32 caracteres en servicios nuevos), `EUREKA_URL` (default http://127.0.0.1:8761/eureka/), `SERVICE_HOST` (default 127.0.0.1), `SERVICE_BIND_ADDRESS` (default 127.0.0.1), `GATEWAY_BIND_ADDRESS` (default 0.0.0.0), `DB_PASSWORD` (opcional para nuevas bases), `APP_CATALOG` (lista de lugares y códigos autorizados, misma en ambos nuevos servicios). No cambiar la contraseña de una base existente sin seguir el procedimiento de H2.
Catálogo por defecto: puntos 1–5 turísticos, 6 no turístico; códigos demo-santiago-ia-01…06. Para un QR personalizado por Admin local, el operador actualiza `APP_CATALOG` en ambas consolas con el ID, código exacto y bandera turística, conservando el resto. Ejemplo: `1:demo-santiago-ia-01:true,2:demo-santiago-ia-02:true,3:demo-santiago-ia-03:true,4:demo-santiago-ia-04:true,5:demo-santiago-ia-05:true,6:demo-santiago-ia-06:false,7:mi-codigo-07:true`. Reiniciar ambos. No se permite que Android autorice su propio catálogo remoto. Los códigos locales no registrados en servidor conservan funcionamiento local de QR/videos, pero no obtienen nuevas selfies remotas.

## Comprobación
```powershell
Invoke-RestMethod http://localhost:8080/api/salud
Invoke-RestMethod http://localhost:8081/api/salud
Invoke-RestMethod http://localhost:8082/api/salud
Invoke-RestMethod http://localhost:8083/api/salud
'retos','selfies','progreso' | ForEach-Object { Invoke-RestMethod "http://localhost:8083/api/salud/$_" }
Invoke-RestMethod http://localhost:8083/api/retos
```
Si hay puerto ocupado, `Get-NetTCPConnection -LocalPort 8080,8081,8082,8083,8761 -State Listen` y revisar procesos. No cerrar procesos desconocidos automáticamente.

## Eureka y Gateway
Abrir http://localhost:8761/ en el PC y comprobar que APRENDO-IA-RETOS, APRENDO-IA-SELFIES, APRENDO-IA-PROGRESO y APRENDO-IA-GATEWAY aparecen UP. Puede tardar decenas de segundos después de Started. Los servicios se registran automáticamente al añadir Eureka Client. El Gateway configura rutas explícitas por nombre, no por IP fija. Las rutas `/api/salud/{servicio}` se reescriben a `/api/salud` en el servicio seleccionado. No se configura ruta pública para `/internal/**`. El Gateway devuelve 503 si no hay instancia disponible. Para celular solo permitir TCP 8083 en red privada. No publicar el panel Eureka ni los puertos de negocio. Esta configuración presupone que todas las apps Spring están en el mismo PC.
