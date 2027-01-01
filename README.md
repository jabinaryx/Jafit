# Jafit

App Android para registrar entrenamientos de gimnasio. Nace para sustituir el bloc de notas donde apuntaba cada día mis rutinas, pesos y repeticiones y al ver que la mayoría de aplicaciones de este tipo son complejas de usar y/o de pago.

## Capturas

| Entrenos | Detalle Entrenos | Rutinas | Detalle Rutinas | Calendario | Gráfico | Notas
|---|---|---|---|---|---|---|
| <img src="screenshots/entrenos.png" width="200"> | <img src="screenshots/detalleEntrenos.png" width="200"> | <img src="screenshots/rutinas.png" width="200"> | <img src="screenshots/detalleRutinas.png" width="200"> | <img src="screenshots/calendario.png" width="200"> | <img src="screenshots/grafico.png" width="200"> | <img src="screenshots/notas.png" width="200">

## Funcionalidades

- **Entrenos:** registro por fecha, con peso, series y repeticiones de cada ejercicio.
- **Rutinas:** plantillas (p. ej. Torso A) que crean el entreno de hoy con los últimos pesos.
- **Progresión:** marca de «subir peso» con la cantidad, que se suma al empezar la siguiente rutina.
- **Última vez:** muestra el registro anterior de cada ejercicio.
- **Gráfica:** evolución del peso máximo por ejercicio.
- **Calendario:** días entrenados y objetivo mensual configurable.
- **Orden:** ejercicios reordenables arrastrando.
- **Notas:** apuntes sueltos.

Los datos se guardan solo en el dispositivo. La app no tiene servidor.

## Tecnologías

- Kotlin, Coroutines y Flow
- Jetpack Compose y Material 3
- Room 3 (SQLite) con KSP
- [Reorderable](https://github.com/Calvin-LL/Reorderable)

## Arquitectura

MVVM con Repository:

```
Pantalla (Compose) → ViewModel → Repository → DAO → SQLite
```

La interfaz observa los datos mediante `Flow`, así que se actualiza sola cuando cambia la base de datos.

```
data/   entidades, DAO, base de datos y repository
ui/     pantallas, ViewModels, componentes y tema
```

## Decisiones técnicas

- **Migraciones de Room** (versión 1 a 4) para cambiar el esquema sin perder datos.
- **Plan y registro separados:** editar una rutina no altera los entrenos ya hechos.
- **Sin inyección de dependencias externa:** el repository se crea una vez en `Application`.
- **Gráfica propia con `Canvas`**, sin librerías.

## Cómo ejecutarla

1. Clona el repositorio y ábrelo con una versión reciente de Android Studio.
2. Sincroniza Gradle.
3. Ejecuta en un emulador o móvil con Android 10 (API 29) o superior.

