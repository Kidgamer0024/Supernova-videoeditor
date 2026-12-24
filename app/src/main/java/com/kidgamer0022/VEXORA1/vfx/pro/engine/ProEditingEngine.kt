package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import com.kidgamer0022.VEXORA1.vfx.pro.model.AnimatableProperty
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.EasingType
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// ────────────────────────── TIME REMAPPING CURVES ──────────────────────────

data class TimeRemapPoint(
    val normalizedTime: Float, // 0f..1f
    val speedMultiplier: Float // 0.1f..6.0f
)

enum class TimeRemapPreset(val label: String, val points: List<TimeRemapPoint>) {
    HERO_RAMP(
        "Hero Ramp",
        listOf(
            TimeRemapPoint(0f, 1.0f),
            TimeRemapPoint(0.25f, 3.2f),
            TimeRemapPoint(0.55f, 0.35f),
            TimeRemapPoint(0.8f, 2.4f),
            TimeRemapPoint(1f, 1.0f)
        )
    ),
    BULLET_TIME(
        "Bullet Time",
        listOf(
            TimeRemapPoint(0f, 1.6f),
            TimeRemapPoint(0.2f, 0.25f),
            TimeRemapPoint(0.75f, 0.25f),
            TimeRemapPoint(1f, 1.8f)
        )
    ),
    MONTAGE_SNAP(
        "Montage Snap",
        listOf(
            TimeRemapPoint(0f, 4.0f),
            TimeRemapPoint(0.3f, 0.5f),
            TimeRemapPoint(0.65f, 3.5f),
            TimeRemapPoint(1f, 0.6f)
        )
    ),
    EASE_IN_OUT(
        "Smooth Ease",
        listOf(
            TimeRemapPoint(0f, 0.4f),
            TimeRemapPoint(0.5f, 2.2f),
            TimeRemapPoint(1f, 0.4f)
        )
    ),
    FLASH_IN(
        "Flash In",
        listOf(
            TimeRemapPoint(0f, 4.5f),
            TimeRemapPoint(0.3f, 1.0f),
            TimeRemapPoint(1f, 1.0f)
        )
    ),
    FLAT_1X(
        "Normal 1x",
        listOf(
            TimeRemapPoint(0f, 1.0f),
            TimeRemapPoint(1f, 1.0f)
        )
    )
}

object TimeRemapEngine {
    fun evaluateSpeedAt(points: List<TimeRemapPoint>, normalizedT: Float): Float {
        if (points.isEmpty()) return 1f
        val sorted = points.sortedBy { it.normalizedTime }
        val t = normalizedT.coerceIn(0f, 1f)
        if (t <= sorted.first().normalizedTime) return sorted.first().speedMultiplier
        if (t >= sorted.last().normalizedTime) return sorted.last().speedMultiplier
        for (i in 0 until sorted.lastIndex) {
            val a = sorted[i]
            val b = sorted[i + 1]
            if (t in a.normalizedTime..b.normalizedTime) {
                val span = (b.normalizedTime - a.normalizedTime).coerceAtLeast(1e-4f)
                val local = ((t - a.normalizedTime) / span).coerceIn(0f, 1f)
                // Smoothstep interpolation between speed control knots
                val smooth = local * local * (3f - 2f * local)
                return (a.speedMultiplier + (b.speedMultiplier - a.speedMultiplier) * smooth)
                    .coerceIn(0.1f, 8.0f)
            }
        }
        return 1f
    }

    fun averageSpeed(points: List<TimeRemapPoint>, samples: Int = 24): Float {
        if (samples <= 0) return 1f
        var sum = 0f
        for (i in 0 until samples) {
            sum += evaluateSpeedAt(points, i.toFloat() / max(1, samples - 1))
        }
        return (sum / samples).coerceIn(0.1f, 8.0f)
    }
}

// ────────────────────────── AUDIO BEAT DETECTION & SYNC ──────────────────────────

data class BeatAnalysisResult(
    val beatTimestampsMs: List<Long>,
    val estimatedBpm: Float,
    val peakEnergy: Float
)

