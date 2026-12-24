package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kidgamer0022.VEXORA1.vfx.pro.model.TextFontChoice
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.CustomUiStyleDefinition
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Curated list of theme font options (reusing locally bundled fonts from res/font/).
 */
val CuratedThemeFonts: List<Pair<String, String>> = listOf(
    "STYLE_DEFAULT" to "Default",
    TextFontChoice.INTER.name to "Inter",
    TextFontChoice.POPPINS.name to "Poppins",
    TextFontChoice.DM_SANS.name to "DM Sans",
    TextFontChoice.PLUS_JAKARTA_SANS.name to "Jakarta",
    TextFontChoice.SPACE_MONO.name to "Space Mono",
    TextFontChoice.JETBRAINS_MONO.name to "JetBrains",
    TextFontChoice.ORBITRON.name to "Orbitron",
    TextFontChoice.SYNE.name to "Syne",
    TextFontChoice.CHAKRA_PETCH.name to "Chakra",
    TextFontChoice.OSWALD.name to "Oswald",
    TextFontChoice.BEBAS_NEUE.name to "Bebas Neue",
    TextFontChoice.CINZEL.name to "Cinzel",
    TextFontChoice.PLAYFAIR_DISPLAY.name to "Playfair",
    TextFontChoice.MERRIWEATHER.name to "Merriweather",
    TextFontChoice.DM_SERIF_DISPLAY.name to "DM Serif",
    TextFontChoice.ROBOTO_MONO.name to "Roboto Mono",
    TextFontChoice.CAVEAT.name to "Caveat",
    TextFontChoice.RIGHTEOUS.name to "Righteous"
)

fun resolveThemeFontFamily(fontKey: String?): FontFamily? {
    if (fontKey.isNullOrBlank() || fontKey == "STYLE_DEFAULT") return null
    val choice = runCatching { TextFontChoice.valueOf(fontKey) }.getOrNull() ?: return null
    return TextStyleRegistry.composeFontFamily(choice)
}

