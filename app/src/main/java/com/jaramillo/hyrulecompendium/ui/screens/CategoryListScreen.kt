package com.jaramillo.hyrulecompendium.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.CloudOff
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
import com.jaramillo.hyrulecompendium.viewmodel.CategoryUiState
import com.jaramillo.hyrulecompendium.viewmodel.CompendiumViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    categoria: CompendiumCategory,
    modeloVistaCompendio: CompendiumViewModel,
    alRegresar: () -> Unit,
    alSeleccionarElemento: (CompendiumEntry) -> Unit
) {
    val estadoActual by modeloVistaCompendio.estadoListaCategoria.collectAsState()

    // Dispara la consulta cuando cambia la categoria seleccionada
    LaunchedEffect(categoria.rutaApi) {
        modeloVistaCompendio.cargarElementosCategoria(categoria.rutaApi)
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
                        text = stringResource(id = categoria.recursoTitulo),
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
                CategoryUiState.Cargando -> {
                    VistaCargando()
                }

                CategoryUiState.SinInternet -> {
                    VistaEstadoError(
                        iconoError = Icons.Outlined.WifiOff,
                        tituloError = stringResource(id = R.string.titulo_sin_internet),
                        mensajeError = stringResource(id = R.string.mensaje_sin_internet),
                        alReintentar = {
                            modeloVistaCompendio.cargarElementosCategoria(
                                rutaCategoria = categoria.rutaApi,
                                forzarRecarga = true
                            )
                        }
                    )
                }

                CategoryUiState.Error -> {
                    VistaEstadoError(
                        iconoError = Icons.Outlined.CloudOff,
                        tituloError = stringResource(id = R.string.titulo_error_conexion),
                        mensajeError = stringResource(id = R.string.mensaje_error_conexion),
                        alReintentar = {
                            modeloVistaCompendio.cargarElementosCategoria(
                                rutaCategoria = categoria.rutaApi,
                                forzarRecarga = true
                            )
                        }
                    )
                }

                is CategoryUiState.Exito -> {
                    if (estadoPantalla.listaElementos.isEmpty()) {
                        VistaListaVacia()
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = estadoPantalla.listaElementos,
                                key = { elemento -> elemento.identificador }
                            ) { elemento ->
                                TarjetaElementoCompendio(
                                    elemento = elemento,
                                    alHacerClic = { alSeleccionarElemento(elemento) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Muestra la imagen asincrona y el nombre formateado de cada elemento
@Composable
private fun TarjetaElementoCompendio(
    elemento: CompendiumEntry,
    alHacerClic: () -> Unit
) {
    val nombreFormateado = formatearNombreElemento(elemento.nombre)
    val contextoActual = LocalContext.current

    ElevatedCard(
        onClick = alHacerClic,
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
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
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
                        .clip(RoundedCornerShape(14.dp)),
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
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = nombreFormateado,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun VistaCargando() {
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
private fun VistaEstadoError(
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

@Composable
private fun VistaListaVacia() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(id = R.string.mensaje_lista_vacia),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// Capitaliza la primera letra del nombre recibido en minusculas desde la API
private fun formatearNombreElemento(nombreOriginal: String): String {
    return nombreOriginal.replaceFirstChar { caracter ->
        if (caracter.isLowerCase()) caracter.titlecase(Locale.US) else caracter.toString()
    }
}