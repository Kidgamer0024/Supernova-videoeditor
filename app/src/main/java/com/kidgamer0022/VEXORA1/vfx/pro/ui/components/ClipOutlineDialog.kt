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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BorderOuter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kidgamer0022.VEXORA1.vfx.pro.R
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipOutlineConfig
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig
import kotlin.math.roundToInt

private val OUTLINE_COLOR_SWATCHES = listOf(
    "White" to 0xFFFFFFFFL,
    "Black" to 0xFF000000L,
    "Cyan" to 0xFF00E5FFL,
    "Pink" to 0xFFFF2E93L,
    "Yellow" to 0xFFFFD600L,
    "Red" to 0xFFFF3B30L,
    "Lime" to 0xFF00E676L,
    "Blue" to 0xFF2979FFL,
    "Purple" to 0xFFAA00FFL,
    "Orange" to 0xFFFF6D00L
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClipOutlineDialog(
    clip: ClipItem,
    onApply: (ClipOutlineConfig?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val uiConfig = studioUiConfig()
    val initial = clip.outlineConfig ?: ClipOutlineConfig(enabled = true)

    var enabled by remember(clip.id) { mutableStateOf(clip.outlineConfig?.enabled ?: true) }
    var colorHex by remember(clip.id) { mutableLongStateOf(initial.colorHex) }
    var widthDp by remember(clip.id) { mutableFloatStateOf(initial.widthDp.coerceIn(1f, 24f)) }
    var opacity by remember(clip.id) { mutableFloatStateOf(initial.opacity.coerceIn(0.05f, 1f)) }
    var cornerRadiusDp by remember(clip.id) { mutableFloatStateOf(initial.cornerRadiusDp.coerceIn(0f, 64f)) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clip(uiConfig.cardShape)
                .testTag("clip_outline_dialog"),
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
                            imageVector = Icons.Default.BorderOuter,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.clip_outline_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = clip.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clip_outline_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Outline Dialog",
                            tint = palette.textSecondary
                        )
                    }
                }

                HorizontalDivider(color = palette.divider)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.clip_outline_enable),
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onAccentPrimary,
                            checkedTrackColor = palette.accentPrimary
                        ),
                        modifier = Modifier.testTag("clip_outline_enable_switch")
                    )
                }

                // Live miniature outline preview
                Surface(
                    color = palette.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(cornerRadiusDp.dp.coerceAtMost(20.dp)))
                                .background(palette.cardBg)
                                .then(
                                    if (enabled) {
                                        Modifier.border(
                                            width = widthDp.dp.coerceAtMost(12.dp),
                                            color = Color(colorHex).copy(alpha = opacity),
                                            shape = RoundedCornerShape(cornerRadiusDp.dp.coerceAtMost(20.dp))
                                        )
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (enabled) "${widthDp.roundToInt()}dp • ${(opacity * 100).roundToInt()}%" else "Outline Off",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.clip_outline_color),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OUTLINE_COLOR_SWATCHES.forEach { (label, hex) ->
                        val selected = colorHex == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    colorHex = hex
                                    enabled = true
                                }
                                .semantics { contentDescription = "Outline color $label" }
                                .testTag("clip_outline_color_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 32.dp else 26.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) palette.accentPrimary else palette.border,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                OutlineSliderRow(
                    label = stringResource(R.string.clip_outline_width),
                    valueText = "${widthDp.roundToInt()} dp",
                    value = widthDp,
                    valueRange = 1f..24f,
                    onValueChange = {
                        widthDp = it
                        enabled = true
                    },
                    tag = "clip_outline_width_slider"
                )

                OutlineSliderRow(
                    label = stringResource(R.string.clip_outline_opacity),
                    valueText = "${(opacity * 100).roundToInt()}%",
                    value = opacity,
                    valueRange = 0.05f..1f,
                    onValueChange = {
                        opacity = it
                        enabled = true
                    },
                    tag = "clip_outline_opacity_slider"
                )

                OutlineSliderRow(
                    label = stringResource(R.string.clip_outline_radius),
                    valueText = "${cornerRadiusDp.roundToInt()} dp",
                    value = cornerRadiusDp,
                    valueRange = 0f..64f,
                    onValueChange = {
                        cornerRadiusDp = it
                        enabled = true
                    },
                    tag = "clip_outline_radius_slider"
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onApply(null)
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, palette.border),
                        shape = uiConfig.buttonShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clip_outline_remove_button")
                    ) {
                        Text(
                            text = stringResource(R.string.clip_outline_remove),
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = {
                            onApply(
                                ClipOutlineConfig(
                                    enabled = enabled,
                                    colorHex = colorHex,
                                    widthDp = widthDp,
                                    opacity = opacity,
                                    cornerRadiusDp = cornerRadiusDp
                                )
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
                            .testTag("clip_outline_apply_button")
                    ) {
                        Text(
                            text = stringResource(R.string.clip_outline_apply),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlineSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    val palette = studioPalette()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}
