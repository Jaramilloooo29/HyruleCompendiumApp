package com.jaramillo.hyrulecompendium.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Esquema de colores para modo claro
private val esquemaColoresClaro = lightColorScheme(
    primary = colorVerdeOscuroZonai,
    onPrimary = Color.White,
    primaryContainer = colorJadeClaroZonai,
    onPrimaryContainer = colorVerdeProfundoZonai,
    secondary = colorJadeZonai,
    onSecondary = Color.White,
    tertiary = colorDoradoHyliano,
    onTertiary = Color.White,
    tertiaryContainer = colorDoradoClaroHyliano,
    onTertiaryContainer = colorSobreTerciarioClaro,
    background = colorFondoClaro,
    onBackground = colorTextoPrincipalClaro,
    surface = colorSuperficieClara,
    onSurface = colorTextoPrincipalClaro,
    surfaceVariant = colorSuperficieVarianteClara,
    onSurfaceVariant = colorTextoSecundarioClaro,
    outline = colorBordeClaro,
    error = colorErrorClaro,
    onError = Color.White
)

// Esquema de colores para modo oscuro
private val esquemaColoresOscuro = darkColorScheme(
    primary = colorJadeZonai,
    onPrimary = colorSobrePrimarioOscuro,
    primaryContainer = colorVerdeOscuroZonai,
    onPrimaryContainer = colorJadeClaroZonai,
    secondary = colorDoradoHyliano,
    onSecondary = colorSobreSecundarioOscuro,
    tertiary = colorDoradoClaroHyliano,
    background = colorFondoOscuro,
    onBackground = colorTextoPrincipalOscuro,
    surface = colorSuperficieOscura,
    onSurface = colorTextoPrincipalOscuro,
    surfaceVariant = colorSuperficieVarianteOscura,
    onSurfaceVariant = colorTextoSecundarioOscuro,
    outline = colorBordeOscuro,
    error = colorErrorOscuro,
    onError = colorSobreErrorOscuro
)

// Aplica la paleta fija de Zelda sin sobrescribirla con colores dinamicos del sistema
@Composable
fun HyruleCompendiumTheme(
    esTemaOscuro: Boolean = isSystemInDarkTheme(),
    contenidoPantalla: @Composable () -> Unit
) {
    val esquemaColoresActivo = if (esTemaOscuro) {
        esquemaColoresOscuro
    } else {
        esquemaColoresClaro
    }

    MaterialTheme(
        colorScheme = esquemaColoresActivo,
        typography = tipografiaAplicacion,
        content = contenidoPantalla
    )
}