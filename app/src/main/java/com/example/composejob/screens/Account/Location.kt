package com.example.composejob.screens.Account

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerInfoWindow
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import java.util.Locale



val ghanaState = LatLng(7.9465, 1.0232)
val defaultCameraPositionState = CameraPosition.fromLatLngZoom(ghanaState, 4f)

@Composable
fun GoogleMapView(
    modifier: Modifier = Modifier,
    cameraPositionState: CameraPositionState = rememberCameraPositionState {
        position = defaultCameraPositionState
    }
) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var markers by remember { mutableStateOf(listOf<LatLng>()) }
    var selectedMarker by remember { mutableStateOf<LatLng?>(null) }
    var isSelectingLocation by remember { mutableStateOf(false) }
    var showLocationStoredMessage by remember { mutableStateOf(false) }

    val mapUISettings by remember {
        mutableStateOf(MapUiSettings(compassEnabled = true, zoomControlsEnabled = true))
    }

    val mapProperties by remember {
        mutableStateOf(MapProperties(mapType = MapType.NORMAL))
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUISettings,
        onMapClick = { latLng ->
            if (isSelectingLocation) {
                markers = markers + latLng
                val locationName = getLocationName(context, latLng)
                storeLocationInFirestore(db, locationName, latLng)
                isSelectingLocation = false
                showLocationStoredMessage = true
            }
        },
        onMapLongClick = { latLng ->
            isSelectingLocation = true
        }
    ) {
        markers.forEach { latLng ->
            Marker(
                state = rememberMarkerState(position = latLng),
                draggable = true,
                onClick = {
                    selectedMarker = latLng
                    true
                },
                title = "Marker at (${latLng.latitude}, ${latLng.longitude})"
            )

            if (selectedMarker == latLng) {
                MarkerInfoWindow(
                    state = rememberMarkerState(position = latLng),
                    title = "Marker at (${latLng.latitude}, ${latLng.longitude})",
                    snippet = "This is a marker info window"
                )
            }
        }
    }

    if (showLocationStoredMessage) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Location stored successfully!")
        }
    }
}

private fun getLocationName(context: Context, latLng: LatLng): String {
    val geocoder = Geocoder(context, Locale.getDefault())
    val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
    return if (addresses?.isNotEmpty() == true) {
        addresses?.get(0)?.locality ?: "${latLng.latitude}, ${latLng.longitude}"
    } else {
        "${latLng.latitude}, ${latLng.longitude}"
    }
}

private fun storeLocationInFirestore(db: FirebaseFirestore, locationName: String, latLng: LatLng) {
    val locationData = hashMapOf(
        "locationName" to locationName,
        "latitude" to latLng.latitude,
        "longitude" to latLng.longitude
    )
    db.collection("locations") // Use the appropriate collection name
        .add(locationData)
        .addOnSuccessListener {
            // Log success
        }
        .addOnFailureListener { e ->
            // Log failure
        }
}
