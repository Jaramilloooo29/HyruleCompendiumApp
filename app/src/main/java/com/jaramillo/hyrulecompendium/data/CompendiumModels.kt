package com.jaramillo.hyrulecompendium.data

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

// Representa un elemento individual del compendio devuelto por la API
data class CompendiumEntry(
    @SerializedName("id")
    val identificador: Int = 0,

    @SerializedName("name")
    val nombre: String = "",

    @SerializedName("category")
    val categoria: String = "",

    @SerializedName("description")
    val descripcion: String? = null,

    @SerializedName("image")
    val urlImagen: String = "",

    @SerializedName("common_locations")
    val ubicacionesComunes: List<String>? = null,

    @SerializedName("dlc")
    val esDlc: Boolean = false
)

// Contenedor flexible para soportar arreglos directos u objetos subdivididos en el campo data
data class CategoryRawResponse(
    @SerializedName("data")
    val datosCrudos: JsonElement? = null
)

// Contenedor para la consulta de detalle de un solo elemento
data class EntryDetailResponse(
    @SerializedName("data")
    val elementoDetalle: CompendiumEntry? = null
)