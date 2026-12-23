package com.kidgamer0022.supernova.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.kidgamer0022.supernova.engine.AiGeneratedImageAsset
import com.kidgamer0022.supernova.engine.AiLipSyncFrame
import com.kidgamer0022.supernova.engine.AiProjectTip
import com.kidgamer0022.supernova.engine.AiStudioSuiteService
import com.kidgamer0022.supernova.engine.CustomEffectChain
import com.kidgamer0022.supernova.engine.CustomEffectChainStore
import com.kidgamer0022.supernova.model.AnimatableProperty
import com.kidgamer0022.supernova.model.ClipItem
import com.kidgamer0022.supernova.model.Keyframe
import com.kidgamer0022.supernova.model.Project
import com.kidgamer0022.supernova.model.VideoEffect
import com.kidgamer0022.supernova.ui.theme.studioPalette
import kotlinx.coroutines.launch

enum class AiSuiteTab(val label: String) {
    IMAGE("AI Image"),
    EFFECT("AI Effect"),
    RELIGHT("AI Relight"),
    ASSISTANT("AI Assistant"),
    LIP_SYNC("AI Lip Sync")
}

@Composable
fun AiCreatorSuiteDialog(
    project: Project,
    selectedClip: ClipItem?,
    onAddImageClip: (AiGeneratedImageAsset, String) -> Unit,
    onApplyEffects: (String, List<VideoEffect>) -> Unit,
    onApplyKeyframes: (String, AnimatableProperty, List<Keyframe>) -> Unit,
    initialTab: AiSuiteTab = AiSuiteTab.IMAGE,
    singleTabMode: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = studioPalette()

    var tab by remember(initialTab) { mutableStateOf(initialTab) }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    var generatedImage by remember { mutableStateOf<AiGeneratedImageAsset?>(null) }
    var generatedChain by remember { mutableStateOf<CustomEffectChain?>(null) }
    var tips by remember { mutableStateOf<List<AiProjectTip>>(emptyList()) }
    var lipFrames by remember { mutableStateOf<List<AiLipSyncFrame>>(emptyList()) }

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
                .heightIn(max = 650.dp)
                .padding(horizontal = 14.dp)
                .testTag("ai_creator_suite_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Creator Suite", tint = palette.accentSecondary)
                        Column {
                            Text(
                                text = if (singleTabMode) tab.label else "AI Creator Suite",
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Powered by Firebase AI Logic • Gemini", color = palette.textMuted, fontSize = 10.sp)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ai_suite_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                if (!singleTabMode) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AiSuiteTab.entries.forEach { t ->
                            val active = t == tab
                            Surface(
                                color = if (active) palette.accentContainer else palette.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) palette.accentSecondary else palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { tab = t; errorMsg = null; statusMsg = null }
                            ) {
                                Text(
                                    text = t.label,
                                    color = if (active) palette.onAccentContainer else palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        enabled = !busy,
                        label = {
                            Text(
                                when (tab) {
                                    AiSuiteTab.IMAGE -> "Describe image or storyboard frame"
                                    AiSuiteTab.EFFECT -> "Describe the visual effect style"
                                    AiSuiteTab.RELIGHT -> "Describe new scene lighting"
                                    AiSuiteTab.ASSISTANT -> "Ask how to improve this edit"
                                    AiSuiteTab.LIP_SYNC -> "Paste spoken script for lip-sync"
                                },
                                fontSize = 11.sp
                            )
                        },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("ai_suite_prompt_input")
                    )

                    if (errorMsg != null) {
                        Surface(color = palette.danger.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(errorMsg!!, color = palette.danger, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                    if (statusMsg != null) {
                        Surface(color = palette.accentContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(statusMsg!!, color = palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                        }
                    }

                    Button(
                        onClick = {
                            if (busy || prompt.isBlank()) return@Button
                            busy = true
                            errorMsg = null
                            statusMsg = null
                            scope.launch {
                                when (tab) {
                                    AiSuiteTab.IMAGE -> {
                                        val res = AiStudioSuiteService.generateImageAsset(context, prompt)
                                        res.onSuccess { asset ->
                                            generatedImage = asset
                                            statusMsg = "Image ready! Tap Add to Timeline below."
                                        }.onFailure { errorMsg = it.localizedMessage ?: "Image generation failed." }
                                    }
                                    AiSuiteTab.EFFECT -> {
                                        val res = AiStudioSuiteService.generateCustomEffectChain(prompt)
                                        res.onSuccess { chain ->
                                            generatedChain = chain
                                            val updated = listOf(chain) + CustomEffectChainStore.loadChains(context)
                                            CustomEffectChainStore.saveChains(context, updated)
                                            statusMsg = "Created \"${chain.name}\" (${chain.effects.size} effects) & saved to chains."
                                        }.onFailure { errorMsg = it.localizedMessage ?: "Effect generation failed." }
                                    }
                                    AiSuiteTab.RELIGHT -> {
                                        val uriStr = selectedClip?.mediaUri
                                        val bmp = uriStr?.let {
                                            com.kidgamer0022.supernova.data.DeviceMediaScanner.loadFullImageBitmap(context, it, isVideoHint = false)
                                        }
                                        if (bmp == null) {
                                            val res = AiStudioSuiteService.generateImageAsset(context, "Cinematic scene lit with: $prompt", subDir = "ai_relight")
                                            res.onSuccess { asset ->
                                                generatedImage = asset
                                                statusMsg = "Generated relit scene image."
                                            }.onFailure { errorMsg = it.localizedMessage ?: "Relighting failed." }
                                        } else {
                                            val androidBmp = bmp.asAndroidBitmap()
                                            val res = AiStudioSuiteService.relightImageAsset(context, androidBmp, prompt)
                                            res.onSuccess { asset ->
                                                generatedImage = asset
                                                statusMsg = "Relit scene image ready!"
                                            }.onFailure { errorMsg = it.localizedMessage ?: "Relighting failed." }
                                        }
                                    }
                                    AiSuiteTab.ASSISTANT -> {
                                        val res = AiStudioSuiteService.analyzeProjectAssistant(project, prompt)
                                        res.onSuccess { list ->
                                            tips = list
                                            statusMsg = "Generated ${list.size} editing recommendations."
                                        }.onFailure { errorMsg = it.localizedMessage ?: "Assistant failed." }
                                    }
                                    AiSuiteTab.LIP_SYNC -> {
                                        val dur = selectedClip?.durationMs ?: 4000L
                                        val res = AiStudioSuiteService.generateLipSyncVisemes(prompt, dur)
                                        res.onSuccess { frames ->
                                            lipFrames = frames
                                            statusMsg = "Generated ${frames.size} lip-sync viseme keyframes."
                                        }.onFailure { errorMsg = it.localizedMessage ?: "Lip-sync analysis failed." }
                                    }
                                }
                                busy = false
                            }
                        },
                        enabled = !busy && prompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentSecondary, contentColor = palette.onAccentPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_suite_run_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(color = palette.onAccentPrimary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (tab == AiSuiteTab.IMAGE || tab == AiSuiteTab.RELIGHT) "Generating (30–60s)…" else "Thinking…", fontSize = 12.sp)
                        } else {
                            Text("Generate with Gemini", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    // Result display
                    val img = generatedImage
                    if (img != null && (tab == AiSuiteTab.IMAGE || tab == AiSuiteTab.RELIGHT)) {
                        AsyncImage(
                            model = img.file,
                            contentDescription = "AI generated image preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = {
                                onAddImageClip(img, if (tab == AiSuiteTab.RELIGHT) "AI Relit Scene" else "AI Image")
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Add to Timeline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    val chain = generatedChain
                    if (chain != null && tab == AiSuiteTab.EFFECT) {
                        Surface(color = palette.surface, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(chain.name, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(chain.description, color = palette.textSecondary, fontSize = 11.sp)
                                chain.effects.forEach { e ->
                                    Text("• ${e.effectiveName} (${(e.intensity * 100).toInt()}%)", color = palette.accentPrimary, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = {
                                        val clip = selectedClip ?: run { errorMsg = "Select a clip first."; return@Button }
                                        onApplyEffects(clip.id, clip.effects + chain.effects)
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Apply Effect Chain to Clip", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (tab == AiSuiteTab.ASSISTANT && tips.isNotEmpty()) {
                        tips.forEach { tip ->
                            Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${tip.category.uppercase()} • ${tip.title}", color = palette.accentPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(tip.detail, color = palette.textSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    if (tab == AiSuiteTab.LIP_SYNC && lipFrames.isNotEmpty()) {
                        Button(
                            onClick = {
                                val clip = selectedClip ?: run { errorMsg = "Select a clip first."; return@Button }
                                val kfs = lipFrames.map { f ->
                                    Keyframe(timeMs = f.timeMs, value = (0.95f + f.openness * 0.28f))
                                }
                                onApplyKeyframes(clip.id, AnimatableProperty.SCALE_Y, kfs)
                                statusMsg = "Baked ${kfs.size} lip-sync keyframes onto ${clip.title}."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Bake Lip-Sync Motion to Clip", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
