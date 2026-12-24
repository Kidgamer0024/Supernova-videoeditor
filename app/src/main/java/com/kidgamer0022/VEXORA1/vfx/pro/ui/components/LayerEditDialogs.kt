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
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraMotionPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipBlendMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.LutPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.NullConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.NullMarkerStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.ShapeConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

fun ClipType.isQuickEditableRigOrGraphic(): Boolean =
    this == ClipType.LIGHT ||
        this == ClipType.NULL_OBJECT ||
        this == ClipType.CAMERA ||
        this == ClipType.SHAPE ||
        this == ClipType.ADJUSTMENT ||
        this == ClipType.GRADIENT

fun ClipItem.isQuickEditableLayer(): Boolean =
    type.isQuickEditableRigOrGraphic() || isAnimatedBackgroundClip()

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
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleParamKeyframe: ((String, Float) -> Unit)? = null
) {
    val palette = studioPalette()
    val rawNc = clip.nullConfig ?: NullConfig()
    val nc = clip.evaluateNullAt(clip.startTimeMs + clipLocalMs) ?: rawNc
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
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "null_influence", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("null_influence", nc.influence) } },
            kfTestTag = "null_kf_influence",
            onValueChange = { onUpdateNullConfig(nc.copy(influence = it)) }
        )
        LayerEditSliderRow(
            label = "Anchor X",
            value = nc.anchorOffsetX,
            range = -200f..200f,
            display = "${nc.anchorOffsetX.toInt()}px",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "null_anchorX", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("null_anchorX", nc.anchorOffsetX) } },
            kfTestTag = "null_kf_anchor_x",
            onValueChange = { onUpdateNullConfig(nc.copy(anchorOffsetX = it)) }
        )
        LayerEditSliderRow(
            label = "Anchor Y",
            value = nc.anchorOffsetY,
            range = -200f..200f,
            display = "${nc.anchorOffsetY.toInt()}px",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "null_anchorY", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("null_anchorY", nc.anchorOffsetY) } },
            kfTestTag = "null_kf_anchor_y",
            onValueChange = { onUpdateNullConfig(nc.copy(anchorOffsetY = it)) }
        )
    }
}

@Composable
fun CameraRigEditDialog(
    clip: ClipItem,
    onUpdateCameraConfig: (CameraConfig) -> Unit,
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleParamKeyframe: ((String, Float) -> Unit)? = null
) {
    val palette = studioPalette()
    val rawCc = clip.cameraConfig ?: CameraConfig()
    val cc = clip.evaluateCameraAt(clip.startTimeMs + clipLocalMs) ?: rawCc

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
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_zoom", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_zoom", cc.zoom) } },
            kfTestTag = "camera_kf_zoom",
            onValueChange = { onUpdateCameraConfig(cc.copy(zoom = it)) }
        )
        LayerEditSliderRow(
            label = "Pan X",
            value = cc.panX,
            range = -300f..300f,
            display = "${cc.panX.toInt()}",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_panX", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_panX", cc.panX) } },
            kfTestTag = "camera_kf_pan_x",
            onValueChange = { onUpdateCameraConfig(cc.copy(panX = it)) }
        )
        LayerEditSliderRow(
            label = "Pan Y",
            value = cc.panY,
            range = -300f..300f,
            display = "${cc.panY.toInt()}",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_panY", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_panY", cc.panY) } },
            kfTestTag = "camera_kf_pan_y",
            onValueChange = { onUpdateCameraConfig(cc.copy(panY = it)) }
        )
        LayerEditSliderRow(
            label = "Roll",
            value = cc.rollDegrees,
            range = -45f..45f,
            display = "${cc.rollDegrees.toInt()}°",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_roll", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_roll", cc.rollDegrees) } },
            kfTestTag = "camera_kf_roll",
            onValueChange = { onUpdateCameraConfig(cc.copy(rollDegrees = it)) }
        )
        LayerEditSliderRow(
            label = "Lens FOV",
            value = cc.fovDegrees,
            range = 24f..110f,
            display = "${cc.fovDegrees.toInt()}°",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_fov", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_fov", cc.fovDegrees) } },
            kfTestTag = "camera_kf_fov",
            onValueChange = { onUpdateCameraConfig(cc.copy(fovDegrees = it)) }
        )
        LayerEditSliderRow(
            label = "Shake",
            value = cc.handheldShake,
            range = 0f..1f,
            display = "${(cc.handheldShake * 100).toInt()}%",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_shake", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_shake", cc.handheldShake) } },
            kfTestTag = "camera_kf_shake",
            onValueChange = { onUpdateCameraConfig(cc.copy(handheldShake = it)) }
        )
        LayerEditSliderRow(
            label = "Vignette",
            value = cc.vignette,
            range = 0f..1f,
            display = "${(cc.vignette * 100).toInt()}%",
            hasKeyframe = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(clip.elementParamKeyframes, "cam_vignette", clipLocalMs),
            onToggleKeyframe = onToggleParamKeyframe?.let { fn -> { fn("cam_vignette", cc.vignette) } },
            kfTestTag = "camera_kf_vignette",
            onValueChange = { onUpdateCameraConfig(cc.copy(vignette = it)) }
        )
    }
}

