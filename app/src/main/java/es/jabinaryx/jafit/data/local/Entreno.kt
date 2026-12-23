package es.jabinaryx.jafit.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class Entreno(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fecha: String, // "2026-12-22
    val nombre: String // Torso A
)