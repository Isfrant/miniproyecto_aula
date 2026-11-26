package com.uts.appfinal.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uts.appfinal.viewmodel.ServiciosViewModel

@Composable
fun MainScreen(
    viewModel: ServiciosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pestanaActual by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaActual == 0,
                    onClick = { pestanaActual = 0 },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    label = { Text("Perfil") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 1,
                    onClick = { pestanaActual = 1 },
                    icon = { Icon(Icons.Default.School, contentDescription = null) },
                    label = { Text("Liquidar") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 2,
                    onClick = { pestanaActual = 2 },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                    label = { Text("Historial") }
                )
            }
        }
    ) { innerPadding ->
        when (pestanaActual) {
            0 -> PerfilScreen(
                uiState = uiState,
                onNombreChange = viewModel::onNombreChange,
                onCodigoChange = viewModel::onCodigoChange,
                onFacultadChange = viewModel::onFacultadChange,
                onGuardarPerfil = viewModel::guardarPerfil,
                onSeleccionarPerfil = viewModel::seleccionarPerfil,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> LiquidacionScreen(
                uiState = uiState,
                onCursoSeleccionado = viewModel::onCursoSeleccionado,
                onBecaUtsChange = viewModel::onBecaUtsChange,
                onIcetexChange = viewModel::onIcetexChange,
                onLiquidarClick = viewModel::liquidarMatricula,
                modifier = Modifier.padding(innerPadding)
            )
            2 -> HistorialScreen(
                uiState = uiState,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

