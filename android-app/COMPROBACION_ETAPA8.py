"""Pruebas locales (sin Android SDK) de la lógica SQL de migración y preferencias."""
import sqlite3
import unittest


class Etapa8SqliteTests(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(':memory:')
        self.db.execute('PRAGMA foreign_keys=ON')
        self.db.executescript('''
            CREATE TABLE players (
                id INTEGER PRIMARY KEY, name TEXT NOT NULL, alias TEXT NOT NULL,
                score INTEGER NOT NULL
            );
            INSERT INTO players VALUES (1,'Ana','ana',110),(2,'Leo','leo',10);
            CREATE TABLE qr_discoveries (playerId INTEGER NOT NULL, pointId INTEGER NOT NULL,
                PRIMARY KEY(playerId,pointId),
                FOREIGN KEY(playerId) REFERENCES players(id) ON DELETE CASCADE);
            INSERT INTO qr_discoveries VALUES (1,2);
        ''')
        # SQL de MIGRATION_5_6 aplicado sobre una base que ya contenía jugadores.
        self.db.executescript('''
            CREATE TABLE IF NOT EXISTS player_preferences (
                playerId INTEGER NOT NULL, notificationsEnabled INTEGER NOT NULL,
                PRIMARY KEY(playerId), FOREIGN KEY(playerId) REFERENCES players(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE);
            INSERT INTO player_preferences (playerId, notificationsEnabled)
                SELECT id, 1 FROM players;
            CREATE TABLE IF NOT EXISTS staff_preferences (
                roleKey TEXT NOT NULL, notificationsEnabled INTEGER NOT NULL, PRIMARY KEY(roleKey));
            INSERT INTO staff_preferences (roleKey, notificationsEnabled)
                VALUES ('admin',1),('gencont',1);
        ''')

    def tearDown(self): self.db.close()

    def test_players_not_modified(self):
        self.assertEqual(self.db.execute('SELECT id,score FROM players ORDER BY id').fetchall(), [(1,110),(2,10)])
        self.assertEqual(self.db.execute('SELECT * FROM qr_discoveries').fetchall(), [(1,2)])

    def test_existing_players_receive_enabled(self):
        self.assertEqual(self.db.execute('SELECT * FROM player_preferences ORDER BY playerId').fetchall(), [(1,1),(2,1)])

    def test_users_independent(self):
        self.db.execute('UPDATE player_preferences SET notificationsEnabled=0 WHERE playerId=1')
        self.assertEqual(self.db.execute('SELECT notificationsEnabled FROM player_preferences WHERE playerId=2').fetchone(),(1,))

    def test_fixed_roles_independent(self):
        self.db.execute("UPDATE staff_preferences SET notificationsEnabled=0 WHERE roleKey='admin'")
        self.assertEqual(self.db.execute("SELECT notificationsEnabled FROM staff_preferences WHERE roleKey='gencont'").fetchone(),(1,))

    def test_delete_player_cascades_preference(self):
        self.db.execute('DELETE FROM players WHERE id=1')
        self.assertEqual(self.db.execute('SELECT * FROM player_preferences').fetchall(),[(2,1)])
        self.assertEqual(self.db.execute('SELECT * FROM qr_discoveries').fetchall(),[])

    def test_new_player_can_start_with_no_preference(self):
        self.db.execute("INSERT INTO players VALUES (3,'Luis','luis',0)")
        self.assertIsNone(self.db.execute('SELECT * FROM player_preferences WHERE playerId=3').fetchone())
        self.db.execute('INSERT INTO player_preferences VALUES (3,0)')
        self.assertEqual(self.db.execute('SELECT notificationsEnabled FROM player_preferences WHERE playerId=3').fetchone(),(0,))

    def test_foreign_keys_are_enforced(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute('INSERT INTO player_preferences VALUES (999,0)')

if __name__ == '__main__': unittest.main(verbosity=2)
