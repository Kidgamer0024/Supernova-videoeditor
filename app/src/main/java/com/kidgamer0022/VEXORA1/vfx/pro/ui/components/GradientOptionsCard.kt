package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipBlendMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.GradientKind
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

private val GRADIENT_SWATCHES = listOf(
    0xFF7C3AEDL, 0xFF00E5FFL, 0xFFFF2E93L, 0xFF38BDF8L,
    0xFF10E878L, 0xFFFFB020L, 0xFFFF4D6DL, 0xFF0A0E17L,
    0xFF100A1CL, 0xFFFFFFFFL
)

private data class GradientQuickPreset(
    val id: String,
    val title: String,
    val config: GradientConfig
)

private val GRADIENT_PRESETS = listOf(
    GradientQuickPreset("sunset_glow", "Sunset", GradientConfig(GradientKind.LINEAR, 0xFFFF5F6DL, 0xFFFFB020L, 0xFF7C3AEDL, true, 35f, 0.52f)),
    GradientQuickPreset("neon_glow", "Neon", GradientConfig(GradientKind.LINEAR, 0xFF00E5FFL, 0xFF7C3AEDL, 0xFFFF2E93L, true, 135f, 0.48f)),
    GradientQuickPreset("aurora_rad", "Aurora", GradientConfig(GradientKind.RADIAL, 0xFF10E878L, 0xFF00E5FFL, 0xFF0A0E17L, true, 0f, 0.55f)),
    GradientQuickPreset("prism_swp", "Prism", GradientConfig(GradientKind.SWEEP, 0xFFFF4D6DL, 0xFF38BDF8L, 0xFF7C3AEDL, true, 0f, 0.5f, animateSpeed = 0.8f)),
    GradientQuickPreset("midnight", "Midnight", GradientConfig(GradientKind.LINEAR, 0xFF0A0E17L, 0xFF1E1B4BL, 0xFF38BDF8L, true, 90f, 0.6f))
)

@Composable
fun GradientPreviewBox(
    config: GradientConfig,
    previewTimeMs: Long = 0L,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val startC = Color(config.startColorHex)
        val midC = Color(config.midColorHex)
        val endC = Color(config.endColorHex)
        val midPos = config.midpoint.coerceIn(0.08f, 0.92f)
        val animAngle = config.angleDeg + if (config.animateSpeed > 0.01f) (previewTimeMs / 1000f) * config.animateSpeed * 42f else 0f
        val rad = animAngle * (PI.toFloat() / 180f)
        val halfDiag = hypot(w / 2f, h / 2f)
        val cx = w / 2f
        val cy = h / 2f
        val stops = if (config.useMidColor) arrayOf(0f to startC, midPos to midC, 1f to endC) else arrayOf(0f to startC, 1f to endC)
        val brush = when (config.kind) {
            GradientKind.LINEAR -> Brush.linearGradient(
                colorStops = stops,
                start = Offset(cx - cos(rad) * halfDiag, cy - sin(rad) * halfDiag),
                end = Offset(cx + cos(rad) * halfDiag, cy + sin(rad) * halfDiag)
            )
            GradientKind.RADIAL -> Brush.radialGradient(
                colorStops = stops,
                center = Offset(
                    cx + if (config.animateSpeed > 0.01f) cos(rad) * w * 0.12f else 0f,
                    cy + if (config.animateSpeed > 0.01f) sin(rad) * h * 0.12f else 0f
                ),
                radius = max(w, h) * (0.45f + midPos * 0.55f)
            )
            GradientKind.SWEEP -> Brush.sweepGradient(
                colorStops = stops,
                center = Offset(cx, cy)
            )
        }
        drawRect(brush = brush, size = Size(w, h), alpha = config.opacity.coerceIn(0f, 1f))
    }
}

