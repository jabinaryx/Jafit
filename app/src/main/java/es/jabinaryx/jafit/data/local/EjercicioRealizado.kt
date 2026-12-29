package es.jabinaryx.jafit.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(foreignKeys = [ForeignKey(
    entity = Entreno::class,
    parentColumns = ["id"],
    childColumns = ["entrenoId"],
    onDelete = ForeignKey.CASCADE // borrar un entreno borra sus ejercicios
)],
    indices = [Index("entrenoId")])
data class EjercicioRealizado(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entrenoId: Long,
    val nombre: String,
    val peso: Double,
    val series: Int,
    val repes: String,
    val subirPeso: Boolean,
    val incremento: Double? = null,
    @ColumnInfo(defaultValue = "0") val orden: Int = 0
)
