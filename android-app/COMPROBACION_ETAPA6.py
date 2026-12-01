"""Comprueba mediante SQLite estándar las reglas de la nueva tabla (sin Android SDK)."""
import sqlite3

c = sqlite3.connect(':memory:')
c.execute('PRAGMA foreign_keys=ON')
c.executescript('''
CREATE TABLE players(id INTEGER PRIMARY KEY, score INTEGER NOT NULL DEFAULT 0, selfiesCompleted INTEGER NOT NULL DEFAULT 0);
CREATE TABLE map_points(id INTEGER PRIMARY KEY, touristSpot INTEGER NOT NULL);
CREATE TABLE qr_discoveries(playerId INTEGER NOT NULL, pointId INTEGER NOT NULL,
    PRIMARY KEY(playerId, pointId),
    FOREIGN KEY(playerId) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY(pointId) REFERENCES map_points(id) ON DELETE CASCADE);
INSERT INTO players(id) VALUES (1), (2);
INSERT INTO map_points(id,touristSpot) VALUES (1,1), (2,0);
INSERT INTO qr_discoveries(playerId,pointId) VALUES(1,1),(2,1),(1,2);
''')
from pathlib import Path
raw = (Path(__file__).parent / 'app/src/main/java/cl/triskeledu/aprendoia/data/local/Migrations.kt').read_text()
s = raw.split('val MIGRATION_4_5', 1)[1].split('val MIGRATION_', 1)[0]
create = s.split('CREATE TABLE IF NOT EXISTS', 1)[1].split('""".trimIndent()', 1)[0]
c.execute('CREATE TABLE IF NOT EXISTS' + create)
c.execute('CREATE INDEX IF NOT EXISTS index_selfie_rewards_pointId ON selfie_rewards (pointId)')


def reward(player, place):
    c.execute('BEGIN')
    try:
        if not c.execute('SELECT touristSpot FROM map_points WHERE id=?', (place,)).fetchone()[0]:
            c.rollback(); return False
        if not c.execute('SELECT 1 FROM qr_discoveries WHERE playerId=? AND pointId=?', (player, place)).fetchone():
            c.rollback(); return False
        inserted = c.execute('INSERT OR IGNORE INTO selfie_rewards(playerId,pointId,photoUri,awardedAtMillis) VALUES(?,?,?,?)',
                (player,place,f'content://test/{player}-{place}',100))
        if inserted.rowcount == 0:
            c.rollback(); return False
        c.execute('UPDATE players SET score=score+100,selfiesCompleted=selfiesCompleted+1 WHERE id=?',(player,))
        c.commit(); return True
    except Exception:
        c.rollback(); raise

assert reward(1,1)
assert not reward(1,1)
assert reward(2,1)
assert not reward(1,2)
assert c.execute('SELECT score,selfiesCompleted FROM players WHERE id=1').fetchone() == (100,1)
assert c.execute('SELECT score,selfiesCompleted FROM players WHERE id=2').fetchone() == (100,1)
assert c.execute('SELECT COUNT(*) FROM selfie_rewards').fetchone()[0] == 2
c.execute('DELETE FROM players WHERE id=1')
assert c.execute('SELECT COUNT(*) FROM selfie_rewards').fetchone()[0] == 1
c.execute('PRAGMA user_version=5')
assert c.execute('PRAGMA foreign_key_check').fetchall() == []
print('OK: migración, unicidad, puntos, jugadores independientes, restricciones y cascada')
