# Guía de estudio y desarrollo — Etapa 1

## 1. ¿Qué exige el caso?

De las 15 pantallas propuestas, esta etapa implementa las primeras cuatro:

1. **Bienvenida:** muestra la idea del juego y un botón Comenzar que lleva a Selección de Jugador (tal como indica el caso).
2. **Registro:** crea una cuenta Cliente/ jugador con nombre, contraseña, alias y avatar, persistida en SQLite. Puede haber varios jugadores en el mismo celular.
3. **Selección:** lista cuentas guardadas y los dos roles fijos. Solicita contraseña antes de abrir la sesión.
4. **Dashboard:** muestra el resumen de QR, videos, lugares y puntos para el jugador seleccionado.

El Administrador debe poder editar/eliminar jugadores: se incluyó un panel administrativo adicional. El creador de contenido dispone de una entrada separada cuyo módulo de gestión se añadirá después.

## 2. ¿Dónde encontrar cada cosa?

- `MainActivity.kt`: punto de entrada de la aplicación Android.
- `AprendoIaApplication.kt`: inicializa la base de datos Room y el repositorio.
- `data/local/PlayerEntity.kt`: describe la tabla `players` de SQLite.
- `data/local/PlayerDao.kt`: consultas SQL para insertar, editar, listar y eliminar.
- `data/local/AppDatabase.kt`: clase de Room y versión del esquema.
- `data/repository/PlayerRepository.kt`: operaciones de datos y autenticación local de clientes.
- `domain/PlayerValidator.kt`: validaciones **fuera de la interfaz**, requisito de la evaluación.
- `domain/PasswordCodec.kt`: hash de contraseñas locales.
- `ui/viewmodel/AppViewModel.kt`: coordina datos, estado, registro, sesión y CRUD.
- `ui/navigation/AprendoIaNavigation.kt`: rutas entre pantallas.
- `ui/screen/*.kt`: código visual Jetpack Compose por pantalla.
- `ui/theme/Theme.kt`: paleta azul y tipografías Material 3.

## 3. Flujo de información (MVVM)

`Pantalla Compose → AppViewModel → PlayerRepository → PlayerDao → Room/SQLite`

En las lecturas se utiliza `StateFlow` con `collectAsStateWithLifecycle` para actualizar la vista sin recargar manualmente. En las validaciones, `PlayerValidator` es independiente de los composables.

## 4. Pruebas mínimas sugeridas

Marca cada prueba una vez verificada en tu propio Android Studio:

- [ ] La app abre Bienvenida sin fallar y muestra su animación.
- [ ] Comenzar lleva a la selección.
- [ ] Crear nuevo jugador abre el formulario.
- [ ] Nombre de 1 letra muestra error; alias inválido muestra error; contraseña de 3 caracteres muestra error.
- [ ] Registro válido guarda jugador y vuelve a selección.
- [ ] Duplicar alias incluso con diferentes mayúsculas produce error.
- [ ] La contraseña equivocada no permite ingresar.
- [ ] La contraseña correcta abre el Dashboard solo del jugador elegido.
- [ ] Al reiniciar la aplicación, los jugadores registrados siguen disponibles.
- [ ] Admin/123 abre el panel del Administrador.
- [ ] Admin puede editar nombre, alias, avatar y eliminar con confirmación.
- [ ] GenCont/123 abre el panel inicial del Creador.
- [ ] `testDebugUnitTest` termina satisfactoriamente.

## 5. Plan sugerido para GitHub y Trello

La evaluación pondera un 20% el trabajo colaborativo real en GitHub y Trello.

**Trello:** crea listas `Pendiente`, `En curso`, `En revisión` y `Terminado`, con una tarjeta por tarea y un responsable asignado.

**Git:** en el repositorio colaborativo, haz commits por funcionalidad real, por ejemplo:

```bash
git add .
git commit -m "feat: configura proyecto Compose y navegación inicial"
git commit -m "feat: implementa persistencia de jugadores con Room"
git commit -m "feat: agrega validaciones y formulario de registro"
git commit -m "feat: implementa selección y autenticación local"
git commit -m "feat: agrega dashboard y panel administrativo"
```

**Importante:** los commits anteriores son ejemplos de mensajes para trabajo futuro; no los declares como actividad realizada si no han sido efectuados por los integrantes. Evita un único commit de todo el trabajo si la rúbrica exige historial distribuido.

## 6. ¿Qué falta para cumplir toda la Evaluación Parcial 2?

- Completar las otras pantallas necesarias para el alcance acordado con el docente.
- Incorporar **dos recursos nativos funcionando**, recomendados: cámara y ubicación GPS; todavía no incluidos.
- Completar gamificación real con lectura de QR, puntos sin duplicación, selfie turística y videos.
- Agregar evidencias reales de pruebas, uso colaborativo GitHub + Trello, README con integrantes.
- Realizar pruebas integradas en emulador/dispositivo y ajustar el diseño a diferentes tamaños.

La carpeta del proyecto está diseñada para extenderse a la EFT sin tener que reescribir completamente la navegación ni el módulo de jugadores.

---

## Continuación: Etapa 8 — Perfil y Configuración

Consulta [GUIA_ETAPA_8_PERFIL_CONFIGURACION.md](GUIA_ETAPA_8_PERFIL_CONFIGURACION.md). Esta etapa sube la versión Room a 6 y añade `MIGRATION_5_6`. Usa la misma firma y aplicación anterior; no borres datos.