@Composable
fun ThemeFontPickerRow(
    selectedFontKey: String,
    onSelectFont: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CuratedThemeFonts.forEach { (key, label) ->
            val isSelected = selectedFontKey == key
            val previewFamily = remember(key) { resolveThemeFontFamily(key) ?: FontFamily.Default }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectFont(key) }
                    .testTag("theme_font_chip_${key.lowercase(Locale.US)}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = if (isSelected) palette.accentContainer else palette.cardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) palette.accentPrimary else palette.border
                    )
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) palette.onAccentContainer else palette.textPrimary,
                        fontFamily = previewFamily,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomUiStyleBuilderDialog(
    initialStyle: CustomUiStyleDefinition? = null,
    onSave: (CustomUiStyleDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val styleId = remember(initialStyle?.id) {
        initialStyle?.id ?: "uistyle_${UUID.randomUUID().toString().take(8)}"
    }
    var name by remember(initialStyle) {
        mutableStateOf(initialStyle?.name ?: "My UI Style")
    }
    var cornerRadiusDp by remember(initialStyle) {
        mutableFloatStateOf(initialStyle?.cornerRadiusDp ?: 14f)
    }
    var borderWidthDp by remember(initialStyle) {
        mutableFloatStateOf(initialStyle?.borderWidthDp ?: 1f)
    }
    var buttonScale by remember(initialStyle) {
        mutableFloatStateOf(initialStyle?.buttonScale ?: 1f)
    }
    var surfaceAlpha by remember(initialStyle) {
        mutableFloatStateOf(initialStyle?.surfaceAlpha ?: 0.94f)
    }
    var elevationDp by remember(initialStyle) {
        mutableFloatStateOf(initialStyle?.elevationDp ?: 2f)
    }
    var fontKey by remember(initialStyle) {
        mutableStateOf(initialStyle?.fontKey ?: "STYLE_DEFAULT")
    }

    val previewFont = remember(fontKey) { resolveThemeFontFamily(fontKey) ?: FontFamily.Default }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .clip(RoundedCornerShape(18.dp))
                .testTag("custom_ui_style_builder_dialog"),
            color = palette.surface.copy(alpha = 1f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            imageVector = Icons.Default.Style,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (initialStyle == null) "Create Custom UI Style" else "Edit Custom UI Style",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("custom_ui_style_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Custom UI Style Builder",
                            tint = palette.textSecondary
                        )
                    }
                }

                // Live UI Style Preview
                Surface(
                    color = palette.darkBg.copy(alpha = surfaceAlpha),
                    shape = RoundedCornerShape(cornerRadiusDp.dp),
                    border = BorderStroke(borderWidthDp.dp, palette.accentPrimary.copy(alpha = 0.7f)),
                    shadowElevation = elevationDp.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.ifBlank { "My UI Style" },
                                fontFamily = previewFont,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cornerRadiusDp.roundToInt()}dp • ${String.format(Locale.US, "%.1f", borderWidthDp)}dp border",
                                fontFamily = previewFont,
                                color = palette.textMuted,
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = palette.accentPrimary,
                            shape = RoundedCornerShape((cornerRadiusDp * 0.85f).dp)
                        ) {
                            Text(
                                text = "Preview",
                                fontFamily = previewFont,
                                color = palette.onAccentPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = (11f * buttonScale.coerceIn(0.85f, 1.25f)).sp,
                                modifier = Modifier.padding(
                                    horizontal = (10f * buttonScale).dp,
                                    vertical = (5f * buttonScale).dp
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(28) },
                    label = { Text("Style Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.border,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedLabelColor = palette.accentPrimary,
                        unfocusedLabelColor = palette.textMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ui_style_name_input")
                )

                StyleSliderRow(
                    label = "Corner Radius",
                    valueText = "${cornerRadiusDp.roundToInt()} dp",
                    value = cornerRadiusDp,
                    range = 0f..30f,
                    onValueChange = { cornerRadiusDp = it }
                )
                StyleSliderRow(
                    label = "Border Width",
                    valueText = String.format(Locale.US, "%.1f dp", borderWidthDp),
                    value = borderWidthDp,
                    range = 0.5f..3.0f,
                    onValueChange = { borderWidthDp = it }
                )
                StyleSliderRow(
                    label = "Surface Opacity",
                    valueText = "${(surfaceAlpha * 100).roundToInt()}%",
                    value = surfaceAlpha,
                    range = 0.60f..1.0f,
                    onValueChange = { surfaceAlpha = it }
                )
                StyleSliderRow(
                    label = "Elevation Shadow",
                    valueText = "${elevationDp.roundToInt()} dp",
                    value = elevationDp,
                    range = 0f..12f,
                    onValueChange = { elevationDp = it }
                )
                StyleSliderRow(
                    label = "Button Scale",
                    valueText = "${(buttonScale * 100).roundToInt()}%",
                    value = buttonScale,
                    range = 0.8f..1.35f,
                    onValueChange = { buttonScale = it }
                )

                Text(
                    text = "UI FONT",
                    color = palette.accentPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                ThemeFontPickerRow(
                    selectedFontKey = fontKey,
                    onSelectFont = { fontKey = it }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = palette.textPrimary)
                    }
                    Button(
                        onClick = {
                            onSave(
                                CustomUiStyleDefinition(
                                    id = styleId,
                                    name = name.trim().ifBlank { "My UI Style" },
                                    cornerRadiusDp = cornerRadiusDp,
                                    borderWidthDp = borderWidthDp,
                                    buttonScale = buttonScale,
                                    surfaceAlpha = surfaceAlpha,
                                    elevationDp = elevationDp,
                                    fontKey = fontKey
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_custom_ui_style_button")
                    ) {
                        Text("Save Style", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = palette.textSecondary, fontSize = 11.sp)
            Text(valueText, color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            )
        )
    }
}
