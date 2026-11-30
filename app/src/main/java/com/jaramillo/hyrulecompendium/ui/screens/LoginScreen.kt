package com.jaramillo.hyrulecompendium.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jaramillo.hyrulecompendium.R

// Credenciales establecidas para el acceso simulado
private const val CORREO_VALIDO = "tallercmovil@gmail.com"
private const val CONTRASENA_VALIDA = "t4ll3rcm0v1l?"

@Composable
fun LoginScreen(
    alIniciarSesionExitosa: (String) -> Unit
) {
    // Estados persistentes ante rotaciones de pantalla
    var correoIngresado by rememberSaveable { mutableStateOf("") }
    var contrasenaIngresada by rememberSaveable { mutableStateOf("") }
    var contrasenaVisible by rememberSaveable { mutableStateOf(false) }

    // Recursos de texto para mostrar errores de validacion sin cadenas fijas
    var recursoErrorCorreo by rememberSaveable { mutableStateOf<Int?>(null) }
    var recursoErrorContrasena by rememberSaveable { mutableStateOf<Int?>(null) }
    var recursoErrorCredenciales by rememberSaveable { mutableStateOf<Int?>(null) }

    val administradorFoco = LocalFocusManager.current

    // Valida campos vacios, formato de correo y coincidencia de credenciales
    fun validarYAcceder() {
        val correoLimpio = correoIngresado.trim()
        recursoErrorCredenciales = null

        recursoErrorCorreo = when {
            correoLimpio.isEmpty() -> R.string.error_correo_vacio
            !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() -> R.string.error_correo_invalido
            else -> null
        }

        recursoErrorContrasena = if (contrasenaIngresada.isEmpty()) {
            R.string.error_contrasena_vacia
        } else {
            null
        }

        if (recursoErrorCorreo == null && recursoErrorContrasena == null) {
            val credencialesCorrectas =
                correoLimpio.equals(CORREO_VALIDO, ignoreCase = true) &&
                        contrasenaIngresada == CONTRASENA_VALIDA

            if (credencialesCorrectas) {
                administradorFoco.clearFocus()
                alIniciarSesionExitosa(correoLimpio)
            } else {
                recursoErrorCredenciales = R.string.error_credenciales_invalidas
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_app2),
                    contentDescription = stringResource(id = R.string.descripcion_logo_aplicacion),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(160.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(id = R.string.titulo_inicio_sesion),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(id = R.string.subtitulo_inicio_sesion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                OutlinedTextField(
                    value = correoIngresado,
                    onValueChange = { nuevoCorreo ->
                        correoIngresado = nuevoCorreo
                        recursoErrorCorreo = null
                        recursoErrorCredenciales = null
                    },
                    label = { Text(text = stringResource(id = R.string.etiqueta_correo)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = stringResource(id = R.string.descripcion_icono_correo)
                        )
                    },
                    isError = recursoErrorCorreo != null || recursoErrorCredenciales != null,
                    supportingText = recursoErrorCorreo?.let { idError ->
                        { Text(text = stringResource(id = idError)) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { administradorFoco.moveFocus(FocusDirection.Down) }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contrasenaIngresada,
                    onValueChange = { nuevaContrasena ->
                        contrasenaIngresada = nuevaContrasena
                        recursoErrorContrasena = null
                        recursoErrorCredenciales = null
                    },
                    label = { Text(text = stringResource(id = R.string.etiqueta_contrasena)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = stringResource(id = R.string.descripcion_icono_contrasena)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                            Icon(
                                imageVector = if (contrasenaVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = stringResource(id = R.string.descripcion_alternar_contrasena)
                            )
                        }
                    },
                    visualTransformation = if (contrasenaVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    isError = recursoErrorContrasena != null || recursoErrorCredenciales != null,
                    supportingText = recursoErrorContrasena?.let { idError ->
                        { Text(text = stringResource(id = idError)) }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { validarYAcceder() }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                recursoErrorCredenciales?.let { idError ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(id = idError),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { validarYAcceder() },
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.boton_entrar_compendio),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}