@Composable
fun ShapeLayerEditDialog(
    clip: ClipItem,
    onUpdateShapeConfig: (ShapeConfig) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleParamKeyframe: ((String, Float) -> Unit)? = null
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
            onUpdateBlendMode = onUpdateBlendMode,
            elementParamKeyframes = clip.elementParamKeyframes,
            clipLocalMs = clipLocalMs,
            onToggleParamKeyframe = onToggleParamKeyframe
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
fun GradientLayerEditDialog(
    clip: ClipItem,
    onUpdateGradientConfig: (com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig) -> Unit,
    onUpdateBlendMode: (ClipBlendMode) -> Unit,
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleParamKeyframe: ((String, Float) -> Unit)? = null
) {
    val gc = clip.gradientConfig ?: com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig()
    LayerEditDialogShell(
        title = "Edit Gradient",
        subtitle = clip.title,
        icon = Icons.Default.AutoAwesome,
        dialogTestTag = "gradient_edit_dialog",
        onReset = {
            onUpdateGradientConfig(com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig())
            onUpdateBlendMode(ClipBlendMode.NORMAL)
        },
        onDismiss = onDismiss
    ) {
        GradientOptionsCard(
            gradientConfig = gc,
            blendMode = clip.blendMode,
            onUpdateGradientConfig = onUpdateGradientConfig,
            onUpdateBlendMode = onUpdateBlendMode,
            elementParamKeyframes = clip.elementParamKeyframes,
            clipLocalMs = clipLocalMs,
            onToggleParamKeyframe = onToggleParamKeyframe
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
fun AnimatedBgLayerEditDialog(
    clip: ClipItem,
    onSaveAnimatedBg: (ClipItem) -> Unit,
    onDismiss: () -> Unit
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
                .fillMaxWidth(0.95f)
                .heightIn(max = 660.dp)
                .testTag("animated_bg_edit_dialog")
        ) {
            AnimatedBackgroundsMenu(
                currentTimeMs = clip.startTimeMs,
                initialClip = clip,
                confirmLabel = "Save Background",
                onCancel = onDismiss,
                onAddAnimatedBgClip = { updated ->
                    onSaveAnimatedBg(updated)
                    onDismiss()
                }
            )
        }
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
    onDismiss: () -> Unit,
    clipLocalMs: Long = 0L,
    onToggleEffectOptionKeyframe: ((String, String) -> Unit)? = null,
    onToggleAllEffectKeyframes: ((String) -> Unit)? = null
) {
    AdjustmentLayerAdvancedDialogContent(
        clip = clip,
        onUpdateColorGrading = onUpdateColorGrading,
        onUpdateEffects = onUpdateEffects,
        onUpdateBlendMode = onUpdateBlendMode,
        onUpdateOpacity = onUpdateOpacity,
        onUpdateColorHex = onUpdateColorHex,
        onOpenFullColorGrading = onOpenFullColorGrading,
        onOpenEffectsLibrary = onOpenEffectsLibrary,
        onDismiss = onDismiss,
        clipLocalMs = clipLocalMs,
        onToggleEffectOptionKeyframe = onToggleEffectOptionKeyframe,
        onToggleAllEffectKeyframes = onToggleAllEffectKeyframes
    )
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
        if (onToggleKeyframe != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (hasKeyframe) palette.accentTertiary.copy(alpha = 0.22f) else palette.cardBg,
                border = BorderStroke(1.dp, if (hasKeyframe) palette.accentTertiary else palette.border),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onToggleKeyframe() }
                    .let { m -> if (kfTestTag != null) m.testTag(kfTestTag) else m }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "◆",
                        color = if (hasKeyframe) palette.accentTertiary else palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
