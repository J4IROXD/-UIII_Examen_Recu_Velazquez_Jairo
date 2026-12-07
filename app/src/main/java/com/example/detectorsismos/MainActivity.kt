package com.example.detectorsismos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// ===================== VISTA (la pantalla) =====================

// Activity principal: solo carga la pantalla de Compose
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaDetector()
                }
            }
        }
    }
}

// La única pantalla de la app.
// viewModel() crea el ViewModel (o reutiliza el mismo si se gira la pantalla).
@Composable
fun PantallaDetector(vm: SismoViewModel = viewModel()) {

    // Observa la lista de Room. Cada vez que se guarda un registro, se actualiza.
    val historial by vm.historial.collectAsState(initial = emptyList())

    // Variable local para mostrar u ocultar el historial al presionar el botón
    var mostrarHistorial by remember { mutableStateOf(false) }

    // Column: acomoda los elementos uno debajo de otro
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---- Fuerza G ----
        Text("Fuerza G", fontSize = 20.sp)
        Text("%.2f m/s²".format(vm.fuerzaG), fontSize = 40.sp)

        // ---- Slider de sensibilidad (0 a 30 m/s²) ----
        Text("Sensibilidad: %.1f m/s²".format(vm.umbral))
        Slider(
            value = vm.umbral,
            onValueChange = { vm.cambiarUmbral(it) }, // Avisa al ViewModel el nuevo valor
            valueRange = 0f..30f
        )

        // ---- Mensaje de estado (aquí salen los errores de conexión) ----
        Text(vm.mensaje)

        // ---- Botón de historial ----
        Button(onClick = { mostrarHistorial = !mostrarHistorial }) {
            Text(if (mostrarHistorial) "Ocultar historial" else "Historial")
        }

        // ---- Lista del historial (datos de Room) ----
        if (mostrarHistorial) {
            // LazyColumn: lista con scroll que solo dibuja lo que se ve
            LazyColumn {
                items(historial) { registro ->
                    Text(
                        "${registro.fecha}  ->  %.2f m/s²".format(registro.fuerzaG),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
