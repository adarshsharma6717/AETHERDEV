package com.sandvik.mysandvik.domain.fleet

/**
 * A component shown in a Machine's IPC. [hotspotNumber] is the callout on the illustration;
 * [x] and [y] place its hotspot as fractions (0..1) of the illustration's width and height.
 */
data class Part(
    val id: String,
    val machineId: String,
    val hotspotNumber: Int,
    val name: String,
    val partNumber: String,
    val description: String,
    val priceMinor: Long,
    val currency: String,
    val x: Float,
    val y: Float,
)
