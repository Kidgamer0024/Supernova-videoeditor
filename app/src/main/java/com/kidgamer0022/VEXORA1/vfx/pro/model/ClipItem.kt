package com.kidgamer0022.VEXORA1.vfx.pro.model

import java.util.UUID

enum class ClipType(val label: String) {
    VIDEO_SAMPLE("Video"),
    COLOR_BG("Solid Background"),
    TEXT("Kinetic Text"),
    SHAPE("Vector Shape"),
    STICKER("Sticker"),
    AUDIO("Audio Track"),
    ADJUSTMENT("Adjustment Layer"),
    NULL_OBJECT("Null Object"),
    CAMERA("Camera Rig"),
    MODEL_3D("3D Model"),
    LIGHT("Light Source"),
    NESTED_COMP("Nested Comp"),
    BEAT_VISUALIZER("Beat Visualizer"),
    GRADIENT("Gradient")
}

enum class ShapeType(val label: String) {
    CIRCLE("Circle"),
    SQUARE("Square"),
    ROUNDED("Rounded"),
    RECTANGLE("Rectangle"),
    TRIANGLE("Triangle"),
    DIAMOND("Diamond"),
    PENTAGON("Pentagon"),
    HEXAGON("Hexagon"),
    OCTAGON("Octagon"),
    STAR("Star"),
    STAR_6("6-point star"),
    SPARKLE("Sparkle"),
    QUAD("Quad"),
    IRREGULAR("Irregular"),
    MULTIFOIL("Multifoil"),
    PLUS("Plus"),
    TEARDROP("Teardrop"),
    PIE("Pie"),
    ARC("Arc"),
    MOON("Moon"),
    STAMP("Stamp"),
    CALLOUT("Callout"),
    POLYGON("Hexagon"),
    HEART("Heart")
}

data class ShapeConfig(
    val type: ShapeType = ShapeType.RECTANGLE,
    val fillColor: Long = 0xFF00E5FF,
    val strokeColor: Long = 0xFFFFFFFF,
    val strokeWidth: Float = 4f,
    val cornerRadius: Float = 16f
)

enum class GradientKind(val label: String) {
    LINEAR("Linear"),
    RADIAL("Radial"),
    SWEEP("Sweep")
}

data class GradientConfig(
    val kind: GradientKind = GradientKind.LINEAR,
    val startColorHex: Long = 0xFF7C3AEDL,
    val midColorHex: Long = 0xFF00E5FFL,
    val endColorHex: Long = 0xFFFF2E93L,
    val useMidColor: Boolean = false,
    val angleDeg: Float = 45f,
    val midpoint: Float = 0.5f,
    val opacity: Float = 1.0f,
    val animateSpeed: Float = 0f
) {
    companion object {
        const val KEY_ANGLE = "grad_angleDeg"
        const val KEY_MIDPOINT = "grad_midpoint"
        const val KEY_OPACITY = "grad_opacity"
        const val KEY_ANIMATE_SPEED = "grad_animateSpeed"
    }
}

enum class StickerType(val label: String, val category: String, val defaultPrimaryHex: Long, val defaultAccentHex: Long, val defaultBadge: String = "") {
    FLAME("Flame", "Reactions", 0xFFFF5722, 0xFFFFD54F),
    LIGHTNING("Lightning", "Reactions", 0xFFFFD600, 0xFFFF6D00),
    HEART_POP("Heart Pop", "Reactions", 0xFFFF2E63, 0xFFFFB3C6),
    THUMBS_UP("Thumbs Up", "Reactions", 0xFF38BDF8, 0xFFFFFFFF),
    SPARKLE_BURST("Sparkle", "Reactions", 0xFFFDE047, 0xFF38BDF8),
    PARTY_POPPER("Party", "Reactions", 0xFFEC4899, 0xFFFACC15),
    CROWN("Crown", "Awards", 0xFFFBBF24, 0xFFFEF08A),
    TROPHY("Trophy", "Awards", 0xFFF59E0B, 0xFFFEF3C7),
    STAR_AWARD("Star Badge", "Awards", 0xFFFACC15, 0xFFEA580C),
    VERIFIED("Verified", "Badges", 0xFF3B82F6, 0xFFFFFFFF),
    LIVE_TAG("LIVE", "Badges", 0xFFEF4444, 0xFFFFFFFF, "LIVE"),
    REC_DOT("REC", "Badges", 0xFFDC2626, 0xFFFFFFFF, "REC"),
    HUNDRED("100%", "Badges", 0xFFFF1744, 0xFFFFF176, "100"),
    WOW_BUBBLE("WOW!", "Callouts", 0xFFFACC15, 0xFF111827, "WOW!"),
    ALERT_BADGE("ALERT", "Callouts", 0xFFF97316, 0xFFFFFFFF, "!"),
    ARROW_GLOW("Pointer", "Callouts", 0xFF10B981, 0xFFFFFFFF),
    TARGET_FOCUS("Target", "HUD", 0xFF00E5FF, 0xFFFFFFFF),
    MUSIC_BEAT("Music Note", "Audio", 0xFFA855F7, 0xFF38BDF8),
    ROCKET("Rocket", "Motion", 0xFFF97316, 0xFF38BDF8),
    SHADES("Cool Shades", "Motion", 0xFF111827, 0xFF00E5FF)
}

