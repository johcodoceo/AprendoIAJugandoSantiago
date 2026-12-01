"""Verificaciones locales (sin SDK Android). Usar python COMPROBACION_ETAPA4.py."""
from pathlib import Path
import re
import sqlite3

BASE = Path(__file__).parent
ROOT = BASE / 'app/src/main/java/cl/triskeledu/aprendoia'

migration_text = (ROOT/'data/local/Migrations.kt').read_text()
mig4 = migration_text.split('val MIGRATION_3_4',1)[1].split('val MIGRATION_4_5',1)[0]
sqls = []
for match in re.finditer(r'db\.execSQL\((?:"""(.*?)"""\.trimIndent\(\)|"([^"]*)")\)', mig4, re.S):
    sqls.append((match.group(1) or match.group(2)).strip())
assert len(sqls) == 5, f'Esperados 5 comandos SQL en la migracion 3-4: {len(sqls)}'

conn = sqlite3.connect(':memory:')
conn.execute('PRAGMA foreign_keys=ON')
conn.executescript('''
CREATE TABLE players (
 id INTEGER PRIMARY KEY, name TEXT NOT NULL, alias TEXT NOT NULL,
 aliasKey TEXT NOT NULL, salt TEXT NOT NULL, passwordHash TEXT NOT NULL,
 avatarId INTEGER NOT NULL, score INTEGER NOT NULL DEFAULT 0,
 qrFound INTEGER NOT NULL DEFAULT 0, videosSeen INTEGER NOT NULL DEFAULT 0,
 placesVisited INTEGER NOT NULL DEFAULT 0, selfiesCompleted INTEGER NOT NULL DEFAULT 0
);
CREATE TABLE map_points (id INTEGER PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL,
latitude REAL NOT NULL, longitude REAL NOT NULL, touristSpot INTEGER NOT NULL);
CREATE TABLE qr_contents (pointId INTEGER NOT NULL PRIMARY KEY, videoTitle TEXT NOT NULL,
 videoUrl TEXT NOT NULL, code TEXT NOT NULL,
 FOREIGN KEY (pointId) REFERENCES map_points(id) ON DELETE CASCADE);
CREATE TABLE qr_discoveries (playerId INTEGER NOT NULL, pointId INTEGER NOT NULL, scannedAtMillis INTEGER NOT NULL,
 PRIMARY KEY (playerId, pointId),
 FOREIGN KEY (playerId) REFERENCES players(id) ON DELETE CASCADE,
 FOREIGN KEY (pointId) REFERENCES map_points(id) ON DELETE CASCADE);
INSERT INTO players VALUES (1, 'Ana', 'ana','ana','s','h',1,10,1,0,1,0);
INSERT INTO players VALUES (2, 'Luis','luis','luis','s','h',1,0,0,0,0,0);
INSERT INTO map_points VALUES (1, 'Plaza de Armas', 'Punto académico', -33.437, -70.651, 1);
INSERT INTO qr_contents VALUES (1, 'Redes neuronales', 'https://www.youtube.com/watch?v=aircAruvnKk', 'demo-santiago-ia-01');
INSERT INTO qr_discoveries VALUES (1,1,1720000000000);
''')
for sql in sqls:
    conn.execute(sql)

assert conn.execute('PRAGMA user_version').fetchone() == (0,)
columns={r[1]:r for r in conn.execute('PRAGMA table_info(qr_contents)')}
assert columns['topic'][4] == "'Inteligencia Artificial'" and columns['author'][4] == "'Material educativo de referencia'"
assert conn.execute('SELECT topic,author FROM qr_contents').fetchone() == ('Redes neuronales', 'Recurso educativo externo')

# Emulación de la lógica de QrRepository + VideoRepository.
def mark(player_id, point_id):
    with conn:
        exists=conn.execute('SELECT 1 FROM qr_discoveries WHERE playerId=? AND pointId=?',(player_id,point_id)).fetchone()
        if exists is None: return 'denied'
        change=conn.execute('INSERT OR IGNORE INTO video_watches VALUES (?,?,?)',(player_id,point_id,1234)).rowcount
        if change:
            conn.execute('UPDATE players SET videosSeen=videosSeen+1 WHERE id=?',(player_id,))
            return 'saved'
        return 'already'
assert mark(2,1) == 'denied'
assert mark(1,1) == 'saved'
assert mark(1,1) == 'already'
assert conn.execute('SELECT videosSeen,score FROM players WHERE id=1').fetchone() == (1,10)
conn.execute('INSERT INTO qr_discoveries VALUES (2,1,1720000000100)')
assert mark(2,1) == 'saved'
assert conn.execute('SELECT COUNT(*) FROM video_watches').fetchone()[0] == 2
assert conn.execute('SELECT videosSeen, score FROM players WHERE id=2').fetchone() == (1,0)
conn.execute('DELETE FROM players WHERE id=1')
assert conn.execute('SELECT COUNT(*) FROM video_watches').fetchone()[0] == 1
print('OK - Migración 3->4 en SQLite')
print('OK - Rechazo de visualización sin descubrir el QR')
print('OK - Registro único por jugador y cápsula')
print('OK - Estadísticas separadas y sin puntos extra')
print('OK - Borrado en cascada de historial de visualizaciones')

nav=(ROOT/'ui/navigation/AprendoIaNavigation.kt').read_text()
assert 'Destinations.VIDEO' in nav and 'onSeeVideo' in nav and 'onViewVideo' in nav
assert 'MIGRATION_3_4' in (ROOT/'AprendoIaApplication.kt').read_text()
assert 'VideoViewModel' in (ROOT/'MainActivity.kt').read_text()
print('OK - Conexiones de navegación, MVVM y migración presentes')
print('NOTA - La compilación/ejecución de Android debe verificarse en Android Studio')
