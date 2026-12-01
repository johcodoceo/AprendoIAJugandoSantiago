# Ajustes visuales y fotografías del usuario — 25/10/2026

## Archivos de imágenes reales integrados
Todas las imágenes se extrajeron del archivo **imagenes para  la app.rar** proporcionado por el usuario y se convirtieron a JPG local para Android (`app/src/main/res/drawable-nodpi`). No se descargan al ejecutar la aplicación.

| Lugar | Recurso local |
|---|---|
| Portada de bienvenida y banner del Dashboard | `santiago_portada.jpg` |
| Plaza de Armas | `plaza_armas.jpg` |
| Cerro Santa Lucía | `cerro_santa_lucia.jpg` |
| Museo Nacional de Bellas Artes | `museo_bellas_artes.jpg` |
| Palacio de La Moneda | `palacio_moneda.jpg` |
| Barrio Lastarria | `barrio_lastarria.jpg` |
| Parque Forestal | `parque_forestal.jpg` |

**Créditos:** son imágenes facilitadas por el usuario. Antes de distribuirlas públicamente hay que comprobar los permisos de reutilización, autores y licencias correspondientes a sus fuentes originales.

## Interfaz
- Portada real como fondo, con capa oscura para legibilidad, texto y tarjeta de funcionalidades.
- Banner del Dashboard basado en portada; la antigua foto de Plaza de Armas en el inicio fue sustituida.
- Botones principales con colores por acción: azul exploración, turquesa QR, violeta videos y rosa selfie, con microanimaciones al presionar.
- Botones secundarios con fondo claro y contraste; barra inferior con selección animada.
- Tarjetas y paleta renovadas. Indicador animado de puntos en Dashboard y confeti de QR conservado.

## Compatibilidad
- Mantiene package `cl.triskeledu.aprendoia`, Room versión 9 y las funciones anteriores.
- No se borran los datos instalando una actualización con el mismo `applicationId` y la misma firma.
- No se ha verificado una compilación Android completa en este entorno; probar en Android Studio y dispositivo.
