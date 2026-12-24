package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipBlendMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorWheelValue
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.HslAdjustment
import com.kidgamer0022.VEXORA1.vfx.pro.model.HslBand
import com.kidgamer0022.VEXORA1.vfx.pro.model.LutPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

private data class AdjKernelOption(
    val kernel: EffectKernel,
    val label: String,
    val category: String,
    val defaultIntensity: Float = 0.55f,
    val paramALabel: String = "Detail",
    val paramBLabel: String = "Phase"
)

private val ADVANCED_ADJ_FX_CATALOG = listOf(
    // Optical & Blur
    AdjKernelOption(EffectKernel.GAUSSIAN_BLUR, "Gaussian Blur", "Blur", 0.45f, "Radius", "Softness"),
    AdjKernelOption(EffectKernel.MOTION_BLUR, "Motion Blur", "Blur", 0.50f, "Angle", "Length"),
    AdjKernelOption(EffectKernel.RADIAL_BLUR, "Radial Blur", "Blur", 0.45f, "Zoom", "Center"),
    AdjKernelOption(EffectKernel.TILT_SHIFT, "Tilt-Shift", "Blur", 0.55f, "Focus", "Band"),
    AdjKernelOption(EffectKernel.SHARPEN_CLARITY, "Sharpen / Clarity", "Tone", 0.50f, "Clarity", "Edge"),
    AdjKernelOption(EffectKernel.FROSTED_GLASS, "Frosted Glass", "Blur", 0.45f, "Grain", "Spread"),
    AdjKernelOption(EffectKernel.FOG_MIST, "Fog Mist", "Atmosphere", 0.40f, "Density", "Height"),
    // Film & Color
    AdjKernelOption(EffectKernel.FILM_GRAIN, "35mm Grain", "Film", 0.42f, "Size", "Roughness"),
    AdjKernelOption(EffectKernel.VIGNETTE, "Vignette", "Tone", 0.50f, "Radius", "Feather"),
    AdjKernelOption(EffectKernel.DUOTONE_GRADE, "Duotone", "Color", 0.55f, "Balance", "Contrast"),
    AdjKernelOption(EffectKernel.THERMAL_HEAT, "Thermal", "Color", 0.65f, "Range", "Shift"),
    AdjKernelOption(EffectKernel.NIGHT_VISION, "Night Vision", "Color", 0.65f, "Gain", "Noise"),
    AdjKernelOption(EffectKernel.SOLARIZE_INVERT, "Solarize", "Color", 0.50f, "Threshold", "Mix"),
    AdjKernelOption(EffectKernel.OLD_FILM_SCRATCH, "Old Film", "Film", 0.50f, "Scratches", "Flicker"),
    AdjKernelOption(EffectKernel.FILM_BURN, "Film Burn", "Film", 0.45f, "Heat", "Edge"),
    // Glow & Light
    AdjKernelOption(EffectKernel.GLOW, "Glow Bloom", "Glow", 0.55f, "Radius", "Threshold"),
    AdjKernelOption(EffectKernel.ORTON_DIFFUSION, "Orton Glow", "Glow", 0.50f, "Bloom", "Contrast"),
    AdjKernelOption(EffectKernel.HALATION_RING, "Halation", "Glow", 0.48f, "Spread", "Warmth"),
    AdjKernelOption(EffectKernel.LIGHT_LEAK, "Light Leak", "Glow", 0.45f, "Warmth", "Drift"),
    AdjKernelOption(EffectKernel.ANAMORPHIC_FLARE, "Anamorphic Flare", "Glow", 0.50f, "Streak", "Angle"),
    AdjKernelOption(EffectKernel.LIGHT_SWEEP, "Light Sweep", "Glow", 0.50f, "Width", "Angle"),
    // Glitch & Retro
    AdjKernelOption(EffectKernel.CHROMATIC_ABERRATION, "RGB Split", "Glitch", 0.45f, "Offset", "Angle"),
    AdjKernelOption(EffectKernel.VHS_TRACKING, "VHS Tracking", "Retro", 0.50f, "Jitter", "Static"),
    AdjKernelOption(EffectKernel.VHS_CHROMA_SHIFT, "VHS Chroma", "Retro", 0.50f, "Bleed", "Noise"),
    AdjKernelOption(EffectKernel.GLITCH_BLOCK, "Glitch Blocks", "Glitch", 0.45f, "Density", "Size"),
    AdjKernelOption(EffectKernel.SCANLINES, "Scanlines", "Retro", 0.40f, "Count", "Opacity"),
    AdjKernelOption(EffectKernel.CRT_CURVATURE, "CRT Curve", "Retro", 0.45f, "Bend", "Border"),
    AdjKernelOption(EffectKernel.HOLOGRAM_SCAN, "Hologram", "Glitch", 0.50f, "Bands", "Flicker"),
    // Stylize & Distortion
    AdjKernelOption(EffectKernel.NEON_EDGES, "Neon Edges", "Stylize", 0.55f, "Edge", "Glow"),
    AdjKernelOption(EffectKernel.WAVE_WARP, "Wave Warp", "Distort", 0.45f, "Freq", "Amp"),
    AdjKernelOption(EffectKernel.LENS_DISTORTION, "Lens Curve", "Distort", 0.40f, "Barrel", "Zoom"),
    AdjKernelOption(EffectKernel.CAMERA_SHAKE, "Camera Shake", "Motion", 0.45f, "Power", "Freq"),
    AdjKernelOption(EffectKernel.PIXELATE, "Pixelate", "Stylize", 0.45f, "Block", "Sharp"),
    AdjKernelOption(EffectKernel.CINEMA_BARS, "Cinema Bars", "Frame", 0.50f, "Ratio", "Feather")
)

