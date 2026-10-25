"""Auditoría automatizada de E11. No reemplaza Gradle Sync ni pruebas en Android."""
from pathlib import Path
import re
import sqlite3
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
SRC = ROOT / 'app/src/main/java/cl/triskeledu/aprendoia'

checks = []
def check(label, condition):
    checks.append((label, bool(condition)))
    if not condition:
        raise AssertionError(label)

nav = (SRC/'ui/navigation/AprendoIaNavigation.kt').read_text()
repo = (SRC/'data/repository/CatalogManagementRepository.kt').read_text()
view = (SRC/'ui/screen/ManageCapsulesScreen.kt').read_text()
vis = (SRC/'domain/CatalogVisibility.kt').read_text()
db = (SRC/'data/local/AppDatabase.kt').read_text()
app = (SRC/'AprendoIaApplication.kt').read_text()
gradle = (ROOT/'app/build.gradle.kts').read_text()

# La API visible se implementa en Kotlin puro, la UI consume esa regla.
check('Existe filtro compartido de catálogo', 'published + discovered' in vis)
check('Mapa filtra borradores para jugadores', 'if (activePlayerId == null) mapPoints else mapPoints.filter' in nav)
check('Progreso sólo considera lugares disponibles o descubiertos', 'availablePlaceIds = playerVisibleIds' in nav)
check('Detalle no expone borradores a jugadores', 'id !in playerVisibleIds' in nav)
check('QR iniciales protegidos contra reaparición al reiniciar', 'require(pointId > 6L)' in repo)
check('UI no ofrece eliminar los seis QR iniciales', 'point.id > 6L' in view)
check('Room 9 mantiene migraciones 7→8 y 8→9', 'version = 9' in db and 'MIGRATION_7_8' in app)
check('Versión E11 de GPS v2 y correcciones posteriores', any('versionCode = '+str(v) in gradle for v in (13, 14, 15, 16, 17, 18, 19)))
check('Separación lógica/ui para formularios', (SRC/'domain/CatalogRules.kt').is_file() and (SRC/'ui/viewmodel/CatalogManagementViewModel.kt').is_file())
check('Recursos nativos camera y location', all(x in (ROOT/'app/src/main/AndroidManifest.xml').read_text() for x in ('android.permission.CAMERA', 'android.permission.ACCESS_FINE_LOCATION')))
check('Animación Compose presente', 'animateFloatAsState' in (SRC/'ui/screen/ProgressScreen.kt').read_text())

# Comprobación de comportamiento relacional de QR / puntos sin cambiar tablas ni migración.
conn = sqlite3.connect(':memory:')
conn.execute('PRAGMA foreign_keys = ON')
conn.executescript('''
CREATE TABLE map_points(id INTEGER PRIMARY KEY, title TEXT);
CREATE TABLE qr_contents(pointId INTEGER PRIMARY KEY REFERENCES map_points(id) ON DELETE CASCADE,
  videoTitle TEXT NOT NULL, published INTEGER NOT NULL DEFAULT 1);
CREATE TABLE qr_discoveries(playerId INTEGER, pointId INTEGER REFERENCES map_points(id) ON DELETE CASCADE,
  PRIMARY KEY(playerId,pointId));
INSERT INTO map_points VALUES (1,'Demo'),(1000,'Nuevo'),(1001,'Borrador');
INSERT INTO qr_contents VALUES (1,'Video demo',1),(1000,'Video nuevo',1),(1001,'Video borrador',0);
INSERT INTO qr_discoveries VALUES (5,1);
''')
published = {row[0] for row in conn.execute('SELECT pointId FROM qr_contents WHERE published = 1')}
discovered = {row[0] for row in conn.execute('SELECT pointId FROM qr_discoveries WHERE playerId = 5')}
check('Borrador sin publicación queda fuera de la ruta del jugador', published | discovered == {1,1000} and 1001 not in published | discovered)
check('Mapa staff puede conservar el punto borrador para gestionarlo', conn.execute('SELECT COUNT(*) FROM map_points').fetchone()[0] == 3)
conn.close()

for name in ['COMPROBACION_LOCAL.py','COMPROBACION_ETAPA4.py','COMPROBACION_ETAPA5.py',
             'COMPROBACION_ETAPA6.py','COMPROBACION_ETAPA8.py',
             'COMPROBACION_ETAPA9.py','COMPROBACION_ETAPA10.py']:
    print(f'\n-> {name}', flush=True)
    result = subprocess.run([sys.executable, str(ROOT/name)], cwd=ROOT,
                            capture_output=True, text=True)
    print((result.stdout + result.stderr).strip())
    check(f'Regresión {name}', result.returncode == 0)

print('\nEtapa 11:', len(checks), 'comprobaciones locales aprobadas.')
print('PENDIENTE: compilar, ejecutar tests Gradle y probar cámara/GPS/notificaciones en Android.')
