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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kidgamer0022.VEXORA1.vfx.pro.R
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CanvasSnapHelper
import com.kidgamer0022.VEXORA1.vfx.pro.model.AspectRatio
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.FrameRate
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectVideoSettingsDialog(
    project: Project,
    onApply: (ExportResolution, FrameRate, AspectRatio, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val uiConfig = studioUiConfig()

    var selectedResolution by remember(project.id) { mutableStateOf(project.resolution) }
    var selectedFrameRate by remember(project.id) { mutableStateOf(project.frameRate) }
    var selectedAspectRatio by remember(project.id) { mutableStateOf(project.aspectRatio) }
    var selectedBgColorHex by remember(project.id) { mutableStateOf(project.previewBgColorHex) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .clip(uiConfig.cardShape)
                .testTag("project_video_settings_dialog"),
            color = palette.surface,
            shape = uiConfig.cardShape,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.video_settings_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.video_settings_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("video_settings_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Video Settings",
                            tint = palette.textSecondary
                        )
                    }
                }

                HorizontalDivider(color = palette.divider)

                Text(
                    text = stringResource(R.string.video_settings_resolution),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExportResolution.entries.forEach { res ->
                        val selected = selectedResolution == res
                        Surface(
                            color = if (selected) palette.accentContainer else palette.surfaceVariant,
                            shape = uiConfig.chipShape,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) palette.accentPrimary else palette.border
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(uiConfig.chipShape)
                                .clickable { selectedResolution = res }
                                .testTag("video_settings_res_${res.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = res.label,
                                    color = if (selected) palette.onAccentContainer else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${res.width}×${res.height}",
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.video_settings_frame_rate),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrameRate.entries.forEach { fps ->
                        val selected = selectedFrameRate == fps
                        Surface(
                            color = if (selected) palette.accentContainer else palette.surfaceVariant,
                            shape = uiConfig.chipShape,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) palette.accentPrimary else palette.border
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(uiConfig.chipShape)
                                .clickable { selectedFrameRate = fps }
                                .testTag("video_settings_fps_${fps.fps}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${fps.fps} FPS",
                                    color = if (selected) palette.onAccentContainer else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = fps.label.substringAfter("(").substringBefore(")"),
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.video_settings_aspect_ratio),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AspectRatio.entries.forEach { ratio ->
                        val selected = selectedAspectRatio == ratio
                        Surface(
                            color = if (selected) palette.accentContainer else palette.surfaceVariant,
                            shape = uiConfig.chipShape,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) palette.accentPrimary else palette.border
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(uiConfig.chipShape)
                                .clickable { selectedAspectRatio = ratio }
                                .testTag("video_settings_ratio_${ratio.ratioText.replace(":", "_")}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ratio.ratioText,
                                    color = if (selected) palette.onAccentContainer else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ratio.useCase.substringBefore(" /"),
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.video_settings_background),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CanvasSnapHelper.PRESET_BACKGROUND_COLORS.forEach { (label, hex) ->
                        val selected = selectedBgColorHex == hex
                        Surface(
                            color = if (selected) palette.accentContainer else palette.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) palette.accentPrimary else palette.border
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedBgColorHex = hex }
                                .testTag("video_settings_bg_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (hex != null) Color(hex) else palette.border)
                                        .border(1.dp, palette.border, CircleShape)
                                )
                                Text(
                                    text = label,
                                    color = palette.textPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, palette.border),
                        shape = uiConfig.buttonShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("video_settings_cancel_button")
                    ) {
                        Text("Cancel", color = palette.textSecondary, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            onApply(
                                selectedResolution,
                                selectedFrameRate,
                                selectedAspectRatio,
                                selectedBgColorHex
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = uiConfig.buttonShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("video_settings_apply_button")
                    ) {
                        Text(
                            text = stringResource(R.string.video_settings_apply),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
