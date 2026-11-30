package com.jaramillo.hyrulecompendium.data

import retrofit2.http.GET
import retrofit2.http.Path

// Define los endpoints REST consumidos del servicio Hyrule Compendium v3
interface HyruleApiService {

    @GET("category/{category}")
    suspend fun obtenerElementosPorCategoria(
        @Path("category") nombreCategoria: String
    ): CategoryRawResponse

    @GET("entry/{id}")
    suspend fun obtenerElementoPorId(
        @Path("id") identificadorElemento: Int
    ): EntryDetailResponse
}