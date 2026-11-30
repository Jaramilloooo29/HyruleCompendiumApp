package com.jaramillo.hyrulecompendium.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Provee una instancia unica del cliente Retrofit configurada para la API v3
object RetrofitClient {

    private const val URL_BASE_API = "https://api.hyrule-compendium.com/v3/compendium/"
    private const val TIEMPO_ESPERA_SEGUNDOS = 15L

    // Usa TimeUnit para mantener compatibilidad completa con API 24
    private val clienteHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
        .readTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
        .writeTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
        .build()

    val servicioApi: HyruleApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE_API)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HyruleApiService::class.java)
    }
}