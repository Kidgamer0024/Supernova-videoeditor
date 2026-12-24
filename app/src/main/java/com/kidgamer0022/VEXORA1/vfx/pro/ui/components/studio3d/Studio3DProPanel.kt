package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DParser
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Skeleton3DPresets
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraDof3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentHdrPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentMap3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.LodSystem3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource
import com.kidgamer0022.VEXORA1.vfx.pro.model.Studio3DSceneObject
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

enum class Studio3DProModal {
    SKELETON_EDITOR,
    RIG_CONTROLS,
    HIERARCHY_SEARCH,
    ENV_MAP,
    CAMERA_DOF,
    MODEL_LOD
}

/**
 * Full laid-out 3D Pro workspace pane living directly inside the outside 3D Studio tab.
 * Shows live inline controls and status readouts for all 6 3D Pro systems.
 */
@Composable
fun Studio3DProPanel(
    sceneObjects: List<Studio3DSceneObject>,
    activeObject: Studio3DSceneObject,
    onSelectObject: (String) -> Unit,
    onToggleObjectVisibility: (String) -> Unit,
    onUpdateActiveConfig: ((Model3DConfig) -> Model3DConfig) -> Unit,
    onOpenModal: (Studio3DProModal) -> Unit
) {
    val palette = studioPalette()
    val cfg = activeObject.config
    val env = cfg.envMap ?: EnvironmentMap3DConfig()
    val dof = cfg.cameraDof ?: CameraDof3DConfig()
    val lod = cfg.lodSystem ?: LodSystem3DConfig()

    var searchQuery by remember { mutableStateOf("") }
    var searchFilter by remember { mutableStateOf("All") }

    val faceCount = remember(cfg.source, cfg.primitiveShape, cfg.libraryModel, cfg.extrusionDepth) {
        when (cfg.source) {
            Model3DSource.LIBRARY_MODEL -> Mesh3DParser.buildLibraryMesh(cfg.libraryModel, cfg.extrusionDepth).faces.size
            Model3DSource.IMAGE_PLANE -> Mesh3DParser.buildImagePlaneMesh(cfg.extrusionDepth).faces.size
            else -> Mesh3DParser.buildPrimitiveMesh(cfg.primitiveShape, cfg.extrusionDepth).faces.size
        }
    }

    val filteredObjects = remember(sceneObjects, searchQuery, searchFilter) {
        val q = searchQuery.trim().lowercase()
        sceneObjects.filter { obj ->
            val passFilter = when (searchFilter) {
                "KF" -> obj.keyframes.isNotEmpty()
                "Rig" -> obj.config.skeleton.isNotEmpty()
                "Off" -> !obj.isVisible
                else -> true
            }
            val passQ = q.isEmpty() ||
                obj.name.lowercase().contains(q) ||
                obj.config.skeleton.any { it.name.lowercase().contains(q) }
            passFilter && passQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio3d_pro_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Scene Hierarchy Search
        ProSectionCard(
            title = "Hierarchy Search",
            badge = "${filteredObjects.size}/${sceneObjects.size}",
            icon = Icons.Default.Search,
            actionLabel = "Expand",
            onAction = { onOpenModal(Studio3DProModal.HIERARCHY_SEARCH) }
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Find object or bone", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio3d_inline_search")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("All", "KF", "Rig", "Off").forEach { f ->
                    val sel = f == searchFilter
                    Surface(
                        color = if (sel) palette.accentPrimary else palette.darkBg,
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { searchFilter = f }
                    ) {
                        Text(
                            text = f,
                            color = if (sel) palette.onAccentPrimary else palette.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            filteredObjects.take(4).forEach { obj ->
                val isSel = obj.id == activeObject.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (isSel) palette.accentPrimary.copy(alpha = 0.14f) else palette.darkBg.copy(alpha = 0.55f))
                        .clickable { onSelectObject(obj.id) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = obj.name,
                        color = if (isSel) palette.accentPrimary else palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onToggleObjectVisibility(obj.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (obj.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (obj.isVisible) "Hide ${obj.name}" else "Show ${obj.name}",
                            tint = if (obj.isVisible) palette.textSecondary else palette.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        // 2. 3D Skeleton Editor
        ProSectionCard(
            title = "Skeleton Editor",
            badge = "${cfg.skeleton.size} bones",
            icon = Icons.Default.AccessibilityNew,
            actionLabel = "Edit",
            onAction = { onOpenModal(Studio3DProModal.SKELETON_EDITOR) }
        ) {
            Text(
                text = if (cfg.skeleton.isEmpty()) "No rig attached. Apply a preset or edit bones."
                else "Active bones: ${cfg.skeleton.take(3).joinToString { it.name }}${if (cfg.skeleton.size > 3) "…" else ""}",
                color = palette.textSecondary,
                fontSize = 10.sp
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    MiniActionChip("Humanoid") {
                        onUpdateActiveConfig { it.copy(skeleton = Skeleton3DPresets.humanoid()) }
                    }
                }
                item {
                    MiniActionChip("Quadruped") {
                        onUpdateActiveConfig { it.copy(skeleton = Skeleton3DPresets.quadruped()) }
                    }
                }
                if (cfg.skeleton.isNotEmpty()) {
                    item {
                        MiniActionChip("Clear") {
                            onUpdateActiveConfig { it.copy(skeleton = emptyList()) }
                        }
                    }
                }
            }
        }

        // 3. 3D Rig & IK Controls
        ProSectionCard(
            title = "Rig & IK Controls",
            badge = if (cfg.skeleton.isNotEmpty()) "Ready" else "Unrigged",
            icon = Icons.Default.ControlCamera,
            actionLabel = "IK Pad",
            onAction = { onOpenModal(Studio3DProModal.RIG_CONTROLS) }
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    MiniActionChip("Neutral") {
                        onUpdateActiveConfig { it.copy(skeleton = Skeleton3DPresets.humanoid()) }
                    }
                }
                item {
                    MiniActionChip("Wave") {
                        onUpdateActiveConfig {
                            it.copy(
                                skeleton = Skeleton3DPresets.humanoid().map { b ->
                                    when (b.id) {
                                        "r_arm" -> b.copy(rotZ = 42f)
                                        "r_forearm" -> b.copy(rotZ = -48f)
                                        else -> b
                                    }
                                }
                            )
                        }
                    }
                }
                item {
                    MiniActionChip("T-Pose") {
                        onUpdateActiveConfig {
                            it.copy(
                                skeleton = Skeleton3DPresets.humanoid().map { b ->
                                    when (b.id) {
                                        "l_arm" -> b.copy(rotZ = -90f)
                                        "r_arm" -> b.copy(rotZ = 90f)
                                        "l_forearm", "r_forearm" -> b.copy(rotZ = 0f)
                                        else -> b
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. Environment Maps (HDR)
        ProSectionCard(
            title = "Environment Maps",
            badge = if (env.enabled) env.preset.label.take(10) else "Off",
            icon = Icons.Default.Hd,
            actionLabel = "HDR",
            onAction = { onOpenModal(Studio3DProModal.ENV_MAP) }
        ) {
            MiniSwitchRow(
                label = "IBL Rim Lighting",
                checked = env.enabled,
                onCheckedChange = { on -> onUpdateActiveConfig { it.copy(envMap = env.copy(enabled = on)) } }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(EnvironmentHdrPreset.entries, key = { it.name }) { preset ->
                    val sel = env.enabled && env.preset == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 38.dp, height = 24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.verticalGradient(listOf(Color(preset.skyHex), Color(preset.horizonHex), Color(preset.groundHex))))
                            .border(if (sel) 2.dp else 1.dp, if (sel) palette.accentPrimary else palette.border, RoundedCornerShape(6.dp))
                            .clickable {
                                onUpdateActiveConfig { it.copy(envMap = env.copy(enabled = true, preset = preset)) }
                            }
                    )
                }
            }
            if (env.enabled) {
                MiniSliderRow("Intensity", env.intensity, 0f..1.5f, "${(env.intensity * 100).toInt()}%") { v ->
                    onUpdateActiveConfig { it.copy(envMap = env.copy(intensity = v)) }
                }
            }
        }

        // 5. Camera Depth of Field
        ProSectionCard(
            title = "Camera DOF",
            badge = if (dof.enabled) String.format(Locale.US, "f/%.1f", dof.apertureFStop) else "Off",
            icon = Icons.Default.BlurOn,
            actionLabel = "Tune",
            onAction = { onOpenModal(Studio3DProModal.CAMERA_DOF) }
        ) {
            MiniSwitchRow(
                label = "Simulate Bokeh Focus",
                checked = dof.enabled,
                onCheckedChange = { on -> onUpdateActiveConfig { it.copy(cameraDof = dof.copy(enabled = on)) } }
            )
            if (dof.enabled) {
                MiniSliderRow("Focus", dof.focalDistance, 0.8f..10f, String.format(Locale.US, "%.1fm", dof.focalDistance)) { v ->
                    onUpdateActiveConfig { it.copy(cameraDof = dof.copy(focalDistance = v)) }
                }
                MiniSliderRow("f-Stop", dof.apertureFStop, 1.2f..16f, String.format(Locale.US, "f/%.1f", dof.apertureFStop)) { v ->
                    onUpdateActiveConfig { it.copy(cameraDof = dof.copy(apertureFStop = v)) }
                }
            }
        }

        // 6. Model LOD System
        ProSectionCard(
            title = "Model LOD System",
            badge = if (lod.enabled) "$faceCount f" else "Full",
            icon = Icons.Default.Layers,
            actionLabel = "LOD",
            onAction = { onOpenModal(Studio3DProModal.MODEL_LOD) }
        ) {
            MiniSwitchRow(
                label = "Auto Distance Simplify",
                checked = lod.enabled,
                onCheckedChange = { on -> onUpdateActiveConfig { it.copy(lodSystem = lod.copy(enabled = on)) } }
            )
            if (lod.enabled) {
                MiniSliderRow("Far %", lod.farDecimationRatio, 0.15f..0.85f, "${(lod.farDecimationRatio * 100).toInt()}%") { v ->
                    onUpdateActiveConfig { it.copy(lodSystem = lod.copy(farDecimationRatio = v)) }
                }
            }
        }
    }
}

@Composable
private fun ProSectionCard(
    title: String,
    badge: String,
    icon: ImageVector,
    actionLabel: String,
    onAction: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = studioPalette()
    Surface(
        color = palette.cardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(icon, contentDescription = title, tint = palette.accentPrimary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Surface(
                    color = palette.accentPrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(badge, color = palette.accentPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                OutlinedButton(
                    onClick = onAction,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.heightIn(min = 30.dp)
                ) {
                    Text(actionLabel, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            content()
        }
    }
}

@Composable
private fun MiniActionChip(label: String, onClick: () -> Unit) {
    val palette = studioPalette()
    Surface(
        color = palette.darkBg,
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
    ) {
        Text(label, color = palette.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
    }
}

@Composable
private fun MiniSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = studioPalette()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textSecondary, fontSize = 10.sp, maxLines = 1, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccentPrimary,
                checkedTrackColor = palette.accentPrimary
            )
        )
    }
}

@Composable
private fun MiniSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(
        modifier = Modifier.fillMaxWidth().height(30.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = palette.textSecondary, fontSize = 10.sp, modifier = Modifier.width(46.dp), maxLines = 1)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary),
            modifier = Modifier.weight(1f)
        )
        Text(display, color = palette.accentPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp), maxLines = 1)
    }
}
