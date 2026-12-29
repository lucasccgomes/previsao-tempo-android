package br.com.ceuagora.app.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import br.com.ceuagora.app.domain.model.CityLocation

interface DeviceLocationProvider {
    fun hasLocationPermission(): Boolean
    fun getLastKnownCity(): CityLocation?
}

class AndroidLocationProvider(
    private val context: Context
) : DeviceLocationProvider {

    override fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse
    }

    @SuppressLint("MissingPermission")
    override fun getLastKnownCity(): CityLocation? {
        if (!hasLocationPermission()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )

        var bestLocation: Location? = null
        for (provider in providers) {
            val location = runCatching {
                if (manager.isProviderEnabled(provider)) manager.getLastKnownLocation(provider) else null
            }.getOrNull() ?: continue

            if (bestLocation == null || location.time > bestLocation.time) {
                bestLocation = location
            }
        }

        val resolved = bestLocation ?: return null
        return CityLocation(
            id = "device-gps",
            name = "Sua localização",
            region = "GPS aproximado",
            country = "",
            latitude = resolved.latitude,
            longitude = resolved.longitude
        )
    }
}
