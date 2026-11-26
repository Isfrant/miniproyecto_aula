package com.uts.appfinal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.uts.appfinal.data.Facultad
import com.uts.appfinal.data.PerfilEstudiante
import com.uts.appfinal.data.ServiciosUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    uiState: ServiciosUiState,
    onNombreChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onFacultadChange: (Facultad) -> Unit,
    onGuardarPerfil: () -> Unit,
    onSeleccionarPerfil: (PerfilEstudiante) -> Unit, // 1. Nuevo parámetro
    modifier: Modifier = Modifier
) {
    var menuExpandido by remember { mutableStateOf(false) }
    val esErrorMensaje = uiState.mensajePerfil?.startsWith("Completa") == true
    val errorNombre = esErrorMensaje && uiState.nombreInput.isBlank()
    val errorCodigo = esErrorMensaje && uiState.codigoInput.isBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // 2. Scroll para múltiples perfiles
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Registro y Perfil Académico",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = uiState.nombreInput,
            onValueChange = onNombreChange,
            label = { Text("Nombre completo") },
            isError = errorNombre,
            supportingText = {
                if (errorNombre) Text("Ingresa tu nombre")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.codigoInput,
            onValueChange = onCodigoChange,
            label = { Text("Código estudiantil") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = errorCodigo,
            supportingText = {
                if (errorCodigo) Text("Ingresa tu código estudiantil")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = menuExpandido,
            onExpandedChange = { menuExpandido = !menuExpandido },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = uiState.facultadSeleccionada?.etiqueta ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Facultad") },
                placeholder = { Text("Selecciona una facultad") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpandido) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = { menuExpandido = false }
            ) {
                Facultad.entries.forEach { facultad ->
                    DropdownMenuItem(
                        text = { Text(facultad.etiqueta) },
                        onClick = {
                            onFacultadChange(facultad)
                            menuExpandido = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = onGuardarPerfil,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar perfil")
        }

        uiState.mensajePerfil?.let { mensaje ->
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = if (!esErrorMensaje) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }

        // 3. Lista de perfiles guardados (al dar clic muestra los detalles del perfil elegido)
        if (uiState.perfilesGuardados.isNotEmpty()) {
            Text(
                text = "Perfiles Guardados (${uiState.perfilesGuardados.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            uiState.perfilesGuardados.forEach { perfil ->
                val esActivo = perfil.codigo == uiState.perfilGuardado.codigo

                Card(
                    onClick = { onSeleccionarPerfil(perfil) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (esActivo) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (esActivo) "${perfil.nombre} (Activo)" else perfil.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Código: ${perfil.codigo}")

                        if (esActivo) {
                            Text("Facultad: ${perfil.facultad?.etiqueta}")
                            Text(
                                text = "Correo UTS: ${perfil.correoInstitucional}",
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Toca para seleccionar y ver detalles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
