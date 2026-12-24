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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.EffectRenderer
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.delay
import java.util.Locale

private data class AnimatedBgPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val kernel: EffectKernel,
    val baseColorHex: Long,
    val primaryColorHex: Long,
    val secondaryColorHex: Long
)

private val ANIMATED_BG_PRESETS = listOf(
    AnimatedBgPreset("plasma_wave", "Plasma Flow", "Organic nebula waves", EffectKernel.PLASMA_WAVE, 0xFF0A0E17L, 0xFF38BDF8L, 0xFFA855F7L),
    AnimatedBgPreset("aurora_ribbons", "Aurora Ribbons", "Polar light curtains", EffectKernel.AURORA_RIBBONS, 0xFF07111AL, 0xFF10E878L, 0xFF00E5FFL),
    AnimatedBgPreset("tunnel_rings", "Hyperspace Rings", "Concentric warp rings", EffectKernel.TUNNEL_RINGS, 0xFF090814L, 0xFFD580FFL, 0xFF38BDF8L),
    AnimatedBgPreset("starfield_warp", "Starfield Warp", "Light-speed star streaks", EffectKernel.STARFIELD_WARP, 0xFF05070DL, 0xFFFFFFFFL, 0xFF38BDF8L),
    AnimatedBgPreset("liquid_mesh", "Liquid Mesh", "Fluid gradient blobs", EffectKernel.LIQUID_MESH, 0xFF100A1CL, 0xFFFF4D6DL, 0xFFFFB020L),
    AnimatedBgPreset("radial_checker", "Motion Checker", "Retro kinetic grid", EffectKernel.RADIAL_CHECKER, 0xFF0F172AL, 0xFFFFD600L, 0xFF00E5FFL),
    AnimatedBgPreset("cyber_grid_horizon", "Synth Horizon", "Synthwave retro grid & sun", EffectKernel.CYBER_GRID_HORIZON, 0xFF080417L, 0xFF00E5FFL, 0xFFFF2E93L),
    AnimatedBgPreset("firefly_drift", "Firefly Drift", "Glowing floating embers", EffectKernel.FIREFLY_DRIFT, 0xFF050B0EL, 0xFF10E878L, 0xFFFFD600L),
    AnimatedBgPreset("prism_caustics", "Prism Caustics", "Refracted water light waves", EffectKernel.PRISM_CAUSTICS, 0xFF050D1AL, 0xFF38BDF8L, 0xFFA855F7L),
    AnimatedBgPreset("solar_flare_orb", "Solar Orb", "Radiant pulsing sun flare", EffectKernel.SOLAR_FLARE_ORB, 0xFF120604L, 0xFFFFB020L, 0xFFFF4D6DL),
    AnimatedBgPreset("neon_matrix_rain", "Matrix Rain", "Digital cascading beams", EffectKernel.NEON_MATRIX_RAIN, 0xFF020905L, 0xFF10E878L, 0xFF00E5FFL),
    AnimatedBgPreset("silk_waves", "Silk Waves", "Velvet layered ribbons", EffectKernel.SILK_WAVES, 0xFF0B0618L, 0xFFA855F7L, 0xFFFF4D6DL),
    AnimatedBgPreset("hex_hive_pulse", "Hex Pulse", "Honeycomb energy wave", EffectKernel.HEX_HIVE_PULSE, 0xFF060914L, 0xFF00E5FFL, 0xFF7C3AEDL),
    AnimatedBgPreset("confetti_bokeh", "Confetti Bokeh", "Dreamy drifting discs", EffectKernel.CONFETTI_BOKEH, 0xFF10081AL, 0xFFFF4D6DL, 0xFF38BDF8L)
)

