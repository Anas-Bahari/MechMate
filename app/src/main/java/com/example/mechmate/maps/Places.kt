package com.example.mechmate.maps

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng

/** Finds the phone's position, and searches and sorts workshops by distance from it. */
object Places {
    /** Used when the location is switched off or refused. */
    val defaultLocation = LatLng(3.0733, 101.5185)
    const val DEFAULT_LOCATION_NAME = "Shah Alam"

    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    fun hasPermission(activity: Activity) = permissions.any {
        ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
    }

    /** Asks the phone for its position, then its last known one. Gives null if there is neither. */
    @SuppressLint("MissingPermission") // hasPermission is checked first
    fun currentLocation(activity: Activity, onResult: (LatLng?) -> Unit) {
        if (!hasPermission(activity)) return onResult(null)
        val client = LocationServices.getFusedLocationProviderClient(activity)
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setDurationMillis(10_000)
            .build()
        client.getCurrentLocation(request, null).addOnCompleteListener(activity) { current ->
            val now = if (current.isSuccessful) current.result else null
            if (now != null) {
                onResult(LatLng(now.latitude, now.longitude))
            } else {
                client.lastLocation.addOnCompleteListener(activity) { last ->
                    val old = if (last.isSuccessful) last.result else null
                    onResult(old?.let { LatLng(it.latitude, it.longitude) })
                }
            }
        }
    }

    fun distanceKm(from: LatLng, workshop: Workshop): Float {
        val metres = FloatArray(1)
        Location.distanceBetween(from.latitude, from.longitude, workshop.latitude, workshop.longitude, metres)
        return metres[0] / 1000
    }

    /** Workshops that match the search text and the chosen service, nearest first. */
    fun filter(workshops: List<Workshop>, search: String, service: String?, from: LatLng): List<Workshop> {
        val text = search.trim()
        return workshops
            .filter { service == null || service in it.services }
            .filter { workshop ->
                (listOf(workshop.name, workshop.address) + workshop.services)
                    .any { it.contains(text, ignoreCase = true) }
            }
            .sortedBy { distanceKm(from, it) }
    }
}
