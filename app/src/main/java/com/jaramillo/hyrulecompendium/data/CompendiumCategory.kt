package com.jaramillo.hyrulecompendium.data

import androidx.annotation.StringRes
import com.jaramillo.hyrulecompendium.R

// Mapea las cinco categorias oficiales de la API con sus recursos de texto
enum class CompendiumCategory(
    val rutaApi: String,
    @StringRes val recursoTitulo: Int,
    @StringRes val recursoDescripcion: Int
) {
    CRIATURAS(
        rutaApi = "creatures",
        recursoTitulo = R.string.categoria_criaturas,
        recursoDescripcion = R.string.descripcion_categoria_criaturas
    ),
    EQUIPAMIENTO(
        rutaApi = "equipment",
        recursoTitulo = R.string.categoria_equipamiento,
        recursoDescripcion = R.string.descripcion_categoria_equipamiento
    ),
    MATERIALES(
        rutaApi = "materials",
        recursoTitulo = R.string.categoria_materiales,
        recursoDescripcion = R.string.descripcion_categoria_materiales
    ),
    MONSTRUOS(
        rutaApi = "monsters",
        recursoTitulo = R.string.categoria_monstruos,
        recursoDescripcion = R.string.descripcion_categoria_monstruos
    ),
    TESOROS(
        rutaApi = "treasure",
        recursoTitulo = R.string.categoria_tesoros,
        recursoDescripcion = R.string.descripcion_categoria_tesoros
    );

    companion object {
        // Busca una categoria a partir del texto recibido desde navegacion o la API
        fun obtenerPorRutaApi(rutaBuscada: String): CompendiumCategory? {
            return entries.find { categoria ->
                categoria.rutaApi.equals(rutaBuscada, ignoreCase = true)
            }
        }
    }
}