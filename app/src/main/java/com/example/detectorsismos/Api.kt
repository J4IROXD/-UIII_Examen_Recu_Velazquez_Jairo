package com.example.detectorsismos

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// ===================== MODELO: CONEXIÓN AL SERVIDOR (RETROFIT) =====================

// Datos que se mandan en el POST. Gson lo convierte a JSON:
// { "fecha": "31/12/2026 14:00:00", "fuerzaG": 15.2 }
data class EventoRequest(
    val fecha: String,
    val fuerzaG: Float
)

// Interfaz con los endpoints del servidor. Retrofit crea el código por nosotros.
interface ApiService {

    // Hace un POST a  http://localhost:8080/api/  mandando el evento en el cuerpo (Body)
    @POST("api/")
    suspend fun enviarEvento(@Body evento: EventoRequest): Response<Unit>
}

// Objeto que crea Retrofit una sola vez
object RetrofitClient {

    // Dirección del servidor (la que está en el pizarrón). Debe terminar en "/"
    private const val BASE_URL = "http://localhost:8080/"

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()) // Objetos Kotlin <-> JSON
        .build()
        .create(ApiService::class.java)
}
