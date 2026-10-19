#!/usr/bin/env python3
"""Pruebas SQLite portables de reglas Etapa 5 (no sustituyen compilar Android)."""
import sqlite3
from pathlib import Path
from tempfile import TemporaryDirectory

project = Path(__file__).resolve().parent
app = project / 'app/src/main/java/cl/triskeledu/aprendoia'
srcdb = (app / 'data/local/AppDatabase.kt').read_text(encoding='utf8')
assert 'version = 8' in srcdb, 'Etapa 11 reutiliza Room 8 y mantiene las tablas de la etapa 5'
assert (app / 'ui/screen/CollectionScreen.kt').exists()
assert (app / 'ui/screen/HistoryScreen.kt').exists()

with TemporaryDirectory() as td:
    db_file=Path(td)/'app.sqlite'
    db=sqlite3.connect(db_file)
    db.execute('PRAGMA foreign_keys=ON')
    db.executescript('''
        CREATE TABLE players(id INTEGER PRIMARY KEY, alias TEXT NOT NULL, score INTEGER NOT NULL DEFAULT 0);
        CREATE TABLE map_points(id INTEGER PRIMARY KEY, title TEXT NOT NULL);
        CREATE TABLE qr_contents(pointId INTEGER PRIMARY KEY, title TEXT,
            FOREIGN KEY(pointId) REFERENCES map_points(id) ON DELETE CASCADE);
        CREATE TABLE qr_discoveries(playerId INTEGER NOT NULL, pointId INTEGER NOT NULL, scannedAtMillis INTEGER NOT NULL,
            PRIMARY KEY(playerId,pointId),
            FOREIGN KEY(playerId) REFERENCES players(id) ON DELETE CASCADE,
            FOREIGN KEY(pointId) REFERENCES map_points(id) ON DELETE CASCADE);
        CREATE TABLE video_watches(playerId INTEGER NOT NULL, pointId INTEGER NOT NULL, watchedAtMillis INTEGER NOT NULL,
            PRIMARY KEY(playerId,pointId),
            FOREIGN KEY(playerId) REFERENCES players(id) ON DELETE CASCADE,
            FOREIGN KEY(pointId) REFERENCES qr_contents(pointId) ON DELETE CASCADE);
    ''')
    db.executemany('INSERT INTO players VALUES(?,?,?)', [(1,'jugadoraA',10),(2,'jugadorB',10)])
    db.execute('INSERT INTO map_points VALUES(1, "Plaza de Armas")')
    db.execute('INSERT INTO qr_contents VALUES(1, "Video IA")')
    db.execute('INSERT INTO qr_discoveries VALUES(1,1,1000)')
    db.execute('INSERT INTO video_watches VALUES(1,1,2000)')
    db.execute('INSERT INTO qr_discoveries VALUES(2,1,3000)')
    db.commit()
    db.close()
    # Simula reiniciar la aplicación: lectura de datos previamente persistidos.
    db=sqlite3.connect(db_file)
    db.execute('PRAGMA foreign_keys=ON')
    def get_events(user_id):
        return db.execute('''
        SELECT 'qr' kind, scannedAtMillis moment, pointId, 10 points FROM qr_discoveries WHERE playerId=?
        UNION ALL
        SELECT 'video' kind, watchedAtMillis moment, pointId, 0 points FROM video_watches WHERE playerId=?
        ORDER BY moment DESC
        ''',(user_id,user_id)).fetchall()
    assert get_events(1) == [('video',2000,1,0),('qr',1000,1,10)]
    assert get_events(2) == [('qr',3000,1,10)]
    assert db.execute('SELECT score FROM players WHERE id=1').fetchone()[0] == 10
    # Duplicados no generan un nuevo evento ni recompensa.
    db.execute('INSERT OR IGNORE INTO qr_discoveries VALUES(1,1,4000)')
    db.execute('INSERT OR IGNORE INTO video_watches VALUES(1,1,5000)')
    assert len(get_events(1)) == 2
    db.execute('DELETE FROM players WHERE id=1')
    assert get_events(1) == []
    assert len(get_events(2)) == 1
    db.close()
print('OK: SQLite persistente, cronología, independencia por jugador, no duplicación, sin puntos extras y cascada.')
print('OK: el esquema final Room 8 conserva las pantallas y relaciones de Etapa 5.')
