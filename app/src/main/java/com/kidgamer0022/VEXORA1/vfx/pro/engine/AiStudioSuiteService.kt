package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

private const val AI_SUITE_TAG = "AiStudioSuiteService"
private const val SUITE_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val SUITE_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val SUITE_IMAGE_MODEL = "gemini-nano-banana-2.1"
private const val SUITE_IMAGE_FALLBACK_MODEL = "gemini-3.1-flash-lite-image"
private const val SUITE_PRIMARY_TIMEOUT_MS = 25_000L
private const val SUITE_FALLBACK_TIMEOUT_MS = 35_000L
private const val SUITE_IMAGE_TIMEOUT_MS = 60_000L

data class AiGeneratedImageAsset(
    val file: File,
    val uriString: String,
    val prompt: String
)

data class AiProjectTip(
    val title: String,
    val detail: String,
    val category: String
)

data class AiRigPlan(
    val preset: RigPreset3D,
    val ikTargetX: Float,
    val ikTargetY: Float,
    val notes: String
)

data class AiLipSyncFrame(
    val timeMs: Long,
    val viseme: String,
    val openness: Float
)

/**
 * Firebase AI Logic suite powering:
 * - AI Effect Generator (structured JSON -> real VideoEffect chain)
 * - AI Project Assistant (structured JSON project review & pacing tips)
 * - AI Image Generator (gemini-nano-banana-2.1 -> saved PNG)
 * - AI Texture Generator (gemini-nano-banana-2.1 -> seamless 3D material texture PNG)
 * - AI Scene Relighting (gemini-nano-banana-2.1 image-to-image relighting)
 * - AI 3D Rigging Advisor (structured JSON -> RigPreset3D + IK target)
 * - AI Lip Sync Analyzer (structured JSON -> viseme mouth-open timeline)
 *
 * Strictly zero mock fallbacks and zero GEMINI_API_KEY usage — routes through Firebase.ai + App Check.
 */
