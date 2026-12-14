package com.example.precarepregrancyai.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Best-effort device location from the platform LocationManager (no Play Services needed).
 * Returns null without permission or when no fix is available; callers fall back gracefully.
 */
class LocationProvider(private val context: Context) {

    private val manager: LocationManager?
        get() = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** True when location services (GPS or network) are switched on in the phone's settings. */
    fun isEnabled(): Boolean = manager?.let { LocationManagerCompat.isLocationEnabled(it) } ?: false

    @SuppressLint("MissingPermission")
    fun lastKnown(): Location? {
        if (!hasPermission()) return null
        val manager = manager ?: return null
        return try {
            manager.getProviders(true)
                .mapNotNull { manager.getLastKnownLocation(it) }
                .maxByOrNull { it.time }
        } catch (e: SecurityException) {
            null
        }
    }

    /**
     * The cached fix if there is one, otherwise asks for a fresh fix and waits up to [timeoutMs].
     * The cache is often empty on a real phone when no app has asked for location recently.
     */
    suspend fun locate(timeoutMs: Long = 4_000): Location? {
        lastKnown()?.let { return it }
        if (!hasPermission()) return null
        val manager = manager ?: return null
        val providers = manager.getProviders(true)
            .filter { it != LocationManager.PASSIVE_PROVIDER }
            .ifEmpty { return null }
        // Ask every enabled provider at once and take the first fix: GPS may not reach indoors and
        // the network provider may be unavailable, so neither alone is reliable.
        return withTimeoutOrNull(timeoutMs) {
            coroutineScope {
                val first = CompletableDeferred<Location>()
                val jobs = providers.map { provider ->
                    launch { currentFix(manager, provider)?.let { first.complete(it) } }
                }
                launch { jobs.joinAll(); first.cancel() } // every provider answered without a fix
                runCatching { first.await() }.getOrNull().also { jobs.forEach { it.cancel() } }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun currentFix(manager: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            try {
                LocationManagerCompat.getCurrentLocation(
                    manager, provider, signal, ContextCompat.getMainExecutor(context)
                ) { location -> if (cont.isActive) cont.resume(location) }
            } catch (e: SecurityException) {
                if (cont.isActive) cont.resume(null)
            }
        }
}
