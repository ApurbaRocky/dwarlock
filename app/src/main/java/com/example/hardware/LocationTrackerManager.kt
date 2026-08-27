package com.example.hardware

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class LocationTrackerManager(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) return@withContext null

        return@withContext try {
            val task = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                null
            )
            val result = com.google.android.gms.tasks.Tasks.await(task)
            result ?: fusedLocationClient.lastLocation.let { com.google.android.gms.tasks.Tasks.await(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): String = withContext(Dispatchers.IO) {
        return@withContext try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var addressResult = "$latitude, $longitude"
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr: Address = addresses[0]
                    addressResult = "${addr.thoroughfare ?: ""}, ${addr.locality ?: ""}, ${addr.countryName ?: ""}".trim(',', ' ')
                }
                addressResult
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr: Address = addresses[0]
                    "${addr.thoroughfare ?: ""}, ${addr.locality ?: ""}, ${addr.countryName ?: ""}".trim(',', ' ')
                } else {
                    "Lat: %.4f, Lng: %.4f".format(latitude, longitude)
                }
            }
        } catch (e: Exception) {
            "Lat: %.4f, Lng: %.4f".format(latitude, longitude)
        }
    }
}