object BeatSyncEngine {
    /**
     * Real energy-flux onset detector over normalized waveform amplitude samples (0f..1f).
     */
    fun detectBeats(
        waveformSamples: List<Float>,
        durationMs: Long,
        sensitivity: Float = 0.55f
    ): BeatAnalysisResult {
        if (waveformSamples.size < 4 || durationMs <= 0L) {
            return BeatAnalysisResult(emptyList(), 0f, 0f)
        }
        val n = waveformSamples.size
        val peak = waveformSamples.maxOrNull()?.coerceAtLeast(0.001f) ?: 1f
        val norm = waveformSamples.map { (abs(it) / peak).coerceIn(0f, 1f) }
        val flux = FloatArray(n)
        for (i in 1 until n) {
            flux[i] = max(0f, norm[i] - norm[i - 1])
        }
        val meanFlux = flux.average().toFloat()
        var variance = 0f
        for (v in flux) {
            val d = v - meanFlux
            variance += d * d
        }
        val stdFlux = kotlin.math.sqrt((variance / n).coerceAtLeast(0f))
        val sensClamped = sensitivity.coerceIn(0f, 1f)
        val threshold = meanFlux + stdFlux * (1.8f - sensClamped * 1.35f)
        val minGapMs = 240L // <= 250 BPM max

        val beats = mutableListOf<Long>()
        var lastBeatMs = -minGapMs
        for (i in 1 until n - 1) {
            val isLocalPeak = flux[i] >= flux[i - 1] && flux[i] >= flux[i + 1]
            if (isLocalPeak && flux[i] >= threshold && flux[i] > 0.04f) {
                val ts = ((i.toFloat() / (n - 1).toFloat()) * durationMs).toLong()
                if (ts - lastBeatMs >= minGapMs) {
                    beats.add(ts)
                    lastBeatMs = ts
                }
            }
        }

        val bpm = if (beats.size >= 2) {
            val intervals = beats.zipWithNext { a, b -> (b - a).toFloat() }.filter { it in 240f..1500f }
            if (intervals.isNotEmpty()) {
                val avgIntervalMs = intervals.average().toFloat()
                (60_000f / avgIntervalMs).roundToInt().toFloat().coerceIn(50f, 220f)
            } else 0f
        } else 0f

        return BeatAnalysisResult(beats, bpm, peak)
    }

    /** Generates a clean synthetic beat waveform if an imported clip has no pre-decoded samples. */
    fun nearestBeatMs(targetMs: Long, beatsMs: List<Long>): Long {
        if (beatsMs.isEmpty()) return targetMs
        return beatsMs.minByOrNull { abs(it - targetMs) } ?: targetMs
    }
}

// ────────────────────────── SEAMLESS LOOP CREATOR ──────────────────────────

enum class SeamlessLoopMode(val label: String, val description: String) {
    CROSSFADE("Crossfade Seam", "Blends tail into head for invisible loop wrap"),
    PING_PONG("Ping-Pong", "Forward + reversed bounce cycle with zero jump"),
    HARD_TRIM("Perfect Beat Loop", "Trim edges cleanly to exact beat cycle")
}

data class LoopPlan(
    val mode: SeamlessLoopMode,
    val crossfadeDurationMs: Long,
    val totalOutputDurationMs: Long,
    val summary: String
)

object SeamlessLoopEngine {
    fun buildPlan(clipDurationMs: Long, mode: SeamlessLoopMode, blendRatio: Float = 0.2f): LoopPlan {
        val safeDur = clipDurationMs.coerceAtLeast(600L)
        val fadeMs = (safeDur * blendRatio.coerceIn(0.05f, 0.45f)).toLong().coerceIn(150L, safeDur / 2L)
        return when (mode) {
            SeamlessLoopMode.CROSSFADE -> LoopPlan(
                mode = mode,
                crossfadeDurationMs = fadeMs,
                totalOutputDurationMs = (safeDur - fadeMs).coerceAtLeast(400L),
                summary = "Head/tail overlap of ${fadeMs}ms for seamless wrap."
            )
            SeamlessLoopMode.PING_PONG -> LoopPlan(
                mode = mode,
                crossfadeDurationMs = 0L,
                totalOutputDurationMs = safeDur * 2L,
                summary = "Appends reversed mirror pass (${safeDur * 2L}ms total)."
            )
            SeamlessLoopMode.HARD_TRIM -> LoopPlan(
                mode = mode,
                crossfadeDurationMs = 0L,
                totalOutputDurationMs = safeDur,
                summary = "Snaps end frame cleanly for continuous repeat."
            )
        }
    }
}

// ────────────────────────── MULTI-CAMERA SYNC & SWITCHER ──────────────────────────

data class MultiCamAngle(
    val clipId: String,
    val label: String,
    val syncOffsetMs: Long = 0L
)

