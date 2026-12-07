// Configuración del módulo "app"
plugins {
    id("com.android.application")            // Esto es una app de Android
    id("org.jetbrains.kotlin.android")       // Escrita en Kotlin
    id("org.jetbrains.kotlin.plugin.compose") // Usa Jetpack Compose
    id("com.google.devtools.ksp")            // KSP: genera el código de Room
}

android {
    namespace = "com.example.detectorsismos"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.detectorsismos"
        minSdk = 24        // Android 7.0 en adelante
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true // Activa Jetpack Compose
    }
}

dependencies {
    // Compose (la interfaz)
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")

    // ViewModel para Compose (MVVM)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Room (base de datos local)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")      // Soporte de corrutinas y Flow
    ksp("androidx.room:room-compiler:2.6.1")             // Genera el código del DAO

    // Retrofit (peticiones HTTP) + Gson (convierte objetos a JSON)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
}
