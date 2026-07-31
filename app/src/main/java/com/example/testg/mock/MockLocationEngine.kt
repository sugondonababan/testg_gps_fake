package com.example.testg.mock

import android.content.Context
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.SystemClock
import android.util.Log

/**
 * Menyuntikkan lokasi palsu lewat test provider milik [LocationManager].
 *
 * Syarat mutlak: aplikasi ini dipilih di Developer Options -> "Select mock location app".
 * Kalau belum, [register] mengembalikan [MockError.NotSelectedAsMockApp].
 */
class MockLocationEngine(context: Context) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val candidateProviders = buildList {
        add(LocationManager.GPS_PROVIDER)
        add(LocationManager.NETWORK_PROVIDER)
        // Google Maps membaca fused provider; di API 31+ ikut disuntik supaya tidak
        // ada sumber lokasi lain yang mengalahkan hasil mock.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
    }

    private val activeProviders = mutableListOf<String>()

    fun register(): MockError? {
        unregister()
        var securityFailure = false
        for (provider in candidateProviders) {
            try {
                runCatching { locationManager.removeTestProvider(provider) }
                @Suppress("DEPRECATION")
                locationManager.addTestProvider(
                    provider,
                    /* requiresNetwork = */ false,
                    /* requiresSatellite = */ false,
                    /* requiresCell = */ false,
                    /* hasMonetaryCost = */ false,
                    /* supportsAltitude = */ true,
                    /* supportsSpeed = */ true,
                    /* supportsBearing = */ true,
                    Criteria.POWER_LOW,
                    Criteria.ACCURACY_FINE
                )
                locationManager.setTestProviderEnabled(provider, true)
                activeProviders += provider
            } catch (e: SecurityException) {
                securityFailure = true
                Log.w(TAG, "Tidak diizinkan mock provider $provider", e)
            } catch (e: IllegalArgumentException) {
                // Provider tidak ada di perangkat ini (mis. FUSED di ROM tertentu). Lewati.
                Log.w(TAG, "Provider $provider tidak tersedia", e)
            }
        }
        return when {
            activeProviders.isNotEmpty() -> null
            securityFailure -> MockError.NotSelectedAsMockApp
            else -> MockError.NoProviderAvailable
        }
    }

    /**
     * Dorong satu fix. Harus dipanggil berulang (~1 detik) — fix yang basi diabaikan
     * konsumen lokasi dan mereka kembali ke posisi asli.
     */
    fun push(latitude: Double, longitude: Double, altitude: Double = DEFAULT_ALTITUDE) {
        val iterator = activeProviders.iterator()
        while (iterator.hasNext()) {
            val provider = iterator.next()
            try {
                locationManager.setTestProviderLocation(
                    provider,
                    buildLocation(provider, latitude, longitude, altitude)
                )
            } catch (e: SecurityException) {
                Log.w(TAG, "Kehilangan izin mock untuk $provider", e)
                iterator.remove()
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "Provider $provider ditolak saat push", e)
                iterator.remove()
            }
        }
    }

    fun unregister() {
        for (provider in activeProviders) {
            runCatching { locationManager.setTestProviderEnabled(provider, false) }
            runCatching { locationManager.removeTestProvider(provider) }
        }
        activeProviders.clear()
    }

    fun hasActiveProvider(): Boolean = activeProviders.isNotEmpty()

    private fun buildLocation(
        provider: String,
        latitude: Double,
        longitude: Double,
        altitude: Double
    ) = Location(provider).apply {
        this.latitude = latitude
        this.longitude = longitude
        this.altitude = altitude
        // Field di bawah ini wajib diisi dan masuk akal. Google Maps membuang fix
        // dengan akurasi 0 atau timestamp yang tidak bergerak.
        accuracy = HORIZONTAL_ACCURACY_METERS
        bearing = 0f
        speed = 0f
        bearingAccuracyDegrees = 0.1f
        verticalAccuracyMeters = 0.1f
        speedAccuracyMetersPerSecond = 0.01f
        time = System.currentTimeMillis()
        elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
    }

    private companion object {
        const val TAG = "MockLocationEngine"
        const val DEFAULT_ALTITUDE = 10.0
        const val HORIZONTAL_ACCURACY_METERS = 3f
    }
}

enum class MockError {
    /** Aplikasi belum dipilih di Developer Options. */
    NotSelectedAsMockApp,

    /** Perangkat tidak mengizinkan satu pun test provider. */
    NoProviderAvailable
}
