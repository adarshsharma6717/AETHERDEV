package com.sandvik.mysandvik.domain.device

/** Device camera barcode scanning capability. */
interface BarcodeScanner {
    /** Scans one barcode and returns its text, or null if the User cancels or the camera is unavailable. */
    suspend fun scan(): String?
}
