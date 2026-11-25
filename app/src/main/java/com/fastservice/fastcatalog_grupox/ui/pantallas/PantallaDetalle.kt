package com.fastservice.fastcatalog_grupox.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.ui.componentes.ChipEstado
import com.fastservice.fastcatalog_grupox.ui.componentes.FotoEvidencia
import com.fastservice.fastcatalog_grupox.util.FormatoUtil

/** Pantalla de detalle (ruta "detalle/{idAlerta}"): recibe el id por argumento de navegación. */
@Composable
fun PantallaDetalle(
    alerta: Alerta?,
    onAvanzar: (Alerta) -> Unit,
    onEliminar: (Alerta) -> Unit,
    onVolver: () -> Unit
) {
    if (alerta == null) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("La alerta ya no existe.", fontSize = 15.sp)
            TextButton(onClick = onVolver) { Text("Volver") }
        }
        return
    }
    var confirmarBorrado by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("#${alerta.id} • ${alerta.tipo}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    ChipEstado(alerta.estado)
                }
                Text("📍 ${alerta.ubicacion}", fontSize = 13.sp)
                if (alerta.latitud != null && alerta.longitud != null) {
                    Text("Coordenadas: ${FormatoUtil.coordenada(alerta.latitud)}, ${FormatoUtil.coordenada(alerta.longitud)}", fontSize = 12.sp)
                }
                Text(alerta.descripcion, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Registrado: ${alerta.fechaHora}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Text(
                    if (alerta.sincronizada) "☁️ Guardada en AWS (id remoto ${alerta.remoteId})" else "📱 Guardada solo en SQLite (pendiente de envío)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        FotoEvidencia(ruta = alerta.fotoRuta, alto = 220.dp)

        alerta.estado.siguiente()?.let { siguiente ->
            Button(onClick = { onAvanzar(alerta) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text("Cambiar a ${siguiente.texto}", fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(onClick = { confirmarBorrado = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Text("  Eliminar del teléfono")
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Eliminar alerta #${alerta.id}?") },
            text = { Text("Se borrará de la base de datos local (SQLite). Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    onEliminar(alerta)
                    onVolver()
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") } }
        )
    }
}
