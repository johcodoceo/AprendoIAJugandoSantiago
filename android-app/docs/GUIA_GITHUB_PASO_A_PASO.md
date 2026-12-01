# Etapa 12 — GitHub paso a paso (Windows / Android Studio)

**Objetivo:** publicar el **mismo proyecto** que funciona en el Samsung, configurar colaboración real y entregar el enlace público. La rúbrica EP2 exige repositorio público, acceso a docente e integrantes, README y commits técnicos distribuidos.

## 0. Antes de subir

1. Haz una copia de seguridad de tu proyecto que ya funciona. No borres archivos antiguos.
2. Confirma que estás usando esta versión de cámara **CameraX interna** y GPS v2, no un ZIP anterior.
3. Abre la carpeta raíz con `app/`, `settings.gradle.kts`, `gradlew.bat` y `README.md`.
4. Copia `gradle/wrapper/gradle-wrapper.jar` **de tu proyecto Android ya funcional**: el ZIP original no lo traía. Debe quedar en `gradle/wrapper/`.
5. Abre Android Studio y comprueba que **compila y ejecuta** antes de publicar.
6. Edita el `README.md`: nombres, sección, equipo y, más tarde, enlaces reales. No publiques datos personales de terceros ni capturas sin consentimiento.

## 1. Crear repositorio GitHub (en navegador)

1. Inicia sesión en https://github.com/.
2. Selecciona **New repository**.
3. Nombre sugerido: `AprendoIA-Jugando-Santiago-EP2`.
4. Elegir **Public** (exigencia de la rúbrica).
5. **No inicialices** con README ni `.gitignore` ni licencia: ya vienen dentro del proyecto.
6. Presiona **Create repository**. Copia su URL HTTPS real.

## 2. Subir desde PowerShell (integrante que inicia el repositorio)

Abre la terminal de Android Studio en la carpeta que contiene `README.md`, `app/` y `settings.gradle.kts`. Comprueba `git --version` y ejecuta **línea por línea**:

```powershell
git init
git branch -M main
git config user.name "TU NOMBRE REAL"
git config user.email "TU_CORREO_DE_GITHUB"
git status
git add .
git status
git commit -m "chore: publica proyecto Android base para revision EP2"
git remote add origin https://github.com/TU_USUARIO/AprendoIA-Jugando-Santiago-EP2.git
git push -u origin main
```

**Reemplaza** usuario, nombre y correo con datos auténticos. GitHub puede pedir autenticación mediante navegador/Git Credential Manager o token; la contraseña normal de la cuenta no sirve como contraseña de Git HTTPS. Si al ejecutar `git remote add origin` responde `remote origin already exists`, usa `git remote -v` y cambia con `git remote set-url origin URL_REAL`, en vez de repetirlo.

> El commit inicial representa la **publicación actual**, no evidencia de que ambos hicieron todas las etapas históricas. No crear commits ficticios ni modificar sus autores para simular trabajo.

## 3. Invitar al segundo integrante y dar acceso al docente

En el repositorio de GitHub: **Settings → Collaborators** (o **Collaborators and teams / Access**) → **Add people**. Invita a tu compañero con su usuario de GitHub; él debe aceptar la invitación. Concede acceso al docente según sus indicaciones, aunque el repositorio sea público.

## 4. Trabajo REAL del segundo integrante

En su propio equipo y con su propia cuenta, el compañero ejecuta:

```powershell
git clone https://github.com/TU_USUARIO/AprendoIA-Jugando-Santiago-EP2.git
cd AprendoIA-Jugando-Santiago-EP2
git config user.name "NOMBRE REAL DEL SEGUNDO INTEGRANTE"
git config user.email "CORREO DE SU CUENTA GITHUB"
git switch -c docs/evidencias-qa
```

Realiza **una tarea verificable** que le corresponda (p. ej. documentar pruebas de QR y selfie en `docs/REGISTRO_PRUEBAS.md`, anexar evidencias permitidas, agregar un test real). Luego:

```powershell
git add docs/REGISTRO_PRUEBAS.md
git commit -m "test: documenta prueba real de QR y selfie en Samsung"
git push -u origin docs/evidencias-qa
```

Después abre GitHub y crea un **Pull request** de `docs/evidencias-qa` hacia `main`. El otro integrante revisa y fusiona los cambios. El nombre del commit debe describir **algo que realmente se hizo**; si no se realizó la prueba, NO usar ese mensaje.

Para cambios posteriores, primero actualizar:

```powershell
git switch main
git pull origin main
```

Si prefieren commits directos en `main`, sólo hacerlo coordinadamente: `git pull origin main`, editar/probar, `git add ...`, `git commit -m "..."`, `git push origin main`. **Es más seguro usar ramas y PR** para registrar revisión de ambos.

## 5. Verificar autoría y seguridad

```powershell
git log --all --graph --decorate --oneline
git status
git ls-files
```

Comprueba en GitHub las pestañas **Commits**, **Pull requests** e **Insights → Contributors** cuando haya registros. Comprueba que no estén publicados `local.properties`, archivos `*.jks`, secretos, capturas sensibles ni builds generados. El archivo `gradle/wrapper/gradle-wrapper.jar` **SÍ** debe estar subido: es oficial y no debe bloquearse en `.gitignore`.

## 6. Regla crítica de AVA y cierre

La pauta indica que **cambios en GitHub después del plazo de entrega y antes de la evaluación pueden provocar nota 1.0**. Cuando el docente cierre entrega, congela el repositorio. No hagas un commit de último minuto si se cerró el plazo. Un integrante entrega el código fuente en AVA grupal y **ambos** activan AVA individual (nombre, equipo y aplicación). Guardar capturas con fecha y enlaces, pero nunca inventarlas.

## Errores frecuentes

- `fatal: not a git repository`: terminal fuera de la carpeta correcta.
- `src refspec main does not match any`: falta hacer el primer commit.
- `remote origin already exists`: confirmar y, si corresponde, reemplazar URL con `git remote set-url origin URL`.
- `rejected (fetch first)`: alguien ya subió cambios; hacer `git pull --rebase origin main` con cuidado o coordinar ramas. No usar `--force` para borrar trabajo.
- Git pide iniciar sesión: completar autenticación propia, no compartir contraseñas o tokens en el chat.
