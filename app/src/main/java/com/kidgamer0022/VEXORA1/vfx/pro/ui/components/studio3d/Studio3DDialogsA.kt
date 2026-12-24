package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Skeleton3DPresets
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SkeletalIkSolver3D
import com.kidgamer0022.VEXORA1.vfx.pro.model.Bone3DNode
import com.kidgamer0022.VEXORA1.vfx.pro.model.Studio3DSceneObject
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale
import java.util.UUID

// ────────────────────────── 19. 3D SKELETON EDITOR ──────────────────────────

@Composable
fun Skeleton3DEditorDialog(
    initialBones: List<Bone3DNode>,
    onApply: (List<Bone3DNode>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var bones by remember { mutableStateOf(initialBones) }
    var selectedBoneId by remember { mutableStateOf(initialBones.firstOrNull()?.id) }
    var newBoneName by remember { mutableStateOf("") }

    FocusedToolDialogShell(
        title = "3D Skeleton Editor",
        subtitle = "${bones.size} bone(s) in character hierarchy",
        icon = Icons.Default.AccessibilityNew,
        testTag = "skeleton_3d_dialog",
        onDismiss = onDismiss
    ) {
        Text("Quick Presets", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolSelectableChip("Humanoid", false, {
                bones = Skeleton3DPresets.humanoid()
                selectedBoneId = bones.firstOrNull()?.id
            }, testTag = "skeleton_preset_humanoid")
            ToolSelectableChip("Quadruped", false, {
                bones = Skeleton3DPresets.quadruped()
                selectedBoneId = bones.firstOrNull()?.id
            }, testTag = "skeleton_preset_quadruped")
            ToolSelectableChip("Clear", false, {
                bones = emptyList()
                selectedBoneId = null
            })
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newBoneName,
                onValueChange = { newBoneName = it },
                label = { Text("New bone name") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("skeleton_new_bone_input")
            )
            OutlinedButton(
                onClick = {
                    val parent = selectedBoneId
                    val added = Bone3DNode(
                        id = "b_${UUID.randomUUID().toString().take(6)}",
                        name = newBoneName.trim().ifEmpty { "Bone ${bones.size + 1}" },
                        parentId = parent,
                        length = 0.35f
                    )
                    bones = bones + added
                    selectedBoneId = added.id
                    newBoneName = ""
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("skeleton_add_bone_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add bone", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontSize = 11.sp)
            }
        }

        if (bones.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(bones, key = { it.id }) { b ->
                    ToolSelectableChip(b.name, b.id == selectedBoneId, { selectedBoneId = b.id })
                }
            }

            val sel = bones.find { it.id == selectedBoneId } ?: bones.first()
            Surface(
                color = palette.cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${sel.name} (Parent: ${bones.find { it.id == sel.parentId }?.name ?: "Root"})",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            bones = bones.filterNot { it.id == sel.id }.map {
                                if (it.parentId == sel.id) it.copy(parentId = sel.parentId) else it
                            }
                            selectedBoneId = bones.firstOrNull()?.id
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete bone", tint = palette.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                    ToolSliderRow("Length", sel.length, 0.1f..1.4f, String.format(Locale.US, "%.2f", sel.length)) { v ->
                        bones = bones.map { if (it.id == sel.id) it.copy(length = v) else it }
                    }
                    ToolSliderRow("Rest X", sel.rotX, -180f..180f, "${sel.rotX.toInt()}°") { v ->
                        bones = bones.map { if (it.id == sel.id) it.copy(rotX = v) else it }
                    }
                    ToolSliderRow("Rest Y", sel.rotY, -180f..180f, "${sel.rotY.toInt()}°") { v ->
                        bones = bones.map { if (it.id == sel.id) it.copy(rotY = v) else it }
                    }
                    ToolSliderRow("Rest Z", sel.rotZ, -180f..180f, "${sel.rotZ.toInt()}°") { v ->
                        bones = bones.map { if (it.id == sel.id) it.copy(rotZ = v) else it }
                    }
                }
            }
        }

        Button(
            onClick = {
                onApply(bones)
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("skeleton_apply_button")
        ) {
            Text("Apply Skeleton to Model", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 20. 3D RIG CONTROLS ──────────────────────────

@Composable
fun RigControls3DDialog(
    initialBones: List<Bone3DNode>,
    onApplyPose: (List<Bone3DNode>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var bones by remember { mutableStateOf(initialBones.ifEmpty { Skeleton3DPresets.humanoid() }) }
    var ikTargetX by remember { mutableFloatStateOf(0.45f) }
    var ikTargetY by remember { mutableFloatStateOf(-0.25f) }

    val ikSolution = remember(ikTargetX, ikTargetY) {
        SkeletalIkSolver3D.solveTwoBoneIk(
            targetX = ikTargetX,
            targetY = ikTargetY,
            bone1Len = 0.45f,
            bone2Len = 0.40f
        )
    }

    FocusedToolDialogShell(
        title = "3D Rig & IK Controls",
        subtitle = "Drag target pad to drive inverse kinematics or apply poses",
        icon = Icons.Default.ControlCamera,
        testTag = "rig_controls_3d_dialog",
        onDismiss = onDismiss
    ) {
        Text("2-Bone IK Target Pad", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        ikTargetX = ((change.position.x / size.width) * 2f - 1f).coerceIn(-0.95f, 0.95f)
                        ikTargetY = ((change.position.y / size.height) * 2f - 1f).coerceIn(-0.95f, 0.95f)
                        val sDeg = Math.toDegrees(ikSolution.shoulderAngleRad.toDouble()).toFloat()
                        val eDeg = Math.toDegrees((ikSolution.elbowAngleRad - ikSolution.shoulderAngleRad).toDouble()).toFloat()
                        bones = bones.map { b ->
                            when (b.id) {
                                "r_arm" -> b.copy(rotZ = sDeg + 90f)
                                "r_forearm" -> b.copy(rotZ = eDeg)
                                else -> b
                            }
                        }
                    }
                }
                .testTag("rig_ik_pad")
        ) {
            val origin = Offset(size.width * 0.35f, size.height * 0.55f)
            val s = size.minDimension * 0.46f
            val elbow = Offset(origin.x + ikSolution.elbowX * s, origin.y + ikSolution.elbowY * s)
            val end = Offset(origin.x + ikSolution.endX * s, origin.y + ikSolution.endY * s)
            val target = Offset(origin.x + ikTargetX * s, origin.y + ikTargetY * s)

            drawLine(palette.accentPrimary, origin, elbow, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(palette.accentSecondary, elbow, end, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(palette.textPrimary, 5.dp.toPx(), origin)
            drawCircle(palette.accentPrimary, 5.dp.toPx(), elbow)
            drawCircle(palette.accentSecondary, 6.dp.toPx(), end)
            drawCircle(palette.accentTertiary, 7.dp.toPx(), target, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
        }

        Text("Pose Presets", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToolSelectableChip("Neutral", false, { bones = Skeleton3DPresets.humanoid() })
            }
            item {
                ToolSelectableChip("Wave", false, {
                    bones = Skeleton3DPresets.humanoid().map {
                        when (it.id) {
                            "r_arm" -> it.copy(rotZ = 42f)
                            "r_forearm" -> it.copy(rotZ = -48f)
                            else -> it
                        }
                    }
                })
            }
            item {
                ToolSelectableChip("Action Stride", false, {
                    bones = Skeleton3DPresets.humanoid().map {
                        when (it.id) {
                            "l_arm" -> it.copy(rotZ = -140f, rotX = 28f)
                            "r_arm" -> it.copy(rotZ = 140f, rotX = -28f)
                            "l_leg" -> it.copy(rotX = -32f)
                            "r_leg" -> it.copy(rotX = 30f)
                            else -> it
                        }
                    }
                })
            }
            item {
                ToolSelectableChip("Heroic T-Pose", false, {
                    bones = Skeleton3DPresets.humanoid().map {
                        when (it.id) {
                            "l_arm" -> it.copy(rotZ = -90f)
                            "r_arm" -> it.copy(rotZ = 90f)
                            "l_forearm", "r_forearm" -> it.copy(rotZ = 0f)
                            else -> it
                        }
                    }
                })
            }
        }

        Button(
            onClick = {
                onApplyPose(bones)
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("rig_apply_button")
        ) {
            Text("Apply Character Pose", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 21. 3D SCENE HIERARCHY SEARCH ──────────────────────────

@Composable
fun SceneHierarchySearchDialog(
    objects: List<Studio3DSceneObject>,
    selectedObjectId: String?,
    onSelectObject: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Keyframed", "Rigged", "Hidden")

    val matches = remember(objects, query, filter) {
        val q = query.trim().lowercase()
        objects.filter { obj ->
            val passFilter = when (filter) {
                "Keyframed" -> obj.keyframes.isNotEmpty()
                "Rigged" -> obj.config.skeleton.isNotEmpty()
                "Hidden" -> !obj.isVisible
                else -> true
            }
            val passQuery = q.isEmpty() ||
                obj.name.lowercase().contains(q) ||
                obj.config.source.label.lowercase().contains(q) ||
                obj.config.skeleton.any { it.name.lowercase().contains(q) }
            passFilter && passQuery
        }
    }

    FocusedToolDialogShell(
        title = "Scene Hierarchy Search",
        subtitle = "${matches.size} of ${objects.size} object(s)",
        icon = Icons.Default.Search,
        testTag = "hierarchy_search_dialog",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search objects, meshes, or bones...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("hierarchy_search_input")
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { f ->
                ToolSelectableChip(f, f == filter, { filter = f })
            }
        }
        HorizontalDivider(color = palette.divider)
        if (matches.isEmpty()) {
            Text("No matching 3D objects or skeleton bones found.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            matches.forEach { obj ->
                val sel = obj.id == selectedObjectId
                Surface(
                    color = if (sel) palette.accentPrimary.copy(alpha = 0.16f) else palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(obj.name, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${obj.config.source.label} • ${obj.keyframes.size} KF • ${obj.config.skeleton.size} bones",
                                color = palette.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleVisibility(obj.id) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (obj.isVisible) "Hide" else "Show", fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                onSelectObject(obj.id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Select", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
