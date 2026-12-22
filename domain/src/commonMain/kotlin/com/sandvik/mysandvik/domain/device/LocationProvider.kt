package com.sandvik.mysandvik.domain.device

data class GeoLocation(val latitude: Double, val longitude: Double)

/** Device geolocation capability. */
interface LocationProvider {
    /** Returns the device's current location, or null if permission is denied or no fix is available. */
    suspend fun currentLocation(): GeoLocation?
}
