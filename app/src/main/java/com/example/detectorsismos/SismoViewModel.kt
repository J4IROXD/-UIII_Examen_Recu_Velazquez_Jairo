package com.example.detectorsismos

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt
import android.widget.Toast
// ===================== VIEWMODEL (la lógica de la app) =====================
// AndroidViewModel nos da acceso al "application" (lo necesitamos para el sensor y Room).
// SensorEventListener nos permite recibir los datos del acelerómetro.
class SismoViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    // ---------- Estado que la pantalla observa ----------
    // Cuando cambian estas variables, Compose redibuja la pantalla automáticamente.
    var fuerzaG by mutableFloatStateOf(0f)        // Fuerza G actual
        private set
    var umbral by mutableFloatStateOf(15f)        // Valor del slider (sensibilidad)
        private set
    var mensaje by mutableStateOf("Esperando movimiento...") // Texto de estado / errores
        private set

    // ---------- Fuentes de datos ----------
    private val dao = AppDatabase.obtener(application).registroDao() // Room
    private val api = RetrofitClient.api                             // Retrofit

    // Lista de registros guardados (Flow de Room, se actualiza sola)
    val historial = dao.obtenerTodos()

    // ---------- Sensor ----------
    private val sensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Sirve para registrar el evento solo UNA vez cada que se cruza el umbral
    // (si no, un solo golpe guardaría decenas de registros)
    private var arribaDelUmbral = false

    // init: se ejecuta al crear el ViewModel -> empezamos a escuchar el acelerómetro
    init {
        sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI)
    }

    // Se llama cada vez que el acelerómetro tiene una nueva lectura
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Fórmula del pizarrón: G = √(x² + y² + z²)
        fuerzaG = sqrt(x * x + y * y + z * z)

        if (fuerzaG > umbral && !arribaDelUmbral) {
            // Se acaba de superar el umbral -> registrar y mandar al servidor
            arribaDelUmbral = true
            registrarEvento(fuerzaG)
        } else if (fuerzaG <= umbral) {
            // Ya bajó del umbral -> listo para detectar el siguiente movimiento
            arribaDelUmbral = false
        }
    }

    // No lo necesitamos, pero la interfaz obliga a escribirlo
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    // Lo llama el slider cuando el usuario lo mueve
    fun cambiarUmbral(nuevo: Float) {
        umbral = nuevo
    }

    // Muestra un mensaje corto flotante en la pantalla
    private fun mostrarToast(texto: String) {
        Toast.makeText(getApplication(), texto, Toast.LENGTH_SHORT).show()
    }

    private fun registrarEvento(g: Float) {
        // Fecha y hora actual con formato "31/12/2026 14:00:00"
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())

        // viewModelScope: corrutina que se cancela sola cuando se destruye el ViewModel
        viewModelScope.launch {
            // 1) Guardar en la base de datos local (Room)
            dao.insertar(Registro(fecha = fecha, fuerzaG = g))

            // 2) Mandar el POST al servidor con manejo de errores
            try {
                val respuesta = api.enviarEvento(EventoRequest(fecha, g))
                if (respuesta.isSuccessful) {
                    mostrarToast("Evento enviado al servidor")
                } else {
                    mostrarToast("Error del servidor: código ${respuesta.code()}") // Ej. 404, 500
                }
            } catch (e: IOException) {
                // Error de conexión: el servidor no existe, no hay internet, timeout, etc.
                mostrarToast("No se pudo conectar al servidor")
            } catch (e: Exception) {
                // Cualquier otro error inesperado
                mostrarToast("Error: ${e.message}")
            }
        }
    }

    // Se llama cuando el ViewModel se destruye -> dejamos de escuchar el sensor (ahorra batería)
    override fun onCleared() {
        super.onCleared()
        sensorManager.unregisterListener(this)
    }
}
