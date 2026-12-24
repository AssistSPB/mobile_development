package com.example.sem_pogoda.ui.location

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers

object DeviceLocation {
    suspend fun current(context: Context): Pair<Double, Double>? = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) return@withContext null

        val last = providers.mapNotNull {
            runCatching { manager.getLastKnownLocation(it) }.getOrNull()
        }.minByOrNull { it.accuracy }

        if (last != null && System.currentTimeMillis() - last.time < 60_000) {
            return@withContext last.latitude to last.longitude
        }
        for (provider in providers) {
            val fresh = requestFresh(manager, provider)
            if (fresh != null) return@withContext fresh.latitude to fresh.longitude
        }
        last?.let { return@withContext it.latitude to it.longitude }
        null
    }

    private suspend fun requestFresh(
        manager: LocationManager,
        provider: String
    ): Location? = withTimeout(8_000) {
        suspendCancellableCoroutine { cont ->
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }

                override fun onProviderDisabled(provider: String) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(null)
                }
            }
            try {
                manager.requestLocationUpdates(
                    provider, 0L, 0f, listener, Looper.getMainLooper()
                )
            } catch (e: SecurityException) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }
            cont.invokeOnCancellation { manager.removeUpdates(listener) }
        }
    }
}
