package com.sandvik.mysandvik.data.mock.device

import com.sandvik.mysandvik.domain.device.BarcodeScanner
import kotlinx.coroutines.delay

/** Returns [barcode] after a short delay; pass null to simulate a cancelled scan. */
class FakeBarcodeScanner(
    private val barcode: String? = "7316570000000",
    private val latencyMillis: Long = 400,
) : BarcodeScanner {
    override suspend fun scan(): String? {
        delay(latencyMillis)
        return barcode
    }
}
