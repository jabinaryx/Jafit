package es.jabinaryx.jafit.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [Entreno::class, EjercicioRealizado::class, Rutina::class, EjercicioRutina::class, Nota::class],
    version = 4,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao
}

val MIGRACION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.executeSQL("CREATE TABLE IF NOT EXISTS `Rutina` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL)")
        connection.executeSQL("CREATE TABLE IF NOT EXISTS `EjercicioRutina` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `rutinaId` INTEGER NOT NULL, `nombre` TEXT NOT NULL, FOREIGN KEY(`rutinaId`) REFERENCES `Rutina`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
        connection.executeSQL("CREATE INDEX IF NOT EXISTS `index_EjercicioRutina_rutinaId` ON `EjercicioRutina` (`rutinaId`)")
    }
}

val MIGRACION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.executeSQL("ALTER TABLE `EjercicioRealizado` ADD COLUMN `incremento` REAL")
        connection.executeSQL("CREATE TABLE IF NOT EXISTS `Nota` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `texto` TEXT NOT NULL, `fecha` TEXT NOT NULL)")
    }
}

val MIGRACION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        for (tabla in listOf("EjercicioRealizado", "EjercicioRutina")) {
            connection.executeSQL("ALTER TABLE `$tabla` ADD COLUMN `orden` INTEGER NOT NULL DEFAULT 0")
            connection.executeSQL("UPDATE `$tabla` SET `orden` = `id`")
        }
    }
}

fun crearBaseDeDatos(context: Context) : GymDatabase =
    Room.databaseBuilder<GymDatabase>(context.applicationContext, "gym.db")
        .setDriver(AndroidSQLiteDriver())
        .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
        .build();