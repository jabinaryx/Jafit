package es.jabinaryx.jafit

import android.app.Application
import es.jabinaryx.jafit.data.GymRepository
import es.jabinaryx.jafit.data.local.crearBaseDeDatos

class GymApplication : Application() {
    val repository by lazy { GymRepository(crearBaseDeDatos(this).dao()) }
}