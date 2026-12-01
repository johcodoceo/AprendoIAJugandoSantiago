"""Comprobación independiente de datos demo, lectura de PNG y SQL, no reemplaza compilar Android."""
from pathlib import Path
import cv2, json, sqlite3

base = Path(__file__).resolve().parent
files=sorted((base/'QR_PRUEBA').glob('contenido_qr_*.json'))
assert len(files)==6
items=[json.loads(f.read_text('utf8')) for f in files]
assert [x['pointId'] for x in items]==list(range(1,7))
assert len({x['code'] for x in items})==6
for i,item in enumerate(items,1):
    assert item['type']=='aprendo_ia_qr' and item['version']==1
    assert item['videoUrl'].startswith('https://')
    png=list((base/'QR_PRUEBA').glob(f'QR_{i:02}_*.png'))[0]
    decoded,pts,_=cv2.QRCodeDetector().detectAndDecode(cv2.imread(str(png)))
    assert json.loads(decoded)==item, f'QR_{i:02} no se pudo leer'
print('OK: los seis QR se leen y contienen JSON completo.')

# Verifica efectos equivalentes a las migraciones y reglas del repositorio con SQLite real.
con=sqlite3.connect(':memory:')
con.execute('PRAGMA foreign_keys = ON')
con.executescript('''
CREATE TABLE players (id INTEGER PRIMARY KEY, name TEXT NOT NULL, score INTEGER NOT NULL DEFAULT 0,
qrFound INTEGER NOT NULL DEFAULT 0, placesVisited INTEGER NOT NULL DEFAULT 0);
CREATE TABLE map_points (id INTEGER PRIMARY KEY, title TEXT NOT NULL);
INSERT INTO players VALUES (1,'Jugadora A',0,0,0),(2,'Jugador B',0,0,0);
INSERT INTO map_points VALUES (1,'Plaza de Armas'),(2,'Cerro Santa Lucía');
CREATE TABLE IF NOT EXISTS qr_contents (
  pointId INTEGER NOT NULL, videoTitle TEXT NOT NULL, videoUrl TEXT NOT NULL, code TEXT NOT NULL,
  PRIMARY KEY(pointId), FOREIGN KEY(pointId) REFERENCES map_points(id) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS qr_discoveries (
  playerId INTEGER NOT NULL, pointId INTEGER NOT NULL, scannedAtMillis INTEGER NOT NULL,
  PRIMARY KEY(playerId, pointId),
  FOREIGN KEY(playerId) REFERENCES players(id) ON UPDATE NO ACTION ON DELETE CASCADE,
  FOREIGN KEY(pointId) REFERENCES map_points(id) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS index_qr_discoveries_pointId ON qr_discoveries(pointId);
''')
for item in items[:2]:
    con.execute('INSERT INTO qr_contents VALUES(?,?,?,?)', (item['pointId'],item['videoTitle'],item['videoUrl'],item['code']))

def scan(player,point):
    with con:
        before=con.total_changes
        con.execute('INSERT OR IGNORE INTO qr_discoveries VALUES (?, ?, ?)',(player,point,123))
        if con.total_changes==before: return 0
        assert con.execute('UPDATE players SET score=score+10,qrFound=qrFound+1,placesVisited=placesVisited+1 WHERE id=?',(player,)).rowcount==1
        return 10

assert scan(1,1)==10
assert scan(1,1)==0
assert scan(2,1)==10
assert scan(1,2)==10
assert con.execute('SELECT score,qrFound,placesVisited FROM players WHERE id=1').fetchone()==(20,2,2)
assert con.execute('SELECT score,qrFound,placesVisited FROM players WHERE id=2').fetchone()==(10,1,1)
con.execute('DELETE FROM players WHERE id=1')
assert con.execute('SELECT COUNT(*) FROM qr_discoveries WHERE playerId=1').fetchone()[0]==0
assert con.execute('SELECT COUNT(*) FROM qr_discoveries WHERE playerId=2').fetchone()[0]==1
print('OK: no duplicados, puntos independientes, cascada de borrado y SQL relacional.')
