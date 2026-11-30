package com.jaramillo.hyrulecompendium.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import java.io.IOException

private const val ETIQUETA_LOG = "CompendiumRepository"

// Representa los resultados posibles al consumir la API REST
sealed class ApiResult<out T> {
    data class Exito<T>(val datos: T) : ApiResult<T>()
    data object SinInternet : ApiResult<Nothing>()
    data object Error : ApiResult<Nothing>()
}

// Coordina la validación de conectividad, peticiones de red y conversión JSON
class CompendiumRepository(
    private val contextoAplicacion: Context,
    private val servicioApi: HyruleApiService = RetrofitClient.servicioApi
) {
    private val conversorJson = Gson()
    private val tipoListaElementos = object : TypeToken<List<CompendiumEntry>>() {}.type

    suspend fun consultarElementosPorCategoria(
        nombreCategoria: String
    ): ApiResult<List<CompendiumEntry>> {
        if (!NetworkUtils.hayConexionInternet(contextoAplicacion)) {
            return ApiResult.SinInternet
        }

        return try {
            val respuestaApi = servicioApi.obtenerElementosPorCategoria(nombreCategoria)
            val listaOrdenada = convertirElementosCategoria(respuestaApi.datosCrudos)
                .sortedBy { elemento -> elemento.identificador }
            ApiResult.Exito(listaOrdenada)
        } catch (excepcionRed: IOException) {
            Log.e(ETIQUETA_LOG, "Error de red al consultar la categoría", excepcionRed)
            ApiResult.SinInternet
        } catch (excepcionGeneral: Exception) {
            Log.e(ETIQUETA_LOG, "Error al consultar la categoría", excepcionGeneral)
            ApiResult.Error
        }
    }

    suspend fun consultarElementoPorId(
        identificadorElemento: Int
    ): ApiResult<CompendiumEntry> {
        if (!NetworkUtils.hayConexionInternet(contextoAplicacion)) {
            return ApiResult.SinInternet
        }

        return try {
            val elementoObtenido = servicioApi.obtenerElementoPorId(identificadorElemento)
                .elementoDetalle
            if (elementoObtenido != null) {
                ApiResult.Exito(elementoObtenido)
            } else {
                ApiResult.Error
            }
        } catch (excepcionRed: IOException) {
            Log.e(ETIQUETA_LOG, "Error de red al consultar el elemento", excepcionRed)
            ApiResult.SinInternet
        } catch (excepcionGeneral: Exception) {
            Log.e(ETIQUETA_LOG, "Error al consultar el elemento", excepcionGeneral)
            ApiResult.Error
        }
    }

    // Convierte listas directas o categorías divididas en varias listas
    private fun convertirElementosCategoria(elementoJson: JsonElement?): List<CompendiumEntry> {
        if (elementoJson == null || elementoJson.isJsonNull) return emptyList()

        return when {
            elementoJson.isJsonArray -> {
                conversorJson.fromJson(elementoJson, tipoListaElementos)
            }
            elementoJson.isJsonObject -> {
                val listaCombinada = mutableListOf<CompendiumEntry>()
                elementoJson.asJsonObject.entrySet().forEach { (_, valorSubcategoria) ->
                    if (valorSubcategoria.isJsonArray) {
                        val sublistaElementos: List<CompendiumEntry> =
                            conversorJson.fromJson(valorSubcategoria, tipoListaElementos)
                        listaCombinada.addAll(sublistaElementos)
                    }
                }
                listaCombinada
            }
            else -> emptyList()
        }
    }
}