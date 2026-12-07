package com.fastservice.fastcatalog_grupox.ui.pantallas

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.TipoIncidente
import com.fastservice.fastcatalog_grupox.ui.componentes.BannerExito
import com.fastservice.fastcatalog_grupox.ui.componentes.BotonPanico
import com.fastservice.fastcatalog_grupox.ui.componentes.CampoValidado
import com.fastservice.fastcatalog_grupox.ui.componentes.FotoEvidencia
import com.fastservice.fastcatalog_grupox.ui.componentes.TarjetaAlerta
import com.fastservice.fastcatalog_grupox.ui.componentes.VisorMapa
import com.fastservice.fastcatalog_grupox.util.AlmacenFotos
import com.fastservice.fastcatalog_grupox.util.FormatoUtil
import com.fastservice.fastcatalog_grupox.validacion.ValidadorAlerta
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaUiState
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Acciones (eventos) que la pantalla del vecino envía hacia arriba. */
class AccionesVecino(
    val onTipo: (TipoIncidente) -> Unit = {},
    val onUbicacion: (String) -> Unit = {},
    val onDescripcion: (String) -> Unit = {},
    val onEmitir: () -> Unit = {},
    val onCamara: () -> Unit = {},
    val onGaleria: () -> Unit = {},
    val onGps: () -> Unit = {},
    val onQuitarFoto: () -> Unit = {},
    val onLlamar: (String) -> Unit = {},
    val onMapaClick: (Double, Double) -> Unit = { _, _ -> },
    val onAvanzar: (Alerta) -> Unit = {},
    val onVerDetalle: (Alerta) -> Unit = {}
)

/**
 * Pantalla con ESTADO: aquí viven los recursos nativos (permisos, cámara, galería, GPS, llamada)
 * porque necesitan Context y launchers. Le pasa todo a [ContenidoVecino], que solo dibuja.
 */
@Composable
fun PantallaVecino(
    estado: AlertaUiState,
    viewModel: AlertaViewModel,
    onVerDetalle: (Alerta) -> Unit
) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    val almacen = remember { AlmacenFotos(context) }
    val ubicacionCliente = remember { LocationServices.getFusedLocationProviderClient(context) }

    fun usarUbicacionReferencial() {
        viewModel.onUbicacionSeleccionada("Los Jazmines #425, Cerrillos (Sector Zaror)", FormatoUtil.LAT_ZAROR, FormatoUtil.LNG_ZAROR)
        Toast.makeText(context, "GPS sin señal: se usó la ubicación referencial de Zaror", Toast.LENGTH_SHORT).show()
    }

    fun leerGps() {
        try {
            ubicacionCliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        viewModel.onUbicacionSeleccionada(
                            FormatoUtil.textoUbicacionGps(location.latitude, location.longitude),
                            location.latitude,
                            location.longitude
                        )
                        Toast.makeText(context, "¡Ubicación GPS obtenida!", Toast.LENGTH_SHORT).show()
                    } else {
                        usarUbicacionReferencial()
                    }
                }
                .addOnFailureListener { usarUbicacionReferencial() }
        } catch (e: SecurityException) {
            usarUbicacionReferencial()
        }
    }

    // ---- Cámara: devuelve un Bitmap pequeño que guardamos como JPG interno ----
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            alcance.launch {
                val ruta = withContext(Dispatchers.IO) { almacen.guardarBitmap(bitmap) }
                viewModel.onFotoCapturada(ruta)
                Toast.makeText(context, "Evidencia fotográfica adjuntada", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) lanzadorCamara.launch(null)
        else Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }

    // ---- Galería: no requiere permiso (el sistema entrega solo la imagen elegida) ----
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            alcance.launch {
                val ruta = withContext(Dispatchers.IO) { almacen.guardarDesdeUri(uri) }
                viewModel.onFotoCapturada(ruta)
                if (ruta == null) Toast.makeText(context, "No se pudo leer la imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ---- GPS: se piden FINE + COARSE juntos (requisito desde Android 12) ----
    val permisoUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        if (resultado.values.any { it }) leerGps()
        else Toast.makeText(context, "Permiso de GPS denegado", Toast.LENGTH_SHORT).show()
    }

    val acciones = AccionesVecino(
        onTipo = viewModel::onTipoChange,
        onUbicacion = viewModel::onUbicacionChange,
        onDescripcion = viewModel::onDescripcionChange,
        onEmitir = viewModel::emitirAlerta,
        onCamara = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                lanzadorCamara.launch(null)
            } else {
                permisoCamara.launch(Manifest.permission.CAMERA)
            }
        },
        onGaleria = { lanzadorGaleria.launch("image/*") },
        onGps = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                leerGps()
            } else {
                permisoUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        },
        onQuitarFoto = {
            almacen.eliminar(estado.formulario.fotoRuta)
            viewModel.onFotoCapturada(null)
        },
        onLlamar = { numero -> context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))) },
        onMapaClick = { lat, lng ->
            viewModel.onUbicacionSeleccionada(FormatoUtil.textoUbicacionMapa(lat, lng), lat, lng)
            Toast.makeText(context, "📍 Ubicación fijada en el formulario", Toast.LENGTH_SHORT).show()
        },
        onAvanzar = viewModel::avanzarEstado,
        onVerDetalle = onVerDetalle
    )

    ContenidoVecino(estado = estado, acciones = acciones)
}

