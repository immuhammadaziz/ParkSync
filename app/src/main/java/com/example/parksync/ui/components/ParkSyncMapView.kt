package com.example.parksync.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.parksync.model.Lot
import com.example.parksync.util.LocationHelper
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Suppress("DEPRECATION")
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ParkSyncMapView(
    modifier: Modifier = Modifier,
    lots: List<Lot> = emptyList(),
    selectedLot: Lot? = null,
    onSelectLot: ((Lot) -> Unit)? = null,
    pickerMode: Boolean = false,
    initialLat: Double = 37.7749,
    initialLng: Double = -122.4194,
    onLocationPicked: ((Double, Double) -> Unit)? = null,
    onUserLocationDetected: ((Double, Double) -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val styleUrl = if (isDark) {
        "https://tiles.openfreemap.org/styles/dark"
    } else {
        "https://tiles.openfreemap.org/styles/positron"
    }

    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLng by remember { mutableStateOf<Double?>(null) }
    var mapLibreMapRef by remember { mutableStateOf<MapLibreMap?>(null) }

    // Request Location Permission & Acquire GPS Coordinates
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            LocationHelper.getCurrentLocation(context) { lat, lng ->
                userLat = lat
                userLng = lng
                onUserLocationDetected?.invoke(lat, lng)
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
        LocationHelper.getCurrentLocation(context) { lat, lng ->
            userLat = lat
            userLng = lng
            onUserLocationDetected?.invoke(lat, lng)
        }
    }

    // Determine target center (User GPS position -> selected lot -> initial location)
    val mapCenterLat = selectedLot?.latitude ?: userLat ?: initialLat
    val mapCenterLng = selectedLot?.longitude ?: userLng ?: initialLng

    // Camera update when GPS coordinates update
    LaunchedEffect(userLat, userLng) {
        if (userLat != null && userLng != null && mapLibreMapRef != null) {
            mapLibreMapRef?.animateCamera(
                org.maplibre.android.camera.CameraUpdateFactory.newLatLngZoom(
                    LatLng(userLat!!, userLng!!), 14.0
                )
            )
        }
    }

    Box(modifier = modifier.clip(RoundedCornerShape(16.dp))) {
        // Native MapLibre Vector Map Engine
        AndroidView(
            factory = { ctx ->
                MapLibre.getInstance(ctx)
                MapView(ctx).apply {
                    onCreate(null)
                    onStart()
                    onResume()

                    getMapAsync { map ->
                        mapLibreMapRef = map
                        map.setStyle(Style.Builder().fromUri(styleUrl)) { _ ->
                            map.cameraPosition = CameraPosition.Builder()
                                .target(LatLng(mapCenterLat, mapCenterLng))
                                .zoom(if (pickerMode) 14.0 else 13.0)
                                .build()

                            if (!pickerMode) {
                                map.clear()
                                lots.forEach { lot ->
                                    val isSelected = selectedLot?.id == lot.id
                                    val badgeBitmap = createBadgeBitmap(
                                        context = ctx,
                                        text = "${lot.freeSpots} free",
                                        isSelected = isSelected
                                    )
                                    val icon = IconFactory.getInstance(ctx).fromBitmap(badgeBitmap)

                                    map.addMarker(
                                        MarkerOptions()
                                            .position(LatLng(lot.latitude, lot.longitude))
                                            .title(lot.name)
                                            .snippet("${lot.freeSpots} free spots")
                                            .icon(icon)
                                    )
                                }

                                map.setOnMarkerClickListener { marker ->
                                    val matched = lots.find { it.name == marker.title }
                                    if (matched != null) {
                                        onSelectLot?.invoke(matched)
                                    }
                                    true
                                }
                            } else {
                                map.addOnCameraMoveListener {
                                    val pos = map.cameraPosition.target
                                    if (pos != null) {
                                        onLocationPicked?.invoke(pos.latitude, pos.longitude)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            update = { mapView ->
                mapLibreMapRef?.let { map ->
                    if (!pickerMode) {
                        map.clear()
                        lots.forEach { lot ->
                            val isSelected = selectedLot?.id == lot.id
                            val badgeBitmap = createBadgeBitmap(
                                context = mapView.context,
                                text = "${lot.freeSpots} free",
                                isSelected = isSelected
                            )
                            val icon = IconFactory.getInstance(mapView.context).fromBitmap(badgeBitmap)

                            map.addMarker(
                                MarkerOptions()
                                    .position(LatLng(lot.latitude, lot.longitude))
                                    .title(lot.name)
                                    .snippet("${lot.freeSpots} free spots")
                                    .icon(icon)
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Center Target Crosshair Pin in Location Picker Mode
        if (pickerMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0B57D0))
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Center Map Pin",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(12.dp, 4.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    )
                }
            }
        }

        // GPS My Location Floating Action Button
        FloatingActionButton(
            onClick = {
                LocationHelper.getCurrentLocation(context) { lat, lng ->
                    userLat = lat
                    userLng = lng
                    mapLibreMapRef?.animateCamera(
                        org.maplibre.android.camera.CameraUpdateFactory.newLatLngZoom(
                            LatLng(lat, lng), 14.0
                        )
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(40.dp),
            containerColor = Color.White,
            contentColor = Color(0xFF0B57D0),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "My Location GPS",
                modifier = Modifier.size(20.dp)
            )
        }

        // Attribution & Map Provider Badge
        Card(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            shape = RoundedCornerShape(6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f))
        ) {
            Text(
                text = "© OpenFreeMap ($styleUrl)",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF475467),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

private fun createBadgeBitmap(context: android.content.Context, text: String, isSelected: Boolean): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthPx = (72 * density).toInt()
    val heightPx = (28 * density).toInt()
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) 0xFF146C2E.toInt() else 0xFF0B57D0.toInt()
        style = Paint.Style.FILL
    }

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
    }

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 11f * density
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    val rect = RectF(2f * density, 2f * density, widthPx - 2f * density, heightPx - 2f * density)
    val cornerRadius = 12f * density
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

    val textY = (heightPx / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
    canvas.drawText(text, widthPx / 2f, textY, textPaint)

    return bitmap
}
