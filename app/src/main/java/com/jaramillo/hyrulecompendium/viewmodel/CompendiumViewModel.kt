package com.jaramillo.hyrulecompendium.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jaramillo.hyrulecompendium.data.ApiResult
import com.jaramillo.hyrulecompendium.data.CompendiumEntry
import com.jaramillo.hyrulecompendium.data.CompendiumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estados posibles de la pantalla de listado por categoria
sealed interface CategoryUiState {
    data object Cargando : CategoryUiState
    data class Exito(val listaElementos: List<CompendiumEntry>) : CategoryUiState
    data object SinInternet : CategoryUiState
    data object Error : CategoryUiState
}

// Estados posibles de la pantalla de detalles de un elemento
sealed interface DetailUiState {
    data object Cargando : DetailUiState
    data class Exito(val elemento: CompendiumEntry) : DetailUiState
    data object SinInternet : DetailUiState
    data object Error : DetailUiState
}

// Gestiona el estado de red, listados por categoria y detalles del compendio
class CompendiumViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val repositorioCompendio = CompendiumRepository(aplicacion.applicationContext)

    private val _estadoListaCategoria =
        MutableStateFlow<CategoryUiState>(CategoryUiState.Cargando)
    val estadoListaCategoria: StateFlow<CategoryUiState> =
        _estadoListaCategoria.asStateFlow()

    private val _estadoDetalleElemento =
        MutableStateFlow<DetailUiState>(DetailUiState.Cargando)
    val estadoDetalleElemento: StateFlow<DetailUiState> =
        _estadoDetalleElemento.asStateFlow()

    private var categoriaCargadaActual: String? = null
    private var idElementoCargadoActual: Int? = null

    // Consulta la API evitando recargas redundantes si la categoria ya esta en memoria
    fun cargarElementosCategoria(
        rutaCategoria: String,
        forzarRecarga: Boolean = false
    ) {
        val yaCargada = !forzarRecarga &&
                categoriaCargadaActual == rutaCategoria &&
                _estadoListaCategoria.value is CategoryUiState.Exito

        if (yaCargada) return

        categoriaCargadaActual = rutaCategoria
        _estadoListaCategoria.value = CategoryUiState.Cargando

        viewModelScope.launch {
            val resultadoConsulta =
                repositorioCompendio.consultarElementosPorCategoria(rutaCategoria)

            _estadoListaCategoria.value = when (resultadoConsulta) {
                is ApiResult.Exito -> CategoryUiState.Exito(resultadoConsulta.datos)
                ApiResult.SinInternet -> CategoryUiState.SinInternet
                ApiResult.Error -> CategoryUiState.Error
            }
        }
    }

    // Consulta el detalle de un elemento por su identificador unico en la API
    fun cargarElementoDetalle(
        identificadorElemento: Int,
        forzarRecarga: Boolean = false
    ) {
        val yaCargado = !forzarRecarga &&
                idElementoCargadoActual == identificadorElemento &&
                _estadoDetalleElemento.value is DetailUiState.Exito

        if (yaCargado) return

        idElementoCargadoActual = identificadorElemento
        _estadoDetalleElemento.value = DetailUiState.Cargando

        viewModelScope.launch {
            val resultadoDetalle =
                repositorioCompendio.consultarElementoPorId(identificadorElemento)

            _estadoDetalleElemento.value = when (resultadoDetalle) {
                is ApiResult.Exito -> DetailUiState.Exito(resultadoDetalle.datos)
                ApiResult.SinInternet -> DetailUiState.SinInternet
                ApiResult.Error -> DetailUiState.Error
            }
        }
    }
}