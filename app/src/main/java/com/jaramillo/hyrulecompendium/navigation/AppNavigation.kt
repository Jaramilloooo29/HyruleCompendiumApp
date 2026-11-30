package com.jaramillo.hyrulecompendium.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jaramillo.hyrulecompendium.data.CompendiumCategory
import com.jaramillo.hyrulecompendium.ui.screens.CategoryListScreen
import com.jaramillo.hyrulecompendium.ui.screens.EntryDetailScreen
import com.jaramillo.hyrulecompendium.ui.screens.HomeScreen
import com.jaramillo.hyrulecompendium.ui.screens.LoginScreen
import com.jaramillo.hyrulecompendium.viewmodel.CompendiumViewModel

// Define las constantes de rutas y argumentos del grafo de navegacion
private object RutasNavegacion {
    const val RUTA_INICIO_SESION = "login"
    const val ARGUMENTO_CORREO = "correo"
    const val RUTA_PANTALLA_PRINCIPAL = "home/{$ARGUMENTO_CORREO}"
    const val ARGUMENTO_CATEGORIA = "categoria"
    const val RUTA_LISTA_CATEGORIA = "category/{$ARGUMENTO_CATEGORIA}"
    const val ARGUMENTO_IDENTIFICADOR = "identificador"
    const val RUTA_DETALLE_ELEMENTO = "detail/{$ARGUMENTO_IDENTIFICADOR}"

    fun construirRutaPrincipal(correoUsuario: String): String {
        return "home/${Uri.encode(correoUsuario)}"
    }

    fun construirRutaCategoria(rutaApiCategoria: String): String {
        return "category/${Uri.encode(rutaApiCategoria)}"
    }

    fun construirRutaDetalle(identificadorElemento: Int): String {
        return "detail/$identificadorElemento"
    }
}

@Composable
fun AppNavigation() {
    val controladorNavegacion = rememberNavController()
    val modeloVistaCompendio: CompendiumViewModel = viewModel()

    NavHost(
        navController = controladorNavegacion,
        startDestination = RutasNavegacion.RUTA_INICIO_SESION
    ) {
        composable(route = RutasNavegacion.RUTA_INICIO_SESION) {
            LoginScreen(
                alIniciarSesionExitosa = { correoAutenticado ->
                    // Elimina el login de la pila para evitar regresar con el boton atras
                    controladorNavegacion.navigate(
                        RutasNavegacion.construirRutaPrincipal(correoAutenticado)
                    ) {
                        popUpTo(RutasNavegacion.RUTA_INICIO_SESION) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = RutasNavegacion.RUTA_PANTALLA_PRINCIPAL,
            arguments = listOf(
                navArgument(RutasNavegacion.ARGUMENTO_CORREO) { type = NavType.StringType }
            )
        ) { entradaPila ->
            val correoCodificado =
                entradaPila.arguments?.getString(RutasNavegacion.ARGUMENTO_CORREO).orEmpty()
            val correoDecodificado = Uri.decode(correoCodificado)

            HomeScreen(
                correoUsuario = correoDecodificado,
                alSeleccionarCategoria = { categoriaSeleccionada ->
                    controladorNavegacion.navigate(
                        RutasNavegacion.construirRutaCategoria(categoriaSeleccionada.rutaApi)
                    )
                },
                alCerrarSesion = {
                    // Limpia toda la pila al cerrar sesion y vuelve al inicio de sesion
                    controladorNavegacion.navigate(RutasNavegacion.RUTA_INICIO_SESION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = RutasNavegacion.RUTA_LISTA_CATEGORIA,
            arguments = listOf(
                navArgument(RutasNavegacion.ARGUMENTO_CATEGORIA) { type = NavType.StringType }
            )
        ) { entradaPila ->
            val rutaCategoriaRecibida =
                entradaPila.arguments?.getString(RutasNavegacion.ARGUMENTO_CATEGORIA).orEmpty()
            val categoriaActual =
                CompendiumCategory.obtenerPorRutaApi(rutaCategoriaRecibida)
                    ?: CompendiumCategory.CRIATURAS

            CategoryListScreen(
                categoria = categoriaActual,
                modeloVistaCompendio = modeloVistaCompendio,
                alRegresar = { controladorNavegacion.popBackStack() },
                alSeleccionarElemento = { elementoSeleccionado ->
                    controladorNavegacion.navigate(
                        RutasNavegacion.construirRutaDetalle(elementoSeleccionado.identificador)
                    )
                }
            )
        }

        composable(
            route = RutasNavegacion.RUTA_DETALLE_ELEMENTO,
            arguments = listOf(
                navArgument(RutasNavegacion.ARGUMENTO_IDENTIFICADOR) { type = NavType.IntType }
            )
        ) { entradaPila ->
            val idElementoRecibido =
                entradaPila.arguments?.getInt(RutasNavegacion.ARGUMENTO_IDENTIFICADOR) ?: 1

            EntryDetailScreen(
                identificadorElemento = idElementoRecibido,
                modeloVistaCompendio = modeloVistaCompendio,
                alRegresar = { controladorNavegacion.popBackStack() }
            )
        }
    }
}