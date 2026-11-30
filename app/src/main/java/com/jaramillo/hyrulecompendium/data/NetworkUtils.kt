package com.jaramillo.hyrulecompendium.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

// Comprueba si el dispositivo cuenta con acceso activo y validado a Internet
object NetworkUtils {

    fun hayConexionInternet(contextoAplicacion: Context): Boolean {
        val administradorConectividad =
            contextoAplicacion.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val redActiva = administradorConectividad.activeNetwork ?: return false
        val capacidadesRed =
            administradorConectividad.getNetworkCapabilities(redActiva) ?: return false

        return capacidadesRed.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capacidadesRed.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}