data class StickerConfig(
    val type: StickerType = StickerType.FLAME,
    val primaryColorHex: Long = StickerType.FLAME.defaultPrimaryHex,
    val accentColorHex: Long = StickerType.FLAME.defaultAccentHex,
    val badgeText: String = "",
    val showOutline: Boolean = true
)

enum class NullMarkerStyle(val label: String) {
    CROSSHAIR("Crosshair"),
    BOX("Bracket Box"),
    CIRCLE("Reticle Ring"),
    DIAMOND("Diamond Pivot")
}

data class NullConfig(
    val markerStyle: NullMarkerStyle = NullMarkerStyle.CROSSHAIR,
    val markerColorHex: Long = 0xFFFFFFFF,
    val showGuide: Boolean = true,
    val showLinkLines: Boolean = true,
    val anchorOffsetX: Float = 0f,
    val anchorOffsetY: Float = 0f,
    val inheritPosition: Boolean = true,
    val inheritScale: Boolean = true,
    val inheritRotation: Boolean = true,
    val influence: Float = 1.0f
)

enum class CameraMotionPreset(val label: String) {
    STATIC("Manual / Static"),
    PUSH_IN("Slow Push In"),
    PULL_OUT("Slow Pull Out"),
    DOLLY_PAN("Dolly Pan"),
    HANDHELD_BREATHE("Handheld Breathe"),
    ORBIT_SWAY("Orbit Sway")
}

data class CameraConfig(
    val zoom: Float = 1.0f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val rollDegrees: Float = 0f,
    val fovDegrees: Float = 50f,
    val depthBlur: Float = 0f,
    val handheldShake: Float = 0f,
    val vignette: Float = 0.15f,
    val isActive: Boolean = true,
    val motionPreset: CameraMotionPreset = CameraMotionPreset.PUSH_IN
)

