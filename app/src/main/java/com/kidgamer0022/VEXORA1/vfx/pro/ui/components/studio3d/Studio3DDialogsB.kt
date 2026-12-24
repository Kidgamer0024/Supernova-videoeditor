package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraDof3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentHdrPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentMap3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.LodSystem3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSwitchRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

// ────────────────────────── 22. ENVIRONMENT MAPS (HDR) ──────────────────────────

@Composable
fun EnvironmentMap3DDialog(
    initialConfig: EnvironmentMap3DConfig?,
    onApply: (EnvironmentMap3DConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val start = initialConfig ?: EnvironmentMap3DConfig()
    var enabled by remember { mutableStateOf(start.enabled) }
    var preset by remember { mutableStateOf(start.preset) }
    var customUri by remember { mutableStateOf(start.customImageUri) }
    var intensity by remember { mutableFloatStateOf(start.intensity) }
    var rotationDeg by remember { mutableFloatStateOf(start.rotationDeg) }
    var blur by remember { mutableFloatStateOf(start.backgroundBlur) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            customUri = uri.toString()
            preset = EnvironmentHdrPreset.CUSTOM_IMAGE
            enabled = true
        }
    }

    FocusedToolDialogShell(
        title = "Environment Maps (HDR)",
        subtitle = "Image-based lighting & directional rim reflections",
        icon = Icons.Default.Hd,
        testTag = "env_map_3d_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Enable Environment Lighting",
            description = "Modulates rim highlight color, intensity, and azimuth direction",
            checked = enabled,
            testTag = "envmap_enable_switch",
            onCheckedChange = { enabled = it }
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(EnvironmentHdrPreset.entries, key = { it.name }) { p ->
                val sel = p == preset
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            preset = p
                            enabled = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.verticalGradient(listOf(Color(p.skyHex), Color(p.horizonHex), Color(p.groundHex))))
                                .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                        )
                        Text(p.label, color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("envmap_pick_custom")
        ) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (customUri == null) "Pick Custom HDR / Environment Image" else "Change Custom Environment Image", fontSize = 11.sp)
        }

        ToolSliderRow("Intensity", intensity, 0f..1.5f, "${(intensity * 100).toInt()}%", "envmap_intensity_slider") { intensity = it }
        ToolSliderRow("Rotation", rotationDeg, 0f..360f, "${rotationDeg.toInt()}°", "envmap_rotation_slider") { rotationDeg = it }
        ToolSliderRow("BG Blur", blur, 0f..1f, "${(blur * 100).toInt()}%") { blur = it }

        Button(
            onClick = {
                onApply(EnvironmentMap3DConfig(enabled, preset, customUri, intensity, rotationDeg, blur))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("envmap_apply_button")
        ) {
            Text("Apply Environment Map", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 23. 3D CAMERA DEPTH OF FIELD ──────────────────────────

@Composable
fun CameraDof3DDialog(
    initialConfig: CameraDof3DConfig?,
    onApply: (CameraDof3DConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val start = initialConfig ?: CameraDof3DConfig()
    var enabled by remember { mutableStateOf(start.enabled) }
    var focalDist by remember { mutableFloatStateOf(start.focalDistance) }
    var aperture by remember { mutableFloatStateOf(start.apertureFStop) }
    var blurStrength by remember { mutableFloatStateOf(start.blurStrength) }

    val fStops = listOf(1.4f, 2.0f, 2.8f, 5.6f, 11f, 16f)

    FocusedToolDialogShell(
        title = "Camera Depth of Field",
        subtitle = "Simulate cinematic lens focus and bokeh falloff",
        icon = Icons.Default.BlurOn,
        testTag = "camera_dof_3d_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Enable Depth of Field",
            description = "Blurs objects away from the focal plane based on aperture f-stop",
            checked = enabled,
            testTag = "dof_enable_switch",
            onCheckedChange = { enabled = it }
        )
        Text("Aperture Presets", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(fStops) { f ->
                ToolSelectableChip("f/${String.format(Locale.US, "%.1f", f)}", kotlin.math.abs(aperture - f) < 0.1f, { aperture = f })
            }
        }
        ToolSliderRow("Focus Dist", focalDist, 0.8f..10f, String.format(Locale.US, "%.1fm", focalDist), "dof_focus_slider") { focalDist = it }
        ToolSliderRow("Aperture", aperture, 1.2f..16f, String.format(Locale.US, "f/%.1f", aperture), "dof_aperture_slider") { aperture = it }
        ToolSliderRow("Bokeh Blur", blurStrength, 0f..1f, "${(blurStrength * 100).toInt()}%", "dof_blur_slider") { blurStrength = it }

        Button(
            onClick = {
                onApply(CameraDof3DConfig(enabled, focalDist, aperture, blurStrength, start.focusObjectId))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("dof_apply_button")
        ) {
            Text("Apply Camera DOF", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 24. 3D MODEL LOD SYSTEM ──────────────────────────

@Composable
fun ModelLod3DDialog(
    initialConfig: LodSystem3DConfig?,
    originalFaceCount: Int,
    onApply: (LodSystem3DConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val start = initialConfig ?: LodSystem3DConfig()
    var enabled by remember { mutableStateOf(start.enabled) }
    var nearDist by remember { mutableFloatStateOf(start.nearDistance) }
    var midDist by remember { mutableFloatStateOf(start.midDistance) }
    var farRatio by remember { mutableFloatStateOf(start.farDecimationRatio) }
    var forcedTier by remember { mutableStateOf(start.forcedTier) }

    val estMid = (originalFaceCount * ((1f + farRatio) * 0.5f)).toInt().coerceAtLeast(8)
    val estFar = (originalFaceCount * farRatio).toInt().coerceAtLeast(8)

    FocusedToolDialogShell(
        title = "3D Model LOD System",
        subtitle = "Automatic triangle simplification at distance for smooth playback",
        icon = Icons.Default.Layers,
        testTag = "model_lod_3d_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Enable Auto-LOD",
            description = "Switches mesh detail dynamically based on camera distance",
            checked = enabled,
            testTag = "lod_enable_switch",
            onCheckedChange = { enabled = it }
        )

        Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "LOD0 (Near): $originalFaceCount faces  •  LOD1 (Mid): $estMid faces  •  LOD2 (Far): $estFar faces",
                color = palette.accentPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp)
            )
        }

        Text("Force Tier Preview", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolSelectableChip("Auto", forcedTier == null, { forcedTier = null })
            ToolSelectableChip("LOD0", forcedTier == 0, { forcedTier = 0 })
            ToolSelectableChip("LOD1", forcedTier == 1, { forcedTier = 1 })
            ToolSelectableChip("LOD2", forcedTier == 2, { forcedTier = 2 })
        }

        ToolSliderRow("Near Dist", nearDist, 1f..6f, String.format(Locale.US, "%.1fm", nearDist)) { nearDist = it }
        ToolSliderRow("Mid Dist", midDist, 2.5f..12f, String.format(Locale.US, "%.1fm", midDist.coerceAtLeast(nearDist + 0.5f))) {
            midDist = it.coerceAtLeast(nearDist + 0.5f)
        }
        ToolSliderRow("Far Keep %", farRatio, 0.15f..0.85f, "${(farRatio * 100).toInt()}%", "lod_ratio_slider") { farRatio = it }

        Button(
            onClick = {
                onApply(LodSystem3DConfig(enabled, nearDist, midDist, farRatio, forcedTier))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("lod_apply_button")
        ) {
            Text("Apply LOD Settings", fontWeight = FontWeight.Bold)
        }
    }
}
