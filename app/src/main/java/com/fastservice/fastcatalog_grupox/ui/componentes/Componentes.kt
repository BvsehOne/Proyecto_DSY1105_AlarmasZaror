package com.fastservice.fastcatalog_grupox.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.util.AlmacenFotos

/**
 * Campo de texto reutilizable con validación visual:
 * borde rojo (isError) + ícono de advertencia + mensaje bajo el campo + contador opcional.
 */
@Composable
fun CampoValidado(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier,
    maxCaracteres: Int? = null,
    unaLinea: Boolean = false,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        isError = error != null,
        singleLine = unaLinea,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        trailingIcon = {
            if (error != null) {
                Icon(Icons.Default.Warning, contentDescription = "Error en $etiqueta", tint = MaterialTheme.colorScheme.error)
            } else if (valor.isNotBlank()) {
                Icon(Icons.Default.CheckCircle, contentDescription = "$etiqueta válido", tint = Color(0xFF2E7D32))
            }
        },
        supportingText = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                if (maxCaracteres != null) {
                    Text(text = "${valor.trim().length}/$maxCaracteres", fontSize = 11.sp)
                }
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    )
}

/** Foto guardada en el almacenamiento interno, con bordes redondeados y recorte (Crop). */
@Composable
fun FotoEvidencia(ruta: String?, alto: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = remember(ruta) { AlmacenFotos(context).cargar(ruta) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Evidencia fotográfica",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxWidth()
                .height(alto)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                .testTag("fotoEvidencia")
        )
    }
}

/** Banner animado de éxito (AnimatedVisibility: desliza + aparece). */
@Composable
fun BannerExito(visible: Boolean, texto: String) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = texto, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
            }
        }
    }
}

/** Botón de pánico con animación de "latido" infinita para llamar la atención. */
@Composable
fun BotonPanico(texto: String, habilitado: Boolean, onClick: () -> Unit) {
    val transicion = rememberInfiniteTransition(label = "latido")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "escalaBoton"
    )
    Button(
        onClick = onClick,
        enabled = habilitado,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(if (habilitado) escala else 1f)
            .testTag("botonEmitir"),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

/** Color según estado. Se anima con animateColorAsState en la tarjeta. */
@Composable
fun colorDeEstado(estado: EstadoAlerta): Color = when (estado) {
    EstadoAlerta.ACTIVA -> MaterialTheme.colorScheme.error
    EstadoAlerta.EN_PROCESO -> Color(0xFFFF9800)
    EstadoAlerta.RESUELTA -> Color(0xFF2E7D32)
}

/** Chip de estado con transición suave de color. */
@Composable
fun ChipEstado(estado: EstadoAlerta) {
    val color by animateColorAsState(targetValue = colorDeEstado(estado), animationSpec = tween(500), label = "colorEstado")
    Box(
        modifier = Modifier
            .background(color, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = estado.texto, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * Tarjeta de alerta: se expande al tocarla (animateContentSize) y muestra
 * el botón para avanzar al siguiente estado.
 */
@Composable
fun TarjetaAlerta(
    alerta: Alerta,
    onAvanzarEstado: ((Alerta) -> Unit)? = null,
    onVerDetalle: ((Alerta) -> Unit)? = null
) {
    var expandido by remember { mutableStateOf(false) }

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300))
            .clickable { expandido = !expandido }
            .testTag("tarjetaAlerta_${alerta.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = alerta.tipo, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                ChipEstado(alerta.estado)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = alerta.ubicacion, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = alerta.descripcion,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expandido) Int.MAX_VALUE else 2
            )

            if (expandido && alerta.tieneFoto) {
                Spacer(modifier = Modifier.height(8.dp))
                FotoEvidencia(ruta = alerta.fotoRuta, alto = 120.dp)
            }

            val siguiente = alerta.estado.siguiente()
            if (siguiente != null && onAvanzarEstado != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onAvanzarEstado(alerta) },
                    colors = ButtonDefaults.buttonColors(containerColor = colorDeEstado(siguiente)),
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    val texto = if (siguiente == EstadoAlerta.EN_PROCESO) "🚨 En camino a asistir / En Proceso" else "✅ Marcar como Resuelta"
                    Text(texto, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registrado: ${alerta.fechaHora} • ${if (alerta.sincronizada) "☁️ En AWS" else "📱 Solo local"}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                if (onVerDetalle != null) {
                    Text(
                        text = "Ver detalle ›",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onVerDetalle(alerta) }.padding(4.dp)
                    )
                }
            }
        }
    }
}

/** Tarjeta de indicador numérico para el panel de la Directiva. */
@Composable
fun TarjetaIndicador(titulo: String, valor: Int, color: Color, modifier: Modifier = Modifier) {
    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = valor.toString(), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = titulo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
