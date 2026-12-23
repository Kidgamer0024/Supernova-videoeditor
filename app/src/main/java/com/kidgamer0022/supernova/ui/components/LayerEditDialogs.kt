package com.kidgamer0022.supernova.ui.components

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.supernova.model.CameraConfig
import com.kidgamer0022.supernova.model.CameraMotionPreset
import com.kidgamer0022.supernova.model.ClipBlendMode
import com.kidgamer0022.supernova.model.ClipItem
import com.kidgamer0022.supernova.model.ClipType
import com.kidgamer0022.supernova.model.ColorGradingSettings
import com.kidgamer0022.supernova.model.EffectType
import com.kidgamer0022.supernova.model.LutPreset
import com.kidgamer0022.supernova.model.NullConfig
import com.kidgamer0022.supernova.model.NullMarkerStyle
import com.kidgamer0022.supernova.model.Project
import com.kidgamer0022.supernova.model.ShapeConfig
import com.kidgamer0022.supernova.model.VideoEffect
import com.kidgamer0022.supernova.ui.theme.studioPalette
import java.util.Locale

fun ClipType.isQuickEditableRigOrGraphic(): Boolean =
    this == ClipType.LIGHT ||
        this == ClipType.NULL_OBJECT ||
        this == ClipType.CAMERA ||
        this == ClipType.SHAPE ||
        this == ClipType.ADJUSTMENT

