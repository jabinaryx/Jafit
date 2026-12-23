package es.jabinaryx.jafit.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class Rutina(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String
)