enum class TextFontChoice(
    val displayName: String,
    val fontKey: String,
    val category: String = "Sans"
) {
    // Original 13 Fonts
    SYSTEM_SANS("Modern Sans", "sans", "Sans"),
    SYSTEM_SERIF("Editorial Serif", "serif", "Serif"),
    SYSTEM_MONO("Studio Mono", "mono", "Mono"),
    BEBAS_NEUE("Bebas Neue", "bebas_neue", "Display"),
    CINZEL("Cinzel Display", "cinzel", "Serif"),
    PACIFICO("Pacifico Script", "pacifico", "Script"),
    PLAYFAIR_DISPLAY("Playfair Display", "playfair_display", "Serif"),
    SPACE_GROTESK("Space Grotesk", "space_grotesk", "Sans"),
    JETBRAINS_MONO("JetBrains Mono", "jetbrains_mono", "Mono"),
    OSWALD("Oswald Impact", "oswald", "Display"),
    MONTSERRAT("Montserrat Pro", "montserrat", "Sans"),
    RIGHTEOUS("Righteous Retro", "righteous", "Display"),
    PERMANENT_MARKER("Marker Brush", "permanent_marker", "Script"),

    // 10 New Sans Fonts
    ROBOTO("Roboto", "roboto", "Sans"),
    OPEN_SANS("Open Sans", "open_sans", "Sans"),
    LATO("Lato", "lato", "Sans"),
    POPPINS("Poppins", "poppins", "Sans"),
    INTER("Inter", "inter", "Sans"),
    RALEWAY("Raleway", "raleway", "Sans"),
    NUNITO("Nunito", "nunito", "Sans"),
    WORK_SANS("Work Sans", "work_sans", "Sans"),
    DM_SANS("DM Sans", "dm_sans", "Sans"),
    PLUS_JAKARTA_SANS("Plus Jakarta", "plus_jakarta_sans", "Sans"),

    // 16 New Display Fonts
    ANTON("Anton", "anton", "Display"),
    BANGERS("Bangers Comic", "bangers", "Display"),
    ORBITRON("Orbitron Sci-Fi", "orbitron", "Display"),
    AUDIOWIDE("Audiowide", "audiowide", "Display"),
    RUSSO_ONE("Russo One", "russo_one", "Display"),
    BLACK_OPS_ONE("Black Ops One", "black_ops_one", "Display"),
    BUNGEE("Bungee Block", "bungee", "Display"),
    TEKO("Teko Condensed", "teko", "Display"),
    BARLOW_CONDENSED("Barlow Cond.", "barlow_condensed", "Display"),
    RUBIK("Rubik", "rubik", "Display"),
    SYNE("Syne Wide", "syne", "Display"),
    TITAN_ONE("Titan One", "titan_one", "Display"),
    MONOTON("Monoton Neon", "monoton", "Display"),
    PRESS_START_2P("Press Start 2P", "press_start_2p", "Display"),
    CHAKRA_PETCH("Chakra Petch", "chakra_petch", "Display"),
    RAJDHANI("Rajdhani", "rajdhani", "Display"),

    // 10 New Serif Fonts
    MERRIWEATHER("Merriweather", "merriweather", "Serif"),
    LORA("Lora", "lora", "Serif"),
    PT_SERIF("PT Serif", "pt_serif", "Serif"),
    CORMORANT_GARAMOND("Cormorant", "cormorant_garamond", "Serif"),
    ABRIL_FATFACE("Abril Fatface", "abril_fatface", "Serif"),
    DM_SERIF_DISPLAY("DM Serif", "dm_serif_display", "Serif"),
    BITTER("Bitter", "bitter", "Serif"),
    LIBRE_BASKERVILLE("Baskerville", "libre_baskerville", "Serif"),
    CRIMSON_TEXT("Crimson Text", "crimson_text", "Serif"),
    BODONI_MODA("Bodoni Moda", "bodoni_moda", "Serif"),

    // 5 New Monospace Fonts
    FIRA_CODE("Fira Code", "fira_code", "Mono"),
    ROBOTO_MONO("Roboto Mono", "roboto_mono", "Mono"),
    SOURCE_CODE_PRO("Source Code Pro", "source_code_pro", "Mono"),
    SPACE_MONO("Space Mono", "space_mono", "Mono"),
    IBM_PLEX_MONO("IBM Plex Mono", "ibm_plex_mono", "Mono"),

    // 9 New Script / Handwriting Fonts
    DANCING_SCRIPT("Dancing Script", "dancing_script", "Script"),
    LOBSTER("Lobster", "lobster", "Script"),
    CAVEAT("Caveat", "caveat", "Script"),
    GREAT_VIBES("Great Vibes", "great_vibes", "Script"),
    SATISFY("Satisfy", "satisfy", "Script"),
    KAUSHAN_SCRIPT("Kaushan Script", "kaushan_script", "Script"),
    SACRAMENTO("Sacramento", "sacramento", "Script"),
    AMATIC_SC("Amatic SC", "amatic_sc", "Script"),
    SHADOWS_INTO_LIGHT("Shadows Light", "shadows_into_light", "Script")
}

enum class TextAnimationType(val label: String) {
    NONE("Static"),
    TYPEWRITER("Typewriter"),
    FADE_POP("Fade & Pop"),
    SLIDE_UP("Slide Up"),
    BOUNCE_IN("Bounce In"),
    GLITCH_FLICKER("Glitch Flicker"),
    KARAOKE_WAVE("Wave Reveal"),
    ZOOM_BURST("Zoom Burst"),
    TRACKING_REVEAL("Tracking Expand")
}

data class TextConfig(
    val text: String = "VEXORA",
    val fontSizeSp: Float = 32f,
    val textColor: Long = 0xFFFFFFFF,
    val isBold: Boolean = true,
    val strokeColor: Long = 0xFF000000,
    val strokeWidth: Float = 2f,
    val letterSpacing: Float = 2f,
    val fontChoice: TextFontChoice = TextFontChoice.MONTSERRAT,
    val animationType: TextAnimationType = TextAnimationType.NONE,
    val animationSpeed: Float = 1.0f,
    val hasBackgroundPill: Boolean = false,
    val backgroundColor: Long = 0xAA0A0E17,
    val backgroundCornerRadius: Float = 14f,
    val shadowEnabled: Boolean = true,
    val templateId: String? = null
)

data class CameraTrackPoint(
    val timeMs: Long,
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val confidence: Float = 1f
)

enum class LightType(val label: String) {
    POINT("Point Glow"),
    SPOTLIGHT("Spotlight Beam"),
    SUNBEAM("Directional Ray"),
    LIGHT_LEAK("Film Light Leak"),
    AMBIENT("Ambient Wash")
}

enum class LightCategory(val label: String) {
    ALL("All"),
    LENS("Lens"),
    GLOW("Glow"),
    BEAM("Beam"),
    FLASH("Flash"),
    OTHERS("Others")
}

