package com.kidgamer0022.VEXORA1.vfx.pro.model

import java.util.UUID

enum class EffectKernel {
    CHROMATIC_ABERRATION,
    GLOW,
    MOTION_BLUR,
    WAVE_WARP,
    FILM_GRAIN,
    SCANLINES,
    LENS_DISTORTION,
    CAMERA_SHAKE,
    VIGNETTE,
    PIXELATE,
    KALEIDOSCOPE,
    PRISM_SHIFT,
    COLOR_PULSE,
    HALFTONE,
    NEON_EDGES,
    LIGHT_SWEEP,
    STARBURST,
    MIRROR_SPLIT,
    GLITCH_BLOCK,
    PARTICLE_SPARK,
    GAUSSIAN_BLUR,
    RADIAL_BLUR,
    AMBIENT_BACKDROP,
    BOKEH_BACKDROP,
    GRID_MATRIX,
    // Expanded Internet & Pro VFX Kernels
    VHS_TRACKING,
    LIGHT_LEAK,
    ANAMORPHIC_FLARE,
    TILT_SHIFT,
    SPEED_LINES,
    STROBE_FLASH,
    DUOTONE_GRADE,
    SHARPEN_CLARITY,
    RAINDROPS,
    CONFETTI_FALL,
    SHADOW_DROP,
    CINEMA_BARS,
    VIEWFINDER_HUD,
    THERMAL_HEAT,
    NIGHT_VISION,
    OLD_FILM_SCRATCH,
    SKETCH_CONTOUR,
    CRT_CURVATURE,
    AUDIO_SPECTRUM,
    SPOTLIGHT_BEAM,
    EDGE_FEATHER,
    ZOOM_PULSE,
    SOLARIZE_INVERT,
    FROSTED_GLASS,
    FOG_MIST,
    // Animated Backgrounds
    PLASMA_WAVE,
    AURORA_RIBBONS,
    TUNNEL_RINGS,
    STARFIELD_WARP,
    LIQUID_MESH,
    RADIAL_CHECKER,
    // Additional Custom VFX Kernels
    HOLOGRAM_SCAN,
    WATER_RIPPLE,
    HEX_PIXELATE,
    HALATION_RING,
    SPARKLE_GLITTER,
    VHS_CHROMA_SHIFT,
    TARGET_RETICLE,
    FILM_BURN,
    ORTON_DIFFUSION,
    VORTEX_SWIRL,
    COMIC_INK_DOTS,
    PRISM_BEAM,
    DEPTH_3D_EXTRUDE,
    COPY_BACKGROUND,
    // Expanded Animated Backgrounds
    CYBER_GRID_HORIZON,
    FIREFLY_DRIFT,
    PRISM_CAUSTICS,
    SOLAR_FLARE_ORB,
    NEON_MATRIX_RAIN,
    SILK_WAVES,
    HEX_HIVE_PULSE,
    CONFETTI_BOKEH;

