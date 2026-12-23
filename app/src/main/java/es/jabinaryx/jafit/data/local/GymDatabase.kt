package es.jabinaryx.jafit.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [Entreno::class, EjercicioRealizado::class],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao
}

fun crearBaseDeDatos(context: Context) : GymDatabase =
    Room.databaseBuilder<GymDatabase>(context.applicationContext, "gym.db")
        .setDriver(AndroidSQLiteDriver())
        .build();