object AiStudioSuiteService {

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val imageGenModel by lazy {
        Firebase.ai.generativeModel(
            modelName = SUITE_IMAGE_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private val imageFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = SUITE_IMAGE_FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isFreeTierZeroQuota(message: String): Boolean {
        val m = message.lowercase()
        return ("free_tier" in m || "free tier" in m) && "limit: 0" in m
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException) return true
        if (e is QuotaExceededException) {
            return !isFreeTierZeroQuota(e.message.orEmpty())
        }
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            if (isFreeTierZeroQuota(m)) return false
            if ("app check" in m || Regex("\\b(?:400|401|403)\\b").containsMatchIn(m)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(m) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit", "deadline").any { it in m }
        }
        return false
    }

    internal fun formatImageGenerationError(e: Exception): String {
        val msg = e.message.orEmpty()
        return when {
            isFreeTierZeroQuota(msg) ->
                "AI image generation requires the Firebase Blaze (pay-as-you-go) plan — free-tier quota is 0. Upgrade your Firebase project in the Firebase Console to enable Gemini image models."
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "Image generation timed out. Please try again."
            e is QuotaExceededException || "quota" in msg.lowercase() || "429" in msg ->
                "Gemini image quota exceeded. Check your Firebase Blaze plan limits or wait a moment and retry."
            else -> e.localizedMessage ?: "Image generation failed."
        }
    }

    private suspend fun generateImageBitmapWithFallback(
        call: suspend (GenerativeModel) -> Bitmap?
    ): Bitmap {
        val first = try {
            withTimeout(SUITE_IMAGE_TIMEOUT_MS) { call(imageGenModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_SUITE_TAG, "Primary image model timed out; failing over to $SUITE_IMAGE_FALLBACK_MODEL", e)
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(AI_SUITE_TAG, "Primary image model hit transient error; failing over to $SUITE_IMAGE_FALLBACK_MODEL", e)
            null
        }
        if (first != null) return first

        return withTimeout(SUITE_IMAGE_TIMEOUT_MS) {
            call(imageFallbackModel)
        } ?: throw IllegalStateException("No image was returned by Gemini.")
    }

    private suspend fun streamJsonWithFallback(schema: Schema, prompt: String): String {
        val primary = createJsonModel(SUITE_PRIMARY_MODEL, ThinkingLevel.LOW, schema)
        val fallback = createJsonModel(SUITE_FALLBACK_MODEL, ThinkingLevel.MINIMAL, schema)
        suspend fun collect(m: GenerativeModel): String {
            val sb = StringBuilder()
            m.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) sb.append(d)
            }
            return sb.toString()
        }
        try {
            return withTimeout(SUITE_PRIMARY_TIMEOUT_MS) { collect(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_SUITE_TAG, "Primary timed out; failing over to $SUITE_FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(AI_SUITE_TAG, "Primary hit transient error; failing over to $SUITE_FALLBACK_MODEL", e)
        }
        return withTimeout(SUITE_FALLBACK_TIMEOUT_MS) { collect(fallback) }
    }

    suspend fun generateCustomEffectChain(description: String): Result<CustomEffectChain> =
        withContext(Dispatchers.IO) {
            try {
                val allowedTypes = EffectType.entries.joinToString(", ") { it.name }
                val schema = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string("Short effect chain name"),
                        "summary" to Schema.string("One-line visual description"),
                        "effects" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "type" to Schema.string("Exact EffectType enum name"),
                                    "intensity" to Schema.double("Intensity 0.1 to 1.0"),
                                    "colorHex" to Schema.string("ARGB hex e.g. 0xFF00E5FF"),
                                    "blendMode" to Schema.string("NORMAL, SCREEN, ADD, OVERLAY, or MULTIPLY")
                                )
                            ),
                            description = "2 to 4 effects to stack"
                        )
                    )
                )
                val prompt = "Design a video VFX chain for: \"$description\". " +
                    "Use ONLY exact type names from: $allowedTypes."
                val jsonStr = streamJsonWithFallback(schema, prompt)
                val root = JSONObject(jsonStr)
                val arr = root.getJSONArray("effects")
                val effects = mutableListOf<VideoEffect>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val type = EffectType.entries.firstOrNull { it.name == o.optString("type") }
                        ?: continue
                    val hexStr = o.optString("colorHex", "0xFF00E5FF").removePrefix("0x").removePrefix("#")
                    val colorHex = hexStr.toLongOrNull(16)?.let { if (it <= 0xFFFFFFL) it or 0xFF000000L else it }
                        ?: 0xFF00E5FFL
                    effects += VideoEffect(
                        type = type,
                        intensity = o.optDouble("intensity", 0.6).toFloat().coerceIn(0.1f, 1f),
                        colorHex = colorHex,
                        customName = root.optString("name").takeIf { it.isNotBlank() }
                    )
                }
                if (effects.isEmpty()) {
                    throw IllegalStateException("AI did not return any matching effects for this prompt.")
                }
                Result.success(
                    CustomEffectChain(
                        name = root.optString("name", "AI Effect Stack"),
                        description = root.optString("summary", description),
                        effects = effects
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_SUITE_TAG, "AI effect generation failed", e)
                Result.failure(e)
            }
        }

    suspend fun analyzeProjectAssistant(project: Project, question: String): Result<List<AiProjectTip>> =
        withContext(Dispatchers.IO) {
            try {
                val schema = Schema.obj(
                    properties = mapOf(
                        "tips" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "title" to Schema.string("Short actionable title"),
                                    "detail" to Schema.string("Clear editing advice"),
                                    "category" to Schema.string("Pacing, Color, Audio, VFX, or Layout")
                                )
                            ),
                            description = "3 to 5 specific project improvements"
                        )
                    )
                )
                val summary = buildString {
                    append("Project: ${project.title}, ${project.aspectRatio.ratioText}, ")
                    append("${project.frameRate.fps}fps, ${project.durationMs}ms. ")
                    append("Tracks: ${project.tracks.size}. ")
                    project.tracks.forEach { t ->
                        append("[${t.type.name}: ${t.clips.size} clips] ")
                    }
                }
                val prompt = "You are a concise film editor reviewing this timeline: $summary. " +
                    "User question: \"$question\". Give 3 to 5 actionable tips."
                val jsonStr = streamJsonWithFallback(schema, prompt)
                val arr = JSONObject(jsonStr).getJSONArray("tips")
                val tips = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    AiProjectTip(
                        title = o.optString("title", "Tip ${i + 1}"),
                        detail = o.optString("detail", ""),
                        category = o.optString("category", "General")
                    )
                }
                Result.success(tips)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_SUITE_TAG, "AI project assistant failed", e)
                Result.failure(e)
            }
        }

    suspend fun generateImageAsset(
        context: Context,
        prompt: String,
        subDir: String = "ai_generated"
    ): Result<AiGeneratedImageAsset> = withContext(Dispatchers.IO) {
        try {
            val bitmap = generateImageBitmapWithFallback { model ->
                val resp = model.generateContent(prompt.trim())
                resp.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image
            }

            val dir = File(context.applicationContext.filesDir, subDir).apply { mkdirs() }
            val outFile = File(dir, "gen_${UUID.randomUUID().toString().replace("-", "").take(10)}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            Result.success(
                AiGeneratedImageAsset(
                    file = outFile,
                    uriString = Uri.fromFile(outFile).toString(),
                    prompt = prompt.trim()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_SUITE_TAG, "AI image generation failed", e)
            Result.failure(IllegalStateException(formatImageGenerationError(e), e))
        }
    }

    suspend fun relightImageAsset(
        context: Context,
        sourceBitmap: Bitmap,
        lightingPrompt: String
    ): Result<AiGeneratedImageAsset> = withContext(Dispatchers.IO) {
        try {
            val scaled = if (maxOf(sourceBitmap.width, sourceBitmap.height) > 1024) {
                val ratio = 1024f / maxOf(sourceBitmap.width, sourceBitmap.height)
                Bitmap.createScaledBitmap(
                    sourceBitmap,
                    (sourceBitmap.width * ratio).toInt().coerceAtLeast(1),
                    (sourceBitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else sourceBitmap

            val bitmap = generateImageBitmapWithFallback { model ->
                val resp = model.generateContent(
                    content {
                        image(scaled)
                        text("Relight this scene while keeping the exact subject and composition: $lightingPrompt")
                    }
                )
                resp.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image
            }

            val dir = File(context.applicationContext.filesDir, "ai_relight").apply { mkdirs() }
            val outFile = File(dir, "relight_${UUID.randomUUID().toString().replace("-", "").take(10)}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            Result.success(
                AiGeneratedImageAsset(
                    file = outFile,
                    uriString = Uri.fromFile(outFile).toString(),
                    prompt = lightingPrompt.trim()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_SUITE_TAG, "AI relighting failed", e)
            Result.failure(IllegalStateException(formatImageGenerationError(e), e))
        }
    }

    suspend fun suggest3DRig(objectName: String, goalDescription: String): Result<AiRigPlan> =
        withContext(Dispatchers.IO) {
            try {
                val schema = Schema.obj(
                    properties = mapOf(
                        "rigPreset" to Schema.string("BIPED_ARM, MECH_LIMB, or SPINE_TAIL"),
                        "ikTargetX" to Schema.double("Target X between -0.9 and 0.9"),
                        "ikTargetY" to Schema.double("Target Y between -0.8 and 0.8"),
                        "notes" to Schema.string("Brief rigging summary")
                    )
                )
                val prompt = "Recommend a 3D skeletal IK rig for object \"$objectName\" with goal: \"$goalDescription\"."
                val json = JSONObject(streamJsonWithFallback(schema, prompt))
                val preset = RigPreset3D.entries.firstOrNull {
                    it.name == json.optString("rigPreset") && it != RigPreset3D.NONE
                } ?: RigPreset3D.BIPED_ARM
                Result.success(
                    AiRigPlan(
                        preset = preset,
                        ikTargetX = json.optDouble("ikTargetX", 0.55).toFloat().coerceIn(-0.9f, 0.9f),
                        ikTargetY = json.optDouble("ikTargetY", -0.15).toFloat().coerceIn(-0.8f, 0.8f),
                        notes = json.optString("notes", "Rig configured")
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_SUITE_TAG, "AI 3D rig advisor failed", e)
                Result.failure(e)
            }
        }

    suspend fun generateLipSyncVisemes(script: String, durationMs: Long): Result<List<AiLipSyncFrame>> =
        withContext(Dispatchers.IO) {
            try {
                val schema = Schema.obj(
                    properties = mapOf(
                        "frames" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "timeMs" to Schema.integer("Timestamp in ms"),
                                    "viseme" to Schema.string("A, E, I, O, U, M, F, or REST"),
                                    "openness" to Schema.double("Mouth openness 0.0 to 1.0")
                                )
                            )
                        )
                    )
                )
                val prompt = "Generate timed lip-sync viseme frames for speech \"$script\" over ${durationMs}ms."
                val arr = JSONObject(streamJsonWithFallback(schema, prompt)).getJSONArray("frames")
                val out = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    AiLipSyncFrame(
                        timeMs = o.optLong("timeMs", 0L).coerceIn(0L, durationMs),
                        viseme = o.optString("viseme", "REST"),
                        openness = o.optDouble("openness", 0.0).toFloat().coerceIn(0f, 1f)
                    )
                }.sortedBy { it.timeMs }
                Result.success(out)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_SUITE_TAG, "AI lip sync generation failed", e)
                Result.failure(e)
            }
        }
}
