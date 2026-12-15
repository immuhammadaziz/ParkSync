package com.example.parksync.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.URL
import kotlin.math.abs

object LocationHelper {
    fun getCurrentLocation(context: Context, onLocationResult: (latitude: Double, longitude: Double) -> Unit) {
        val finePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarsePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

        val hasPermission = finePermission == PackageManager.PERMISSION_GRANTED ||
                coarsePermission == PackageManager.PERMISSION_GRANTED

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        var locationFound = false

        if (hasPermission && locationManager != null) {
            try {
                val gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                val networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

                val bestLocation = when {
                    gpsLocation != null && networkLocation != null -> {
                        if (gpsLocation.time > networkLocation.time) gpsLocation else networkLocation
                    }
                    gpsLocation != null -> gpsLocation
                    else -> networkLocation
                }

                if (bestLocation != null && !isDefaultEmulatorLocation(bestLocation.latitude, bestLocation.longitude)) {
                    locationFound = true
                    onLocationResult(bestLocation.latitude, bestLocation.longitude)
                }

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!isDefaultEmulatorLocation(location.latitude, location.longitude)) {
                            onLocationResult(location.latitude, location.longitude)
                        }
                        try {
                            locationManager.removeUpdates(this)
                        } catch (_: Exception) {}
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, null)
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, listener, null)
                }
            } catch (_: Exception) {}
        }

        // If location is default emulator location or not found yet, query real IP location in background
        if (!locationFound) {
            fetchIpLocation(onLocationResult)
        }
    }

    private fun isDefaultEmulatorLocation(lat: Double, lng: Double): Boolean {
        // Detect static Google HQ / Mountain View emulator mock coordinates
        return (abs(lat - 37.4220) < 0.05 && abs(lng - (-122.0841)) < 0.05)
    }

    private fun fetchIpLocation(onLocationResult: (latitude: Double, longitude: Double) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsonStr = URL("http://ip-api.com/json/").readText()
                val json = JSONObject(jsonStr)
                val status = json.optString("status")
                if (status == "success") {
                    val lat = json.getDouble("lat")
                    val lon = json.getDouble("lon")
                    CoroutineScope(Dispatchers.Main).launch {
                        onLocationResult(lat, lon)
                    }
                }
            } catch (_: Exception) {
                // Ignore if offline
            }
        }
    }
}