enum class LightPresetStyle(
    val label: String,
    val category: LightCategory,
    val legacyType: LightType,
    val defaultRadius: Float = 230f,
    val defaultRays: Float = 0.75f,
    val defaultGlow: Float = 0.60f,
    val defaultFalloff: Float = 0.80f,
    val defaultAngle: Float = 45f,
    val defaultSpread: Float = 55f
) {
    LENS_FLARE("Lens Flare", LightCategory.LENS, LightType.POINT, 230f, 0.75f, 0.60f, 0.80f, 0f, 50f),
    GLOW("Glow", LightCategory.GLOW, LightType.POINT, 220f, 0.0f, 0.90f, 0.78f, 0f, 60f),
    LIGHT_BEAM("Light Beam", LightCategory.BEAM, LightType.SUNBEAM, 260f, 0.86f, 0.52f, 0.82f, 0f, 36f),
    STAR_LIGHT("Star Light", LightCategory.LENS, LightType.POINT, 230f, 0.95f, 0.64f, 0.82f, 22f, 45f),
    LENS_FLARE_2("Lens Flare 2", LightCategory.LENS, LightType.LIGHT_LEAK, 240f, 0.68f, 0.56f, 0.76f, 40f, 48f),
    SPOTLIGHT("Spotlight", LightCategory.BEAM, LightType.SPOTLIGHT, 250f, 0.45f, 0.50f, 0.76f, 90f, 52f),
    STAGE_LIGHT("Stage Light", LightCategory.BEAM, LightType.SPOTLIGHT, 260f, 0.68f, 0.55f, 0.74f, 122f, 34f),
    LIGHT_RAYS("Light Rays", LightCategory.BEAM, LightType.SUNBEAM, 270f, 0.92f, 0.48f, 0.75f, 90f, 66f),
    LIGHT_HAZE("Light Haze", LightCategory.GLOW, LightType.LIGHT_LEAK, 280f, 0.15f, 0.86f, 0.66f, 0f, 70f),
    AMBIENT_LIGHT("Ambient Light", LightCategory.GLOW, LightType.AMBIENT, 290f, 0.12f, 0.88f, 0.64f, 90f, 88f),
    LIGHT_RING("Light Ring", LightCategory.OTHERS, LightType.POINT, 220f, 0.10f, 0.82f, 0.80f, 0f, 60f),
    CIRCLE_LIGHT("Circle Light", LightCategory.OTHERS, LightType.POINT, 210f, 0.05f, 0.58f, 0.85f, 0f, 60f),
    HEART_LIGHT("Heart Light", LightCategory.OTHERS, LightType.POINT, 200f, 0.05f, 0.66f, 0.85f, 0f, 60f),
    STAR_NEON("Star Neon", LightCategory.OTHERS, LightType.POINT, 210f, 0.15f, 0.72f, 0.85f, 0f, 60f),
    FRAME_LIGHT("Frame Light", LightCategory.OTHERS, LightType.POINT, 220f, 0.10f, 0.66f, 0.85f, 0f, 60f),
    LIGHT_STREAKS("Light Streaks", LightCategory.BEAM, LightType.SUNBEAM, 270f, 0.90f, 0.52f, 0.78f, 0f, 44f),
    SPARKLES("Sparkles", LightCategory.FLASH, LightType.POINT, 230f, 0.85f, 0.62f, 0.80f, 0f, 60f),
    LIGHT_PARTICLES("Light Particles", LightCategory.FLASH, LightType.POINT, 240f, 0.40f, 0.74f, 0.76f, 0f, 60f),
    BOKEH("Bokeh", LightCategory.FLASH, LightType.AMBIENT, 250f, 0.12f, 0.85f, 0.72f, 0f, 60f),
    VIGNETTE("Vignette", LightCategory.GLOW, LightType.AMBIENT, 260f, 0.05f, 0.82f, 0.70f, 0f, 60f);

    fun toDefaultConfig(colorHex: Long = 0xFFFFFFFFL): LightConfig = LightConfig(
        type = legacyType,
        presetStyle = this,
        colorHex = colorHex,
        intensity = 1.0f,
        rays = defaultRays,
        glowAmount = defaultGlow,
        radius = defaultRadius,
        falloff = defaultFalloff,
        angleDegrees = defaultAngle,
        coneSpreadDegrees = defaultSpread,
        feather = defaultFalloff,
        blendAmount = 1.0f,
        positionAnchorIndex = 1,
        inAnimation = LightTransitionAnim.FADE_IN,
        outAnimation = LightTransitionAnim.FADE_OUT,
        animDurationSec = 0.5f,
        curveType = LightEasingCurve.EASE_IN_OUT,
        blendAdd = true
    )
}

enum class LightTransitionAnim(val label: String) {
    NONE("None"),
    FADE_IN("Fade In"),
    FADE_OUT("Fade Out"),
    PULSE("Pulse"),
    ZOOM_BLOOM("Bloom"),
    FLICKER("Flicker"),
    SWEEP("Sweep")
}