@Composable
fun AnimatedBackgroundsMenu(
    currentTimeMs: Long,
    onAddAnimatedBgClip: (ClipItem) -> Unit,
    modifier: Modifier = Modifier,
    initialClip: ClipItem? = null,
    confirmLabel: String = "Add Animated Background",
    onCancel: (() -> Unit)? = null
) {
    val palette = studioPalette()
    val existingFx = remember(initialClip?.id) {
        initialClip?.effects?.firstOrNull {
            it.category == "Animated Backgrounds" || it.effectiveKernel in com.kidgamer0022.VEXORA1.vfx.pro.model.ANIMATED_BG_KERNELS
        } ?: initialClip?.effects?.firstOrNull()
    }
    val initialPreset = remember(initialClip?.id) {
        val k = existingFx?.effectiveKernel
        ANIMATED_BG_PRESETS.firstOrNull { it.kernel == k } ?: ANIMATED_BG_PRESETS.first()
    }
    var selectedPreset by remember(initialClip?.id) { mutableStateOf(initialPreset) }
    var baseBgHex by remember(initialClip?.id) { mutableLongStateOf(initialClip?.colorHex ?: initialPreset.baseColorHex) }
    var primaryFxHex by remember(initialClip?.id) { mutableLongStateOf(existingFx?.colorHex ?: initialPreset.primaryColorHex) }
    var secondaryFxHex by remember(initialClip?.id) { mutableLongStateOf(existingFx?.secondaryColorHex ?: initialPreset.secondaryColorHex) }
    var speed by remember(initialClip?.id) { mutableFloatStateOf(existingFx?.speed ?: 1.0f) }
    var intensity by remember(initialClip?.id) { mutableFloatStateOf(existingFx?.intensity ?: 0.85f) }
    var detail by remember(initialClip?.id) { mutableFloatStateOf(existingFx?.paramA ?: 0.65f) }
    var durationSec by remember(initialClip?.id) { mutableFloatStateOf(((initialClip?.durationMs ?: 6000L) / 1000f).coerceIn(1f, 60f)) }
    var previewTimeMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(32L)
            previewTimeMs += 32L
        }
    }

    val activeEffect = remember(selectedPreset, primaryFxHex, secondaryFxHex, speed, intensity, detail, existingFx?.id) {
        (existingFx ?: VideoEffect(
            type = EffectType.GLOW,
            category = "Animated Backgrounds",
            supportsSecondaryColor = true,
            paramALabel = "Detail",
            paramBLabel = "Flow"
        )).copy(
            customName = selectedPreset.title,
            category = "Animated Backgrounds",
            kernel = selectedPreset.kernel,
            intensity = intensity,
            speed = speed,
            paramA = detail,
            colorHex = primaryFxHex,
            secondaryColorHex = secondaryFxHex,
            supportsSecondaryColor = true,
            paramALabel = "Detail",
            paramBLabel = "Flow"
        )
    }

    val swatchChoices = remember {
        listOf(
            0xFF0A0E17L, 0xFF100A1CL, 0xFF00E5FFL, 0xFF38BDF8L,
            0xFFA855F7L, 0xFF10E878L, 0xFFFF4D6DL, 0xFFFFB020L, 0xFFFFFFFFL
        )
    }

    fun addCurrentAnimatedBg() {
        val durMs = (durationSec * 1000L).toLong().coerceIn(1000L, 60_000L)
        if (initialClip != null) {
            val replaced = if (existingFx != null) {
                initialClip.effects.map { if (it.id == existingFx.id) activeEffect else it }
            } else {
                listOf(activeEffect) + initialClip.effects
            }
            onAddAnimatedBgClip(
                initialClip.copy(
                    title = selectedPreset.title,
                    colorHex = baseBgHex,
                    durationMs = durMs,
                    effects = replaced
                )
            )
        } else {
            onAddAnimatedBgClip(
                ClipItem(
                    title = selectedPreset.title,
                    type = ClipType.COLOR_BG,
                    colorHex = baseBgHex,
                    startTimeMs = currentTimeMs.coerceAtLeast(0L),
                    durationMs = durMs,
                    effects = listOf(activeEffect)
                )
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("animated_backgrounds_menu")
    ) {
        // Pinned Header with always-visible Add button
        Surface(
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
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
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = "Animated Background",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedPreset.title,
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { addCurrentAnimatedBg() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .testTag("header_add_animated_bg_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (initialClip != null) "Save" else "Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        androidx.compose.material3.HorizontalDivider(color = palette.divider, thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        // Live Animated Preview Stage
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(baseBgHex),
            border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    clipRect {
                        drawRect(color = Color(baseBgHex))
                        translate(left = size.width / 2f, top = size.height / 2f) {
                            EffectRenderer.run {
                                drawEffectOverlay(
                                    effect = activeEffect,
                                    canvasW = size.width,
                                    canvasH = size.height,
                                    currentTimeMs = previewTimeMs
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${selectedPreset.title} • ${selectedPreset.subtitle}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Pattern Gallery Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ANIMATED_BG_PRESETS, key = { it.id }) { preset ->
                val sel = preset.id == selectedPreset.id
                val previewFx = remember(preset) {
                    VideoEffect(
                        type = EffectType.GLOW,
                        kernel = preset.kernel,
                        intensity = 0.9f,
                        speed = 1.0f,
                        paramA = 0.65f,
                        colorHex = preset.primaryColorHex,
                        secondaryColorHex = preset.secondaryColorHex,
                        supportsSecondaryColor = true
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(preset.baseColorHex),
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .width(98.dp)
                        .height(74.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedPreset = preset
                            if (initialClip == null || preset.kernel != existingFx?.effectiveKernel) {
                                baseBgHex = preset.baseColorHex
                                primaryFxHex = preset.primaryColorHex
                                secondaryFxHex = preset.secondaryColorHex
                            }
                        }
                        .testTag("anim_bg_preset_${preset.id}")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            clipRect {
                                translate(left = size.width / 2f, top = size.height / 2f) {
                                    EffectRenderer.run {
                                        drawEffectOverlay(
                                            effect = previewFx,
                                            canvasW = size.width,
                                            canvasH = size.height,
                                            currentTimeMs = previewTimeMs
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = preset.title,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.56f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
        // Primary & Secondary Colors
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Palette", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Primary", color = palette.textMuted, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        swatchChoices.drop(2).forEach { hex ->
                            val sel = primaryFxHex == hex
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (sel) 2.dp else 1.dp, if (sel) Color.White else palette.border, CircleShape)
                                    .clickable { primaryFxHex = hex }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Base BG", color = palette.textMuted, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0xFF0A0E17L, 0xFF07111AL, 0xFF100A1CL, 0xFF0F172AL, 0xFF000000L).forEach { hex ->
                            val sel = baseBgHex == hex
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (sel) 2.dp else 1.dp, if (sel) palette.accentPrimary else palette.border, CircleShape)
                                    .clickable { baseBgHex = hex }
                            )
                        }
                    }
                }
            }
        }

        // Motion Sliders
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnimBgSliderRow("Speed", speed, 0.2f..3.0f, String.format(Locale.US, "%.1fx", speed)) { speed = it }
                AnimBgSliderRow("Intensity", intensity, 0.1f..1.0f, "${(intensity * 100).toInt()}%") { intensity = it }
                AnimBgSliderRow("Detail", detail, 0.1f..1.0f, "${(detail * 100).toInt()}%") { detail = it }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration", color = palette.textMuted, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3f, 5f, 8f, 12f).forEach { sec ->
                            val sel = durationSec == sec
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) palette.accentPrimary else palette.surfaceVariant,
                                border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                                modifier = Modifier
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
        }

        }

        androidx.compose.material3.HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Surface(
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { addCurrentAnimatedBg() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = palette.onAccentPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .height(48.dp)
                    .testTag("confirm_animated_bg_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(confirmLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (onCancel != null) {
                androidx.compose.material3.TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .heightIn(min = 40.dp)
                ) {
                    Text("Cancel", color = palette.textSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun AnimBgSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = palette.textMuted, fontSize = 10.sp, modifier = Modifier.width(56.dp))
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
        Text(display, color = palette.accentPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(40.dp))
    }
}