@Composable
fun GradientOptionsCard(
    gradientConfig: GradientConfig,
    blendMode: ClipBlendMode,
    onUpdateGradientConfig: (GradientConfig) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    elementParamKeyframes: Map<String, List<Keyframe>> = emptyMap(),
    clipLocalMs: Long = 0L,
    onToggleParamKeyframe: ((String, Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    var previewTimeMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(gradientConfig.animateSpeed) {
        if (gradientConfig.animateSpeed > 0.01f) {
            while (true) {
                delay(32L)
                previewTimeMs += 32L
            }
        }
    }

    val evalAngle = ParamKeyframeEngine.evaluate(elementParamKeyframes, GradientConfig.KEY_ANGLE, gradientConfig.angleDeg, clipLocalMs)
    val evalMid = ParamKeyframeEngine.evaluate(elementParamKeyframes, GradientConfig.KEY_MIDPOINT, gradientConfig.midpoint, clipLocalMs).coerceIn(0.08f, 0.92f)
    val evalOpacity = ParamKeyframeEngine.evaluate(elementParamKeyframes, GradientConfig.KEY_OPACITY, gradientConfig.opacity, clipLocalMs).coerceIn(0f, 1f)
    val evalSpeed = ParamKeyframeEngine.evaluate(elementParamKeyframes, GradientConfig.KEY_ANIMATE_SPEED, gradientConfig.animateSpeed, clipLocalMs).coerceIn(0f, 3f)
    val liveConfig = gradientConfig.copy(
        angleDeg = evalAngle,
        midpoint = evalMid,
        opacity = evalOpacity,
        animateSpeed = evalSpeed
    )

    Surface(
        color = palette.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gradient_options_card")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Gradient, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Gradient Properties", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(gradientConfig.kind.label, color = palette.textMuted, fontSize = 10.sp)
                    }
                }
                IconButton(
                    onClick = {
                        onUpdateGradientConfig(GradientConfig())
                        onUpdateBlendMode(ClipBlendMode.NORMAL)
                    },
                    modifier = Modifier.testTag("gradient_reset_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset Gradient", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
            ) {
                GradientPreviewBox(config = liveConfig, previewTimeMs = previewTimeMs, modifier = Modifier.fillMaxSize())
            }

            // Style Presets
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GRADIENT_PRESETS, key = { it.id }) { preset ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .width(64.dp)
                            .height(34.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onUpdateGradientConfig(preset.config) }
                            .testTag("gradient_preset_${preset.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            GradientPreviewBox(config = preset.config, modifier = Modifier.fillMaxSize())
                            Text(
                                text = preset.title,
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Kind Selector
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                GradientKind.entries.forEach { kind ->
                    val active = gradientConfig.kind == kind
                    Surface(
                        color = if (active) palette.accentPrimary else palette.cardBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onUpdateGradientConfig(gradientConfig.copy(kind = kind)) }
                            .testTag("gradient_kind_${kind.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                            Text(
                                text = kind.label,
                                color = if (active) palette.onAccentPrimary else palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Color Stops
            GradientColorRow("Start", gradientConfig.startColorHex) {
                onUpdateGradientConfig(gradientConfig.copy(startColorHex = it))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Use Middle Stop", color = palette.textSecondary, fontSize = 11.sp)
                Switch(
                    checked = gradientConfig.useMidColor,
                    onCheckedChange = { onUpdateGradientConfig(gradientConfig.copy(useMidColor = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.onAccentPrimary,
                        checkedTrackColor = palette.accentPrimary
                    ),
                    modifier = Modifier.testTag("gradient_mid_toggle")
                )
            }
            if (gradientConfig.useMidColor) {
                GradientColorRow("Middle", gradientConfig.midColorHex) {
                    onUpdateGradientConfig(gradientConfig.copy(midColorHex = it))
                }
            }
            GradientColorRow("End", gradientConfig.endColorHex) {
                onUpdateGradientConfig(gradientConfig.copy(endColorHex = it))
            }

            // Keyframeable Sliders
            GradientSliderRow(
                label = "Angle",
                value = evalAngle,
                range = 0f..360f,
                display = "${evalAngle.toInt()}°",
                hasKeyframe = ParamKeyframeEngine.hasKeyframeAt(elementParamKeyframes, GradientConfig.KEY_ANGLE, clipLocalMs),
                showKeyframeButton = onToggleParamKeyframe != null,
                onToggleKeyframe = { onToggleParamKeyframe?.invoke(GradientConfig.KEY_ANGLE, evalAngle) },
                testTag = "gradient_angle_slider",
                onValueChange = { onUpdateGradientConfig(gradientConfig.copy(angleDeg = it)) }
            )
            GradientSliderRow(
                label = "Midpoint",
                value = evalMid,
                range = 0.1f..0.9f,
                display = "${(evalMid * 100).toInt()}%",
                hasKeyframe = ParamKeyframeEngine.hasKeyframeAt(elementParamKeyframes, GradientConfig.KEY_MIDPOINT, clipLocalMs),
                showKeyframeButton = onToggleParamKeyframe != null,
                onToggleKeyframe = { onToggleParamKeyframe?.invoke(GradientConfig.KEY_MIDPOINT, evalMid) },
                testTag = "gradient_midpoint_slider",
                onValueChange = { onUpdateGradientConfig(gradientConfig.copy(midpoint = it)) }
            )
            GradientSliderRow(
                label = "Opacity",
                value = evalOpacity,
                range = 0f..1f,
                display = "${(evalOpacity * 100).toInt()}%",
                hasKeyframe = ParamKeyframeEngine.hasKeyframeAt(elementParamKeyframes, GradientConfig.KEY_OPACITY, clipLocalMs),
                showKeyframeButton = onToggleParamKeyframe != null,
                onToggleKeyframe = { onToggleParamKeyframe?.invoke(GradientConfig.KEY_OPACITY, evalOpacity) },
                testTag = "gradient_opacity_slider",
                onValueChange = { onUpdateGradientConfig(gradientConfig.copy(opacity = it)) }
            )
            GradientSliderRow(
                label = "Motion",
                value = evalSpeed,
                range = 0f..3f,
                display = String.format(Locale.US, "%.1fx", evalSpeed),
                hasKeyframe = ParamKeyframeEngine.hasKeyframeAt(elementParamKeyframes, GradientConfig.KEY_ANIMATE_SPEED, clipLocalMs),
                showKeyframeButton = onToggleParamKeyframe != null,
                onToggleKeyframe = { onToggleParamKeyframe?.invoke(GradientConfig.KEY_ANIMATE_SPEED, evalSpeed) },
                testTag = "gradient_speed_slider",
                onValueChange = { onUpdateGradientConfig(gradientConfig.copy(animateSpeed = it)) }
            )

            Text("Blending Mode", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ClipBlendMode.entries, key = { it.name }) { mode ->
                    val active = mode == blendMode
                    Surface(
                        color = if (active) palette.accentPrimary else palette.cardBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onUpdateBlendMode(mode) }
                            .testTag("gradient_blend_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            color = if (active) palette.onAccentPrimary else palette.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GradientCreatorPane(
    currentTimeMs: Long,
    onAddGradientClip: (ClipItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    var config by remember { mutableStateOf(GradientConfig(useMidColor = true)) }
    var blendMode by remember { mutableStateOf(ClipBlendMode.NORMAL) }
    var durationSec by remember { mutableFloatStateOf(5f) }

    fun addGradient() {
        onAddGradientClip(
            ClipItem(
                title = "${config.kind.label} Gradient",
                type = ClipType.GRADIENT,
                colorHex = config.startColorHex,
                startTimeMs = currentTimeMs.coerceAtLeast(0L),
                durationMs = (durationSec * 1000L).toLong().coerceIn(1000L, 60_000L),
                blendMode = blendMode,
                gradientConfig = config
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("gradient_creator_pane")
    ) {
        Surface(color = palette.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Gradient, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                    Column {
                        Text("Gradient Layer", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${config.kind.label} blend", color = palette.textMuted, fontSize = 10.sp, maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { addGradient() },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .testTag("header_add_gradient_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GradientOptionsCard(
                gradientConfig = config,
                blendMode = blendMode,
                onUpdateGradientConfig = { config = it },
                onUpdateBlendMode = { blendMode = it }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Duration", color = palette.textMuted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(3f, 5f, 8f, 12f).forEach { sec ->
                        val sel = durationSec == sec
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) palette.accentPrimary else palette.surfaceVariant,
                            border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { durationSec = sec }
                        ) {
                            Text(
                                text = "${sec.toInt()}s",
                                color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Surface(color = palette.surface, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { addGradient() },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .height(48.dp)
                    .testTag("confirm_gradient_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Gradient Element", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GradientColorRow(
    label: String,
    selectedHex: Long,
    onSelect: (Long) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textMuted, fontSize = 10.sp, modifier = Modifier.width(42.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GRADIENT_SWATCHES, key = { it }) { hex ->
                val sel = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (sel) 2.dp else 1.dp, if (sel) Color.White else palette.border, CircleShape)
                        .clickable { onSelect(hex) }
                )
            }
        }
    }
}

@Composable
private fun GradientSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    hasKeyframe: Boolean,
    showKeyframeButton: Boolean,
    onToggleKeyframe: () -> Unit,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = palette.textMuted, fontSize = 10.sp, modifier = Modifier.width(50.dp))
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )
        Text(display, color = palette.accentPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(38.dp))
        if (showKeyframeButton) {
            IconButton(
                onClick = onToggleKeyframe,
                modifier = Modifier.testTag("${testTag}_kf")
            ) {
                Text(
                    text = "◆",
                    fontSize = 13.sp,
                    color = if (hasKeyframe) palette.accentPrimary else palette.textMuted
                )
            }
        }
    }
}