/** Pantalla SIN estado propio: solo dibuja [estado] y avisa eventos. Fácil de probar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoVecino(
    estado: AlertaUiState,
    acciones: AccionesVecino,
    mostrarMapa: Boolean = true
) {
    val f = estado.formulario
    val listaEstado = rememberLazyListState()
    val alcance = rememberCoroutineScope()

    LazyColumn(state = listaEstado, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (mostrarMapa) {
            item {
                VisorMapa(
                    alertas = estado.alertas,
                    gpsActivo = f.latitud != null && f.longitud != null,
                    latActual = f.latitud ?: FormatoUtil.LAT_ZAROR,
                    lngActual = f.longitud ?: FormatoUtil.LNG_ZAROR,
                    onMapaClick = { lat, lng ->
                        acciones.onMapaClick(lat, lng)
                        alcance.launch { listaEstado.animateScrollToItem(1) }
                    }
                )
            }
        }

        item {
            BannerExito(visible = estado.mostrarExito, texto = "¡Alerta registrada y guardada en el teléfono!")
            Spacer(modifier = Modifier.height(6.dp))

            ElevatedCard(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(300))
                    .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).background(MaterialTheme.colorScheme.error, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Alerta", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("BOTÓN DE PÁNICO Y LLAMADA RÁPIDA", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                            Text("Toca el mapa, usa GPS o llama a emergencias", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tipos de incidente: grilla 2x2 de FilterChip
                    TipoIncidente.entries.chunked(2).forEach { fila ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            fila.forEach { tipo ->
                                val seleccionado = f.tipo == tipo
                                FilterChip(
                                    selected = seleccionado,
                                    onClick = { acciones.onTipo(tipo) },
                                    label = { Text(tipo.etiqueta, fontSize = 11.sp, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium) },
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    CampoValidado(
                        valor = f.ubicacion,
                        onValorChange = acciones.onUbicacion,
                        etiqueta = "Ubicación exacta (mapa o GPS)",
                        error = f.errorUbicacion,
                        unaLinea = true,
                        modifier = Modifier.testTag("campoUbicacion")
                    )
                    CampoValidado(
                        valor = f.descripcion,
                        onValorChange = acciones.onDescripcion,
                        etiqueta = "Detalle de la emergencia",
                        error = f.errorDescripcion,
                        maxCaracteres = ValidadorAlerta.MAX_DESCRIPCION,
                        modifier = Modifier.testTag("campoDescripcion")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Recursos nativos: cámara, galería y GPS
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = acciones.onCamara, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" Cámara", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = acciones.onGaleria, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Text("Galería", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = acciones.onGps, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (f.fotoRuta != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FotoEvidencia(ruta = f.fotoRuta, alto = 140.dp)
                        TextButton(onClick = acciones.onQuitarFoto) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(" Quitar foto", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (estado.enviando) {
                        // Loader mientras se guarda en Room y se envía a AWS
                        CircularProgressIndicator(modifier = Modifier.size(36.dp).testTag("cargando"))
                    } else {
                        BotonPanico(texto = "EMITIR ALERTA AHORA", habilitado = true, onClick = acciones.onEmitir)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Llamado directo a Servicios de Emergencia:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            Triple("133", "133 Carab.", Color(0xFF1565C0)),
                            Triple("131", "131 Ambul.", Color(0xFFC62828)),
                            Triple("132", "132 Bomb.", Color(0xFFEF6C00))
                        ).forEach { (numero, etiqueta, color) ->
                            Button(
                                onClick = { acciones.onLlamar(numero) },
                                colors = ButtonDefaults.buttonColors(containerColor = color),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text(etiqueta, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Historial Reciente de Emergencias (${estado.alertas.size}):", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        if (estado.alertas.isEmpty()) {
            item { Text("Aún no hay alertas. ¡Crea la primera con el formulario!", fontSize = 13.sp, color = Color.Gray) }
        } else {
            items(estado.alertas, key = { it.id }) { alerta ->
                TarjetaAlerta(alerta = alerta, onAvanzarEstado = acciones.onAvanzar, onVerDetalle = acciones.onVerDetalle)
            }
        }
    }
}
