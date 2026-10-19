"""Pruebas sqlite3 locales (sin Android SDK); no sustituye una compilación Android real."""
import sqlite3
from pathlib import Path

c = sqlite3.connect(':memory:')
c.execute('PRAGMA foreign_keys=ON')
c.executescript('''
CREATE TABLE players(id INTEGER PRIMARY KEY, name TEXT NOT NULL, score INTEGER NOT NULL);
CREATE TABLE player_preferences(playerId INTEGER PRIMARY KEY, notificationsEnabled INTEGER NOT NULL,
 FOREIGN KEY(playerId) REFERENCES players(id) ON DELETE CASCADE);
CREATE TABLE qr_discoveries(playerId INTEGER NOT NULL, pointId INTEGER NOT NULL,
 PRIMARY KEY(playerId,pointId));
INSERT INTO players VALUES(1,'Uno',110),(2,'Dos',20);
INSERT INTO player_preferences VALUES(1,1),(2,0);
INSERT INTO qr_discoveries VALUES(1,3),(2,1);
''')
# Debe coincidir con MIGRATION_6_7.
c.executescript('''
CREATE TABLE IF NOT EXISTS `local_notifications` (
`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
`ownerKey` TEXT NOT NULL,
`playerId` INTEGER,
`title` TEXT NOT NULL,
`message` TEXT NOT NULL,
`type` TEXT NOT NULL,
`destination` TEXT NOT NULL,
`pointId` INTEGER,
`createdAtMillis` INTEGER NOT NULL,
`isRead` INTEGER NOT NULL,
FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS `index_local_notifications_playerId` ON `local_notifications` (`playerId`);
CREATE INDEX IF NOT EXISTS `index_local_notifications_ownerKey` ON `local_notifications` (`ownerKey`);
''')
assert c.execute('SELECT score FROM players WHERE id=1').fetchone()[0]==110
assert c.execute('SELECT COUNT(*) FROM qr_discoveries').fetchone()[0]==2
assert c.execute('SELECT notificationsEnabled FROM player_preferences WHERE playerId=2').fetchone()[0]==0

def insert(owner, pid, title, typ='TEST', millis=1000):
    return c.execute('''INSERT INTO local_notifications
     (ownerKey,playerId,title,message,type,destination,pointId,createdAtMillis,isRead)
     VALUES (?,?,?,?,?,'MAP',NULL,?,0)''',(owner,pid,title,'mensaje',typ,millis)).lastrowid

a=insert('player:1',1,'Prueba uno')
b=insert('player:2',2,'Prueba dos')
cid=insert('admin',None,'Prueba admin')
insert('player:1',1,'Otra prueba',millis=2000)
assert len(c.execute("SELECT id FROM local_notifications WHERE ownerKey='player:1'").fetchall())==2
assert c.execute("SELECT title FROM local_notifications WHERE ownerKey='player:1' ORDER BY createdAtMillis DESC,id DESC LIMIT 1").fetchone()[0]=='Otra prueba'
# Operaciones WHERE ownerKey: ni cambios ni lectura en otros perfiles.
c.execute('UPDATE local_notifications SET isRead=1 WHERE id=? AND ownerKey=?',(b,'player:1'))
assert c.execute('SELECT isRead FROM local_notifications WHERE id=?',(b,)).fetchone()[0]==0
c.execute('UPDATE local_notifications SET isRead=1 WHERE id=? AND ownerKey=?',(a,'player:1'))
assert c.execute('SELECT isRead FROM local_notifications WHERE id=?',(a,)).fetchone()[0]==1
c.execute('DELETE FROM players WHERE id=1')
assert c.execute("SELECT COUNT(*) FROM local_notifications WHERE ownerKey='player:1'").fetchone()[0]==0
assert c.execute("SELECT COUNT(*) FROM local_notifications WHERE ownerKey='player:2'").fetchone()[0]==1
assert c.execute('SELECT COUNT(*) FROM local_notifications WHERE id=?',(cid,)).fetchone()[0]==1
print('OK: migración 6->7, datos previos, filtros por cuenta, orden, lectura, FK CASCADE, personal.')

# Verificaciones de cableado y dependencias básicas.
root=Path(__file__).parent/'app/src/main/java/cl/triskeledu/aprendoia'
nav=(root/'ui/navigation/AprendoIaNavigation.kt').read_text()
assert 'Destinations.NOTIFICATIONS' in nav and 'noticesVm.qrDiscovered' in nav
assert 'noticesVm.videoWatched' in nav and 'noticesVm.selfieAwarded' in nav
assert 'resolveSystemTap' in nav
app=(root/'AprendoIaApplication.kt').read_text()
assert 'MIGRATION_6_7' in app
assert '<uses-permission android:name="android.permission.POST_NOTIFICATIONS"' in (
    Path(__file__).parent/'app/src/main/AndroidManifest.xml').read_text()
print('OK: rutas, eventos QR/video/selfie, migración, permiso notificaciones.')
