package com.kidgamer0022.VEXORA1.vfx.pro.engine

import kotlin.math.abs

data class CenterSnapResult(
    val x: Float,
    val y: Float,
    val snappedX: Boolean,
    val snappedY: Boolean
)

/**
 * Pure-Kotlin magnetic center snapping helper for objects moved on the video monitor canvas.
 * Uses canvas-relative center coordinates where (0f, 0f) is the exact center of the frame.
 */
object CanvasSnapHelper {
    const val DEFAULT_SNAP_THRESHOLD_PX = 18f

    fun snapToCenter(
        candidateX: Float,
        candidateY: Float,
        thresholdPx: Float = DEFAULT_SNAP_THRESHOLD_PX,
        enabled: Boolean = true
    ): CenterSnapResult {
        if (!enabled) {
            return CenterSnapResult(
                x = candidateX,
                y = candidateY,
                snappedX = false,
                snappedY = false
            )
        }
        val snapX = abs(candidateX) <= thresholdPx
        val snapY = abs(candidateY) <= thresholdPx
        return CenterSnapResult(
            x = if (snapX) 0f else candidateX,
            y = if (snapY) 0f else candidateY,
            snappedX = snapX,
            snappedY = snapY
        )
    }

    /** Preset solid preview background swatches for replacing the transparency checkerboard. */
    val PRESET_BACKGROUND_COLORS: List<Pair<String, Long?>> = listOf(
        "Checker" to null,
        "Pure Black" to 0xFF000000L,
        "Pure White" to 0xFFFFFFFFL,
        "Studio Charcoal" to 0xFF1A1D24L,
        "Chroma Green" to 0xFF00B140L,
        "Chroma Blue" to 0xFF0047BBL,
        "Midnight Indigo" to 0xFF10132EL,
        "Warm Cream" to 0xFFF5EFE2L,
        "Slate Teal" to 0xFF16353AL,
        "Soft Rose" to 0xFF3E1C29L
    )
}
