package cl.triskeledu.aprendoia.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** IMPORTANTE: agrega la nueva tabla y conserva los perfiles creados en Etapa 1. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `map_points` (
                `id` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL,
                `touristSpot` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
        """.trimIndent())
    }
}

/** Agrega catálogo y descubrimientos QR; mantiene jugadores/puntos de Etapas 1 y 2. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `qr_contents` (
                `pointId` INTEGER NOT NULL,
                `videoTitle` TEXT NOT NULL,
                `videoUrl` TEXT NOT NULL,
                `code` TEXT NOT NULL,
                PRIMARY KEY(`pointId`),
                FOREIGN KEY(`pointId`) REFERENCES `map_points`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `qr_discoveries` (
                `playerId` INTEGER NOT NULL,
                `pointId` INTEGER NOT NULL,
                `scannedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`playerId`, `pointId`),
                FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`pointId`) REFERENCES `map_points`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_qr_discoveries_pointId` ON `qr_discoveries` (`pointId`)")
    }
}


/** Etapa 4: añade metadatos de cápsula y visualizaciones sin borrar los QR/jugadores. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `qr_contents` ADD COLUMN `topic` TEXT NOT NULL DEFAULT 'Inteligencia Artificial'")
        db.execSQL("ALTER TABLE `qr_contents` ADD COLUMN `author` TEXT NOT NULL DEFAULT 'Material educativo de referencia'")
        db.execSQL("""
            UPDATE `qr_contents` SET `topic` = 'Redes neuronales', `author` = 'Recurso educativo externo'
            WHERE `code` LIKE 'demo-santiago-ia-%'
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `video_watches` (
                `playerId` INTEGER NOT NULL,
                `pointId` INTEGER NOT NULL,
                `watchedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`playerId`, `pointId`),
                FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`pointId`) REFERENCES `qr_contents`(`pointId`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_video_watches_pointId` ON `video_watches` (`pointId`)")
    }
}

/** Etapa 6: bonificaciones únicas con fotografía. No modifica registros anteriores. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `selfie_rewards` (
                `playerId` INTEGER NOT NULL,
                `pointId` INTEGER NOT NULL,
                `photoUri` TEXT NOT NULL,
                `awardedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`playerId`, `pointId`),
                FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`pointId`) REFERENCES `map_points`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_selfie_rewards_pointId` ON `selfie_rewards` (`pointId`)")
    }
}


/** Etapa 8: configuración local por rol y jugador, sin modificar estadísticas ni contraseñas. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `player_preferences` (
                `playerId` INTEGER NOT NULL,
                `notificationsEnabled` INTEGER NOT NULL,
                PRIMARY KEY(`playerId`),
                FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("""
            INSERT INTO `player_preferences` (`playerId`, `notificationsEnabled`)
            SELECT `id`, 1 FROM `players`
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `staff_preferences` (
                `roleKey` TEXT NOT NULL,
                `notificationsEnabled` INTEGER NOT NULL,
                PRIMARY KEY(`roleKey`)
            )
        """.trimIndent())
        db.execSQL("INSERT INTO `staff_preferences` (`roleKey`, `notificationsEnabled`) VALUES ('admin', 1), ('gencont', 1)")
    }
}


/** Etapa 9: bandeja local por cuenta; conserva íntegros QR, puntajes y preferencias. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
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
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_notifications_playerId` ON `local_notifications` (`playerId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_notifications_ownerKey` ON `local_notifications` (`ownerKey`)")
    }
}


/** Etapa 10: los seis videos previos continúan publicados; los nuevos son borradores. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `qr_contents` ADD COLUMN `published` INTEGER NOT NULL DEFAULT 1")
    }
}

/** Mejora visual y formulario: agrega datos de contacto sin perder perfiles existentes. */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `players` ADD COLUMN `email` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `players` ADD COLUMN `phone` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `players` ADD COLUMN `address` TEXT NOT NULL DEFAULT ''")
    }
}

/** Conserva los premios EP4; null distingue fotografías aún no sincronizadas. */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `selfie_rewards` ADD COLUMN `remoteId` TEXT")
    }
}