// ────────────────────────── PROCEDURAL ANIMATION ENGINE ──────────────────────────

enum class ProceduralWaveType(val label: String, val formula: String) {
    SINE("Sine Wave", "A·sin(2πft + φ)"),
    COSINE_ORBIT("Cosine Orbit", "A·cos(2πft + φ)"),
    ELASTIC_BOUNCE("Elastic Bounce", "A·|sin(πft)|·e^-dt"),
    PULSE("Pulse", "A·sin(2πft)³"),
    HEARTBEAT("Heartbeat", "Double-spike pulse"),
    SAWTOOTH("Sawtooth", "Linear ramp reset"),
    SPRING("Damped Spring", "A·e^-dt·cos(2πft)"),
    JITTER_NOISE("Handheld Noise", "Deterministic multi-harmonic")
}

object ProceduralAnimationEngine {
    fun sample(
        wave: ProceduralWaveType,
        normalizedT: Float,
        frequencyHz: Float,
        phaseDeg: Float,
        damping: Float
    ): Float {
        val phaseRad = phaseDeg * (PI.toFloat() / 180f)
        val arg = 2f * PI.toFloat() * frequencyHz * normalizedT + phaseRad
        val decay = exp(-damping.coerceIn(0f, 6f) * normalizedT)
        return when (wave) {
            ProceduralWaveType.SINE -> sin(arg) * decay
            ProceduralWaveType.COSINE_ORBIT -> cos(arg) * decay
            ProceduralWaveType.ELASTIC_BOUNCE -> abs(sin(arg * 0.5f)) * decay
            ProceduralWaveType.PULSE -> {
                val s = sin(arg)
                s * s * s * decay
            }
            ProceduralWaveType.HEARTBEAT -> {
                val cyc = ((frequencyHz * normalizedT) + (phaseDeg / 360f)) % 1f
                val u = if (cyc < 0f) cyc + 1f else cyc
                val p1 = exp(-((u - 0.16f) * (u - 0.16f)) / 0.0028f)
                val p2 = 0.68f * exp(-((u - 0.34f) * (u - 0.34f)) / 0.0038f)
                (p1 + p2) * decay
            }
            ProceduralWaveType.SAWTOOTH -> {
                val cyc = ((frequencyHz * normalizedT) + (phaseDeg / 360f)) % 1f
                val u = if (cyc < 0f) cyc + 1f else cyc
                (u * 2f - 1f) * decay
            }
            ProceduralWaveType.SPRING -> cos(arg) * exp(-damping.coerceIn(0.4f, 6f) * normalizedT)
            ProceduralWaveType.JITTER_NOISE -> {
                (0.55f * sin(arg * 1.7f) +
                    0.30f * sin(arg * 3.9f + 1.3f) +
                    0.15f * cos(arg * 7.3f + 2.1f)) * decay
            }
        }
    }

    fun bakeKeyframes(
        durationMs: Long,
        property: AnimatableProperty,
        baseValue: Float,
        amplitude: Float,
        frequencyHz: Float,
        phaseDeg: Float,
        damping: Float,
        wave: ProceduralWaveType,
        steps: Int = 18
    ): List<Keyframe> {
        val safeDur = durationMs.coerceAtLeast(300L)
        val count = steps.coerceIn(4, 48)
        return (0..count).map { i ->
            val u = i.toFloat() / count.toFloat()
            val v = property.sanitizeValue(
                baseValue + amplitude * sample(wave, u, frequencyHz, phaseDeg, damping)
            )
            Keyframe(
                timeMs = (u * safeDur).toLong(),
                value = v,
                easing = EasingType.Linear
            )
        }
    }
}

// ────────────────────────── CUSTOM EFFECT CHAINS STORE ──────────────────────────

data class CustomEffectChain(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val effects: List<VideoEffect>,
    val createdAt: Long = System.currentTimeMillis()
)

object CustomEffectChainStore {
    private const val FILE_NAME = "custom_effect_chains.json"

