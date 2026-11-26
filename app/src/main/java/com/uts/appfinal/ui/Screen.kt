package com.uts.appfinal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import com.uts.appfinal.data.ServiciosUiState
import com.uts.appfinal.data.Liquidacion

@Composable
fun HistorialScreen(
    uiState: ServiciosUiState,
    modifier: Modifier = Modifier
) {
    val formatoMoneda = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply { maximumFractionDigits = 0 }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Historial y Consolidado Financiero",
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

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Total Acumulado a Pagar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = formatoMoneda.format(uiState.totalAcumulado),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Matrículas liquidadas: ${uiState.historialLiquidaciones.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (uiState.historialLiquidaciones.isEmpty()) {
            Text(
                text = "Aún no hay liquidaciones registradas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.historialLiquidaciones,
                    key = { it.id }
                ) { item ->
                    LiquidacionItemCard(
                        liquidacion = item,
                        formatoMoneda = formatoMoneda
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidacionItemCard(
    liquidacion: Liquidacion,
    formatoMoneda: NumberFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "#${liquidacion.id} · ${liquidacion.curso.nombre}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatoMoneda.format(liquidacion.totalPagar),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Base: ${formatoMoneda.format(liquidacion.costoBase)} | " +
                        "Beca UTS: ${if (liquidacion.tieneBecaUts) "Sí (-50%)" else "No"} | " +
                        "ICETEX: ${if (liquidacion.financiaIcetex) "Sí (+5%)" else "No"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}