enum class LightEasingCurve(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In-Out"),
    BOUNCE("Bounce");

    fun evaluate(t: Float): Float {
        val u = t.coerceIn(0f, 1f)
        return when (this) {
            LINEAR -> u
            EASE_IN -> u * u
            EASE_OUT -> 1f - (1f - u) * (1f - u)
            EASE_IN_OUT -> u * u * (3f - 2f * u)
            BOUNCE -> {
                val overshoot = 1.35f
                val s = u - 1f
                1f + s * s * ((overshoot + 1f) * s + overshoot)
            }
        }.coerceIn(0f, 1.25f)
    }
}

data class LightConfig(
    val type: LightType = LightType.POINT,
    val colorHex: Long = 0xFFFFB020,
    val intensity: Float = 1.0f,
    val radius: Float = 220f,
    val angleDegrees: Float = 45f,
    val coneSpreadDegrees: Float = 60f,
    val feather: Float = 0.65f,
    val pulsing: Boolean = false,
    val pulseSpeed: Float = 1.0f,
    val blendAdd: Boolean = true,
    val presetStyle: LightPresetStyle = LightPresetStyle.LENS_FLARE,
    val rays: Float = 0.75f,
    val glowAmount: Float = 0.60f,
    val falloff: Float = 0.80f,
    val blendAmount: Float = 1.0f,
    val positionAnchorIndex: Int = 1,
    val inAnimation: LightTransitionAnim = LightTransitionAnim.FADE_IN,
    val outAnimation: LightTransitionAnim = LightTransitionAnim.FADE_OUT,
    val animDurationSec: Float = 0.5f,
    val curveType: LightEasingCurve = LightEasingCurve.EASE_IN_OUT
)

enum class ClipBlendMode(val label: String) {
    NORMAL("Normal"),
    MULTIPLY("Multiply"),
    SCREEN("Screen"),
    OVERLAY("Overlay"),
    SOFT_LIGHT("Soft Light"),
    ADD("Add"),
    DARKEN("Darken"),
    LIGHTEN("Lighten")
}

enum class TransitionType(val label: String, val desc: String) {
    NONE("Cut (None)", "Direct cut without transition"),
    CROSS_FADE("Cross-Fade", "Smooth opacity dissolve between clips"),
    SLIDE_LEFT("Slide Left", "Incoming clip slides in from right"),
    SLIDE_RIGHT("Slide Right", "Incoming clip slides in from left"),
    SLIDE_UP("Slide Up", "Incoming clip glides upward into frame"),
    ZOOM_IN("Zoom In", "Scales up dynamically into frame"),
    ZOOM_OUT("Zoom Out", "Pulls back smoothly into frame"),
    WIPE_RIGHT("Linear Wipe", "Directional reveal wipe left-to-right"),
    WHIP_PAN("Whip Pan", "High-energy horizontal sweep pan")
}

data class ClipTransition(
    val type: TransitionType = TransitionType.CROSS_FADE,
    val durationMs: Long = 500L
)

data class SpeedRampPoint(
    val positionFraction: Float,
    val speed: Float
)

data class MotionBlurConfig(
    val enabled: Boolean = false,
    val intensity: Float = 0.55f,
    val shutterAngle: Float = 180f
)

enum class ProxyStatus(val label: String) {
    NONE("Original"),
    GENERATING("Building Proxy..."),
    READY("720p Proxy Ready")
}

data class TransformState(
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val positionZ: Float = 0f,
    val scaleX: Float = 1.0f,
    val scaleY: Float = 1.0f,
    val flipX: Boolean = false,
    val flipY: Boolean = false,
    val rotation: Float = 0f,
    val skewX: Float = 0f,
    val skewY: Float = 0f,
    val opacity: Float = 1.0f,
    val pivotX: Float = 0f,
    val pivotY: Float = 0f
)

data class ClipMarker(
    val id: String = UUID.randomUUID().toString(),
    val timeMs: Long = 0L,
    val name: String = "Marker",
    val colorHex: Long = 0xFF00E5FFL
)

data class ChromaKeyConfig(
    val enabled: Boolean = false,
    val keyColorHex: Long = 0xFF00B140L,
    val similarity: Float = 0.34f,
    val softness: Float = 0.16f,
    val spillSuppression: Float = 0.65f
)

data class AudioEnvelopePoint(
    val timeFraction: Float = 0f,
    val gain: Float = 1f
)

