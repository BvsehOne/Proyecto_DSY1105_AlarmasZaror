package com.fastservice.fastcatalog_grupox.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.modelo.Rol
import com.fastservice.fastcatalog_grupox.ui.componentes.TarjetaAlerta
import com.fastservice.fastcatalog_grupox.ui.componentes.TarjetaIndicador
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaUiState

/** Panel de la Directiva: indicadores + sincronización con AWS + historial. */
@Composable
fun PantallaDirectiva(
    estado: AlertaUiState,
    onSincronizar: () -> Unit,
    onAvanzar: (Alerta) -> Unit,
    onVerDetalle: (Alerta) -> Unit,
    onIrA: (Rol) -> Unit
) {
    val alertas = estado.alertas
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ElevatedCard(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onIrA(Rol.ENCARGADO) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Panel de la Directiva Zaror", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Toca aquí para ver el panel de Mantención", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaIndicador("Total", alertas.size, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                TarjetaIndicador("Activas", estado.totalActivas, MaterialTheme.colorScheme.error, Modifier.weight(1f))
                TarjetaIndicador("En proceso", alertas.count { it.estado == EstadoAlerta.EN_PROCESO }, Color(0xFFFF9800), Modifier.weight(1f))
                TarjetaIndicador("Resueltas", alertas.count { it.estado == EstadoAlerta.RESUELTA }, Color(0xFF2E7D32), Modifier.weight(1f))
            }
        }
        item {
            Button(onClick = onSincronizar, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Text("  Sincronizar con AWS (${estado.totalPendientesSync} pendientes)", fontWeight = FontWeight.Bold)
            }
        }
        item { Text("Historial de incidentes:", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        if (alertas.isEmpty()) {
            item { Text("Aún no hay alertas emitidas. Crea una desde la vista de Vecino/a.", fontSize = 13.sp, color = Color.Gray) }
        } else {
            items(alertas, key = { it.id }) { alerta ->
                TarjetaAlerta(alerta = alerta, onAvanzarEstado = onAvanzar, onVerDetalle = onVerDetalle)
            }
        }
    }
}

/** Panel del Encargado de mantención: switch de disponibilidad + incidencias + fallas. */
@Composable
fun PantallaEncargado(
    estado: AlertaUiState,
    onAvanzar: (Alerta) -> Unit,
    onVerDetalle: (Alerta) -> Unit,
    onIrA: (Rol) -> Unit
) {
    var atendiendo by rememberSaveable { mutableStateOf(false) }
    val hayActivas = estado.hayEmergenciasActivas

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ElevatedCard(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onIrA(Rol.DIRECTIVA) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Panel del Encargado (Mantención)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                text = if (atendiendo) "🚨 En camino a asistir incidencia" else "🟢 Disponible en central",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (atendiendo) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                            )
                        }
                        Switch(checked = atendiendo || hayActivas, onCheckedChange = { atendiendo = it })
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (hayActivas) "🚨 ¡ATENCIÓN! Hay ${estado.totalActivas} emergencia(s) en curso." else "✅ Sistema de alarmas operativo.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hayActivas) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                    )
                }
            }
        }
        item { Text("Incidencias en curso:", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        val enCurso = estado.alertas.filter { it.estado != EstadoAlerta.RESUELTA }
        if (enCurso.isEmpty()) {
            item { Text("No hay incidencias pendientes.", fontSize = 13.sp, color = Color.Gray) }
        } else {
            items(enCurso, key = { it.id }) { alerta ->
                TarjetaAlerta(alerta = alerta, onAvanzarEstado = onAvanzar, onVerDetalle = onVerDetalle)
            }
        }
        item { Text("Estado de componentes y sirenas:", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp)) }
        items(estado.fallas, key = { "falla_${it.id}" }) { falla ->
            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Componente: ${falla.componente}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Falla: ${falla.descripcion}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Estado: ${falla.estado}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