@Composable
private fun LayerEditDialogShell(
    title: String,
    subtitle: String,
    icon: ImageVector,
    dialogTestTag: String,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = studioPalette()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.darkBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .testTag(dialogTestTag)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("${dialogTestTag}_reset")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset $title",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("${dialogTestTag}_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close $title",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = palette.divider)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }

                HorizontalDivider(color = palette.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${dialogTestTag}_done")
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun NullObjectEditDialog(
    clip: ClipItem,
    project: Project,
    onUpdateNullConfig: (NullConfig) -> Unit,
    onLinkParent: (childId: String, parentId: String?) -> Unit,
    onResetTransform: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val nc = clip.nullConfig ?: NullConfig()
    val attachableChildren = project.tracks
        .flatMap { it.clips }
        .filter { it.id != clip.id && it.type != ClipType.AUDIO }

    LayerEditDialogShell(
        title = "Edit Null Object",
        subtitle = clip.title,
        icon = Icons.Default.ControlCamera,
        dialogTestTag = "null_edit_dialog",
        onReset = {
            onResetTransform()
            onUpdateNullConfig(NullConfig())
        },
        onDismiss = onDismiss
    ) {
        Text("Linked Child Objects", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        if (attachableChildren.isEmpty()) {
            Text(
                "Add a video, text, shape, light, or camera layer to attach it to this Null.",
                color = palette.textMuted,
                fontSize = 11.sp
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(attachableChildren, key = { it.id }) { child ->
                    val attachedHere = child.parentClipId == clip.id
                    Surface(
                        color = if (attachedHere) palette.accentPrimary else palette.cardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (attachedHere) palette.accentPrimary else palette.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onLinkParent(child.id, if (attachedHere) null else clip.id)
                            }
                            .testTag("null_edit_attach_${child.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (attachedHere) Icons.Default.Link else Icons.Default.Add,
                                contentDescription = null,
                                tint = if (attachedHere) palette.onAccentPrimary else palette.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = child.title,
                                color = if (attachedHere) palette.onAccentPrimary else palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Text("Marker Style", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(NullMarkerStyle.entries, key = { it.name }) { style ->
                val sel = style == nc.markerStyle
                Surface(
                    color = if (sel) palette.accentPrimary else palette.cardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onUpdateNullConfig(nc.copy(markerStyle = style)) }
                        .testTag("null_edit_marker_${style.name.lowercase()}")
                ) {
                    Text(
                        text = style.label,
                        color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Guide Color", color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.width(74.dp))
            listOf(0xFFFFFFFFL, 0xFF00E5FFL, 0xFFFFB020L, 0xFF10B981L, 0xFFFF3366L, 0xFFA855F7L).forEach { col ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(
                            width = if (nc.markerColorHex == col) 2.5.dp else 1.dp,
                            color = if (nc.markerColorHex == col) palette.accentPrimary else palette.border,
                            shape = CircleShape
                        )
                        .clickable { onUpdateNullConfig(nc.copy(markerColorHex = col)) }
                )
            }
        }

        HorizontalDivider(color = palette.divider)

        LayerEditSwitchRow("Show Canvas Guide", nc.showGuide) {
            onUpdateNullConfig(nc.copy(showGuide = it))
        }
        LayerEditSwitchRow("Show Parent Link Lines", nc.showLinkLines) {
            onUpdateNullConfig(nc.copy(showLinkLines = it))
        }
        LayerEditSwitchRow("Children Inherit Position", nc.inheritPosition) {
            onUpdateNullConfig(nc.copy(inheritPosition = it))
        }
        LayerEditSwitchRow("Children Inherit Scale", nc.inheritScale) {
            onUpdateNullConfig(nc.copy(inheritScale = it))
        }
        LayerEditSwitchRow("Children Inherit Rotation", nc.inheritRotation) {
            onUpdateNullConfig(nc.copy(inheritRotation = it))
        }

        LayerEditSliderRow(
            label = "Influence",
            value = nc.influence,
            range = 0f..1.5f,
            display = "${(nc.influence * 100).toInt()}%",
            onValueChange = { onUpdateNullConfig(nc.copy(influence = it)) }
        )
        LayerEditSliderRow(
            label = "Anchor X",
            value = nc.anchorOffsetX,
            range = -200f..200f,
            display = "${nc.anchorOffsetX.toInt()}px",
            onValueChange = { onUpdateNullConfig(nc.copy(anchorOffsetX = it)) }
        )
        LayerEditSliderRow(
            label = "Anchor Y",
            value = nc.anchorOffsetY,
            range = -200f..200f,
            display = "${nc.anchorOffsetY.toInt()}px",
            onValueChange = { onUpdateNullConfig(nc.copy(anchorOffsetY = it)) }
        )
    }
}

@Composable
fun CameraRigEditDialog(
    clip: ClipItem,
    onUpdateCameraConfig: (CameraConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cc = clip.cameraConfig ?: CameraConfig()

    LayerEditDialogShell(
        title = "Edit Camera Rig",
        subtitle = clip.title,
        icon = Icons.Default.Videocam,
        dialogTestTag = "camera_edit_dialog",
        onReset = { onUpdateCameraConfig(CameraConfig()) },
        onDismiss = onDismiss
    ) {
        LayerEditSwitchRow("Active Camera", cc.isActive) {
            onUpdateCameraConfig(cc.copy(isActive = it))
        }

        Text("Camera Motion Preset", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CameraMotionPreset.entries, key = { it.name }) { preset ->
                val sel = preset == cc.motionPreset
                Surface(
                    color = if (sel) palette.accentPrimary else palette.cardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onUpdateCameraConfig(cc.copy(motionPreset = preset)) }
                        .testTag("camera_edit_preset_${preset.name.lowercase()}")
                ) {
                    Text(
                        text = preset.label,
                        color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = palette.divider)

        LayerEditSliderRow(
            label = "Zoom",
            value = cc.zoom,
            range = 0.4f..3.0f,
            display = String.format(Locale.US, "%.2fx", cc.zoom),
            onValueChange = { onUpdateCameraConfig(cc.copy(zoom = it)) }
        )
        LayerEditSliderRow(
            label = "Pan X",
            value = cc.panX,
            range = -300f..300f,
            display = "${cc.panX.toInt()}",
            onValueChange = { onUpdateCameraConfig(cc.copy(panX = it)) }
        )
        LayerEditSliderRow(
            label = "Pan Y",
            value = cc.panY,
            range = -300f..300f,
            display = "${cc.panY.toInt()}",
            onValueChange = { onUpdateCameraConfig(cc.copy(panY = it)) }
        )
        LayerEditSliderRow(
            label = "Roll",
            value = cc.rollDegrees,
            range = -45f..45f,
            display = "${cc.rollDegrees.toInt()}°",
            onValueChange = { onUpdateCameraConfig(cc.copy(rollDegrees = it)) }
        )
        LayerEditSliderRow(
            label = "Lens FOV",
            value = cc.fovDegrees,
            range = 24f..110f,
            display = "${cc.fovDegrees.toInt()}°",
            onValueChange = { onUpdateCameraConfig(cc.copy(fovDegrees = it)) }
        )
        LayerEditSliderRow(
            label = "Shake",
            value = cc.handheldShake,
            range = 0f..1f,
            display = "${(cc.handheldShake * 100).toInt()}%",
            onValueChange = { onUpdateCameraConfig(cc.copy(handheldShake = it)) }
        )
        LayerEditSliderRow(
            label = "Vignette",
            value = cc.vignette,
            range = 0f..1f,
            display = "${(cc.vignette * 100).toInt()}%",
            onValueChange = { onUpdateCameraConfig(cc.copy(vignette = it)) }
        )
    }
}

@Composable
fun ShapeLayerEditDialog(
    clip: ClipItem,
    onUpdateShapeConfig: (ShapeConfig) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sc = clip.shapeConfig ?: ShapeConfig()

    LayerEditDialogShell(
        title = "Edit Shape",
        subtitle = clip.title,
        icon = Icons.Default.Category,
        dialogTestTag = "shape_edit_dialog",
        onReset = {
            onUpdateShapeConfig(ShapeConfig(type = sc.type))
            onUpdateBlendMode(ClipBlendMode.NORMAL)
        },
        onDismiss = onDismiss
    ) {
        ShapeOptionsCard(
            shapeConfig = sc,
            blendMode = clip.blendMode,
            onUpdateShapeConfig = onUpdateShapeConfig,
            onUpdateBlendMode = onUpdateBlendMode
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
fun AdjustmentLayerEditDialog(
    clip: ClipItem,
    onUpdateColorGrading: (ColorGradingSettings) -> Unit,
    onUpdateEffects: (List<VideoEffect>) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    onUpdateOpacity: (Float) -> Unit,
    onUpdateColorHex: (Long) -> Unit,
    onOpenFullColorGrading: () -> Unit,
    onOpenEffectsLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cg = clip.colorGrading
    val currentOpacity = clip.baseTransform.opacity.coerceIn(0f, 1f)

    LayerEditDialogShell(
        title = "Edit Adjustment Layer",
        subtitle = clip.title,
        icon = Icons.Default.FilterVintage,
        dialogTestTag = "adjustment_edit_dialog",
        onReset = {
            onUpdateColorGrading(ColorGradingSettings())
            onUpdateEffects(emptyList())
            onUpdateBlendMode(ClipBlendMode.NORMAL)
            onUpdateOpacity(1f)
        },
        onDismiss = onDismiss
    ) {
        Text("Look / LUT Preset", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LutPreset.entries, key = { it.name }) { preset ->
                val sel = preset == cg.lutPreset
                Surface(
                    color = if (sel) palette.accentPrimary else palette.cardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else Color(preset.previewColor).copy(alpha = 0.55f)),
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
            LayerEditSliderRow(
                label = "LUT Mix",
                value = cg.lutIntensity,
                range = 0f..1f,
                display = "${(cg.lutIntensity * 100).toInt()}%",
                onValueChange = { onUpdateColorGrading(cg.copy(lutIntensity = it)) }
            )
        }

        LayerEditSliderRow(
            label = "Strength",
            value = currentOpacity,
            range = 0f..1f,
            display = "${(currentOpacity * 100).toInt()}%",
            onValueChange = onUpdateOpacity
        )

        HorizontalDivider(color = palette.divider)
        Text("Color & Tone Adjustments", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

        LayerEditSliderRow(
            label = "Exposure",
            value = cg.exposure,
            range = -2f..2f,
            display = String.format(Locale.US, "%+.2f", cg.exposure),
            onValueChange = { onUpdateColorGrading(cg.copy(exposure = it)) }
        )
        LayerEditSliderRow(
            label = "Contrast",
            value = cg.contrast,
            range = 0.5f..2.0f,
            display = String.format(Locale.US, "%.2fx", cg.contrast),
            onValueChange = { onUpdateColorGrading(cg.copy(contrast = it)) }
        )
        LayerEditSliderRow(
            label = "Saturation",
            value = cg.saturation,
            range = 0f..2.0f,
            display = "${(cg.saturation * 100).toInt()}%",
            onValueChange = { onUpdateColorGrading(cg.copy(saturation = it)) }
        )
        LayerEditSliderRow(
            label = "Vibrance",
            value = cg.vibrance,
            range = -100f..100f,
            display = "${cg.vibrance.toInt()}",
            onValueChange = { onUpdateColorGrading(cg.copy(vibrance = it)) }
        )
        LayerEditSliderRow(
            label = "Temp",
            value = cg.temperature,
            range = -100f..100f,
            display = "${cg.temperature.toInt()}",
            onValueChange = { onUpdateColorGrading(cg.copy(temperature = it)) }
        )
        LayerEditSliderRow(
            label = "Tint",
            value = cg.tint,
            range = -100f..100f,
            display = "${cg.tint.toInt()}",
            onValueChange = { onUpdateColorGrading(cg.copy(tint = it)) }
        )
        LayerEditSliderRow(
            label = "Highlights",
            value = cg.highlights,
            range = -100f..100f,
            display = "${cg.highlights.toInt()}",
            onValueChange = { onUpdateColorGrading(cg.copy(highlights = it)) }
        )
        LayerEditSliderRow(
            label = "Shadows",
            value = cg.shadows,
            range = -100f..100f,
            display = "${cg.shadows.toInt()}",
            onValueChange = { onUpdateColorGrading(cg.copy(shadows = it)) }
        )
        LayerEditSliderRow(
            label = "Vignette",
            value = cg.vignette,
            range = 0f..100f,
            display = "${cg.vignette.toInt()}%",
            onValueChange = { onUpdateColorGrading(cg.copy(vignette = it)) }
        )

        HorizontalDivider(color = palette.divider)
        Text("Adjustment Layer Effects", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

        val quickEffectTypes = listOf(
            EffectType.GLOW,
            EffectType.CHROMATIC_ABERRATION,
            EffectType.FILM_GRAIN,
            EffectType.SCANLINES,
            EffectType.MOTION_BLUR,
            EffectType.WAVE_WARP,
            EffectType.CAMERA_SHAKE
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickEffectTypes, key = { it.name }) { fxType ->
                val activeFx = clip.effects.firstOrNull { it.type == fxType && it.isEnabled }
                val isOn = activeFx != null
                Surface(
                    color = if (isOn) palette.accentPrimary else palette.cardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isOn) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val next = if (isOn) {
                                clip.effects.filterNot { it.type == fxType }
                            } else {
                                clip.effects + VideoEffect(
                                    type = fxType,
                                    kernel = fxType.toKernel(),
                                    customName = fxType.displayName,
                                    category = fxType.category,
                                    intensity = 0.5f,
                                    isEnabled = true
                                )
                            }
                            onUpdateEffects(next)
                        }
                        .testTag("adj_fx_toggle_${fxType.name.lowercase()}")
                ) {
                    Text(
                        text = fxType.displayName,
                        color = if (isOn) palette.onAccentPrimary else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        clip.effects.filter { it.isEnabled }.forEach { fx ->
            LayerEditSliderRow(
                label = (fx.customName?.ifBlank { null } ?: fx.type.displayName).take(10),
                value = fx.intensity,
                range = 0f..1.5f,
                display = "${(fx.intensity * 100).toInt()}%",
                onValueChange = { newVal ->
                    onUpdateEffects(
                        clip.effects.map { item ->
                            if (item.id == fx.id) item.copy(intensity = newVal) else item
                        }
                    )
                }
            )
        }

        HorizontalDivider(color = palette.divider)
        Text("Blend Mode & Tint Wash", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Wash Tint", color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.width(66.dp))
            listOf(0xFF00E5FFL, 0xFFFFB020L, 0xFFFF3366L, 0xFFA855F7L, 0xFF10E878L, 0xFFFFFFFFL).forEach { col ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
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
                Text("Color Curves", color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                Text("All Effects", color = palette.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LayerEditSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textSecondary, fontSize = 12.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccentPrimary,
                checkedTrackColor = palette.accentPrimary,
                uncheckedThumbColor = palette.textMuted,
                uncheckedTrackColor = palette.surface
            )
        )
    }
}

@Composable
private fun LayerEditSliderRow(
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
            .heightIn(min = 38.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 11.sp,
            modifier = Modifier.width(62.dp)
        )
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
            text = display,
            color = palette.accentPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(46.dp)
        )
    }
}