data class AudioProcessingConfig(
    val eqLowDb: Float = 0f,
    val eqMidDb: Float = 0f,
    val eqHighDb: Float = 0f,
    val pan: Float = 0f,
    val pitchSemitones: Float = 0f,
    val duckingEnabled: Boolean = false,
    val duckingReductionDb: Float = -12f,
    val isSpeechTrigger: Boolean = false,
    val reverbMix: Float = 0f,
    val reverbRoomSize: Float = 0.5f,
    val echoDelayMs: Long = 0L,
    val echoFeedback: Float = 0.25f,
    val noiseGateThresholdDb: Float = -60f,
    val noiseGateReduction: Float = 0.8f,
    val volumeEnvelope: List<AudioEnvelopePoint> = emptyList()
)

enum class BeatVisualizerStyle(val label: String) {
    SPECTRUM_BARS("Spectrum Bars"),
    RADIAL_PULSE("Radial Pulse"),
    WAVEFORM_RIBBON("Waveform Ribbon"),
    NEON_RING("Neon Ring")
}

data class BeatVisualizerConfig(
    val style: BeatVisualizerStyle = BeatVisualizerStyle.SPECTRUM_BARS,
    val primaryColorHex: Long = 0xFF00E5FFL,
    val secondaryColorHex: Long = 0xFFFF2E93L,
    val sensitivity: Float = 0.75f,
    val barCount: Int = 28,
    val glowIntensity: Float = 0.65f,
    val sourceAudioClipId: String? = null
)

data class NestedCompConfig(
    val sourceProjectId: String,
    val sourceProjectTitle: String,
    val startOffsetMs: Long = 0L
)

data class StabilizationOffsetPoint(
    val timeMs: Long,
    val shiftX: Float,
    val shiftY: Float
)

data class StabilizationConfig(
    val enabled: Boolean = false,
    val strength: Float = 0.7f,
    val cropZoom: Float = 1.08f,
    val horizonLock: Boolean = false,
    val offsets: List<StabilizationOffsetPoint> = emptyList()
)

data class MultiCamAngle(
    val label: String,
    val mediaUri: String? = null,
    val assetResId: Int? = null,
    val colorHex: Long = 0xFF1F2A44L,
    val syncOffsetMs: Long = 0L
)

data class MultiCamConfig(
    val groupId: String = UUID.randomUUID().toString(),
    val activeAngleIndex: Int = 0,
    val angles: List<MultiCamAngle> = emptyList()
)

data class ClipOutlineConfig(
    val enabled: Boolean = false,
    val colorHex: Long = 0xFFFFFFFFL,
    val widthDp: Float = 4f,
    val opacity: Float = 1.0f,
    val cornerRadiusDp: Float = 0f
)

