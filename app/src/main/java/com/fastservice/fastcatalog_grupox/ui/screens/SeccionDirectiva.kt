package com.fastservice.fastcatalog_grupox.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.ui.componse.TarjetaAlerta
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaViewModel

@Composable
fun SeccionDirectiva(viewModel: AlertaViewModel, alertas: List<Alerta>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ElevatedCard(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.cambiarRol("Encargado") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Panel de la Directiva Zaror (Toca para ver Mantención)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Total de incidentes reportados: ${alertas.size}", fontSize = 13.sp)
                    Text(
                        text = "Alertas activas en monitoreo: ${alertas.count { it.estado == "ACTIVA" }}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        item {
            Text(
                text = "Historial de Incidentes Creados desde 0:",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (alertas.isEmpty()) {
            item {
                Text(text = "Aún no hay alertas emitidas. Crea una desde la vista de Vecino/a.", fontSize = 13.sp, color = Color.Gray)
            }
        } else {
            items(alertas) { alerta ->
                TarjetaAlerta(alerta = alerta, onCambiarEstado = { id, nuevoEstado ->
                    viewModel.cambiarEstadoAlerta(id, nuevoEstado)
                })
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PreviewSeccionDirectiva() {
    SeccionDirectiva(
        viewModel = viewModel(),
        alertas = emptyList()
    )
}