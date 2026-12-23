package es.jabinaryx.jafit.data.local

import androidx.room3.Embedded

data class UltimaVez(
    @Embedded val ejercicio: EjercicioRealizado,
    val fecha: String
)
