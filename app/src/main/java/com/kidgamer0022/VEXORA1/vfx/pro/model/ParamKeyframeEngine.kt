package com.kidgamer0022.VEXORA1.vfx.pro.model

import kotlin.math.abs

/**
 * Shared multi-option keyframe engine used identically across VideoEffects and
 * every Element layer (Shapes, Gradients, Animated Backgrounds, etc.).
 *
 * Workflow:
 * 1. Set options at time A and add a keyframe (or tap ◆ All to snapshot every option).
 * 2. Move the playhead to time B and adjust any option — if that option is already keyframed,
 *    a new keyframe is automatically recorded at time B (or tap ◆ again to add/remove manually).
 * 3. During playback/scrubbing/export, every keyframed option smoothly interpolates
 *    between surrounding keyframes using the active easing curve.
 */
object ParamKeyframeEngine {
    const val DEFAULT_TOLERANCE_MS: Long = 160L

    fun evaluate(
        paramKeyframes: Map<String, List<Keyframe>>,
        key: String,
        fallback: Float,
        clipLocalMs: Long,
        easingCurve: (Float) -> Float = { it }
    ): Float {
        val track = paramKeyframes[key]
        if (track.isNullOrEmpty()) return fallback
        return evaluateTrack(track, fallback, clipLocalMs, easingCurve)
    }

    fun evaluateTrack(
        keyframes: List<Keyframe>,
        fallback: Float,
        clipLocalMs: Long,
        easingCurve: (Float) -> Float = { it }
    ): Float {
        if (keyframes.isEmpty()) return fallback
        val sorted = keyframes.sortedBy { it.timeMs }
        if (clipLocalMs <= sorted.first().timeMs) return sorted.first().value
        if (clipLocalMs >= sorted.last().timeMs) return sorted.last().value
        for (i in 0 until sorted.lastIndex) {
            val kA = sorted[i]
            val kB = sorted[i + 1]
            if (clipLocalMs in kA.timeMs..kB.timeMs) {
                val span = (kB.timeMs - kA.timeMs).toFloat()
                if (span <= 0f) return kA.value
                val rawT = ((clipLocalMs - kA.timeMs) / span).coerceIn(0f, 1f)
                val easedT = easingCurve(rawT)
                return kA.value + easedT * (kB.value - kA.value)
            }
        }
        return fallback
    }

    fun hasKeyframeAt(
        paramKeyframes: Map<String, List<Keyframe>>,
        key: String,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Boolean {
        val track = paramKeyframes[key] ?: return false
        return track.any { abs(it.timeMs - clipLocalMs) <= toleranceMs }
    }

    fun hasAnyKeyframeAt(
        paramKeyframes: Map<String, List<Keyframe>>,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Boolean = paramKeyframes.values.any { track ->
        track.any { abs(it.timeMs - clipLocalMs) <= toleranceMs }
    }

    fun allKeyframeTimesMs(
        paramKeyframes: Map<String, List<Keyframe>>,
        legacyKeyframes: List<Keyframe> = emptyList()
    ): List<Long> {
        val times = mutableListOf<Long>()
        legacyKeyframes.forEach { times.add(it.timeMs) }
        paramKeyframes.values.forEach { track ->
            track.forEach { kf -> times.add(kf.timeMs) }
        }
        if (times.isEmpty()) return emptyList()
        val sorted = times.sorted()
        val deduped = mutableListOf<Long>()
        for (t in sorted) {
            if (deduped.isEmpty() || abs(t - deduped.last()) > 80L) {
                deduped.add(t)
            }
        }
        return deduped
    }

    fun toggleKeyframe(
        paramKeyframes: Map<String, List<Keyframe>>,
        key: String,
        currentValue: Float,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Map<String, List<Keyframe>> {
        val existingTrack = paramKeyframes[key].orEmpty()
        val match = existingTrack.minByOrNull { abs(it.timeMs - clipLocalMs) }
            ?.takeIf { abs(it.timeMs - clipLocalMs) <= toleranceMs }
        val nextTrack = if (match != null) {
            existingTrack.filterNot { it.id == match.id }
        } else {
            (existingTrack + Keyframe(timeMs = clipLocalMs, value = currentValue))
                .sortedBy { it.timeMs }
        }
        return if (nextTrack.isEmpty()) {
            paramKeyframes - key
        } else {
            paramKeyframes + (key to nextTrack)
        }
    }

    fun setKeyframeValue(
        paramKeyframes: Map<String, List<Keyframe>>,
        key: String,
        value: Float,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Map<String, List<Keyframe>> {
        val existingTrack = paramKeyframes[key].orEmpty()
        val match = existingTrack.minByOrNull { abs(it.timeMs - clipLocalMs) }
            ?.takeIf { abs(it.timeMs - clipLocalMs) <= toleranceMs }
        val nextTrack = if (match != null) {
            existingTrack.map { if (it.id == match.id) it.copy(value = value) else it }
        } else {
            (existingTrack + Keyframe(timeMs = clipLocalMs, value = value))
                .sortedBy { it.timeMs }
        }
        return paramKeyframes + (key to nextTrack)
    }

    fun removeKeyframesAt(
        paramKeyframes: Map<String, List<Keyframe>>,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Map<String, List<Keyframe>> {
        val result = mutableMapOf<String, List<Keyframe>>()
        for ((k, track) in paramKeyframes) {
            val filtered = track.filterNot { abs(it.timeMs - clipLocalMs) <= toleranceMs }
            if (filtered.isNotEmpty()) {
                result[k] = filtered
            }
        }
        return result
    }

    fun recordIfKeyframed(
        paramKeyframes: Map<String, List<Keyframe>>,
        key: String,
        newValue: Float,
        clipLocalMs: Long,
        toleranceMs: Long = DEFAULT_TOLERANCE_MS
    ): Map<String, List<Keyframe>> {
        val existingTrack = paramKeyframes[key]
        if (existingTrack.isNullOrEmpty()) return paramKeyframes
        return setKeyframeValue(paramKeyframes, key, newValue, clipLocalMs, toleranceMs)
    }
}
