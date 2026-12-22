package com.sandvik.mysandvik.data.mock.device

import com.sandvik.mysandvik.domain.device.GeoLocation
import com.sandvik.mysandvik.domain.device.LocationProvider
import kotlinx.coroutines.delay

/** Returns [location] after a short delay; pass null to simulate denied permission or no fix. */
class FakeLocationProvider(
    private val location: GeoLocation? = GeoLocation(latitude = 60.6749, longitude = 17.1413),
    private val latencyMillis: Long = 300,
) : LocationProvider {
    override suspend fun currentLocation(): GeoLocation? {
        delay(latencyMillis)
        return location
    }
}
