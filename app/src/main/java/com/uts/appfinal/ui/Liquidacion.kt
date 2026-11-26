package com.uts.appfinal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import com.uts.appfinal.data.ServiciosUiState
import com.uts.appfinal.data.CursoLibre
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidacionScreen(
    uiState: ServiciosUiState,
    onCursoSeleccionado: (CursoLibre) -> Unit,
    onBecaUtsChange: (Boolean) -> Unit,
    onIcetexChange: (Boolean) -> Unit,
    onLiquidarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuCursosExpandido by remember { mutableStateOf(false) }
    val formatoMoneda = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply { maximumFractionDigits = 0 }
    }

    val cursoActual = uiState.cursoSeleccionado
    val costoBase = cursoActual?.costoBase ?: 0.0
    val descuento = if (uiState.tieneBecaUts) costoBase * 0.50 else 0.0
    val subtotal = costoBase - descuento
    val recargo = if (uiState.financiaIcetex) subtotal * 0.05 else 0.0
    val totalEstimado = subtotal + recargo

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Liquidación de Matrícula Extracurricular",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (uiState.perfilGuardado.estaCompleto) {
            Text(
                text = "Estudiante: ${uiState.perfilGuardado.nombre} (${uiState.perfilGuardado.codigo})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (!uiState.perfilGuardado.estaCompleto) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Completa primero el Módulo 1 (Perfil Académico) para habilitar el botón Liquidar.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        ExposedDropdownMenuBox(
            expanded = menuCursosExpandido,
            onExpandedChange = { menuCursosExpandido = !menuCursosExpandido },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = cursoActual?.let {
                    "${it.nombre} (${formatoMoneda.format(it.costoBase)})"
                } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Curso libre") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCursosExpandido)
                },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuCursosExpandido,
                onDismissRequest = { menuCursosExpandido = false }
            ) {
                uiState.cursosDisponibles.forEach { curso ->
                    DropdownMenuItem(
                        text = {
                            Text("${curso.nombre} — ${formatoMoneda.format(curso.costoBase)}")
                        },
                        onClick = {
                            onCursoSeleccionado(curso)
                            menuCursosExpandido = false
                        }
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = uiState.tieneBecaUts,
                onCheckedChange = onBecaUtsChange
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Beca de Excelencia UTS (-50% descuento)",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Financiación con ICETEX (+5% recargo)",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = uiState.financiaIcetex,
                onCheckedChange = onIcetexChange
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Costo base: ${formatoMoneda.format(costoBase)}")
                Text("Descuento Beca UTS: -${formatoMoneda.format(descuento)}")
                Text("Recargo ICETEX: +${formatoMoneda.format(recargo)}")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Total a liquidar: ${formatoMoneda.format(totalEstimado)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onLiquidarClick,
            enabled = uiState.puedeLiquidar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Liquidar")
        }

        uiState.mensajeLiquidacion?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}