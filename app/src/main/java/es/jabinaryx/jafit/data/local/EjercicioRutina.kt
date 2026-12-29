package es.jabinaryx.jafit.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    foreignKeys = [ForeignKey(
        entity = Rutina::class,
        parentColumns = ["id"],
        childColumns = ["rutinaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("rutinaId")]
)
data class EjercicioRutina(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rutinaId: Long,
    val nombre: String,
    @ColumnInfo(defaultValue = "0") val orden: Int = 0
)