    fun loadChains(context: Context): List<CustomEffectChain> {
        val file = File(context.applicationContext.filesDir, FILE_NAME)
        if (!file.exists()) return defaultStarterChains()
        return runCatching {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).mapNotNull { i ->
                decodeChain(arr.optJSONObject(i) ?: return@mapNotNull null)
            }
        }.getOrElse { defaultStarterChains() }
    }

    fun saveChains(context: Context, chains: List<CustomEffectChain>) {
        runCatching {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            val arr = JSONArray()
            chains.forEach { arr.put(encodeChain(it)) }
            file.writeText(arr.toString(2))
        }
    }

    fun exportChainAsJson(chain: CustomEffectChain): String = encodeChain(chain).toString(2)

    fun importChainFromJson(rawJson: String): CustomEffectChain? = runCatching {
        decodeChain(JSONObject(rawJson))?.copy(id = UUID.randomUUID().toString())
    }.getOrNull()

    private fun encodeChain(chain: CustomEffectChain): JSONObject = JSONObject().apply {
        put("id", chain.id)
        put("name", chain.name)
        put("description", chain.description)
        put("createdAt", chain.createdAt)
        val effArr = JSONArray()
        chain.effects.forEach { e ->
            effArr.put(JSONObject().apply {
                put("type", e.type.name)
                put("kernel", e.effectiveKernel.name)
                put("intensity", e.intensity.toDouble())
                put("colorHex", e.colorHex)
                put("customName", e.customName ?: "")
            })
        }
        put("effects", effArr)
    }

    private fun decodeChain(obj: JSONObject): CustomEffectChain? {
        val name = obj.optString("name", "").trim()
        if (name.isEmpty()) return null
        val effArr = obj.optJSONArray("effects") ?: JSONArray()
        val effects = (0 until effArr.length()).mapNotNull { idx ->
            val eo = effArr.optJSONObject(idx) ?: return@mapNotNull null
            val typeName = eo.optString("type", "")
            val type = EffectType.entries.firstOrNull { it.name == typeName } ?: return@mapNotNull null
            val kernelName = eo.optString("kernel", "")
            val kernel = EffectKernel.entries.firstOrNull { it.name == kernelName }
            VideoEffect(
                type = type,
                kernel = kernel,
                intensity = eo.optDouble("intensity", 0.6).toFloat().coerceIn(0f, 1f),
                colorHex = eo.optLong("colorHex", 0xFF00E5FFL),
                customName = eo.optString("customName").takeIf { it.isNotBlank() }
            )
        }
        if (effects.isEmpty()) return null
        return CustomEffectChain(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = name,
            description = obj.optString("description", ""),
            effects = effects,
            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    fun defaultStarterChains(): List<CustomEffectChain> = listOf(
        CustomEffectChain(
            id = "starter_neon_dream",
            name = "Neon Dream Stack",
            description = "Glow + Chromatic Split + Subtle Vignette",
            effects = listOf(
                VideoEffect(type = EffectType.GLOW, kernel = EffectKernel.GLOW, intensity = 0.65f, colorHex = 0xFF00E5FFL),
                VideoEffect(type = EffectType.CHROMATIC_ABERRATION, kernel = EffectKernel.CHROMATIC_ABERRATION, intensity = 0.45f),
                VideoEffect(type = EffectType.FILM_GRAIN, kernel = EffectKernel.VIGNETTE, intensity = 0.40f, customName = "Vignette")
            )
        ),
        CustomEffectChain(
            id = "starter_retro_vhs",
            name = "Analog VHS Tape",
            description = "VHS Tracking + Film Grain + Orton Glow",
            effects = listOf(
                VideoEffect(type = EffectType.CHROMATIC_ABERRATION, kernel = EffectKernel.VHS_TRACKING, intensity = 0.60f, customName = "VHS Tracking"),
                VideoEffect(type = EffectType.FILM_GRAIN, kernel = EffectKernel.FILM_GRAIN, intensity = 0.42f),
                VideoEffect(type = EffectType.GLOW, kernel = EffectKernel.ORTON_DIFFUSION, intensity = 0.35f, customName = "Soft Diffusion")
            )
        ),
        CustomEffectChain(
            id = "starter_cyber_punch",
            name = "Cyber Impact",
            description = "RGB Glitch + Neon Edges + Clarity Sharpen",
            effects = listOf(
                VideoEffect(type = EffectType.CHROMATIC_ABERRATION, kernel = EffectKernel.PRISM_SHIFT, intensity = 0.58f, customName = "RGB Split"),
                VideoEffect(type = EffectType.SCANLINES, kernel = EffectKernel.NEON_EDGES, intensity = 0.55f, colorHex = 0xFFFF4FD8L, customName = "Neon Edges"),
                VideoEffect(type = EffectType.FILM_GRAIN, kernel = EffectKernel.SHARPEN_CLARITY, intensity = 0.50f, customName = "Sharpen Clarity")
            )
        )
    )
}
