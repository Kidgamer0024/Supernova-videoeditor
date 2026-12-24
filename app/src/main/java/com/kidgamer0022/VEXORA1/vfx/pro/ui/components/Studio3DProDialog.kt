package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AiStudioSuiteService
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ConstraintType3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.EnvironmentPreset3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DParser
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DRenderer.drawModel3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ParticleConfig3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ParticlePreset3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ParticleSimulator3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.PhysicsConfig3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.PhysicsSimulator3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProceduralModelType
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProceduralModeler3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.RenderPass3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.RenderPassExporter3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.RigPreset3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SkeletalIkSolver3D
import com.kidgamer0022.VEXORA1.vfx.pro.engine.Studio3DProSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe3DEntry
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource
import com.kidgamer0022.VEXORA1.vfx.pro.model.RenderMode3D
import com.kidgamer0022.VEXORA1.vfx.pro.model.Studio3DSceneObject
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

enum class Pro3DTab(val label: String) {
    MODEL("Procedural Modeling"),
    PARTICLES("3D Particles"),
    PHYSICS("Physics Simulation"),
    RIG_IK("Rig & IK"),
    CONSTRAINTS("Object Constraints"),
    ENVIRONMENT("Environment & Lighting"),
    RENDER_PASSES("Render Passes"),
    AI_TEX("AI Texture Generator")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Studio3DProDialog(
    activeObject: Studio3DSceneObject,
    sceneObjects: List<Studio3DSceneObject>,
    settings: Studio3DProSettings,
    initialTab: Pro3DTab = Pro3DTab.MODEL,
    singleTabMode: Boolean = false,
    onUpdateSettings: (Studio3DProSettings) -> Unit,
    onApplyProceduralMesh: (String, String, com.kidgamer0022.VEXORA1.vfx.pro.model.Mesh3DData) -> Unit,
    onBakePhysicsKeyframes: (List<Keyframe3DEntry>) -> Unit,
    onApplyTextureUri: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = studioPalette()

    var tab by remember(initialTab) { mutableStateOf(initialTab) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    var procType by remember { mutableStateOf(ProceduralModelType.PARAMETRIC_GEAR) }
    var procComplexity by remember { mutableFloatStateOf(0.55f) }
    var procTwist by remember { mutableFloatStateOf(0.5f) }
    var procExtrusion by remember { mutableFloatStateOf(0.45f) }

    var gravity by remember { mutableFloatStateOf(9.8f) }
    var bounce by remember { mutableFloatStateOf(0.65f) }
    var initialVy by remember { mutableFloatStateOf(-2.4f) }

    var texPrompt by remember { mutableStateOf("") }
    var rigGoal by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    var animSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(tab) {
        while (isActive) {
            animSec += 0.033f
            delay(33L)
        }
    }

    val procMesh = remember(procType, procComplexity, procTwist, procExtrusion) {
        ProceduralModeler3D.buildMesh(procType, procComplexity, procTwist, procExtrusion)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.darkBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 14.dp)
                .testTag("studio_3d_pro_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (singleTabMode) tab.label else "3D Pro Lab",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text("Active Object: ${activeObject.name}", color = palette.textMuted, fontSize = 10.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("studio_3d_pro_close")) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close ${if (singleTabMode) tab.label else "3D Pro Lab"}",
                            tint = palette.textSecondary
                        )
                    }
                }

