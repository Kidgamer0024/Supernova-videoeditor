package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.VEXORA1.vfx.pro.data.DeviceMediaScanner
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class DrawToolType(val label: String) {
    PEN("Pen"),
    MARKER("Marker"),
    NEON("Neon Glow"),
    CALLIGRAPHY("Calligraphy"),
    SPRAY("Spray"),
    DASHED("Dashed"),
    RAINBOW("Rainbow"),
    ERASER("Eraser"),
    LINE("Line"),
    ARROW("Arrow"),
    RECTANGLE("Rect"),
    CIRCLE("Circle");

    val isShapeTool: Boolean
        get() = this == LINE || this == ARROW || this == RECTANGLE || this == CIRCLE
}

enum class DrawSymmetryMode(val label: String) {
    NONE("Mirror: Off"),
    HORIZONTAL("Mirror X"),
    VERTICAL("Mirror Y"),
    QUAD("4-Way")
}

enum class DrawBackdropMode(val label: String) {
    TRANSPARENT("Transparent"),
    DARK("Dark Canvas"),
    LIGHT("Paper White"),
    SOLID("Solid Fill")
}

data class DrawStrokeAction(
    val tool: DrawToolType,
    val points: List<Offset>, // Normalized 0f..1f coordinates
    val colorHex: Long,
    val strokeWidthNorm: Float, // Relative to min(width, height)
    val opacity: Float,
    val glowNorm: Float,
    val symmetry: DrawSymmetryMode,
    val filled: Boolean = false,
    val seed: Int = 0
)

private val DRAW_PALETTE_COLORS = listOf(
    0xFFFFFFFFL,
    0xFF0A0A0FL,
    0xFF10E878L,
    0xFF00E5FFL,
    0xFFFFB020L,
    0xFFFF3366L,
    0xFFFF4D6DL,
    0xFFA855F7L,
    0xFF38BDF8L,
    0xFF84CC16L,
    0xFFFACC15L,
    0xFFFB7185L,
    0xFF2DD4BFL,
    0xFF818CF8L,
    0xFFF97316L,
    0xFF94A3B8L
)