    fun toLegacyEffectType(): EffectType = when (this) {
        CHROMATIC_ABERRATION, PRISM_SHIFT, GLITCH_BLOCK, VHS_TRACKING, SOLARIZE_INVERT, VHS_CHROMA_SHIFT -> EffectType.CHROMATIC_ABERRATION
        GLOW, LIGHT_SWEEP, STARBURST, PARTICLE_SPARK, AMBIENT_BACKDROP, BOKEH_BACKDROP,
        LIGHT_LEAK, ANAMORPHIC_FLARE, STROBE_FLASH, SPOTLIGHT_BEAM, CONFETTI_FALL,
        PLASMA_WAVE, AURORA_RIBBONS, STARFIELD_WARP, HALATION_RING, SPARKLE_GLITTER,
        FILM_BURN, ORTON_DIFFUSION, PRISM_BEAM,
        FIREFLY_DRIFT, PRISM_CAUSTICS, SOLAR_FLARE_ORB, SILK_WAVES, CONFETTI_BOKEH -> EffectType.GLOW
        MOTION_BLUR, GAUSSIAN_BLUR, RADIAL_BLUR, TILT_SHIFT, FROSTED_GLASS, FOG_MIST, EDGE_FEATHER -> EffectType.MOTION_BLUR
        WAVE_WARP, KALEIDOSCOPE, MIRROR_SPLIT, SPEED_LINES, ZOOM_PULSE,
        TUNNEL_RINGS, LIQUID_MESH, WATER_RIPPLE, VORTEX_SWIRL, DEPTH_3D_EXTRUDE, COPY_BACKGROUND -> EffectType.WAVE_WARP
        FILM_GRAIN, VIGNETTE, COLOR_PULSE, DUOTONE_GRADE, SHARPEN_CLARITY,
        THERMAL_HEAT, NIGHT_VISION, OLD_FILM_SCRATCH, SHADOW_DROP, RAINDROPS -> EffectType.FILM_GRAIN
        SCANLINES, PIXELATE, HALFTONE, NEON_EDGES, GRID_MATRIX,
        CINEMA_BARS, VIEWFINDER_HUD, SKETCH_CONTOUR, CRT_CURVATURE, AUDIO_SPECTRUM,
        RADIAL_CHECKER, HOLOGRAM_SCAN, HEX_PIXELATE, TARGET_RETICLE, COMIC_INK_DOTS,
        CYBER_GRID_HORIZON, NEON_MATRIX_RAIN, HEX_HIVE_PULSE -> EffectType.SCANLINES
        LENS_DISTORTION -> EffectType.LENS_DISTORTION
        CAMERA_SHAKE -> EffectType.CAMERA_SHAKE
    }
}

val ANIMATED_BG_KERNELS: Set<EffectKernel> = setOf(
    EffectKernel.PLASMA_WAVE,
    EffectKernel.AURORA_RIBBONS,
    EffectKernel.TUNNEL_RINGS,
    EffectKernel.STARFIELD_WARP,
    EffectKernel.LIQUID_MESH,
    EffectKernel.RADIAL_CHECKER,
    EffectKernel.CYBER_GRID_HORIZON,
    EffectKernel.FIREFLY_DRIFT,
    EffectKernel.PRISM_CAUSTICS,
    EffectKernel.SOLAR_FLARE_ORB,
    EffectKernel.NEON_MATRIX_RAIN,
    EffectKernel.SILK_WAVES,
    EffectKernel.HEX_HIVE_PULSE,
    EffectKernel.CONFETTI_BOKEH
)

enum class EffectType(val displayName: String, val category: String, val iconDescription: String) {
    CHROMATIC_ABERRATION("RGB Split", "Filters", "Separates red and cyan channels for chromatic fringe"),
    GLOW("Diffusion Glow", "Lighting", "Soft highlight bloom and ambient studio haze"),
    MOTION_BLUR("Directional Blur", "Blur", "Dynamic velocity blur along directional vectors"),
    WAVE_WARP("Wave Warp", "Distortion", "Liquid oscillation wave distortion"),
    FILM_GRAIN("35mm Film Grain", "Filters", "Authentic analog cinematic silver halide grain"),
    SCANLINES("CRT Scanlines", "Glitch & Retro", "Vintage arcade cathode ray monitor lines"),
    LENS_DISTORTION("Anamorphic Lens", "Distortion", "Curved glass optical barrel distortion"),
    CAMERA_SHAKE("Action Cam Shake", "Motion & Shake", "Handheld camera movement turbulence");

    fun toKernel(): EffectKernel = when (this) {
        CHROMATIC_ABERRATION -> EffectKernel.CHROMATIC_ABERRATION
        GLOW -> EffectKernel.GLOW
        MOTION_BLUR -> EffectKernel.MOTION_BLUR
        WAVE_WARP -> EffectKernel.WAVE_WARP
        FILM_GRAIN -> EffectKernel.FILM_GRAIN
        SCANLINES -> EffectKernel.SCANLINES
        LENS_DISTORTION -> EffectKernel.LENS_DISTORTION
        CAMERA_SHAKE -> EffectKernel.CAMERA_SHAKE
    }
}

