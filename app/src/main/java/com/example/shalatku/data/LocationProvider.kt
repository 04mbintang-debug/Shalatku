package com.example.shalatku.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine

class LocationProvider(private val context: Context) {
    @SuppressLint("MissingPermission") // runtime permission UI is out of scope - caller falls back to a fixed city
    suspend fun getLastLocation(): Pair<Double, Double>? = suspendCancellableCoroutine { cont ->
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { loc ->
                cont.resume(loc?.let { it.latitude to it.longitude }) {}
            }
            .addOnFailureListener { cont.resume(null) {} }
    }
}