@Composable
fun DrawingCanvasStudio(
    currentTimeMs: Long,
    onAddDrawClip: (ClipItem) -> Unit
) {
    val context = LocalContext.current
    val palette = studioPalette()

    val strokes = remember { mutableStateListOf<DrawStrokeAction>() }
    val redoStack = remember { mutableStateListOf<DrawStrokeAction>() }

    var activeTool by remember { mutableStateOf(DrawToolType.PEN) }
    var brushColor by remember { mutableLongStateOf(0xFF10E878L) }
    var brushSizePx by remember { mutableFloatStateOf(12f) }
    var brushOpacity by remember { mutableFloatStateOf(1f) }
    var glowAmount by remember { mutableFloatStateOf(8f) }
    var symmetryMode by remember { mutableStateOf(DrawSymmetryMode.NONE) }
    var fillShape by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(false) }
    var backdropMode by remember { mutableStateOf(DrawBackdropMode.TRANSPARENT) }
    var solidBackdropColor by remember { mutableLongStateOf(0xFF111827L) }
    var showFullscreenCanvas by remember { mutableStateOf(false) }

    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var activeSeed by remember { mutableIntStateOf(0) }
    var exportError by remember { mutableStateOf<String?>(null) }

    val activeDraftAction = remember(
        activePoints,
        activeTool,
        brushColor,
        brushSizePx,
        brushOpacity,
        glowAmount,
        symmetryMode,
        fillShape,
        activeSeed
    ) {
        if (activePoints.isEmpty()) null
        else DrawStrokeAction(
            tool = activeTool,
            points = activePoints,
            colorHex = brushColor,
            strokeWidthNorm = (brushSizePx / 420f).coerceIn(0.004f, 0.2f),
            opacity = brushOpacity,
            glowNorm = (glowAmount / 420f).coerceIn(0f, 0.1f),
            symmetry = symmetryMode,
            filled = fillShape,
            seed = activeSeed
        )
    }

    fun exportAndAddDrawing() {
        if (strokes.isEmpty() && backdropMode != DrawBackdropMode.SOLID) {
            exportError = "Draw at least one stroke on the canvas first."
            return
        }
        exportError = null
        val savedUri = exportDrawingBitmapToFile(
            context = context,
            strokes = strokes.toList(),
            includeSolidBackdrop = backdropMode == DrawBackdropMode.SOLID,
            solidColorHex = solidBackdropColor
        )
        if (savedUri == null) {
            exportError = "Could not save drawing image."
            return
        }
        onAddDrawClip(
            ClipItem(
                title = "Drawing (${strokes.size} strokes)",
                type = ClipType.VIDEO_SAMPLE,
                mediaUri = savedUri.toString(),
                colorHex = brushColor,
                startTimeMs = currentTimeMs,
                durationMs = 5000L
            )
        )
    }

    @Composable
    fun DrawBoard(modifier: Modifier) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .testTag("drawing_interactive_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(
                        activeTool,
                        brushColor,
                        brushSizePx,
                        brushOpacity,
                        glowAmount,
                        symmetryMode,
                        fillShape
                    ) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            val startNorm = Offset(
                                (down.position.x / w).coerceIn(0f, 1f),
                                (down.position.y / h).coerceIn(0f, 1f)
                            )
                            exportError = null
                            activeSeed = (System.nanoTime() and 0x7FFFFFFF).toInt()
                            activePoints = listOf(startNorm)

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                if (change == null) break
                                change.consume()
                                val posNorm = Offset(
                                    (change.position.x / w).coerceIn(0f, 1f),
                                    (change.position.y / h).coerceIn(0f, 1f)
                                )
                                if (!change.pressed) {
                                    val finalPts = if (activeTool.isShapeTool) {
                                        listOf(startNorm, posNorm)
                                    } else {
                                        if (activePoints.size == 1) activePoints + posNorm else activePoints
                                    }
                                    strokes.add(
                                        DrawStrokeAction(
                                            tool = activeTool,
                                            points = finalPts,
                                            colorHex = brushColor,
                                            strokeWidthNorm = (brushSizePx / 420f).coerceIn(0.004f, 0.2f),
                                            opacity = brushOpacity,
                                            glowNorm = (glowAmount / 420f).coerceIn(0f, 0.1f),
                                            symmetry = symmetryMode,
                                            filled = fillShape,
                                            seed = activeSeed
                                        )
                                    )
                                    redoStack.clear()
                                    activePoints = emptyList()
                                    break
                                } else {
                                    if (activeTool.isShapeTool) {
                                        activePoints = listOf(startNorm, posNorm)
                                    } else {
                                        val prev = activePoints.lastOrNull()
                                        if (prev == null || hypot((posNorm.x - prev.x) * w, (posNorm.y - prev.y) * h) >= 2.5f) {
                                            activePoints = activePoints + posNorm
                                        }
                                    }
                                }
                            }
                        }
                    }
            ) {
                val cw = size.width
                val ch = size.height

                // Backdrop preview
                when (backdropMode) {
                    DrawBackdropMode.TRANSPARENT -> {
                        val cell = 14.dp.toPx()
                        val cols = (cw / cell).toInt() + 1
                        val rows = (ch / cell).toInt() + 1
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val isLight = (r + c) % 2 == 0
                                drawRect(
                                    color = if (isLight) Color(0xFF1F2430) else Color(0xFF151922),
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell, cell)
                                )
                            }
                        }
                    }
                    DrawBackdropMode.DARK -> drawRect(Color(0xFF0A0D14))
                    DrawBackdropMode.LIGHT -> drawRect(Color(0xFFF4F6FA))
                    DrawBackdropMode.SOLID -> drawRect(Color(solidBackdropColor))
                }

                // Rule of thirds & symmetry guides
                if (showGrid) {
                    val guideColor = if (backdropMode == DrawBackdropMode.LIGHT) {
                        Color.Black.copy(alpha = 0.16f)
                    } else {
                        Color.White.copy(alpha = 0.16f)
                    }
                    for (i in 1..2) {
                        val gx = cw * (i / 3f)
                        val gy = ch * (i / 3f)
                        drawLine(guideColor, Offset(gx, 0f), Offset(gx, ch), strokeWidth = 1.dp.toPx())
                        drawLine(guideColor, Offset(0f, gy), Offset(cw, gy), strokeWidth = 1.dp.toPx())
                    }
                }
                if (symmetryMode == DrawSymmetryMode.HORIZONTAL || symmetryMode == DrawSymmetryMode.QUAD) {
                    drawLine(
                        color = palette.accentPrimary.copy(alpha = 0.45f),
                        start = Offset(cw / 2f, 0f),
                        end = Offset(cw / 2f, ch),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }
                if (symmetryMode == DrawSymmetryMode.VERTICAL || symmetryMode == DrawSymmetryMode.QUAD) {
                    drawLine(
                        color = palette.accentPrimary.copy(alpha = 0.45f),
                        start = Offset(0f, ch / 2f),
                        end = Offset(cw, ch / 2f),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                // Isolated layer so true Eraser (PorterDuff.Mode.CLEAR) clears only strokes, not the backdrop
                drawIntoCanvas { canvas ->
                    val nc = canvas.nativeCanvas
                    val layerId = nc.saveLayer(0f, 0f, cw, ch, null)
                    try {
                        strokes.forEach { s -> drawStrokeAction(nc, cw, ch, s) }
                        activeDraftAction?.let { draft -> drawStrokeAction(nc, cw, ch, draft) }
                    } finally {
                        nc.restoreToCount(layerId)
                    }
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty()) {
                Text(
                    text = "Draw here with your finger",
                    color = if (backdropMode == DrawBackdropMode.LIGHT) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }

    @Composable
    fun DrawControlsStrip(compact: Boolean) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Top Undo / Redo / Clear / Grid / Backdrop / Fullscreen controls
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    DrawMiniIconPill(
                        icon = Icons.Default.Undo,
                        label = "Undo",
                        enabled = strokes.isNotEmpty(),
                        tag = "draw_undo_button"
                    ) {
                        if (strokes.isNotEmpty()) {
                            redoStack.add(strokes.removeAt(strokes.lastIndex))
                        }
                    }
                }
                item {
                    DrawMiniIconPill(
                        icon = Icons.Default.Redo,
                        label = "Redo",
                        enabled = redoStack.isNotEmpty(),
                        tag = "draw_redo_button"
                    ) {
                        if (redoStack.isNotEmpty()) {
                            strokes.add(redoStack.removeAt(redoStack.lastIndex))
                        }
                    }
                }
                item {
                    DrawMiniIconPill(
                        icon = Icons.Default.DeleteSweep,
                        label = "Clear",
                        enabled = strokes.isNotEmpty(),
                        tag = "draw_clear_button"
                    ) {
                        strokes.clear()
                        redoStack.clear()
                    }
                }
                item {
                    DrawMiniIconPill(
                        icon = Icons.Default.GridOn,
                        label = "Grid",
                        active = showGrid,
                        tag = "draw_grid_button"
                    ) {
                        showGrid = !showGrid
                    }
                }
                item {
                    DrawMiniChip(
                        text = backdropMode.label,
                        active = backdropMode == DrawBackdropMode.SOLID,
                        tag = "draw_backdrop_button"
                    ) {
                        val all = DrawBackdropMode.entries
                        backdropMode = all[(backdropMode.ordinal + 1) % all.size]
                    }
                }
                if (compact) {
                    item {
                        DrawMiniIconPill(
                            icon = Icons.Default.Fullscreen,
                            label = "Full",
                            tag = "draw_fullscreen_button"
                        ) {
                            showFullscreenCanvas = true
                        }
                    }
                }
            }

            // Brush & Shape Tools Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DrawToolType.entries, key = { it.name }) { tool ->
                    DrawMiniChip(
                        text = tool.label,
                        active = activeTool == tool,
                        tag = "draw_tool_${tool.name.lowercase()}"
                    ) {
                        activeTool = tool
                    }
                }
            }

            // Symmetry & Shape Fill Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DrawSymmetryMode.entries, key = { it.name }) { mode ->
                    DrawMiniChip(
                        text = mode.label,
                        active = symmetryMode == mode,
                        tag = "draw_symmetry_${mode.name.lowercase()}"
                    ) {
                        symmetryMode = mode
                    }
                }
                if (activeTool == DrawToolType.RECTANGLE || activeTool == DrawToolType.CIRCLE) {
                    item {
                        DrawMiniChip(
                            text = if (fillShape) "Fill: On" else "Outline",
                            active = fillShape,
                            tag = "draw_shape_fill_toggle"
                        ) {
                            fillShape = !fillShape
                        }
                    }
                }
            }

            // Color Palette Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(DRAW_PALETTE_COLORS, key = { it }) { col ->
                    val isSel = if (backdropMode == DrawBackdropMode.SOLID && activeTool == DrawToolType.ERASER) {
                        solidBackdropColor == col
                    } else {
                        brushColor == col
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(col))
                            .border(
                                width = if (isSel) 2.5.dp else 1.dp,
                                color = if (isSel) palette.accentPrimary else palette.border,
                                shape = CircleShape
                            )
                            .clickable {
                                if (activeTool == DrawToolType.ERASER) {
                                    activeTool = DrawToolType.PEN
                                }
                                brushColor = col
                                if (backdropMode == DrawBackdropMode.SOLID) {
                                    solidBackdropColor = col
                                }
                            }
                            .testTag("draw_color_${col.toString(16)}")
                    )
                }
            }

            // Size & Opacity (+ Glow for Neon) Sliders
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant)
                        .border(1.dp, palette.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val dotSize = (brushSizePx * 0.45f).coerceIn(3f, 20f).dp
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(
                                if (activeTool == DrawToolType.ERASER) palette.textMuted
                                else Color(brushColor).copy(alpha = brushOpacity)
                            )
                    )
                }
                Text("Size", color = palette.textSecondary, fontSize = 10.sp, modifier = Modifier.width(30.dp))
                Slider(
                    value = brushSizePx,
                    onValueChange = { brushSizePx = it },
                    valueRange = 2f..64f,
                    colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary),
                    modifier = Modifier.weight(1f)
                )
                Text("${brushSizePx.roundToInt()}", color = palette.accentPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(26.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Opacity", color = palette.textSecondary, fontSize = 10.sp, modifier = Modifier.width(44.dp))
                Slider(
                    value = brushOpacity,
                    onValueChange = { brushOpacity = it },
                    valueRange = 0.1f..1f,
                    colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary),
                    modifier = Modifier.weight(1f)
                )
                Text("${(brushOpacity * 100).roundToInt()}%", color = palette.accentPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
            }

            if (activeTool == DrawToolType.NEON || glowAmount > 0.5f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Glow", color = palette.textSecondary, fontSize = 10.sp, modifier = Modifier.width(44.dp))
                    Slider(
                        value = glowAmount,
                        onValueChange = { glowAmount = it },
                        valueRange = 0f..32f,
                        colors = SliderDefaults.colors(thumbColor = palette.accentSecondary, activeTrackColor = palette.accentSecondary),
                        modifier = Modifier.weight(1f)
                    )
                    Text("${glowAmount.roundToInt()}", color = palette.accentSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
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
                    Icon(Icons.Default.Brush, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                    Column {
                        Text("Drawing Canvas", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${strokes.size} strokes", color = palette.textMuted, fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { exportAndAddDrawing() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .testTag("header_add_draw_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrawBoard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )

            DrawControlsStrip(compact = true)
        }

        androidx.compose.material3.HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Surface(
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!exportError.isNullOrBlank()) {
                    Text(exportError!!, color = palette.danger, fontSize = 11.sp)
                }

                Button(
                    onClick = { exportAndAddDrawing() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("confirm_inline_draw_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Drawing Layer", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    if (showFullscreenCanvas) {
        Dialog(
            onDismissRequest = { showFullscreenCanvas = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = palette.darkBg,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = palette.accentPrimary)
                            Text("Drawing Studio", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    if (strokes.isNotEmpty() || backdropMode == DrawBackdropMode.SOLID) {
                                        showFullscreenCanvas = false
                                    }
                                    exportAndAddDrawing()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPrimary,
                                    contentColor = palette.onAccentPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 36.dp)
                                    .testTag("fullscreen_header_add_draw_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            IconButton(onClick = { showFullscreenCanvas = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Exit Fullscreen", tint = palette.textSecondary)
                            }
                        }
                    }

                    if (!exportError.isNullOrBlank()) {
                        Text(exportError!!, color = palette.danger, fontSize = 11.sp)
                    }

                    DrawBoard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    DrawControlsStrip(compact = false)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showFullscreenCanvas = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.surfaceVariant,
                                contentColor = palette.textPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Back", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                if (strokes.isNotEmpty() || backdropMode == DrawBackdropMode.SOLID) {
                                    showFullscreenCanvas = false
                                }
                                exportAndAddDrawing()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPrimary,
                                contentColor = palette.onAccentPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Drawing to Timeline", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawMiniIconPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    active: Boolean = false,
    tag: String,
    onClick: () -> Unit
) {
    val palette = studioPalette()
    val tint = when {
        !enabled -> palette.textMuted.copy(alpha = 0.45f)
        active -> palette.onAccentPrimary
        else -> palette.textPrimary
    }
    Surface(
        color = if (active) palette.accentPrimary else palette.cardBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
            Text(label, color = tint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DrawMiniChip(
    text: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val palette = studioPalette()
    Surface(
        color = if (active) palette.accentPrimary else palette.cardBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = text,
            color = if (active) palette.onAccentPrimary else palette.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

private fun mirrorOffsets(pt: Offset, symmetry: DrawSymmetryMode): List<Offset> = when (symmetry) {
    DrawSymmetryMode.NONE -> listOf(pt)
    DrawSymmetryMode.HORIZONTAL -> listOf(pt, Offset(1f - pt.x, pt.y))
    DrawSymmetryMode.VERTICAL -> listOf(pt, Offset(pt.x, 1f - pt.y))
    DrawSymmetryMode.QUAD -> listOf(
        pt,
        Offset(1f - pt.x, pt.y),
        Offset(pt.x, 1f - pt.y),
        Offset(1f - pt.x, 1f - pt.y)
    )
}

private fun drawStrokeAction(
    canvas: AndroidCanvas,
    w: Float,
    h: Float,
    action: DrawStrokeAction
) {
    if (action.points.isEmpty()) return
    val ref = min(w, h).coerceAtLeast(1f)
    val strokePx = (action.strokeWidthNorm * ref).coerceAtLeast(1.5f)
    val glowPx = (action.glowNorm * ref).coerceAtLeast(0f)
    val alphaInt = (action.opacity.coerceIn(0.05f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val baseColor = action.colorHex.toInt()

    val symmetryCount = when (action.symmetry) {
        DrawSymmetryMode.NONE -> 1
        DrawSymmetryMode.HORIZONTAL, DrawSymmetryMode.VERTICAL -> 2
        DrawSymmetryMode.QUAD -> 4
    }

    for (branch in 0 until symmetryCount) {
        val branchPts = action.points.map { raw ->
            val mirrored = mirrorOffsets(raw, action.symmetry)[branch]
            Offset(mirrored.x * w, mirrored.y * h)
        }
        drawSingleBranchStroke(canvas, branchPts, action, baseColor, strokePx, glowPx, alphaInt)
    }
}

private fun drawSingleBranchStroke(
    canvas: AndroidCanvas,
    pts: List<Offset>,
    action: DrawStrokeAction,
    baseColor: Int,
    strokePx: Float,
    glowPx: Float,
    alphaInt: Int
) {
    if (pts.isEmpty()) return

    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = baseColor
        alpha = when (action.tool) {
            DrawToolType.MARKER -> (alphaInt * 0.55f).roundToInt().coerceIn(12, 255)
            else -> alphaInt
        }
        style = if (action.filled && (action.tool == DrawToolType.RECTANGLE || action.tool == DrawToolType.CIRCLE)) {
            AndroidPaint.Style.FILL_AND_STROKE
        } else {
            AndroidPaint.Style.STROKE
        }
        strokeWidth = strokePx
        strokeCap = when (action.tool) {
            DrawToolType.MARKER, DrawToolType.CALLIGRAPHY -> AndroidPaint.Cap.SQUARE
            else -> AndroidPaint.Cap.ROUND
        }
        strokeJoin = AndroidPaint.Join.ROUND
    }

    when (action.tool) {
        DrawToolType.ERASER -> {
            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            paint.color = AndroidColor.TRANSPARENT
            paint.alpha = 255
        }
        DrawToolType.DASHED -> {
            paint.pathEffect = DashPathEffect(floatArrayOf(strokePx * 2.2f, strokePx * 1.6f), 0f)
        }
        DrawToolType.NEON -> {
            val blurR = maxOf(glowPx, strokePx * 0.85f).coerceIn(2f, 48f)
            val glowPaint = AndroidPaint(paint).apply {
                maskFilter = BlurMaskFilter(blurR, BlurMaskFilter.Blur.NORMAL)
                strokeWidth = strokePx * 1.6f
            }
            val neonPath = buildSmoothPath(pts)
            canvas.drawPath(neonPath, glowPaint)
            paint.color = AndroidColor.WHITE
            paint.strokeWidth = (strokePx * 0.55f).coerceAtLeast(1.5f)
            canvas.drawPath(neonPath, paint)
            return
        }
        DrawToolType.CALLIGRAPHY -> {
            val nibDx = cos(Math.toRadians(35.0)).toFloat() * strokePx * 0.55f
            val nibDy = -sin(Math.toRadians(35.0)).toFloat() * strokePx * 0.55f
            val ribPaint = AndroidPaint(paint).apply {
                style = AndroidPaint.Style.FILL
            }
            for (i in 0 until pts.size - 1) {
                val p0 = pts[i]
                val p1 = pts[i + 1]
                val quad = AndroidPath().apply {
                    moveTo(p0.x - nibDx, p0.y - nibDy)
                    lineTo(p0.x + nibDx, p0.y + nibDy)
                    lineTo(p1.x + nibDx, p1.y + nibDy)
                    lineTo(p1.x - nibDx, p1.y - nibDy)
                    close()
                }
                canvas.drawPath(quad, ribPaint)
            }
            return
        }
        DrawToolType.SPRAY -> {
            val rng = Random(action.seed)
            val dotPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                color = baseColor
                alpha = (alphaInt * 0.45f).roundToInt().coerceIn(10, 220)
                style = AndroidPaint.Style.FILL
            }
            val radius = (strokePx * 1.6f).coerceAtLeast(6f)
            for (p in pts) {
                repeat(12) {
                    val ang = rng.nextFloat() * 2f * PI.toFloat()
                    val dist = rng.nextFloat() * radius
                    val dotR = (rng.nextFloat() * strokePx * 0.18f).coerceAtLeast(1f)
                    canvas.drawCircle(p.x + cos(ang) * dist, p.y + sin(ang) * dist, dotR, dotPaint)
                }
            }
            return
        }
        DrawToolType.RAINBOW -> {
            val hsv = floatArrayOf(0f, 0.92f, 1f)
            for (i in 0 until pts.size - 1) {
                hsv[0] = ((i * 11f) % 360f)
                paint.color = AndroidColor.HSVToColor(alphaInt, hsv)
                canvas.drawLine(pts[i].x, pts[i].y, pts[i + 1].x, pts[i + 1].y, paint)
            }
            return
        }
        DrawToolType.LINE -> {
            val start = pts.first()
            val end = pts.last()
            canvas.drawLine(start.x, start.y, end.x, end.y, paint)
            return
        }
        DrawToolType.ARROW -> {
            val start = pts.first()
            val end = pts.last()
            canvas.drawLine(start.x, start.y, end.x, end.y, paint)
            val ang = atan2(end.y - start.y, end.x - start.x)
            val headLen = (strokePx * 3.2f).coerceAtLeast(16f)
            val spread = 0.52f
            canvas.drawLine(
                end.x,
                end.y,
                end.x - cos(ang - spread) * headLen,
                end.y - sin(ang - spread) * headLen,
                paint
            )
            canvas.drawLine(
                end.x,
                end.y,
                end.x - cos(ang + spread) * headLen,
                end.y - sin(ang + spread) * headLen,
                paint
            )
            return
        }
        DrawToolType.RECTANGLE -> {
            val start = pts.first()
            val end = pts.last()
            val left = minOf(start.x, end.x)
            val top = minOf(start.y, end.y)
            val right = maxOf(start.x, end.x)
            val bottom = maxOf(start.y, end.y)
            canvas.drawRect(left, top, right, bottom, paint)
            return
        }
        DrawToolType.CIRCLE -> {
            val start = pts.first()
            val end = pts.last()
            val left = minOf(start.x, end.x)
            val top = minOf(start.y, end.y)
            val right = maxOf(start.x, end.x)
            val bottom = maxOf(start.y, end.y)
            canvas.drawOval(left, top, right, bottom, paint)
            return
        }
        DrawToolType.PEN, DrawToolType.MARKER -> Unit
    }

    if (pts.size == 1) {
        paint.style = AndroidPaint.Style.FILL
        canvas.drawCircle(pts[0].x, pts[0].y, strokePx * 0.5f, paint)
    } else {
        canvas.drawPath(buildSmoothPath(pts), paint)
    }
}

private fun buildSmoothPath(pts: List<Offset>): AndroidPath {
    val path = AndroidPath()
    if (pts.isEmpty()) return path
    path.moveTo(pts[0].x, pts[0].y)
    if (pts.size == 1) {
        path.lineTo(pts[0].x + 0.5f, pts[0].y + 0.5f)
        return path
    }
    for (i in 1 until pts.size - 1) {
        val midX = (pts[i].x + pts[i + 1].x) * 0.5f
        val midY = (pts[i].y + pts[i + 1].y) * 0.5f
        path.quadTo(pts[i].x, pts[i].y, midX, midY)
    }
    val last = pts.last()
    path.lineTo(last.x, last.y)
    return path
}

private fun exportDrawingBitmapToFile(
    context: Context,
    strokes: List<DrawStrokeAction>,
    includeSolidBackdrop: Boolean,
    solidColorHex: Long
): Uri? = runCatching {
    val sizePx = 1080
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    if (includeSolidBackdrop) {
        canvas.drawColor(solidColorHex.toInt())
    } else {
        canvas.drawColor(AndroidColor.TRANSPARENT, PorterDuff.Mode.CLEAR)
    }
    val layerId = canvas.saveLayer(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), null)
    try {
        strokes.forEach { action ->
            drawStrokeAction(canvas, sizePx.toFloat(), sizePx.toFloat(), action)
        }
    } finally {
        canvas.restoreToCount(layerId)
    }

    val dir = File(context.applicationContext.filesDir, "drawings").apply { mkdirs() }
    val outFile = File(dir, "drawing_${System.currentTimeMillis()}.png")
    FileOutputStream(outFile).use { fos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
        fos.flush()
    }
    bmp.recycle()

    DeviceMediaScanner.registerExternalFileInStudioLibrary(
        context = context.applicationContext,
        file = outFile,
        mimeType = "image/png",
        title = "Drawing"
    )
    Uri.fromFile(outFile)
}.getOrNull()
