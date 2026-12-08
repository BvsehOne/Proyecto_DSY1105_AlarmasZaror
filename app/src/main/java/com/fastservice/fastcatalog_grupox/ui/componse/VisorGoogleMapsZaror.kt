package com.fastservice.fastcatalog_grupox.ui.componse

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
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale

@Composable
fun VisorGoogleMapsZaror(
    alertas: List<Alerta>,
    gpsActivo: Boolean,
    latActual: Double,
    lngActual: Double,
    onUbicacionSeleccionada: (String) -> Unit
) {
    val zarorLatLng = LatLng(-33.5042, -70.7185)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(zarorLatLng, 15f)
    }

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng ->
                    onUbicacionSeleccionada("Población Zaror, Cerrillos (Lat: ${String.format(Locale.getDefault(), "%.4f", latLng.latitude)}, Lng: ${String.format(Locale.getDefault(), "%.4f", latLng.longitude)})")
                }
            ) {
                Marker(
                    state = MarkerState(position = zarorLatLng),
                    title = "Sede Social - Población Zaror",
                    snippet = "Los Jazmines #425, Cerrillos"
                )

                if (gpsActivo) {
                    Marker(
                        state = MarkerState(position = LatLng(latActual, lngActual)),
                        title = "Tu Ubicación GPS Exacta",
                        snippet = "Lat: ${String.format(Locale.getDefault(), "%.4f", latActual)}, Lng: ${String.format(Locale.getDefault(), "%.4f", lngActual)}"
                    )
                }

                alertas.filter { it.estado == "ACTIVA" }.forEachIndexed { index, alerta ->
                    val latOffset = -33.5042 + (index * 0.0012)
                    val lngOffset = -70.7185 + (index * 0.0012)
                    Marker(
                        state = MarkerState(position = LatLng(latOffset, lngOffset)),
                        title = "Alerta: ${alerta.tipo}",
                        snippet = alerta.ubicacion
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
                Text(
                    text = "🗺️ Toca el mapa para fijar ubicación",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color(0xFF1A237E)
                )
                Text(
                    text = "Google Maps • Población Zaror",
                    fontSize = 9.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}