data class EffectPreset(
    val id: String,
    val name: String,
    val category: String,
    val kernel: EffectKernel,
    val description: String,
    val defaultIntensity: Float = 0.60f,
    val defaultSpeed: Float = 1.0f,
    val defaultParamA: Float = 0.50f,
    val defaultParamB: Float = 0.50f,
    val defaultColorHex: Long = 0xFF00E5FF,
    val paramALabel: String = "Detail",
    val paramBLabel: String = "Phase",
    val defaultParamC: Float = 0.50f,
    val paramCLabel: String = "Softness",
    val defaultSecondaryColorHex: Long = 0xFFFFFFFFL,
    val supportsSecondaryColor: Boolean = false,
    val defaultVariantEnabled: Boolean = false,
    val variantLabel: String = "Alt Mode",
    val tags: List<String> = emptyList(),
    val defaultDepthTiltX: Float = 18f,
    val defaultDepthTiltY: Float = -24f,
    val defaultDepthExtrusion: Float = 0.55f,
    val defaultDepthSlices: Int = 12,
    val defaultDepthPerspective: Float = 0.55f,
    val defaultDepthShadowStrength: Float = 0.60f,
    val defaultDepthRimLight: Float = 0.65f,
    val defaultDepthAutoOrbit: Boolean = false,
    val defaultCopyBgMirrorCount: Int = 2,
    val defaultCopyBgLayoutMode: String = "Flip H",
    val defaultCopyBgSpread: Float = 0.55f,
    val defaultCopyBgScaleStep: Float = 0.90f,
    val defaultCopyBgAngleDeg: Float = 0f,
    val defaultCopyBgOpacityDecay: Float = 0.68f,
    val defaultCopyBgFlipAlternate: Boolean = true,
    val defaultCopyBgTintMix: Float = 0.24f
)