@Composable
fun AdjustmentLayerAdvancedDialogContent(
    clip: ClipItem,
    onUpdateColorGrading: (ColorGradingSettings) -> Unit,
    onUpdateEffects: (List<VideoEffect>) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    onUpdateOpacity: (Float) -> Unit,
    onUpdateColorHex: (Long) -> Unit,
    onOpenFullColorGrading: () -> Unit,
    onOpenEffectsLibrary: () -> Unit,
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleEffectOptionKeyframe: ((String, String) -> Unit)? = null,
    onToggleAllEffectKeyframes: ((String) -> Unit)? = null
) {
    val palette = studioPalette()
    val cg = clip.colorGrading
    val currentOpacity = clip.baseTransform.opacity.coerceIn(0f, 1f)
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Color", "Wheels", "HSL", "FX (${clip.effects.size})", "Blend")
    var selectedHslBand by remember { mutableStateOf(HslBand.RED) }
    var fxCategoryFilter by remember { mutableStateOf("All") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .testTag("adjustment_edit_dialog"),
            color = palette.surface,
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FilterVintage,
                            contentDescription = "Adjustment Layer",
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Advanced Adjustment Layer",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${clip.title} • ${clip.effects.count { it.isEnabled }} active FX",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            onUpdateColorGrading(ColorGradingSettings())
                            onUpdateEffects(emptyList())
                            onUpdateBlendMode(ClipBlendMode.NORMAL)
                            onUpdateOpacity(1f)
                        },
                        modifier = Modifier.testTag("adj_reset_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset adjustment layer", tint = palette.textSecondary)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("adj_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Section selector tabs
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        val selected = idx == activeTab
                        Surface(
                            color = if (selected) palette.accentPrimary else palette.cardBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeTab = idx }
                                .testTag("adj_tab_$idx")
                        ) {
                            Text(
                                text = tabs[idx],
                                color = if (selected) palette.onAccentPrimary else palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = palette.divider)
                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            // Color & LUT
                            Text("LUT Preset", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(LutPreset.entries, key = { it.name }) { preset ->
                                    val sel = preset == cg.lutPreset
                                    Surface(
                                        color = if (sel) palette.accentPrimary else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (sel) palette.accentPrimary else Color(preset.previewColor).copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onUpdateColorGrading(cg.copy(lutPreset = preset)) }
                                            .testTag("adj_lut_${preset.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(preset.previewColor))
                                            )
                                            Text(
                                                text = preset.displayName,
                                                color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            if (cg.lutPreset != LutPreset.NONE) {
                                AdjSliderRow("LUT Mix", cg.lutIntensity, 0f..1f, "${(cg.lutIntensity * 100).toInt()}%") {
                                    onUpdateColorGrading(cg.copy(lutIntensity = it))
                                }
                            }
                            AdjSliderRow("Strength", currentOpacity, 0f..1f, "${(currentOpacity * 100).toInt()}%", onValueChange = onUpdateOpacity)
                            HorizontalDivider(color = palette.divider)
                            Text("Primary Tone & Clarity", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            AdjSliderRow("Exposure", cg.exposure, -2f..2f, String.format(Locale.US, "%+.2f", cg.exposure)) {
                                onUpdateColorGrading(cg.copy(exposure = it))
                            }
                            AdjSliderRow("Contrast", cg.contrast, 0.5f..2.0f, String.format(Locale.US, "%.2fx", cg.contrast)) {
                                onUpdateColorGrading(cg.copy(contrast = it))
                            }
                            AdjSliderRow("Highlights", cg.highlights, -100f..100f, "${cg.highlights.toInt()}") {
                                onUpdateColorGrading(cg.copy(highlights = it))
                            }
                            AdjSliderRow("Shadows", cg.shadows, -100f..100f, "${cg.shadows.toInt()}") {
                                onUpdateColorGrading(cg.copy(shadows = it))
                            }
                            AdjSliderRow("Temp", cg.temperature, -100f..100f, "${cg.temperature.toInt()}") {
                                onUpdateColorGrading(cg.copy(temperature = it))
                            }
                            AdjSliderRow("Tint", cg.tint, -100f..100f, "${cg.tint.toInt()}") {
                                onUpdateColorGrading(cg.copy(tint = it))
                            }
                            AdjSliderRow("Saturation", cg.saturation, 0f..2.0f, "${(cg.saturation * 100).toInt()}%") {
                                onUpdateColorGrading(cg.copy(saturation = it))
                            }
                            AdjSliderRow("Vibrance", cg.vibrance, -100f..100f, "${cg.vibrance.toInt()}") {
                                onUpdateColorGrading(cg.copy(vibrance = it))
                            }
                            AdjSliderRow("Sharpness", cg.sharpness, 0f..100f, "${cg.sharpness.toInt()}%") {
                                onUpdateColorGrading(cg.copy(sharpness = it))
                            }
                            AdjSliderRow("Vignette", cg.vignette, 0f..100f, "${cg.vignette.toInt()}%") {
                                onUpdateColorGrading(cg.copy(vignette = it))
                            }
                        }

                        1 -> {
                            // 3-Way Wheels + Offset
                            WheelControlCard("Lift (Shadows)", cg.lift) { onUpdateColorGrading(cg.copy(lift = it)) }
                            WheelControlCard("Gamma (Midtones)", cg.gamma) { onUpdateColorGrading(cg.copy(gamma = it)) }
                            WheelControlCard("Gain (Highlights)", cg.gain) { onUpdateColorGrading(cg.copy(gain = it)) }
                            WheelControlCard("Offset (Global)", cg.offset) { onUpdateColorGrading(cg.copy(offset = it)) }
                        }

                        2 -> {
                            // HSL Secondary
                            Text("Select Color Band", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(HslBand.entries, key = { it.name }) { band ->
                                    val sel = band == selectedHslBand
                                    Surface(
                                        color = if (sel) Color(band.baseColorHex).copy(alpha = 0.28f) else palette.cardBg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) Color(band.baseColorHex) else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { selectedHslBand = band }
                                            .testTag("adj_hsl_band_${band.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(band.baseColorHex))
                                            )
                                            Text(band.label, color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                            val hslVal = cg.hslAdjustments[selectedHslBand] ?: HslAdjustment()
                            fun saveHsl(updated: HslAdjustment) {
                                val nextMap = cg.hslAdjustments.toMutableMap()
                                nextMap[selectedHslBand] = updated
                                onUpdateColorGrading(cg.copy(hslAdjustments = nextMap))
                            }
                            Surface(
                                color = palette.cardBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${selectedHslBand.label} Secondary Grade", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        OutlinedButton(
                                            onClick = { saveHsl(HslAdjustment()) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Reset Band", fontSize = 10.sp)
                                        }
                                    }
                                    AdjSliderRow("Hue", hslVal.hueShift, -180f..180f, "${hslVal.hueShift.toInt()}°") {
                                        saveHsl(hslVal.copy(hueShift = it))
                                    }
                                    AdjSliderRow("Sat", hslVal.saturation, -100f..100f, "${hslVal.saturation.toInt()}%") {
                                        saveHsl(hslVal.copy(saturation = it))
                                    }
                                    AdjSliderRow("Lum", hslVal.luminance, -100f..100f, "${hslVal.luminance.toInt()}%") {
                                        saveHsl(hslVal.copy(luminance = it))
                                    }
                                }
                            }
                        }

                        3 -> {
                            // Full Multi-Effect Stack
                            val cats = remember { listOf("All") + ADVANCED_ADJ_FX_CATALOG.map { it.category }.distinct() }
                            Text("Add Effect to Stack (${ADVANCED_ADJ_FX_CATALOG.size} FX)", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(cats) { cat ->
                                    val sel = cat == fxCategoryFilter
                                    Surface(
                                        color = if (sel) palette.accentSecondary else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (sel) palette.accentSecondary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { fxCategoryFilter = cat }
                                    ) {
                                        Text(
                                            cat,
                                            color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            val filtered = remember(fxCategoryFilter) {
                                if (fxCategoryFilter == "All") ADVANCED_ADJ_FX_CATALOG
                                else ADVANCED_ADJ_FX_CATALOG.filter { it.category == fxCategoryFilter }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filtered, key = { it.kernel.name }) { opt ->
                                    val exists = clip.effects.any { it.effectiveKernel == opt.kernel }
                                    Surface(
                                        color = if (exists) palette.accentPrimary.copy(alpha = 0.22f) else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (exists) palette.accentPrimary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                val added = VideoEffect(
                                                    type = opt.kernel.toLegacyEffectType(),
                                                    kernel = opt.kernel,
                                                    customName = opt.label,
                                                    category = opt.category,
                                                    intensity = opt.defaultIntensity,
                                                    speed = 1.0f,
                                                    paramALabel = opt.paramALabel,
                                                    paramBLabel = opt.paramBLabel,
                                                    isEnabled = true
                                                )
                                                onUpdateEffects(clip.effects + added)
                                            }
                                            .testTag("adj_add_fx_${opt.kernel.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = if (exists) "+ ${opt.label} ✓" else "+ ${opt.label}",
                                            color = if (exists) palette.accentPrimary else palette.textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.divider)
                            Text("Active Effect Stack (${clip.effects.size})", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            if (clip.effects.isEmpty()) {
                                Text(
                                    "No effects added yet. Tap any effect above to stack Blur, Sharpen, Film Grain, Chromatic Aberration, Glow, VHS, Distortion & more.",
                                    color = palette.textMuted,
                                    fontSize = 11.sp
                                )
                            } else {
                                clip.effects.forEachIndexed { idx, fx ->
                                    Surface(
                                        color = palette.cardBg,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (fx.isEnabled) palette.accentPrimary.copy(alpha = 0.5f) else palette.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${idx + 1}. ${fx.effectiveName}",
                                                    color = if (fx.isEnabled) palette.textPrimary else palette.textMuted,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        if (idx > 0) {
                                                            val m = clip.effects.toMutableList()
                                                            val tmp = m[idx - 1]; m[idx - 1] = m[idx]; m[idx] = tmp
                                                            onUpdateEffects(m)
                                                        }
                                                    },
                                                    enabled = idx > 0
                                                ) {
                                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move effect up", tint = if (idx > 0) palette.textSecondary else palette.textMuted, modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (idx < clip.effects.lastIndex) {
                                                            val m = clip.effects.toMutableList()
                                                            val tmp = m[idx + 1]; m[idx + 1] = m[idx]; m[idx] = tmp
                                                            onUpdateEffects(m)
                                                        }
                                                    },
                                                    enabled = idx < clip.effects.lastIndex
                                                ) {
                                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move effect down", tint = if (idx < clip.effects.lastIndex) palette.textSecondary else palette.textMuted, modifier = Modifier.size(16.dp))
                                                }
                                                Switch(
                                                    checked = fx.isEnabled,
                                                    onCheckedChange = { checked ->
                                                        onUpdateEffects(clip.effects.map { if (it.id == fx.id) it.copy(isEnabled = checked) else it })
                                                    },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = palette.onAccentPrimary,
                                                        checkedTrackColor = palette.accentPrimary
                                                    )
                                                )
                                                if (onToggleAllEffectKeyframes != null) {
                                                    val hasAllAtHead = fx.hasKeyframeAt(clipLocalMs)
                                                    val kfCount = fx.allKeyframeTimesMs().size
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (hasAllAtHead) palette.accentTertiary.copy(alpha = 0.22f) else palette.cardBg,
                                                        border = BorderStroke(1.dp, if (hasAllAtHead) palette.accentTertiary else palette.border),
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable { onToggleAllEffectKeyframes(fx.id) }
                                                            .testTag("adj_fx_kf_all_${fx.id}")
                                                    ) {
                                                        Text(
                                                            text = if (kfCount > 0) "◆ All ($kfCount)" else "◆ All",
                                                            color = if (hasAllAtHead) palette.accentTertiary else palette.textPrimary,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = { onUpdateEffects(clip.effects.filterNot { it.id == fx.id }) }
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Remove effect", tint = palette.danger, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            if (fx.isEnabled) {
                                                val evalFx = fx.evaluateAt(clipLocalMs)
                                                AdjSliderRow(
                                                    label = "Intensity",
                                                    value = evalFx.intensity,
                                                    range = 0f..1.5f,
                                                    display = "${(evalFx.intensity * 100).toInt()}%",
                                                    hasKeyframe = fx.hasParamKeyframeAt(VideoEffect.KEY_INTENSITY, clipLocalMs),
                                                    onToggleKeyframe = onToggleEffectOptionKeyframe?.let { fn -> { fn(fx.id, VideoEffect.KEY_INTENSITY) } },
                                                    kfTestTag = "adj_fx_kf_intensity_${fx.id}"
                                                ) { v ->
                                                    onUpdateEffects(clip.effects.map { if (it.id == fx.id) evalFx.copy(intensity = v) else it })
                                                }
                                                AdjSliderRow(
                                                    label = "Speed",
                                                    value = evalFx.speed,
                                                    range = 0.1f..3.0f,
                                                    display = String.format(Locale.US, "%.1fx", evalFx.speed),
                                                    hasKeyframe = fx.hasParamKeyframeAt(VideoEffect.KEY_SPEED, clipLocalMs),
                                                    onToggleKeyframe = onToggleEffectOptionKeyframe?.let { fn -> { fn(fx.id, VideoEffect.KEY_SPEED) } },
                                                    kfTestTag = "adj_fx_kf_speed_${fx.id}"
                                                ) { v ->
                                                    onUpdateEffects(clip.effects.map { if (it.id == fx.id) evalFx.copy(speed = v) else it })
                                                }
                                                AdjSliderRow(
                                                    label = fx.paramALabel.take(8),
                                                    value = evalFx.paramA,
                                                    range = 0f..1f,
                                                    display = "${(evalFx.paramA * 100).toInt()}%",
                                                    hasKeyframe = fx.hasParamKeyframeAt(VideoEffect.KEY_PARAM_A, clipLocalMs),
                                                    onToggleKeyframe = onToggleEffectOptionKeyframe?.let { fn -> { fn(fx.id, VideoEffect.KEY_PARAM_A) } },
                                                    kfTestTag = "adj_fx_kf_paramA_${fx.id}"
                                                ) { v ->
                                                    onUpdateEffects(clip.effects.map { if (it.id == fx.id) evalFx.copy(paramA = v) else it })
                                                }
                                                AdjSliderRow(
                                                    label = fx.paramBLabel.take(8),
                                                    value = evalFx.paramB,
                                                    range = 0f..1f,
                                                    display = "${(evalFx.paramB * 100).toInt()}%",
                                                    hasKeyframe = fx.hasParamKeyframeAt(VideoEffect.KEY_PARAM_B, clipLocalMs),
                                                    onToggleKeyframe = onToggleEffectOptionKeyframe?.let { fn -> { fn(fx.id, VideoEffect.KEY_PARAM_B) } },
                                                    kfTestTag = "adj_fx_kf_paramB_${fx.id}"
                                                ) { v ->
                                                    onUpdateEffects(clip.effects.map { if (it.id == fx.id) evalFx.copy(paramB = v) else it })
                                                }
                                                AdjSliderRow(
                                                    label = fx.paramCLabel.take(8),
                                                    value = evalFx.paramC,
                                                    range = 0f..1f,
                                                    display = "${(evalFx.paramC * 100).toInt()}%",
                                                    hasKeyframe = fx.hasParamKeyframeAt(VideoEffect.KEY_PARAM_C, clipLocalMs),
                                                    onToggleKeyframe = onToggleEffectOptionKeyframe?.let { fn -> { fn(fx.id, VideoEffect.KEY_PARAM_C) } },
                                                    kfTestTag = "adj_fx_kf_paramC_${fx.id}"
                                                ) { v ->
                                                    onUpdateEffects(clip.effects.map { if (it.id == fx.id) evalFx.copy(paramC = v) else it })
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            // Blend & Tint Wash
                            AdjSliderRow("Opacity", currentOpacity, 0f..1f, "${(currentOpacity * 100).toInt()}%", onValueChange = onUpdateOpacity)
                            Text("Blend Mode", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ClipBlendMode.entries, key = { it.name }) { mode ->
                                    val sel = mode == clip.blendMode
                                    Surface(
                                        color = if (sel) palette.accentPrimary else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onUpdateBlendMode(mode) }
                                            .testTag("adj_blend_${mode.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = mode.label,
                                            color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Color Wash Tint", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0xFF00E5FFL, 0xFFFFB020L, 0xFFFF3366L, 0xFFA855F7L, 0xFF10E878L, 0xFFFFFFFFL).forEach { col ->
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(col))
                                            .border(
                                                width = if (clip.colorHex == col) 2.5.dp else 1.dp,
                                                color = if (clip.colorHex == col) palette.accentPrimary else palette.border,
                                                shape = CircleShape
                                            )
                                            .clickable { onUpdateColorHex(col) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenFullColorGrading()
                        },
                        border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adj_open_full_grading")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Curve Graph", color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenEffectsLibrary()
                        },
                        border = BorderStroke(1.dp, palette.accentSecondary.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adj_open_fx_library")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FX Browser", color = palette.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelControlCard(
    title: String,
    value: ColorWheelValue,
    onChange: (ColorWheelValue) -> Unit
) {
    val palette = studioPalette()
    val previewColor = remember(value.hue, value.saturation, value.luminance) {
        val hsv = floatArrayOf(value.hue.coerceIn(0f, 360f), value.saturation.coerceIn(0f, 1f), (0.55f + value.luminance * 0.4f).coerceIn(0.15f, 1f))
        Color(android.graphics.Color.HSVToColor(hsv))
    }
    Surface(
        color = palette.cardBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(previewColor)
                            .border(1.dp, palette.border, CircleShape)
                    )
                    Text(title, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onChange(ColorWheelValue()) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Reset", fontSize = 10.sp)
                }
            }
            AdjSliderRow("Hue", value.hue, 0f..360f, "${value.hue.toInt()}°") { onChange(value.copy(hue = it)) }
            AdjSliderRow("Sat", value.saturation, 0f..1f, "${(value.saturation * 100).toInt()}%") { onChange(value.copy(saturation = it)) }
            AdjSliderRow("Lum", value.luminance, -1f..1f, String.format(Locale.US, "%+.2f", value.luminance)) { onChange(value.copy(luminance = it)) }
        }
    }
}

@Composable
private fun AdjSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    hasKeyframe: Boolean = false,
    onToggleKeyframe: (() -> Unit)? = null,
    kfTestTag: String? = null,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.width(62.dp), maxLines = 1)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            display,
            color = palette.accentPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(42.dp),
            maxLines = 1
        )
        if (onToggleKeyframe != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (hasKeyframe) palette.accentTertiary.copy(alpha = 0.22f) else palette.cardBg,
                border = BorderStroke(1.dp, if (hasKeyframe) palette.accentTertiary else palette.border),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onToggleKeyframe() }
                    .then(if (kfTestTag != null) Modifier.testTag(kfTestTag) else Modifier)
            ) {
                Text(
                    text = "◆",
                    color = if (hasKeyframe) palette.accentTertiary else palette.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}