data class ClipItem(
    val id: String = UUID.randomUUID().toString(),
    val trackId: String = "",
    val title: String,
    val type: ClipType = ClipType.VIDEO_SAMPLE,
    val assetResId: Int? = null,
    val mediaUri: String? = null,
    val colorHex: Long = 0xFF121722,
    val startTimeMs: Long,
    val durationMs: Long,
    val speed: Float = 1.0f,
    val preserveAudioPitch: Boolean = true,
    val isReversed: Boolean = false,
    val volume: Float = 1.0f,
    val isLocked: Boolean = false,
    val parentClipId: String? = null,
    val baseTransform: TransformState = TransformState(),
    val keyframeTracks: Map<AnimatableProperty, KeyframeTrack> = emptyMap(),
    val colorGrading: ColorGradingSettings = ColorGradingSettings(),
    val effects: List<VideoEffect> = emptyList(),
    val masks: List<MaskConfig> = emptyList(),
    val textConfig: TextConfig? = null,
    val shapeConfig: ShapeConfig? = null,
    val stickerConfig: StickerConfig? = null,
    val nullConfig: NullConfig? = null,
    val cameraConfig: CameraConfig? = null,
    val model3dConfig: Model3DConfig? = null,
    val lightConfig: LightConfig? = null,
    val blendMode: ClipBlendMode = ClipBlendMode.NORMAL,
    val inTransition: ClipTransition? = null,
    val speedRampPoints: List<SpeedRampPoint> = emptyList(),
    val motionBlur: MotionBlurConfig = MotionBlurConfig(),
    val proxyStatus: ProxyStatus = ProxyStatus.NONE,
    val proxyUri: String? = null,
    val waveformSamples: List<Float> = emptyList(),
    val cameraTrackPoints: List<CameraTrackPoint> = emptyList(),
    val beatMarkersMs: List<Long> = emptyList(),
    val markers: List<ClipMarker> = emptyList(),
    val chromaKey: ChromaKeyConfig? = null,
    val audioProcessing: AudioProcessingConfig = AudioProcessingConfig(),
    val beatVisualizerConfig: BeatVisualizerConfig? = null,
    val nestedCompConfig: NestedCompConfig? = null,
    val stabilizationConfig: StabilizationConfig? = null,
    val multiCamConfig: MultiCamConfig? = null,
    val gradientConfig: GradientConfig? = null,
    val outlineConfig: ClipOutlineConfig? = null,
    val elementParamKeyframes: Map<String, List<Keyframe>> = emptyMap(),
    val zOrder: Int = 0
) {
    val endTimeMs: Long
        get() = startTimeMs + durationMs

    fun isAnimatedBackgroundClip(): Boolean =
        type == ClipType.COLOR_BG && effects.any {
            it.category == "Animated Backgrounds" || it.effectiveKernel in ANIMATED_BG_KERNELS
        }

    fun evaluateElementParam(key: String, fallback: Float, clipLocalMs: Long): Float =
        ParamKeyframeEngine.evaluate(elementParamKeyframes, key, fallback, clipLocalMs)

    fun evaluateGradientAt(globalTimeMs: Long): GradientConfig? {
        val gc = gradientConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        return gc.copy(
            angleDeg = evaluateElementParam(GradientConfig.KEY_ANGLE, gc.angleDeg, localMs),
            midpoint = evaluateElementParam(GradientConfig.KEY_MIDPOINT, gc.midpoint, localMs).coerceIn(0.05f, 0.95f),
            opacity = evaluateElementParam(GradientConfig.KEY_OPACITY, gc.opacity, localMs).coerceIn(0f, 1f),
            animateSpeed = evaluateElementParam(GradientConfig.KEY_ANIMATE_SPEED, gc.animateSpeed, localMs).coerceIn(0f, 3f)
        )
    }

    fun evaluateShapeAt(globalTimeMs: Long): ShapeConfig? {
        val sc = shapeConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        return sc.copy(
            strokeWidth = evaluateElementParam("shape_strokeWidth", sc.strokeWidth, localMs).coerceIn(0f, 48f),
            cornerRadius = evaluateElementParam("shape_cornerRadius", sc.cornerRadius, localMs).coerceIn(0f, 64f)
        )
    }

    fun evaluateCameraAt(globalTimeMs: Long): CameraConfig? {
        val cc = cameraConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        return cc.copy(
            zoom = evaluateElementParam("cam_zoom", cc.zoom, localMs).coerceIn(0.25f, 5f),
            panX = evaluateElementParam("cam_panX", cc.panX, localMs).coerceIn(-1200f, 1200f),
            panY = evaluateElementParam("cam_panY", cc.panY, localMs).coerceIn(-1200f, 1200f),
            rollDegrees = evaluateElementParam("cam_roll", cc.rollDegrees, localMs).coerceIn(-180f, 180f),
            fovDegrees = evaluateElementParam("cam_fov", cc.fovDegrees, localMs).coerceIn(20f, 120f),
            depthBlur = evaluateElementParam("cam_depthBlur", cc.depthBlur, localMs).coerceIn(0f, 1f),
            handheldShake = evaluateElementParam("cam_shake", cc.handheldShake, localMs).coerceIn(0f, 1f),
            vignette = evaluateElementParam("cam_vignette", cc.vignette, localMs).coerceIn(0f, 1f)
        )
    }

    fun evaluateNullAt(globalTimeMs: Long): NullConfig? {
        val nc = nullConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        return nc.copy(
            influence = evaluateElementParam("null_influence", nc.influence, localMs).coerceIn(0f, 2f),
            anchorOffsetX = evaluateElementParam("null_anchorX", nc.anchorOffsetX, localMs).coerceIn(-800f, 800f),
            anchorOffsetY = evaluateElementParam("null_anchorY", nc.anchorOffsetY, localMs).coerceIn(-800f, 800f)
        )
    }

    fun evaluateLightAt(globalTimeMs: Long): LightConfig? {
        val lc = lightConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        val evaluatedFalloff = evaluateElementParam("light_falloff", lc.falloff, localMs).coerceIn(0.05f, 1f)
        return lc.copy(
            intensity = evaluateElementParam("light_intensity", lc.intensity, localMs).coerceIn(0f, 2.5f),
            rays = evaluateElementParam("light_rays", lc.rays, localMs).coerceIn(0f, 1.5f),
            glowAmount = evaluateElementParam("light_glow", lc.glowAmount, localMs).coerceIn(0f, 1.5f),
            radius = evaluateElementParam("light_radius", lc.radius, localMs).coerceIn(20f, 600f),
            falloff = evaluatedFalloff,
            feather = evaluatedFalloff,
            angleDegrees = evaluateElementParam("light_angle", lc.angleDegrees, localMs),
            coneSpreadDegrees = evaluateElementParam("light_spread", lc.coneSpreadDegrees, localMs).coerceIn(5f, 160f)
        )
    }

    fun evaluateTextAt(globalTimeMs: Long): TextConfig? {
        val tc = textConfig ?: return null
        val localMs = (globalTimeMs - startTimeMs).coerceIn(0L, durationMs.coerceAtLeast(1L))
        return tc.copy(
            fontSizeSp = evaluateElementParam("text_fontSize", tc.fontSizeSp, localMs).coerceIn(8f, 180f),
            letterSpacing = evaluateElementParam("text_letterSpacing", tc.letterSpacing, localMs).coerceIn(-4f, 32f),
            strokeWidth = evaluateElementParam("text_strokeWidth", tc.strokeWidth, localMs).coerceIn(0f, 24f),
            animationSpeed = evaluateElementParam("text_animSpeed", tc.animationSpeed, localMs).coerceIn(0.1f, 4f)
        )
    }

    fun snapshotElementParamsAt(globalTimeMs: Long): Map<String, Float> {
        val out = linkedMapOf<String, Float>()
        evaluateShapeAt(globalTimeMs)?.let { sc ->
            out["shape_strokeWidth"] = sc.strokeWidth
            out["shape_cornerRadius"] = sc.cornerRadius
        }
        evaluateGradientAt(globalTimeMs)?.let { gc ->
            out[GradientConfig.KEY_ANGLE] = gc.angleDeg
            out[GradientConfig.KEY_MIDPOINT] = gc.midpoint
            out[GradientConfig.KEY_OPACITY] = gc.opacity
            out[GradientConfig.KEY_ANIMATE_SPEED] = gc.animateSpeed
        }
        evaluateCameraAt(globalTimeMs)?.let { cc ->
            out["cam_zoom"] = cc.zoom
            out["cam_panX"] = cc.panX
            out["cam_panY"] = cc.panY
            out["cam_roll"] = cc.rollDegrees
            out["cam_fov"] = cc.fovDegrees
            out["cam_shake"] = cc.handheldShake
            out["cam_vignette"] = cc.vignette
            out["cam_depthBlur"] = cc.depthBlur
        }
        evaluateNullAt(globalTimeMs)?.let { nc ->
            out["null_influence"] = nc.influence
            out["null_anchorX"] = nc.anchorOffsetX
            out["null_anchorY"] = nc.anchorOffsetY
        }
        evaluateLightAt(globalTimeMs)?.let { lc ->
            out["light_intensity"] = lc.intensity
            out["light_rays"] = lc.rays
            out["light_glow"] = lc.glowAmount
            out["light_radius"] = lc.radius
            out["light_falloff"] = lc.falloff
            out["light_angle"] = lc.angleDegrees
            out["light_spread"] = lc.coneSpreadDegrees
        }
        evaluateTextAt(globalTimeMs)?.let { tc ->
            out["text_fontSize"] = tc.fontSizeSp
            out["text_letterSpacing"] = tc.letterSpacing
            out["text_strokeWidth"] = tc.strokeWidth
            out["text_animSpeed"] = tc.animationSpeed
        }
        return out
    }

    fun allEffectsAndElementsKeyframeTimesMs(): List<Long> {
        val raw = mutableListOf<Long>()
        raw.addAll(ParamKeyframeEngine.allKeyframeTimesMs(elementParamKeyframes))
        effects.forEach { fx -> raw.addAll(fx.allKeyframeTimesMs()) }
        if (raw.isEmpty()) return emptyList()
        val sorted = raw.sorted()
        val deduped = mutableListOf<Long>()
        for (t in sorted) {
            if (deduped.isEmpty() || kotlin.math.abs(t - deduped.last()) > 80L) {
                deduped.add(t)
            }
        }
        return deduped
    }

    fun hasEffectsOrElementsKeyframeAt(timeMs: Long): Boolean {
        if (timeMs !in startTimeMs..endTimeMs) return false
        val relTime = (timeMs - startTimeMs).coerceIn(0L, durationMs)
        return effects.any { it.hasKeyframeAt(relTime) } ||
            ParamKeyframeEngine.hasAnyKeyframeAt(elementParamKeyframes, relTime)
    }

    fun hasKeyframeAt(property: AnimatableProperty, timeMs: Long): Boolean {
        if (timeMs !in startTimeMs..endTimeMs) return false
        val relTime = (timeMs - startTimeMs).coerceIn(0L, durationMs)
        return keyframeTracks[property]?.getKeyframeAt(relTime, toleranceMs = 160L) != null
    }

    fun hasAnyKeyframeAt(timeMs: Long): Boolean {
        if (timeMs !in startTimeMs..endTimeMs) return false
        val relTime = (timeMs - startTimeMs).coerceIn(0L, durationMs)
        return keyframeTracks.values.any { it.getKeyframeAt(relTime, toleranceMs = 160L) != null } ||
            effects.any { it.hasKeyframeAt(relTime) } ||
            ParamKeyframeEngine.hasAnyKeyframeAt(elementParamKeyframes, relTime)
    }
}