data class VideoEffect(
    val id: String = UUID.randomUUID().toString(),
    val type: EffectType,
    val isEnabled: Boolean = true,
    val intensity: Float = 0.5f,
    val speed: Float = 1.0f,
    val startOffsetMs: Long = 0L,
    val durationMs: Long? = null,
    val presetId: String? = null,
    val customName: String? = null,
    val category: String? = null,
    val kernel: EffectKernel? = null,
    val paramA: Float = 0.5f,
    val paramB: Float = 0.5f,
    val colorHex: Long = 0xFF00E5FF,
    val paramALabel: String = "Detail",
    val paramBLabel: String = "Phase",
    val paramC: Float = 0.5f,
    val paramCLabel: String = "Softness",
    val secondaryColorHex: Long = 0xFFFFFFFFL,
    val supportsSecondaryColor: Boolean = false,
    val variantEnabled: Boolean = false,
    val variantLabel: String = "Alt Mode",
    val motionCurve: String = "Ease In-Out",
    val playbackMode: String = "Loop",
    val depthTiltX: Float = 18f,
    val depthTiltY: Float = -24f,
    val depthExtrusion: Float = 0.55f,
    val depthSlices: Int = 12,
    val depthPerspective: Float = 0.55f,
    val depthShadowStrength: Float = 0.60f,
    val depthRimLight: Float = 0.65f,
    val depthAutoOrbit: Boolean = false,
    val copyBgMirrorCount: Int = 2,
    val copyBgLayoutMode: String = "Flip H",
    val copyBgSpread: Float = 0.55f,
    val copyBgScaleStep: Float = 0.90f,
    val copyBgAngleDeg: Float = 0f,
    val copyBgOpacityDecay: Float = 0.68f,
    val copyBgFlipAlternate: Boolean = true,
    val copyBgTintMix: Float = 0.24f,
    val keyframes: List<Keyframe> = emptyList(),
    val paramKeyframes: Map<String, List<Keyframe>> = emptyMap()
) {
    companion object {
        const val KEY_INTENSITY = "intensity"
        const val KEY_SPEED = "speed"
        const val KEY_PARAM_A = "paramA"
        const val KEY_PARAM_B = "paramB"
        const val KEY_PARAM_C = "paramC"
        const val KEY_DEPTH_TILT_X = "depthTiltX"
        const val KEY_DEPTH_TILT_Y = "depthTiltY"
        const val KEY_DEPTH_EXTRUSION = "depthExtrusion"
        const val KEY_DEPTH_PERSPECTIVE = "depthPerspective"
        const val KEY_DEPTH_SHADOW = "depthShadowStrength"
        const val KEY_DEPTH_RIM = "depthRimLight"
        const val KEY_COPY_SPREAD = "copyBgSpread"
        const val KEY_COPY_SCALE = "copyBgScaleStep"
        const val KEY_COPY_ANGLE = "copyBgAngleDeg"
        const val KEY_COPY_DECAY = "copyBgOpacityDecay"
        const val KEY_COPY_TINT = "copyBgTintMix"
    }

    val effectiveName: String
        get() = customName ?: type.displayName

    val effectiveCategory: String
        get() = category ?: type.category

    val effectiveKernel: EffectKernel
        get() = kernel ?: type.toKernel()

    fun isActiveAt(clipLocalMs: Long): Boolean {
        if (!isEnabled) return false
        if (clipLocalMs < startOffsetMs) return false
        val span = durationMs ?: return true
        return clipLocalMs <= startOffsetMs + span.coerceAtLeast(0L)
    }

    private fun effectiveIntensityTrack(): List<Keyframe> =
        paramKeyframes[KEY_INTENSITY].takeUnless { it.isNullOrEmpty() } ?: keyframes

    fun hasParamKeyframeAt(paramKey: String, clipLocalMs: Long, toleranceMs: Long = 160L): Boolean {
        if (paramKey == KEY_INTENSITY) {
            return effectiveIntensityTrack().any { kotlin.math.abs(it.timeMs - clipLocalMs) <= toleranceMs }
        }
        return ParamKeyframeEngine.hasKeyframeAt(paramKeyframes, paramKey, clipLocalMs, toleranceMs)
    }

    fun hasKeyframeAt(clipLocalMs: Long, toleranceMs: Long = 160L): Boolean {
        return keyframes.any { kotlin.math.abs(it.timeMs - clipLocalMs) <= toleranceMs } ||
            ParamKeyframeEngine.hasAnyKeyframeAt(paramKeyframes, clipLocalMs, toleranceMs)
    }

    fun allKeyframeTimesMs(): List<Long> =
        ParamKeyframeEngine.allKeyframeTimesMs(paramKeyframes, keyframes)

    fun hasAnyKeyframes(): Boolean =
        keyframes.isNotEmpty() || paramKeyframes.values.any { it.isNotEmpty() }

    fun evaluateParam(paramKey: String, fallback: Float, clipLocalMs: Long): Float {
        if (paramKey == KEY_INTENSITY) {
            return ParamKeyframeEngine.evaluateTrack(effectiveIntensityTrack(), fallback, clipLocalMs) { applyCurve(it) }
        }
        return ParamKeyframeEngine.evaluate(paramKeyframes, paramKey, fallback, clipLocalMs) { applyCurve(it) }
    }

    fun evaluateIntensityAt(clipLocalMs: Long): Float =
        evaluateParam(KEY_INTENSITY, intensity, clipLocalMs).coerceIn(0f, 1f)

    /**
     * Returns a copy of this effect with every keyframed option smoothly interpolated
     * at [clipLocalMs].
     */
    fun evaluateAt(clipLocalMs: Long): VideoEffect {
        if (!hasAnyKeyframes()) return this
        return copy(
            intensity = evaluateIntensityAt(clipLocalMs),
            speed = evaluateParam(KEY_SPEED, speed, clipLocalMs).coerceIn(0.05f, 5.0f),
            paramA = evaluateParam(KEY_PARAM_A, paramA, clipLocalMs).coerceIn(0f, 1f),
            paramB = evaluateParam(KEY_PARAM_B, paramB, clipLocalMs).coerceIn(0f, 1f),
            paramC = evaluateParam(KEY_PARAM_C, paramC, clipLocalMs).coerceIn(0f, 1f),
            depthTiltX = evaluateParam(KEY_DEPTH_TILT_X, depthTiltX, clipLocalMs),
            depthTiltY = evaluateParam(KEY_DEPTH_TILT_Y, depthTiltY, clipLocalMs),
            depthExtrusion = evaluateParam(KEY_DEPTH_EXTRUSION, depthExtrusion, clipLocalMs).coerceIn(0f, 2f),
            depthPerspective = evaluateParam(KEY_DEPTH_PERSPECTIVE, depthPerspective, clipLocalMs).coerceIn(0f, 1f),
            depthShadowStrength = evaluateParam(KEY_DEPTH_SHADOW, depthShadowStrength, clipLocalMs).coerceIn(0f, 1f),
            depthRimLight = evaluateParam(KEY_DEPTH_RIM, depthRimLight, clipLocalMs).coerceIn(0f, 1f),
            copyBgSpread = evaluateParam(KEY_COPY_SPREAD, copyBgSpread, clipLocalMs).coerceIn(0f, 2f),
            copyBgScaleStep = evaluateParam(KEY_COPY_SCALE, copyBgScaleStep, clipLocalMs).coerceIn(0.3f, 1.5f),
            copyBgAngleDeg = evaluateParam(KEY_COPY_ANGLE, copyBgAngleDeg, clipLocalMs),
            copyBgOpacityDecay = evaluateParam(KEY_COPY_DECAY, copyBgOpacityDecay, clipLocalMs).coerceIn(0f, 1f),
            copyBgTintMix = evaluateParam(KEY_COPY_TINT, copyBgTintMix, clipLocalMs).coerceIn(0f, 1f)
        )
    }

    fun currentOptionValue(paramKey: String): Float = when (paramKey) {
        KEY_INTENSITY -> intensity
        KEY_SPEED -> speed
        KEY_PARAM_A -> paramA
        KEY_PARAM_B -> paramB
        KEY_PARAM_C -> paramC
        KEY_DEPTH_TILT_X -> depthTiltX
        KEY_DEPTH_TILT_Y -> depthTiltY
        KEY_DEPTH_EXTRUSION -> depthExtrusion
        KEY_DEPTH_PERSPECTIVE -> depthPerspective
        KEY_DEPTH_SHADOW -> depthShadowStrength
        KEY_DEPTH_RIM -> depthRimLight
        KEY_COPY_SPREAD -> copyBgSpread
        KEY_COPY_SCALE -> copyBgScaleStep
        KEY_COPY_ANGLE -> copyBgAngleDeg
        KEY_COPY_DECAY -> copyBgOpacityDecay
        KEY_COPY_TINT -> copyBgTintMix
        else -> intensity
    }

    fun withToggledOptionKeyframe(paramKey: String, clipLocalMs: Long): VideoEffect {
        val currentVal = evaluateParam(paramKey, currentOptionValue(paramKey), clipLocalMs)
        val updatedMap = ParamKeyframeEngine.toggleKeyframe(paramKeyframes, paramKey, currentVal, clipLocalMs)
        val syncedLegacy = if (paramKey == KEY_INTENSITY) updatedMap[KEY_INTENSITY].orEmpty() else keyframes
        return copy(keyframes = syncedLegacy, paramKeyframes = updatedMap)
    }

    fun withToggledAllOptionKeyframes(clipLocalMs: Long): VideoEffect {
        if (hasKeyframeAt(clipLocalMs)) {
            val cleanedMap = ParamKeyframeEngine.removeKeyframesAt(paramKeyframes, clipLocalMs)
            val cleanedLegacy = keyframes.filterNot { kotlin.math.abs(it.timeMs - clipLocalMs) <= ParamKeyframeEngine.DEFAULT_TOLERANCE_MS }
            return copy(keyframes = cleanedLegacy, paramKeyframes = cleanedMap)
        }
        val eval = evaluateAt(clipLocalMs)
        var nextMap = paramKeyframes
        val pairs = listOf(
            KEY_INTENSITY to eval.intensity,
            KEY_SPEED to eval.speed,
            KEY_PARAM_A to eval.paramA,
            KEY_PARAM_B to eval.paramB,
            KEY_PARAM_C to eval.paramC
        )
        pairs.forEach { (k, v) ->
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, k, v, clipLocalMs)
        }
        if (effectiveKernel == EffectKernel.DEPTH_3D_EXTRUDE) {
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_DEPTH_TILT_X, eval.depthTiltX, clipLocalMs)
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_DEPTH_TILT_Y, eval.depthTiltY, clipLocalMs)
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_DEPTH_EXTRUSION, eval.depthExtrusion, clipLocalMs)
        }
        if (effectiveKernel == EffectKernel.COPY_BACKGROUND) {
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_COPY_SPREAD, eval.copyBgSpread, clipLocalMs)
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_COPY_SCALE, eval.copyBgScaleStep, clipLocalMs)
            nextMap = ParamKeyframeEngine.setKeyframeValue(nextMap, KEY_COPY_ANGLE, eval.copyBgAngleDeg, clipLocalMs)
        }
        return copy(keyframes = nextMap[KEY_INTENSITY].orEmpty(), paramKeyframes = nextMap)
    }

    fun withAutoRecordedOptionChanges(previous: VideoEffect, clipLocalMs: Long): VideoEffect {
        var nextMap = paramKeyframes
        fun check(key: String, oldVal: Float, newVal: Float) {
            if (kotlin.math.abs(oldVal - newVal) > 0.0008f) {
                nextMap = ParamKeyframeEngine.recordIfKeyframed(nextMap, key, newVal, clipLocalMs)
            }
        }
        check(KEY_INTENSITY, previous.intensity, intensity)
        check(KEY_SPEED, previous.speed, speed)
        check(KEY_PARAM_A, previous.paramA, paramA)
        check(KEY_PARAM_B, previous.paramB, paramB)
        check(KEY_PARAM_C, previous.paramC, paramC)
        check(KEY_DEPTH_TILT_X, previous.depthTiltX, depthTiltX)
        check(KEY_DEPTH_TILT_Y, previous.depthTiltY, depthTiltY)
        check(KEY_DEPTH_EXTRUSION, previous.depthExtrusion, depthExtrusion)
        check(KEY_DEPTH_PERSPECTIVE, previous.depthPerspective, depthPerspective)
        check(KEY_DEPTH_SHADOW, previous.depthShadowStrength, depthShadowStrength)
        check(KEY_DEPTH_RIM, previous.depthRimLight, depthRimLight)
        check(KEY_COPY_SPREAD, previous.copyBgSpread, copyBgSpread)
        check(KEY_COPY_SCALE, previous.copyBgScaleStep, copyBgScaleStep)
        check(KEY_COPY_ANGLE, previous.copyBgAngleDeg, copyBgAngleDeg)
        check(KEY_COPY_DECAY, previous.copyBgOpacityDecay, copyBgOpacityDecay)
        check(KEY_COPY_TINT, previous.copyBgTintMix, copyBgTintMix)
        val syncedLegacy = if (kotlin.math.abs(previous.intensity - intensity) > 0.0008f && !nextMap[KEY_INTENSITY].isNullOrEmpty()) {
            nextMap[KEY_INTENSITY].orEmpty()
        } else {
            keyframes
        }
        return copy(keyframes = syncedLegacy, paramKeyframes = nextMap)
    }

    fun applyCurve(rawProgress: Float): Float {
        val t = rawProgress.coerceIn(0f, 1f)
        return when (motionCurve) {
            "Linear" -> t
            "Ease In" -> t * t * t
            "Ease Out" -> {
                val inv = 1f - t
                1f - inv * inv * inv
            }
            else -> if (t < 0.5f) {
                4f * t * t * t
            } else {
                val f = -2f * t + 2f
                1f - (f * f * f) / 2f
            }
        }
    }
}
