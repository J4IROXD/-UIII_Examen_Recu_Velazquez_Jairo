# Detector de Movimientos Bruscos

App Android con Kotlin + Jetpack Compose, arquitectura MVVM, Room y Retrofit.

## Archivos (app/src/main/java/com/example/detectorsismos/)
- **MainActivity.kt** → VISTA: la pantalla (fuerza G, slider, mensaje, historial).
- **SismoViewModel.kt** → VIEWMODEL: lee el acelerómetro, calcula G = √(x²+y²+z²),
  revisa el umbral y lanza la corrutina que guarda en Room y manda el POST.
- **Database.kt** → MODELO: Room (Entidad `Registro`, `RegistroDao`, `AppDatabase`).
- **Api.kt** → MODELO: Retrofit (POST a `http://localhost:8080/api/`).

## Si el Gradle Sync falla con "Incompatible Gradle JVM version"
Settings → Build, Execution, Deployment → Build Tools → Gradle → **Gradle JDK** → elige
una versión 17 o 21 (o "Download JDK…" → versión 21) → OK → Sync.