                if (!singleTabMode) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Pro3DTab.entries.forEach { t ->
                            val active = t == tab
                            Surface(
                                color = if (active) palette.accentContainer else palette.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { tab = t; statusMsg = null }
                            ) {
                                Text(
                                    text = t.label,
                                    color = if (active) palette.onAccentContainer else palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                if (statusMsg != null) {
                    Surface(color = palette.accentContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(statusMsg!!, color = palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (tab) {
                        Pro3DTab.MODEL -> {
                            val previewCfg = remember(animSec) {
                                Model3DConfig(
                                    source = Model3DSource.IMPORTED_FILE,
                                    rotationX = 20f,
                                    rotationY = (animSec * 42f) % 360f,
                                    materialColorHex = activeObject.config.materialColorHex,
                                    renderMode = RenderMode3D.SHADED
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    translate(size.width / 2f, size.height / 2f) {
                                        drawModel3D(procMesh, previewCfg, size.minDimension * 1.15f)
                                    }
                                }
                                Text(
                                    text = "${procMesh.vertices.size} verts • ${procMesh.faces.size} tris",
                                    color = palette.success,
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ProceduralModelType.entries.forEach { pt ->
                                    val active = pt == procType
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable { procType = pt }
                                    ) {
                                        Text(pt.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            Pro3DSlider("Complexity", procComplexity, 0f..1f, "${(procComplexity * 100).toInt()}%") { procComplexity = it }
                            Pro3DSlider("Twist/Freq", procTwist, 0f..1f, "${(procTwist * 100).toInt()}%") { procTwist = it }
                            Pro3DSlider("Extrusion", procExtrusion, 0.1f..1f, "${(procExtrusion * 100).toInt()}%") { procExtrusion = it }
                            Button(
                                onClick = {
                                    val key = "proc://${procType.name.lowercase()}_${System.currentTimeMillis()}"
                                    Mesh3DParser.registerCustomMesh(key, procMesh)
                                    onApplyProceduralMesh(key, procMesh.name, procMesh)
                                    statusMsg = "Applied parametric \"${procMesh.name}\" to ${activeObject.name}."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Apply Parametric Mesh to Object", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Pro3DTab.PARTICLES -> {
                            val pc = settings.particles
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(settings.environment.bottomHex))
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height * 0.58f
                                    ParticleSimulator3D.sample(pc, animSec).forEach { p ->
                                        drawCircle(
                                            color = Color(pc.colorHex).copy(alpha = p.alpha),
                                            radius = p.radius,
                                            center = Offset(cx + p.x * size.minDimension * 0.42f, cy + p.y * size.minDimension * 0.42f)
                                        )
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ParticlePreset3D.entries.forEach { preset ->
                                    val active = preset == pc.preset
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            onUpdateSettings(settings.copy(particles = pc.copy(preset = preset, colorHex = if (preset == ParticlePreset3D.NONE) pc.colorHex else preset.colorHex)))
                                        }
                                    ) {
                                        Text(preset.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            Pro3DSlider("Count", pc.count.toFloat(), 10f..120f, "${pc.count}") {
                                onUpdateSettings(settings.copy(particles = pc.copy(count = it.toInt())))
                            }
                            Pro3DSlider("Spread", pc.spread, 0.2f..1.8f, String.format(Locale.US, "%.1f", pc.spread)) {
                                onUpdateSettings(settings.copy(particles = pc.copy(spread = it)))
                            }
                            Pro3DSlider("Speed", pc.speedMultiplier, 0.3f..2.5f, String.format(Locale.US, "%.1fx", pc.speedMultiplier)) {
                                onUpdateSettings(settings.copy(particles = pc.copy(speedMultiplier = it)))
                            }
                        }

                        Pro3DTab.PHYSICS -> {
                            Text("Rigid-Body Gravity & Bounce Physics", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Pro3DSlider("Gravity", gravity, 1f..20f, String.format(Locale.US, "%.1f", gravity)) { gravity = it }
                            Pro3DSlider("Bounce", bounce, 0.1f..0.95f, "${(bounce * 100).toInt()}%") { bounce = it }
                            Pro3DSlider("Launch Vy", initialVy, -5f..2f, String.format(Locale.US, "%.1f", initialVy)) { initialVy = it }
                            Button(
                                onClick = {
                                    val kfs = PhysicsSimulator3D.bakeBounceKeyframes(
                                        base = activeObject.config,
                                        physics = PhysicsConfig3D(
                                            gravity = gravity,
                                            bounceRestitution = bounce,
                                            initialVelocityY = initialVy
                                        )
                                    )
                                    onBakePhysicsKeyframes(kfs)
                                    statusMsg = "Baked ${kfs.size} physics keyframes onto ${activeObject.name}!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Simulate & Bake Physics Keyframes", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Pro3DTab.RIG_IK -> {
                            val ik = remember(settings.ikTargetX, settings.ikTargetY) {
                                SkeletalIkSolver3D.solveTwoBoneIk(settings.ikTargetX, settings.ikTargetY)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val origin = Offset(size.width * 0.35f, size.height * 0.55f)
                                    val unit = size.minDimension * 0.55f
                                    val elbow = Offset(origin.x + ik.elbowX * unit, origin.y + ik.elbowY * unit)
                                    val wrist = Offset(origin.x + ik.endX * unit, origin.y + ik.endY * unit)
                                    val target = Offset(origin.x + settings.ikTargetX * unit, origin.y + settings.ikTargetY * unit)
                                    drawLine(Color(0xFF00E5FF), origin, elbow, strokeWidth = 10f)
                                    drawLine(Color(0xFFFF4FD8), elbow, wrist, strokeWidth = 8f)
                                    drawCircle(Color.White, 8f, origin)
                                    drawCircle(Color(0xFF00E5FF), 7f, elbow)
                                    drawCircle(Color(0xFFFFEA00), 9f, target)
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RigPreset3D.entries.forEach { rp ->
                                    val active = rp == settings.rigPreset
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            onUpdateSettings(settings.copy(rigPreset = rp))
                                        }
                                    ) {
                                        Text(rp.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            Pro3DSlider("IK Target X", settings.ikTargetX, -0.9f..0.95f, String.format(Locale.US, "%.2f", settings.ikTargetX)) {
                                onUpdateSettings(settings.copy(ikTargetX = it))
                            }
                            Pro3DSlider("IK Target Y", settings.ikTargetY, -0.8f..0.8f, String.format(Locale.US, "%.2f", settings.ikTargetY)) {
                                onUpdateSettings(settings.copy(ikTargetY = it))
                            }
                            OutlinedTextField(
                                value = rigGoal,
                                onValueChange = { rigGoal = it },
                                label = { Text("AI 3D Rigging Goal", fontSize = 11.sp) },
                                placeholder = { Text("Waving robot arm", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedButton(
                                onClick = {
                                    if (busy || rigGoal.isBlank()) return@OutlinedButton
                                    busy = true
                                    scope.launch {
                                        val res = AiStudioSuiteService.suggest3DRig(activeObject.name, rigGoal)
                                        busy = false
                                        res.onSuccess { plan ->
                                            onUpdateSettings(settings.copy(rigPreset = plan.preset, ikTargetX = plan.ikTargetX, ikTargetY = plan.ikTargetY))
                                            statusMsg = "AI Rig: ${plan.preset.label} — ${plan.notes}"
                                        }.onFailure { statusMsg = it.localizedMessage ?: "AI rigging failed." }
                                    }
                                },
                                enabled = !busy,
                                border = BorderStroke(1.dp, palette.accentSecondary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Auto-Configure Rig with Gemini", color = palette.accentSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Pro3DTab.ENVIRONMENT -> {
                            Text("Environment & Volumetric Lighting", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                EnvironmentPreset3D.entries.forEach { ep ->
                                    val active = ep == settings.environment
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            onUpdateSettings(settings.copy(environment = ep))
                                        }
                                    ) {
                                        Text(ep.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Ground Grid Floor", color = palette.textSecondary, fontSize = 11.sp)
                                Switch(checked = settings.showGridFloor, onCheckedChange = { onUpdateSettings(settings.copy(showGridFloor = it)) })
                            }
                            Pro3DSlider("Fog Density", settings.fogDensity, 0f..1f, "${(settings.fogDensity * 100).toInt()}%") {
                                onUpdateSettings(settings.copy(fogDensity = it))
                            }
                            Pro3DSlider("Volumetric", settings.volumetricLightIntensity, 0f..1f, "${(settings.volumetricLightIntensity * 100).toInt()}%") {
                                onUpdateSettings(settings.copy(volumetricLightIntensity = it))
                            }
                            OutlinedTextField(
                                value = settings.decalText,
                                onValueChange = { onUpdateSettings(settings.copy(decalText = it.take(18))) },
                                label = { Text("3D Surface Decal Text / Badge", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Pro3DTab.CONSTRAINTS -> {
                            Text("Object Constraints", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Control how ${activeObject.name} moves relative to other objects in the scene.", color = palette.textSecondary, fontSize = 11.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ConstraintType3D.entries.forEach { ct ->
                                    val active = ct == settings.constraintType
                                    val targetId = sceneObjects.firstOrNull { it.id != activeObject.id }?.id
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            onUpdateSettings(settings.copy(constraintType = ct, constraintTargetId = targetId))
                                        }
                                    ) {
                                        Text(ct.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                                    }
                                }
                            }
                            val targetObjName = sceneObjects.firstOrNull { it.id == settings.constraintTargetId }?.name
                            Text(
                                text = if (targetObjName != null) "Target Object: $targetObjName" else "Add another object to the scene to bind constraints.",
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }

                        Pro3DTab.RENDER_PASSES -> {
                            Text("Render Passes & Export", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Export separate lighting, depth, or object mask layers as PNG.", color = palette.textSecondary, fontSize = 11.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RenderPass3D.entries.forEach { rp ->
                                    val active = rp == settings.renderPass
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            onUpdateSettings(settings.copy(renderPass = rp))
                                        }
                                    ) {
                                        Text(rp.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val mesh = Mesh3DParser.getOrBuildMesh(context, activeObject.config)
                                        val res = RenderPassExporter3D.exportPassPng(context, settings.renderPass, mesh, settings.environment)
                                        res.onSuccess { f -> statusMsg = "Exported ${settings.renderPass.label} PNG (${f.name})." }
                                            .onFailure { statusMsg = it.localizedMessage ?: "Export failed." }
                                    }
                                },
                                border = BorderStroke(1.dp, palette.accentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Export ${settings.renderPass.label} Pass PNG", color = palette.accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Pro3DTab.AI_TEX -> {
                            Text("AI Seamless Texture Generator", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Generate a custom material texture with Gemini and apply it straight onto ${activeObject.name}.", color = palette.textSecondary, fontSize = 11.sp)
                            OutlinedTextField(
                                value = texPrompt,
                                onValueChange = { texPrompt = it },
                                label = { Text("Material description", fontSize = 11.sp) },
                                placeholder = { Text("Brushed gold carbon fiber seamless texture", fontSize = 11.sp) },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (busy || texPrompt.isBlank()) return@Button
                                    busy = true
                                    scope.launch {
                                        val res = AiStudioSuiteService.generateImageAsset(
                                            context = context,
                                            prompt = "Seamless tileable 3D PBR surface texture map, flat lighting, no perspective: $texPrompt",
                                            subDir = "ai_textures"
                                        )
                                        busy = false
                                        res.onSuccess { asset ->
                                            onApplyTextureUri(asset.uriString)
                                            statusMsg = "Applied AI texture to ${activeObject.name}!"
                                        }.onFailure { statusMsg = it.localizedMessage ?: "Texture generation failed." }
                                    }
                                },
                                enabled = !busy && texPrompt.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentSecondary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                if (busy) CircularProgressIndicator(color = palette.onAccentPrimary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate & Apply Texture", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Pro3DSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.width(74.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary),
            modifier = Modifier.weight(1f)
        )
        Text(readout, color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(46.dp))
    }
}
