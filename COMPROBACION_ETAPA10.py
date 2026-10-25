"""Pruebas SQLite y cableado; no reemplazan una compilación Android."""
from pathlib import Path
import sqlite3
import re

ROOT = Path(__file__).parent
SRC = ROOT / 'app/src/main/java/cl/triskeledu/aprendoia'


def assert_contains(path, *parts):
    content = (SRC / path).read_text(encoding='utf-8')
    for part in parts:
        assert part in content, f'Falta {part!r} en {path}'


conn = sqlite3.connect(':memory:')
conn.execute('PRAGMA foreign_keys=ON')
conn.executescript('''
 CREATE TABLE players(id INTEGER PRIMARY KEY, score INTEGER NOT NULL);
 CREATE TABLE map_points(id INTEGER PRIMARY KEY, title TEXT NOT NULL, touristSpot INTEGER NOT NULL);
 CREATE TABLE qr_contents(
  pointId INTEGER PRIMARY KEY REFERENCES map_points(id) ON DELETE CASCADE,
  videoTitle TEXT NOT NULL, videoUrl TEXT NOT NULL, code TEXT NOT NULL,
  topic TEXT NOT NULL DEFAULT 'Inteligencia Artificial',
  author TEXT NOT NULL DEFAULT 'Material educativo de referencia');
 CREATE TABLE qr_discoveries(playerId INTEGER NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  pointId INTEGER NOT NULL REFERENCES map_points(id) ON DELETE CASCADE,
  scannedAtMillis INTEGER NOT NULL, PRIMARY KEY(playerId, pointId));
 CREATE TABLE video_watches(playerId INTEGER NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  pointId INTEGER NOT NULL REFERENCES qr_contents(pointId) ON DELETE CASCADE,
  watchedAtMillis INTEGER NOT NULL, PRIMARY KEY(playerId, pointId));
 INSERT INTO players VALUES(21,10);
 INSERT INTO map_points VALUES (1,'Plaza de Armas',1);
 INSERT INTO qr_contents(pointId,videoTitle,videoUrl,code) VALUES
  (1, 'Video anterior','https://www.youtube.com/watch?v=aircAruvnKk','demo-santiago-ia-01');
 INSERT INTO qr_discoveries VALUES (21,1,12345678);
 INSERT INTO video_watches VALUES (21,1,23456789);
''')
# Equivalente SQL a MIGRATION_7_8 en código de Room.
assert_contains('data/local/Migrations.kt',
                'MIGRATION_7_8',
                'ALTER TABLE `qr_contents` ADD COLUMN `published` INTEGER NOT NULL DEFAULT 1')
conn.execute('ALTER TABLE qr_contents ADD COLUMN published INTEGER NOT NULL DEFAULT 1')
assert conn.execute('SELECT published FROM qr_contents').fetchone()[0] == 1
assert conn.execute('SELECT score FROM players').fetchone()[0] == 10

# El borrador editado debe usar UPDATE, nunca INSERT OR REPLACE, que borraría reproducciones.
assert_contains('data/local/QrDao.kt', '@Update', 'updateContent', 'insertContent')
conn.execute('UPDATE qr_contents SET published=0 WHERE pointId=1')
conn.execute("UPDATE qr_contents SET videoTitle='Nuevo video', published=0 WHERE pointId=1")
assert conn.execute('SELECT COUNT(*) FROM video_watches WHERE pointId=1').fetchone()[0] == 1
assert conn.execute('SELECT COUNT(*) FROM qr_discoveries WHERE pointId=1').fetchone()[0] == 1
assert conn.execute('SELECT score FROM players').fetchone()[0] == 10
assert conn.execute('SELECT published FROM qr_contents').fetchone()[0] == 0
conn.execute('UPDATE qr_contents SET published=1 WHERE pointId=1')
assert conn.execute('SELECT published FROM qr_contents').fetchone()[0] == 1

# Protecciones y rutas.
assert_contains('data/repository/CatalogManagementRepository.kt',
                'countDiscoveries(pointId)', 'countWatches(pointId)', 'countForPoint(pointId)',
                'previous?.code', 'maxOf(999L', 'pointId > 6L')
assert_contains('data/repository/QrRepository.kt', '!reference.published')
assert_contains('ui/navigation/AprendoIaNavigation.kt',
                'Destinations.MANAGE_PLACES', 'Destinations.MANAGE_CAPSULES',
                'Destinations.STAFF_QR', 'session == ActiveSession.Administrator')
assert_contains('platform/QrImageStore.kt',
                '"aprendo_ia_qr"', '"pointId"', '"videoTitle"', '"videoUrl"', '"code"',
                'MediaStore.Images.Media.EXTERNAL_CONTENT_URI')
assert_contains('AprendoIaApplication.kt', 'MIGRATION_7_8')
assert_contains('data/local/AppDatabase.kt', 'version = 9')
assert_contains('ui/screen/StaffScreen.kt', 'onManagePlaces', 'onManageCapsules')
print('Etapa 10: 15 comprobaciones locales SQL/código OK')
