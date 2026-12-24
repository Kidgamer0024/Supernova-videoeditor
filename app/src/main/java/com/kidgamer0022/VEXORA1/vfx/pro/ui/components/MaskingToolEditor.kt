package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Polyline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskShapeType
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskVertex
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MaskingToolEditor(
    clip: ClipItem?,
    currentTimeMs: Long,
    selectedMaskId: String? = null,
    isMaskCanvasDragEnabled: Boolean = true,
    onSelectMask: (String?) -> Unit = {},
    onToggleCanvasDragMode: (Boolean) -> Unit = {},
    onAddMask: (MaskConfig) -> Unit,
    onUpdateMask: (MaskConfig) -> Unit,
    onDeleteMask: (String) -> Unit,
    onToggleMaskKeyframe: (String) -> Unit,
    onOpenTimeline: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()

    if (clip == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.darkBg)
                .padding(16.dp)
                .testTag("mask_empty_clip_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select a visual clip to mask",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Choose a video, image, shape, or text layer on the timeline to apply shape cutouts, feathering, and keyframes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
                if (onOpenTimeline != null) {
                    Button(
                        onClick = onOpenTimeline,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("mask_go_to_timeline_button")
                    ) {
                        Text("Back to Timeline", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    var localSelectedMaskId by remember(clip.id) {
        mutableStateOf(selectedMaskId ?: clip.masks.firstOrNull()?.id)
    }
    LaunchedEffect(selectedMaskId, clip.masks) {
        val candidate = selectedMaskId ?: localSelectedMaskId
        if (candidate == null || clip.masks.none { it.id == candidate }) {
            localSelectedMaskId = clip.masks.firstOrNull()?.id
        } else {
            localSelectedMaskId = candidate
        }
    }

    val selectedMask = clip.masks.find { it.id == localSelectedMaskId } ?: clip.masks.firstOrNull()
    val relTime = (currentTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs)
    val hasMaskKeyframe = selectedMask?.keyframes?.any { kotlin.math.abs(it.timeMs - relTime) <= 80L } == true

    fun createMaskWithShape(shape: MaskShapeType) {
        val newMask = MaskConfig(
            name = "Mask ${clip.masks.size + 1}",
            shapeType = shape,
            featherPx = if (shape == MaskShapeType.RADIAL_VIGNETTE || shape == MaskShapeType.LINEAR_SPLIT) 18f else 0f
        )
        onAddMask(newMask)
        localSelectedMaskId = newMask.id
        onSelectMask(newMask.id)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.darkBg)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("masking_tool_editor")
    ) {
        // Top Header Row: Title, Keyframe toggle, Canvas Touch Mode, + Add Mask
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Masks (${clip.masks.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (selectedMask != null) {
                    Surface(
                        color = if (hasMaskKeyframe) palette.accentPrimary else palette.accentContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.accentPrimary),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { onToggleMaskKeyframe(selectedMask.id) }
                            .testTag("mask_keyframe_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Diamond,
                                contentDescription = "Toggle Mask Keyframe",
                                tint = if (hasMaskKeyframe) palette.onAccentPrimary else palette.onAccentContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (hasMaskKeyframe) "KF ●" else "+ KF",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasMaskKeyframe) palette.onAccentPrimary else palette.onAccentContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = if (isMaskCanvasDragEnabled) palette.accentContainer else palette.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isMaskCanvasDragEnabled) palette.accentPrimary else palette.border
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) {
                                onToggleCanvasDragMode(!isMaskCanvasDragEnabled)
                            }
                            .testTag("mask_canvas_drag_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PanTool,
                                contentDescription = "Toggle Canvas Drag Target",
                                tint = if (isMaskCanvasDragEnabled) palette.accentPrimary else palette.textMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isMaskCanvasDragEnabled) "Drag: Mask" else "Drag: Clip",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMaskCanvasDragEnabled) palette.onAccentContainer else palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Surface(
                color = palette.accentContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.accentPrimary),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) {
                        createMaskWithShape(MaskShapeType.RECTANGLE)
                    }
                    .testTag("add_mask_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Mask",
                        tint = palette.onAccentContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Add Mask",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAccentContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (clip.masks.isEmpty()) {
            Surface(
                color = palette.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No masks on '${clip.title.ifBlank { clip.type.label }}'",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Pick a shape preset below to cut out, vignette, split-screen, or draw a custom polygon mask.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MaskShapeType.entries.forEach { shape ->
                            Surface(
                                color = palette.cardBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Button) {
                                        createMaskWithShape(shape)
                                    }
                                    .testTag("quick_add_mask_${shape.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = shapeIconFor(shape),
                                        contentDescription = shape.displayName,
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = shape.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedMask != null) {
            // Mask List Chips (Select + Enable/Disable Eye Toggle)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(clip.masks, key = { it.id }) { mask ->
                    val isSel = mask.id == selectedMask.id
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                if (isSel) palette.accentPrimary else palette.border,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable(role = Role.Tab) {
                                localSelectedMaskId = mask.id
                                onSelectMask(mask.id)
                            }
                            .testTag("mask_chip_${mask.name.lowercase().replace(' ', '_')}"),
                        color = if (isSel) palette.accentContainer else palette.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = mask.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) palette.onAccentContainer else palette.textPrimary,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                            if (mask.isAnimated) {
                                Icon(
                                    imageVector = Icons.Default.Timeline,
                                    contentDescription = "Animated",
                                    tint = palette.accentPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        onUpdateMask(mask.copy(isEnabled = !mask.isEnabled))
                                    }
                                    .padding(6.dp)
                                    .testTag("mask_visibility_toggle_${mask.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (mask.isEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (mask.isEnabled) "Disable Mask" else "Enable Mask",
                                    tint = if (mask.isEnabled) palette.accentPrimary else palette.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Shape Type Selector Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(MaskShapeType.entries, key = { it.name }) { shapeType ->
                    val isSel = shapeType == selectedMask.shapeType
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                if (isSel) palette.accentPrimary else palette.border,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable(role = Role.Button) {
                                onUpdateMask(selectedMask.copy(shapeType = shapeType))
                            }
                            .testTag("mask_shape_${shapeType.name.lowercase()}"),
                        color = if (isSel) palette.accentContainer else palette.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = shapeIconFor(shapeType),
                                contentDescription = null,
                                tint = if (isSel) palette.onAccentContainer else palette.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = shapeType.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) palette.onAccentContainer else palette.textSecondary,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            var selectedVertexIndex by remember(selectedMask.id) { mutableIntStateOf(0) }
            val safeVertexIdx = selectedVertexIndex.coerceIn(0, (selectedMask.vertices.size - 1).coerceAtLeast(0))

            // Controls: Invert Toggle, Reset, Delete, Feather, Position, Width/Height, Corner Radius, Expand, Opacity, Border, Polygon Vertices
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Switch(
                                checked = selectedMask.isInverted,
                                onCheckedChange = { onUpdateMask(selectedMask.copy(isInverted = it)) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = palette.onAccentPrimary,
                                    checkedTrackColor = palette.accentPrimary,
                                    uncheckedThumbColor = palette.textMuted,
                                    uncheckedTrackColor = palette.surface
                                ),
                                modifier = Modifier.testTag("mask_invert_switch")
                            )
                            Text(
                                text = "Invert Mask",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onUpdateMask(
                                        selectedMask.copy(
                                            positionX = 0f,
                                            positionY = 0f,
                                            scaleX = 1f,
                                            scaleY = 1f,
                                            rotation = 0f,
                                            aspectWidth = 1f,
                                            aspectHeight = 1f,
                                            expansion = 0f,
                                            featherPx = 0f,
                                            opacity = 1f
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("reset_mask_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset Mask Transform",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteMask(selectedMask.id) },
                                modifier = Modifier.testTag("delete_mask_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Mask",
                                    tint = palette.danger,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Feathering Slider
                item {
                    MaskSliderRow(
                        label = "Feather",
                        value = selectedMask.featherPx.coerceIn(0f, 80f),
                        valueRange = 0f..80f,
                        unit = "px",
                        onValueChange = { onUpdateMask(selectedMask.copy(featherPx = it)) }
                    )
                }

                // Mask Scale
                item {
                    MaskSliderRow(
                        label = "Scale",
                        value = selectedMask.scaleX.coerceIn(0.15f, 3.0f),
                        valueRange = 0.15f..3.0f,
                        unit = "x",
                        onValueChange = { onUpdateMask(selectedMask.copy(scaleX = it, scaleY = it)) }
                    )
                }

                // Mask Offset X & Y
                item {
                    MaskSliderRow(
                        label = "Pos X",
                        value = selectedMask.positionX.coerceIn(-350f, 350f),
                        valueRange = -350f..350f,
                        unit = "px",
                        onValueChange = { onUpdateMask(selectedMask.copy(positionX = it)) }
                    )
                }
                item {
                    MaskSliderRow(
                        label = "Pos Y",
                        value = selectedMask.positionY.coerceIn(-450f, 450f),
                        valueRange = -450f..450f,
                        unit = "px",
                        onValueChange = { onUpdateMask(selectedMask.copy(positionY = it)) }
                    )
                }

                // Aspect Width & Height
                if (selectedMask.shapeType != MaskShapeType.CIRCLE &&
                    selectedMask.shapeType != MaskShapeType.LINEAR_SPLIT &&
                    selectedMask.shapeType != MaskShapeType.FREEFORM_POLYGON
                ) {
                    item {
                        MaskSliderRow(
                            label = "Width",
                            value = selectedMask.aspectWidth.coerceIn(0.25f, 2.5f),
                            valueRange = 0.25f..2.5f,
                            unit = "x",
                            onValueChange = { onUpdateMask(selectedMask.copy(aspectWidth = it)) }
                        )
                    }
                    item {
                        MaskSliderRow(
                            label = "Height",
                            value = selectedMask.aspectHeight.coerceIn(0.25f, 2.5f),
                            valueRange = 0.25f..2.5f,
                            unit = "x",
                            onValueChange = { onUpdateMask(selectedMask.copy(aspectHeight = it)) }
                        )
                    }
                }

                // Corner Radius for Rectangle mask
                if (selectedMask.shapeType == MaskShapeType.RECTANGLE) {
                    item {
                        MaskSliderRow(
                            label = "Corner",
                            value = selectedMask.cornerRadiusPx.coerceIn(0f, 160f),
                            valueRange = 0f..160f,
                            unit = "px",
                            onValueChange = { onUpdateMask(selectedMask.copy(cornerRadiusPx = it)) }
                        )
                    }
                }

                // Expansion Slider
                if (selectedMask.shapeType != MaskShapeType.FREEFORM_POLYGON) {
                    item {
                        MaskSliderRow(
                            label = if (selectedMask.shapeType == MaskShapeType.LINEAR_SPLIT) "Split" else "Expand",
                            value = selectedMask.expansion.coerceIn(-120f, 120f),
                            valueRange = -120f..120f,
                            unit = "px",
                            onValueChange = { onUpdateMask(selectedMask.copy(expansion = it)) }
                        )
                    }
                }

                // Opacity Slider
                item {
                    MaskSliderRow(
                        label = "Opacity",
                        value = (selectedMask.opacity * 100f).coerceIn(0f, 100f),
                        valueRange = 0f..100f,
                        unit = "%",
                        onValueChange = { onUpdateMask(selectedMask.copy(opacity = (it / 100f).coerceIn(0f, 1f))) }
                    )
                }

                // Border Width & Color Swatches
                item {
                    MaskSliderRow(
                        label = "Border",
                        value = selectedMask.borderWidthPx.coerceIn(0f, 24f),
                        valueRange = 0f..24f,
                        unit = "px",
                        onValueChange = { onUpdateMask(selectedMask.copy(borderWidthPx = it)) }
                    )
                }

                item {
                    val borderSwatches = listOf(0xFFFFFFFFL, 0xFF00E5FFL, 0xFFFFB020L, 0xFF10E878L, 0xFFFF4D6DL, 0xFF000000L)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Stroke",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.width(65.dp)
                        )
                        borderSwatches.forEach { hex ->
                            val selectedColor = selectedMask.borderColorHex == hex
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        onUpdateMask(selectedMask.copy(borderColorHex = hex))
                                    }
                                    .padding(6.dp)
                                    .testTag("mask_border_color_${hex.toString(16)}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selectedColor) 2.5.dp else 1.dp,
                                            color = if (selectedColor) palette.accentPrimary else palette.border,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Mask Rotation
                item {
                    MaskSliderRow(
                        label = "Rotation",
                        value = selectedMask.rotation.coerceIn(-180f, 180f),
                        valueRange = -180f..180f,
                        unit = "°",
                        onValueChange = { onUpdateMask(selectedMask.copy(rotation = it)) }
                    )
                }

                // Custom Polygon Vertex Editor
                if (selectedMask.shapeType == MaskShapeType.FREEFORM_POLYGON) {
                    item {
                        Surface(
                            color = palette.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Polygon Points (${selectedMask.vertices.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (selectedMask.vertices.size > 3) {
                                            OutlinedButton(
                                                onClick = {
                                                    val updatedVerts = selectedMask.vertices.toMutableList().apply {
                                                        removeAt(safeVertexIdx)
                                                    }
                                                    selectedVertexIndex = safeVertexIdx.coerceAtMost(updatedVerts.lastIndex)
                                                    onUpdateMask(selectedMask.copy(vertices = updatedVerts))
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.testTag("mask_remove_vertex_btn")
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Remove Point", modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Remove", fontSize = 10.sp)
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                val prev = selectedMask.vertices.getOrNull(safeVertexIdx)
                                                val next = selectedMask.vertices.getOrNull((safeVertexIdx + 1) % selectedMask.vertices.size.coerceAtLeast(1))
                                                val newVertex = if (prev != null && next != null) {
                                                    MaskVertex(
                                                        x = ((prev.x + next.x) * 0.5f).coerceIn(-300f, 300f),
                                                        y = ((prev.y + next.y) * 0.5f).coerceIn(-400f, 400f)
                                                    )
                                                } else {
                                                    MaskVertex(x = 20f, y = 20f)
                                                }
                                                val insertIdx = (safeVertexIdx + 1).coerceIn(0, selectedMask.vertices.size)
                                                val updatedVerts = selectedMask.vertices.toMutableList().apply {
                                                    add(insertIdx, newVertex)
                                                }
                                                selectedVertexIndex = insertIdx
                                                onUpdateMask(selectedMask.copy(vertices = updatedVerts))
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.accentContainer,
                                                contentColor = palette.onAccentContainer
                                            ),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("mask_add_vertex_btn")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Add Point", modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Add Point", fontSize = 10.sp)
                                        }
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    itemsIndexed(selectedMask.vertices) { idx, _ ->
                                        val isPtSel = idx == safeVertexIdx
                                        Surface(
                                            color = if (isPtSel) palette.accentContainer else palette.cardBg,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, if (isPtSel) palette.accentPrimary else palette.border),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable(role = Role.Tab) { selectedVertexIndex = idx }
                                        ) {
                                            Text(
                                                text = "P${idx + 1}",
                                                color = if (isPtSel) palette.onAccentContainer else palette.textPrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                selectedMask.vertices.getOrNull(safeVertexIdx)?.let { activeVertex ->
                                    MaskSliderRow(
                                        label = "P${safeVertexIdx + 1} X",
                                        value = activeVertex.x.coerceIn(-300f, 300f),
                                        valueRange = -300f..300f,
                                        unit = "px",
                                        onValueChange = { newX ->
                                            val updated = selectedMask.vertices.mapIndexed { idx, v ->
                                                if (idx == safeVertexIdx) v.copy(x = newX) else v
                                            }
                                            onUpdateMask(selectedMask.copy(vertices = updated))
                                        }
                                    )
                                    MaskSliderRow(
                                        label = "P${safeVertexIdx + 1} Y",
                                        value = activeVertex.y.coerceIn(-400f, 400f),
                                        valueRange = -400f..400f,
                                        unit = "px",
                                        onValueChange = { newY ->
                                            val updated = selectedMask.vertices.mapIndexed { idx, v ->
                                                if (idx == safeVertexIdx) v.copy(y = newY) else v
                                            }
                                            onUpdateMask(selectedMask.copy(vertices = updated))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shapeIconFor(shapeType: MaskShapeType) = when (shapeType) {
    MaskShapeType.RECTANGLE -> Icons.Default.CropSquare
    MaskShapeType.CIRCLE,
    MaskShapeType.ELLIPSE,
    MaskShapeType.RADIAL_VIGNETTE -> Icons.Default.RadioButtonUnchecked
    else -> Icons.Default.Polyline
}

@Composable
private fun MaskSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            modifier = Modifier.width(65.dp),
            fontSize = 11.sp
        )
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier.weight(1f)
        )
        val formatted = if (unit == "x") {
            String.format(Locale.US, "%.2fx", value)
        } else {
            "${value.toInt()}$unit"
        }
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelSmall,
            color = palette.accentPrimary,
            modifier = Modifier.width(46.dp),
            fontSize = 11.sp
        )
    }
}
