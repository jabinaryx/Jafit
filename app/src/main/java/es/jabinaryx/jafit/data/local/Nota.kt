package es.jabinaryx.jafit.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class Nota(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String,
    val fecha: String
)
