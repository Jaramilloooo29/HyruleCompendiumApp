package com.jaramillo.hyrulecompendium.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.jaramillo.hyrulecompendium.R
import com.jaramillo.hyrulecompendium.data.CompendiumCategory
import com.jaramillo.hyrulecompendium.data.CompendiumEntry
import com.jaramillo.hyrulecompendium.viewmodel.CompendiumViewModel
import com.jaramillo.hyrulecompendium.viewmodel.DetailUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    identificadorElemento: Int,
    modeloVistaCompendio: CompendiumViewModel,
    alRegresar: () -> Unit
) {
    val estadoActual by modeloVistaCompendio.estadoDetalleElemento.collectAsState()

    // Solicita el detalle del elemento al entrar o cambiar de identificador
    LaunchedEffect(identificadorElemento) {
        modeloVistaCompendio.cargarElementoDetalle(identificadorElemento)
    }

    val tituloBarra = when (val estadoPantalla = estadoActual) {
        is DetailUiState.Exito -> formatearTextoCapitalizado(estadoPantalla.elemento.nombre)
        else -> stringResource(id = R.string.app_name)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = alRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(id = R.string.descripcion_regresar),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                title = {
                    Text(
                        text = tituloBarra,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    ) { espaciadoInterno ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(espaciadoInterno)
        ) {
            when (val estadoPantalla = estadoActual) {
                DetailUiState.Cargando -> {
                    VistaCargandoDetalle()
                }

                DetailUiState.SinInternet -> {
                    VistaErrorDetalle(
                        iconoError = Icons.Outlined.WifiOff,
                        tituloError = stringResource(id = R.string.titulo_sin_internet),
                        mensajeError = stringResource(id = R.string.mensaje_sin_internet),
                        alReintentar = {
                            modeloVistaCompendio.cargarElementoDetalle(
                                identificadorElemento = identificadorElemento,
                                forzarRecarga = true
                            )
                        }
                    )
                }

                DetailUiState.Error -> {
                    VistaErrorDetalle(
                        iconoError = Icons.Outlined.CloudOff,
                        tituloError = stringResource(id = R.string.titulo_error_conexion),
                        mensajeError = stringResource(id = R.string.mensaje_error_conexion),
                        alReintentar = {
                            modeloVistaCompendio.cargarElementoDetalle(
                                identificadorElemento = identificadorElemento,
                                forzarRecarga = true
                            )
                        }
                    )
                }

                is DetailUiState.Exito -> {
                    ContenidoDetalleElemento(elemento = estadoPantalla.elemento)
                }
            }
        }
    }
}

// Presenta imagen, nombre, categoria, descripcion y ubicaciones comunes del elemento
@Composable
private fun ContenidoDetalleElemento(elemento: CompendiumEntry) {
    val contextoActual = LocalContext.current
    val nombreFormateado = formatearTextoCapitalizado(elemento.nombre)

    val categoriaMapeada = CompendiumCategory.obtenerPorRutaApi(elemento.categoria)
    val textoCategoria = if (categoriaMapeada != null) {
        stringResource(id = categoriaMapeada.recursoTitulo)
    } else {
        formatearTextoCapitalizado(elemento.categoria)
    }

    val textoDescripcion = elemento.descripcion
        ?.takeIf { texto -> texto.isNotBlank() }
        ?: stringResource(id = R.string.mensaje_sin_descripcion)

    val listaUbicaciones = elemento.ubicacionesComunes
        ?.filter { ubicacion -> ubicacion.isNotBlank() }
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                width = 2.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
            ),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .aspectRatio(1f)
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(contextoActual)
                    .data(elemento.urlImagen)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(
                    id = R.string.descripcion_imagen_elemento,
                    nombreFormateado
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp)),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BrokenImage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EtiquetaInsignia(
                textoEtiqueta = stringResource(
                    id = R.string.etiqueta_numero_elemento,
                    elemento.identificador
                ),
                colorFondo = MaterialTheme.colorScheme.primaryContainer,
                colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
            )

            EtiquetaInsignia(
                textoEtiqueta = stringResource(
                    id = if (elemento.esDlc) {
                        R.string.etiqueta_contenido_dlc
                    } else {
                        R.string.etiqueta_juego_base
                    }
                ),
                colorFondo = MaterialTheme.colorScheme.tertiaryContainer,
                colorTexto = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = nombreFormateado,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        TarjetaSeccionDetalle(
            iconoSeccion = Icons.Outlined.Category,
            tituloSeccion = stringResource(id = R.string.etiqueta_categoria)
        ) {
            Text(
                text = textoCategoria,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaSeccionDetalle(
            iconoSeccion = Icons.Outlined.Description,
            tituloSeccion = stringResource(id = R.string.etiqueta_descripcion)
        ) {
            Text(
                text = textoDescripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaSeccionDetalle(
            iconoSeccion = Icons.Outlined.LocationOn,
            tituloSeccion = stringResource(id = R.string.etiqueta_ubicaciones_comunes)
        ) {
            if (listaUbicaciones.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.mensaje_sin_ubicaciones),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listaUbicaciones.forEach { ubicacion ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = ubicacion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun EtiquetaInsignia(
    textoEtiqueta: String,
    colorFondo: Color,
    colorTexto: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorFondo
    ) {
        Text(
            text = textoEtiqueta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorTexto,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TarjetaSeccionDetalle(
    iconoSeccion: ImageVector,
    tituloSeccion: String,
    contenidoSeccion: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconoSeccion,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tituloSeccion,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            contenidoSeccion()
        }
    }
}

@Composable
private fun VistaCargandoDetalle() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.mensaje_cargando_elementos),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VistaErrorDetalle(
    iconoError: ImageVector,
    tituloError: String,
    mensajeError: String,
    alReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = iconoError,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = tituloError,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mensajeError,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = alReintentar,
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(text = stringResource(id = R.string.boton_reintentar))
        }
    }
}

// Capitaliza la primera letra del texto recibido en minusculas desde la API
private fun formatearTextoCapitalizado(textoOriginal: String): String {
    return textoOriginal.replaceFirstChar { caracter ->
        if (caracter.isLowerCase()) caracter.titlecase(Locale.US) else caracter.toString()
    }
}