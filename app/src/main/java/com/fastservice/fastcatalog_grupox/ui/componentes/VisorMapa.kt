package com.fastservice.fastcatalog_grupox.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.util.FormatoUtil
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

/** Mapa de Google (recurso externo) con la sede, tu GPS y las alertas activas. */
@Composable
fun VisorMapa(
    alertas: List<Alerta>,
    gpsActivo: Boolean,
    latActual: Double,
    lngActual: Double,
    onMapaClick: (Double, Double) -> Unit
) {
    val sede = LatLng(FormatoUtil.LAT_ZAROR, FormatoUtil.LNG_ZAROR)
    val camara = rememberCameraPositionState { 
        position = CameraPosition.fromLatLngZoom(
            if (gpsActivo) LatLng(latActual, lngActual) else sede, 
            if (gpsActivo) 17f else 15f
        ) 
    }

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(200.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camara,
                onMapClick = { latLng -> onMapaClick(latLng.latitude, latLng.longitude) }
            ) {
                Marker(state = MarkerState(position = sede), title = "Sede Social - Población Zaror", snippet = "Los Jazmines #425, Cerrillos")
                if (gpsActivo) {
                    Marker(
                        state = MarkerState(position = LatLng(latActual, lngActual)),
                        title = "Tu ubicación GPS",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }
                alertas.filter { it.estado == EstadoAlerta.ACTIVA }.forEachIndexed { indice, alerta ->
                    val (lat, lng) = FormatoUtil.posicionMarcador(indice + 1, alerta.latitud, alerta.longitud)
                    Marker(
                        state = MarkerState(position = LatLng(lat, lng)),
                        title = "Alerta: ${alerta.tipo}",
                        snippet = alerta.ubicacion,
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopStart)
                    .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(text = "🗺️ Toca el mapa para fijar ubicación", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = Color(0xFF1A237E))
                Text(text = "Google Maps • Población Zaror", fontSize = 9.sp, color = Color.DarkGray)
            }
        }
    }
}
