package com.kidgamer0022.VEXORA1.vfx.pro.data.local

import com.kidgamer0022.VEXORA1.vfx.pro.model.AnimatableProperty
import com.kidgamer0022.VEXORA1.vfx.pro.model.AspectRatio
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioEnvelopePoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioProcessingConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.Bone3DNode
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraDof3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraMotionPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraTrackPoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.ChannelCurve
import com.kidgamer0022.VEXORA1.vfx.pro.model.ChromaKeyConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipBlendMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipOutlineConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipMarker
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipTransition
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorWheelValue
import com.kidgamer0022.VEXORA1.vfx.pro.model.CurveBreakpoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.CurvePoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.EasingType
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentHdrPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentMap3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.FrameRate
import com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.GradientKind
import com.kidgamer0022.VEXORA1.vfx.pro.model.HslAdjustment
import com.kidgamer0022.VEXORA1.vfx.pro.model.HslBand
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.KeyframeTrack
import com.kidgamer0022.VEXORA1.vfx.pro.model.Library3DModel
import com.kidgamer0022.VEXORA1.vfx.pro.model.LightConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.LightEasingCurve
import com.kidgamer0022.VEXORA1.vfx.pro.model.LightPresetStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.LightTransitionAnim
import com.kidgamer0022.VEXORA1.vfx.pro.model.LightType
import com.kidgamer0022.VEXORA1.vfx.pro.model.LodSystem3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.LutPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskKeyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskShapeType
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskVertex
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource
import com.kidgamer0022.VEXORA1.vfx.pro.model.MotionBlurConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MultiCamAngle
import com.kidgamer0022.VEXORA1.vfx.pro.model.MultiCamConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.NestedCompConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.NullConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.NullMarkerStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.Primitive3DShape
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProxyStatus
import com.kidgamer0022.VEXORA1.vfx.pro.model.RenderMode3D
import com.kidgamer0022.VEXORA1.vfx.pro.model.ShapeConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ShapeType
import com.kidgamer0022.VEXORA1.vfx.pro.model.SpeedRampPoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.StabilizationConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.StabilizationOffsetPoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.StickerConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.StickerType
import com.kidgamer0022.VEXORA1.vfx.pro.model.TextAnimationType
import com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.TextFontChoice
import com.kidgamer0022.VEXORA1.vfx.pro.model.Track
import com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType
import com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState
import com.kidgamer0022.VEXORA1.vfx.pro.model.TransitionType
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import org.json.JSONArray
import org.json.JSONObject

/**
 * Dependency-free JSON serializer for full [Project] timelines (tracks, clips, keyframes,
 * easing breakpoints, color grading, effects, masks, 3D model configs, and camera tracking).
 * Uses Android's built-in org.json so Room & Firestore preserve full timelines seamlessly.
 */
object ProjectJsonCodec {

    fun encode(project: Project): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("id", project.id)
        root.put("title", project.title)
        root.put("aspectRatio", project.aspectRatio.name)
        root.put("frameRate", project.frameRate.name)
        root.put("resolution", project.resolution.name)
        root.put("durationMs", project.durationMs)
        root.put("createdAt", project.createdAt)
        root.put("updatedAt", project.updatedAt)
        root.put("masterColorGrading", encodeColorGrading(project.masterColorGrading))
        if (project.previewBgColorHex != null) {
            root.put("previewBgColorHex", project.previewBgColorHex)
        }

        val tracksArr = JSONArray()
        project.tracks.forEach { track ->
            tracksArr.put(encodeTrack(track))
        }
        root.put("tracks", tracksArr)
        return root.toString()
    }

    fun encodeBoundedForCloud(project: Project, maxChars: Int = 840_000): String {
        val full = encode(project)
        if (full.length <= maxChars) return full
        val trimmedWaveforms = project.copy(
            tracks = project.tracks.map { track ->
                track.copy(
                    clips = track.clips.map { clip ->
                        clip.copy(
                            waveformSamples = clip.waveformSamples.take(32),
                            cameraTrackPoints = clip.cameraTrackPoints.take(60)
                        )
                    }
                )
            }
        )
        val pass1 = encode(trimmedWaveforms)
        if (pass1.length <= maxChars) return pass1
        val strippedSamples = project.copy(
            tracks = project.tracks.map { track ->
                track.copy(
                    clips = track.clips.map { clip ->
                        clip.copy(waveformSamples = emptyList(), cameraTrackPoints = emptyList())
                    }
                )
            }
        )
        return encode(strippedSamples)
    }

    fun decode(jsonStr: String): Project? {
        if (jsonStr.isBlank()) return null
        return runCatching {
            val root = JSONObject(jsonStr)
            val id = root.optString("id", "").ifBlank { return null }
            val title = root.optString("title", "Untitled Project")
            val aspectRatio = safeEnum(root.optString("aspectRatio"), AspectRatio.PORTRAIT_9_16)
            val frameRate = safeEnum(root.optString("frameRate"), FrameRate.FPS_60)
            val resolution = safeEnum(root.optString("resolution"), ExportResolution.FHD_1080P)
            val durationMs = root.optLong("durationMs", 10_000L).coerceAtLeast(500L)
            val createdAt = root.optLong("createdAt", System.currentTimeMillis())
            val updatedAt = root.optLong("updatedAt", createdAt)
            val masterGrading = root.optJSONObject("masterColorGrading")
                ?.let { decodeColorGrading(it) } ?: ColorGradingSettings()
            val previewBgColorHex = if (root.has("previewBgColorHex") && !root.isNull("previewBgColorHex")) {
                root.optLong("previewBgColorHex")
            } else null

            val tracks = mutableListOf<Track>()
            val tracksArr = root.optJSONArray("tracks")
            if (tracksArr != null) {
                for (i in 0 until tracksArr.length()) {
                    val obj = tracksArr.optJSONObject(i) ?: continue
                    tracks += decodeTrack(obj)
                }
            }

            Project(
                id = id,
                title = title,
                aspectRatio = aspectRatio,
                frameRate = frameRate,
                resolution = resolution,
                durationMs = durationMs,
                tracks = tracks,
                masterColorGrading = masterGrading,
                previewBgColorHex = previewBgColorHex,
                createdAt = createdAt,
                updatedAt = updatedAt
            )
        }.getOrNull()
    }

    private fun encodeTrack(track: Track): JSONObject {
        val obj = JSONObject()
        obj.put("id", track.id)
        obj.put("name", track.name)
        obj.put("type", track.type.name)
        obj.put("isMuted", track.isMuted)
        obj.put("isLocked", track.isLocked)
        obj.put("isVisible", track.isVisible)
        val clipsArr = JSONArray()
        track.clips.forEach { clipsArr.put(encodeClip(it)) }
        obj.put("clips", clipsArr)
        return obj
    }

    private fun decodeTrack(obj: JSONObject): Track {
        val clips = mutableListOf<ClipItem>()
        val clipsArr = obj.optJSONArray("clips")
        if (clipsArr != null) {
            for (i in 0 until clipsArr.length()) {
                val clipObj = clipsArr.optJSONObject(i) ?: continue
                clips += decodeClip(clipObj)
            }
        }
        return Track(
            id = obj.optString("id"),
            name = obj.optString("name", "Track"),
            type = safeEnum(obj.optString("type"), TrackType.MAIN_VIDEO),
            isMuted = obj.optBoolean("isMuted", false),
            isLocked = obj.optBoolean("isLocked", false),
            isVisible = obj.optBoolean("isVisible", true),
            clips = clips
        )
    }

    private fun encodeClip(clip: ClipItem): JSONObject {
        val obj = JSONObject()
        obj.put("id", clip.id)
        obj.put("trackId", clip.trackId)
        obj.put("title", clip.title)
        obj.put("type", clip.type.name)
        if (clip.assetResId != null) obj.put("assetResId", clip.assetResId)
        if (clip.mediaUri != null) obj.put("mediaUri", clip.mediaUri)
        obj.put("colorHex", clip.colorHex)
        obj.put("startTimeMs", clip.startTimeMs)
        obj.put("durationMs", clip.durationMs)
        obj.put("speed", clip.speed.toDouble())
        obj.put("preserveAudioPitch", clip.preserveAudioPitch)
        obj.put("isReversed", clip.isReversed)
        obj.put("volume", clip.volume.toDouble())
        obj.put("isLocked", clip.isLocked)
        if (clip.zOrder != 0) obj.put("zOrder", clip.zOrder)
        if (clip.parentClipId != null) obj.put("parentClipId", clip.parentClipId)

        obj.put("baseTransform", JSONObject().apply {
            put("positionX", clip.baseTransform.positionX.toDouble())
            put("positionY", clip.baseTransform.positionY.toDouble())
            put("positionZ", clip.baseTransform.positionZ.toDouble())
            put("scaleX", clip.baseTransform.scaleX.toDouble())
            put("scaleY", clip.baseTransform.scaleY.toDouble())
            if (clip.baseTransform.flipX) put("flipX", true)
            if (clip.baseTransform.flipY) put("flipY", true)
            put("rotation", clip.baseTransform.rotation.toDouble())
            put("skewX", clip.baseTransform.skewX.toDouble())
            put("skewY", clip.baseTransform.skewY.toDouble())
            put("opacity", clip.baseTransform.opacity.toDouble())
            put("pivotX", clip.baseTransform.pivotX.toDouble())
            put("pivotY", clip.baseTransform.pivotY.toDouble())
        })

        val kfTracksObj = JSONObject()
        clip.keyframeTracks.forEach { (prop, track) ->
            val arr = JSONArray()
            track.keyframes.forEach { kf ->
                arr.put(JSONObject().apply {
                    put("id", kf.id)
                    put("timeMs", kf.timeMs)
                    put("value", kf.value.toDouble())
                    put("easing", encodeEasing(kf.easing))
                })
            }
            kfTracksObj.put(prop.name, arr)
        }
        obj.put("keyframeTracks", kfTracksObj)

        obj.put("colorGrading", encodeColorGrading(clip.colorGrading))

        val effectsArr = JSONArray()
        clip.effects.forEach { eff ->
            effectsArr.put(JSONObject().apply {
                put("id", eff.id)
                put("type", eff.type.name)
                put("isEnabled", eff.isEnabled)
                put("intensity", eff.intensity.toDouble())
                put("speed", eff.speed.toDouble())
                put("startOffsetMs", eff.startOffsetMs)
                if (eff.durationMs != null) put("durationMs", eff.durationMs)
                if (eff.presetId != null) put("presetId", eff.presetId)
                if (eff.customName != null) put("customName", eff.customName)
                if (eff.category != null) put("category", eff.category)
                if (eff.kernel != null) put("kernel", eff.kernel.name)
                put("paramA", eff.paramA.toDouble())
                put("paramB", eff.paramB.toDouble())
                put("colorHex", eff.colorHex)
                put("paramALabel", eff.paramALabel)
                put("paramBLabel", eff.paramBLabel)
                put("paramC", eff.paramC.toDouble())
                put("paramCLabel", eff.paramCLabel)
                put("secondaryColorHex", eff.secondaryColorHex)
                put("supportsSecondaryColor", eff.supportsSecondaryColor)
                put("variantEnabled", eff.variantEnabled)
                put("variantLabel", eff.variantLabel)
                put("motionCurve", eff.motionCurve)
                put("playbackMode", eff.playbackMode)
                put("depthTiltX", eff.depthTiltX.toDouble())
                put("depthTiltY", eff.depthTiltY.toDouble())
                put("depthExtrusion", eff.depthExtrusion.toDouble())
                put("depthSlices", eff.depthSlices)
                put("depthPerspective", eff.depthPerspective.toDouble())
                put("depthShadowStrength", eff.depthShadowStrength.toDouble())
                put("depthRimLight", eff.depthRimLight.toDouble())
                put("depthAutoOrbit", eff.depthAutoOrbit)
                put("copyBgMirrorCount", eff.copyBgMirrorCount)
                put("copyBgLayoutMode", eff.copyBgLayoutMode)
                put("copyBgSpread", eff.copyBgSpread.toDouble())
                put("copyBgScaleStep", eff.copyBgScaleStep.toDouble())
                put("copyBgAngleDeg", eff.copyBgAngleDeg.toDouble())
                put("copyBgOpacityDecay", eff.copyBgOpacityDecay.toDouble())
                put("copyBgFlipAlternate", eff.copyBgFlipAlternate)
                put("copyBgTintMix", eff.copyBgTintMix.toDouble())
                if (eff.keyframes.isNotEmpty()) {
                    val fxKfArr = JSONArray()
                    eff.keyframes.forEach { kf ->
                        fxKfArr.put(JSONObject().apply {
                            put("id", kf.id)
                            put("timeMs", kf.timeMs)
                            put("value", kf.value.toDouble())
                            put("easing", encodeEasing(kf.easing))
                        })
                    }
                    put("keyframes", fxKfArr)
                }
                if (eff.paramKeyframes.isNotEmpty()) {
                    put("paramKeyframes", encodeParamKeyframeMap(eff.paramKeyframes))
                }
            })
        }
        obj.put("effects", effectsArr)

        val masksArr = JSONArray()
        clip.masks.forEach { mask -> masksArr.put(encodeMask(mask)) }
        obj.put("masks", masksArr)

        clip.textConfig?.let { tc ->
            obj.put("textConfig", JSONObject().apply {
                put("text", tc.text)
                put("fontSizeSp", tc.fontSizeSp.toDouble())
                put("textColor", tc.textColor)
                put("isBold", tc.isBold)
                put("strokeColor", tc.strokeColor)
                put("strokeWidth", tc.strokeWidth.toDouble())
                put("letterSpacing", tc.letterSpacing.toDouble())
                put("fontChoice", tc.fontChoice.name)
                put("animationType", tc.animationType.name)
                put("animationSpeed", tc.animationSpeed.toDouble())
                put("hasBackgroundPill", tc.hasBackgroundPill)
                put("backgroundColor", tc.backgroundColor)
                put("backgroundCornerRadius", tc.backgroundCornerRadius.toDouble())
                put("shadowEnabled", tc.shadowEnabled)
                if (tc.templateId != null) put("templateId", tc.templateId)
            })
        }

        clip.shapeConfig?.let { sc ->
            obj.put("shapeConfig", JSONObject().apply {
                put("type", sc.type.name)
                put("fillColor", sc.fillColor)
                put("strokeColor", sc.strokeColor)
                put("strokeWidth", sc.strokeWidth.toDouble())
                put("cornerRadius", sc.cornerRadius.toDouble())
            })
        }

        clip.gradientConfig?.let { gc ->
            obj.put("gradientConfig", JSONObject().apply {
                put("kind", gc.kind.name)
                put("startColorHex", gc.startColorHex)
                put("midColorHex", gc.midColorHex)
                put("endColorHex", gc.endColorHex)
                put("useMidColor", gc.useMidColor)
                put("angleDeg", gc.angleDeg.toDouble())
                put("midpoint", gc.midpoint.toDouble())
                put("opacity", gc.opacity.toDouble())
                put("animateSpeed", gc.animateSpeed.toDouble())
            })
        }

        clip.outlineConfig?.let { oc ->
            obj.put("outlineConfig", JSONObject().apply {
                put("enabled", oc.enabled)
                put("colorHex", oc.colorHex)
                put("widthDp", oc.widthDp.toDouble())
                put("opacity", oc.opacity.toDouble())
                put("cornerRadiusDp", oc.cornerRadiusDp.toDouble())
            })
        }

        if (clip.elementParamKeyframes.isNotEmpty()) {
            obj.put("elementParamKeyframes", encodeParamKeyframeMap(clip.elementParamKeyframes))
        }

        clip.stickerConfig?.let { st ->
            obj.put("stickerConfig", JSONObject().apply {
                put("type", st.type.name)
                put("primaryColorHex", st.primaryColorHex)
                put("accentColorHex", st.accentColorHex)
                put("badgeText", st.badgeText)
                put("showOutline", st.showOutline)
            })
        }

        clip.nullConfig?.let { nc ->
            obj.put("nullConfig", JSONObject().apply {
                put("markerStyle", nc.markerStyle.name)
                put("markerColorHex", nc.markerColorHex)
                put("showGuide", nc.showGuide)
                put("showLinkLines", nc.showLinkLines)
                put("anchorOffsetX", nc.anchorOffsetX.toDouble())
                put("anchorOffsetY", nc.anchorOffsetY.toDouble())
                put("inheritPosition", nc.inheritPosition)
                put("inheritScale", nc.inheritScale)
                put("inheritRotation", nc.inheritRotation)
                put("influence", nc.influence.toDouble())
            })
        }

        clip.cameraConfig?.let { cc ->
            obj.put("cameraConfig", JSONObject().apply {
                put("zoom", cc.zoom.toDouble())
                put("panX", cc.panX.toDouble())
                put("panY", cc.panY.toDouble())
                put("rollDegrees", cc.rollDegrees.toDouble())
                put("fovDegrees", cc.fovDegrees.toDouble())
                put("depthBlur", cc.depthBlur.toDouble())
                put("handheldShake", cc.handheldShake.toDouble())
                put("vignette", cc.vignette.toDouble())
                put("isActive", cc.isActive)
                put("motionPreset", cc.motionPreset.name)
            })
        }

        clip.model3dConfig?.let { m3 ->
            obj.put("model3dConfig", JSONObject().apply {
                put("source", m3.source.name)
                put("primitiveShape", m3.primitiveShape.name)
                put("libraryModel", m3.libraryModel.name)
                if (m3.importedUri != null) put("importedUri", m3.importedUri)
                if (m3.importedFileName != null) put("importedFileName", m3.importedFileName)
                put("extrudedText", m3.extrudedText)
                put("fontChoice", m3.fontChoice.name)
                if (m3.imageUri != null) put("imageUri", m3.imageUri)
                put("textureMix", m3.textureMix.toDouble())
                put("posX", m3.posX.toDouble())
                put("posY", m3.posY.toDouble())
                put("rotationX", m3.rotationX.toDouble())
                put("rotationY", m3.rotationY.toDouble())
                put("rotationZ", m3.rotationZ.toDouble())
                put("depthZ", m3.depthZ.toDouble())
                put("extrusionDepth", m3.extrusionDepth.toDouble())
                put("modelScale", m3.modelScale.toDouble())
                put("scaleX", m3.scaleX.toDouble())
                put("scaleY", m3.scaleY.toDouble())
                put("scaleZ", m3.scaleZ.toDouble())
                put("fovDegrees", m3.fovDegrees.toDouble())
                put("materialColorHex", m3.materialColorHex)
                put("edgeColorHex", m3.edgeColorHex)
                put("metallic", m3.metallic.toDouble())
                put("lightAzimuthDeg", m3.lightAzimuthDeg.toDouble())
                put("lightElevationDeg", m3.lightElevationDeg.toDouble())
                put("renderMode", m3.renderMode.name)
                put("showEdges", m3.showEdges)
                if (m3.skeleton.isNotEmpty()) {
                    put("skeleton", JSONArray().apply {
                        m3.skeleton.forEach { b ->
                            put(JSONObject().apply {
                                put("id", b.id)
                                put("name", b.name)
                                if (b.parentId != null) put("parentId", b.parentId)
                                put("length", b.length.toDouble())
                                put("rotX", b.rotX.toDouble())
                                put("rotY", b.rotY.toDouble())
                                put("rotZ", b.rotZ.toDouble())
                            })
                        }
                    })
                }
                m3.envMap?.let { em ->
                    put("envMap", JSONObject().apply {
                        put("enabled", em.enabled)
                        put("preset", em.preset.name)
                        if (em.customImageUri != null) put("customImageUri", em.customImageUri)
                        put("intensity", em.intensity.toDouble())
                        put("rotationDeg", em.rotationDeg.toDouble())
                        put("backgroundBlur", em.backgroundBlur.toDouble())
                    })
                }
                m3.cameraDof?.let { dof ->
                    put("cameraDof", JSONObject().apply {
                        put("enabled", dof.enabled)
                        put("focalDistance", dof.focalDistance.toDouble())
                        put("apertureFStop", dof.apertureFStop.toDouble())
                        put("blurStrength", dof.blurStrength.toDouble())
                        if (dof.focusObjectId != null) put("focusObjectId", dof.focusObjectId)
                    })
                }
                m3.lodSystem?.let { lod ->
                    put("lodSystem", JSONObject().apply {
                        put("enabled", lod.enabled)
                        put("nearDistance", lod.nearDistance.toDouble())
                        put("midDistance", lod.midDistance.toDouble())
                        put("farDecimationRatio", lod.farDecimationRatio.toDouble())
                        if (lod.forcedTier != null) put("forcedTier", lod.forcedTier)
                    })
                }
            })
        }

        clip.lightConfig?.let { lc ->
            obj.put("lightConfig", JSONObject().apply {
                put("type", lc.type.name)
                put("colorHex", lc.colorHex)
                put("intensity", lc.intensity.toDouble())
                put("radius", lc.radius.toDouble())
                put("angleDegrees", lc.angleDegrees.toDouble())
                put("coneSpreadDegrees", lc.coneSpreadDegrees.toDouble())
                put("feather", lc.feather.toDouble())
                put("pulsing", lc.pulsing)
                put("pulseSpeed", lc.pulseSpeed.toDouble())
                put("blendAdd", lc.blendAdd)
                put("presetStyle", lc.presetStyle.name)
                put("rays", lc.rays.toDouble())
                put("glowAmount", lc.glowAmount.toDouble())
                put("falloff", lc.falloff.toDouble())
                put("blendAmount", lc.blendAmount.toDouble())
                put("positionAnchorIndex", lc.positionAnchorIndex)
                put("inAnimation", lc.inAnimation.name)
                put("outAnimation", lc.outAnimation.name)
                put("animDurationSec", lc.animDurationSec.toDouble())
                put("curveType", lc.curveType.name)
            })
        }

        obj.put("blendMode", clip.blendMode.name)
        clip.inTransition?.let { tr ->
            obj.put("inTransition", JSONObject().apply {
                put("type", tr.type.name)
                put("durationMs", tr.durationMs)
            })
        }
        if (clip.speedRampPoints.isNotEmpty()) {
            val srArr = JSONArray()
            clip.speedRampPoints.forEach { pt ->
                srArr.put(JSONObject().apply {
                    put("positionFraction", pt.positionFraction.toDouble())
                    put("speed", pt.speed.toDouble())
                })
            }
            obj.put("speedRampPoints", srArr)
        }
        obj.put("motionBlur", JSONObject().apply {
            put("enabled", clip.motionBlur.enabled)
            put("intensity", clip.motionBlur.intensity.toDouble())
            put("shutterAngle", clip.motionBlur.shutterAngle.toDouble())
        })
        obj.put("proxyStatus", clip.proxyStatus.name)
        if (clip.proxyUri != null) obj.put("proxyUri", clip.proxyUri)

        if (clip.waveformSamples.isNotEmpty()) {
            val wf = JSONArray()
            clip.waveformSamples.take(96).forEach { wf.put(it.toDouble()) }
            obj.put("waveformSamples", wf)
        }

        if (clip.cameraTrackPoints.isNotEmpty()) {
            val ct = JSONArray()
            clip.cameraTrackPoints.take(240).forEach { pt ->
                ct.put(JSONObject().apply {
                    put("timeMs", pt.timeMs)
                    put("x", pt.x.toDouble())
                    put("y", pt.y.toDouble())
                    put("scale", pt.scale.toDouble())
                    put("rotation", pt.rotation.toDouble())
                    put("confidence", pt.confidence.toDouble())
                })
            }
            obj.put("cameraTrackPoints", ct)
        }

        if (clip.beatMarkersMs.isNotEmpty()) {
            val bm = JSONArray()
            clip.beatMarkersMs.forEach { bm.put(it) }
            obj.put("beatMarkersMs", bm)
        }

        if (clip.markers.isNotEmpty()) {
            val arr = JSONArray()
            clip.markers.forEach { m ->
                arr.put(JSONObject().apply {
                    put("id", m.id)
                    put("timeMs", m.timeMs)
                    put("name", m.name)
                    put("colorHex", m.colorHex)
                })
            }
            obj.put("markers", arr)
        }

        clip.chromaKey?.let { ck ->
            obj.put("chromaKey", JSONObject().apply {
                put("enabled", ck.enabled)
                put("keyColorHex", ck.keyColorHex)
                put("similarity", ck.similarity.toDouble())
                put("softness", ck.softness.toDouble())
                put("spillSuppression", ck.spillSuppression.toDouble())
            })
        }

        val ap = clip.audioProcessing
        if (ap != AudioProcessingConfig()) {
            obj.put("audioProcessing", JSONObject().apply {
                put("eqLowDb", ap.eqLowDb.toDouble())
                put("eqMidDb", ap.eqMidDb.toDouble())
                put("eqHighDb", ap.eqHighDb.toDouble())
                put("pan", ap.pan.toDouble())
                put("pitchSemitones", ap.pitchSemitones.toDouble())
                put("duckingEnabled", ap.duckingEnabled)
                put("duckingReductionDb", ap.duckingReductionDb.toDouble())
                put("isSpeechTrigger", ap.isSpeechTrigger)
                put("reverbMix", ap.reverbMix.toDouble())
                put("reverbRoomSize", ap.reverbRoomSize.toDouble())
                put("echoDelayMs", ap.echoDelayMs)
                put("echoFeedback", ap.echoFeedback.toDouble())
                put("noiseGateThresholdDb", ap.noiseGateThresholdDb.toDouble())
                put("noiseGateReduction", ap.noiseGateReduction.toDouble())
                if (ap.volumeEnvelope.isNotEmpty()) {
                    put("volumeEnvelope", JSONArray().apply {
                        ap.volumeEnvelope.forEach { pt ->
                            put(JSONObject().apply {
                                put("t", pt.timeFraction.toDouble())
                                put("g", pt.gain.toDouble())
                            })
                        }
                    })
                }
            })
        }

        clip.beatVisualizerConfig?.let { bv ->
            obj.put("beatVisualizerConfig", JSONObject().apply {
                put("style", bv.style.name)
                put("primaryColorHex", bv.primaryColorHex)
                put("secondaryColorHex", bv.secondaryColorHex)
                put("sensitivity", bv.sensitivity.toDouble())
                put("barCount", bv.barCount)
                put("glowIntensity", bv.glowIntensity.toDouble())
                if (bv.sourceAudioClipId != null) put("sourceAudioClipId", bv.sourceAudioClipId)
            })
        }

        clip.nestedCompConfig?.let { nc ->
            obj.put("nestedCompConfig", JSONObject().apply {
                put("sourceProjectId", nc.sourceProjectId)
                put("sourceProjectTitle", nc.sourceProjectTitle)
                put("startOffsetMs", nc.startOffsetMs)
            })
        }

        clip.stabilizationConfig?.let { st ->
            obj.put("stabilizationConfig", JSONObject().apply {
                put("enabled", st.enabled)
                put("strength", st.strength.toDouble())
                put("cropZoom", st.cropZoom.toDouble())
                put("horizonLock", st.horizonLock)
                if (st.offsets.isNotEmpty()) {
                    put("offsets", JSONArray().apply {
                        st.offsets.take(240).forEach { o ->
                            put(JSONObject().apply {
                                put("t", o.timeMs)
                                put("x", o.shiftX.toDouble())
                                put("y", o.shiftY.toDouble())
                            })
                        }
                    })
                }
            })
        }

        clip.multiCamConfig?.let { mc ->
            obj.put("multiCamConfig", JSONObject().apply {
                put("groupId", mc.groupId)
                put("activeAngleIndex", mc.activeAngleIndex)
                put("angles", JSONArray().apply {
                    mc.angles.forEach { a ->
                        put(JSONObject().apply {
                            put("label", a.label)
                            if (a.mediaUri != null) put("mediaUri", a.mediaUri)
                            if (a.assetResId != null) put("assetResId", a.assetResId)
                            put("colorHex", a.colorHex)
                            put("syncOffsetMs", a.syncOffsetMs)
                        })
                    }
                })
            })
        }

        return obj
    }

    private fun decodeClip(obj: JSONObject): ClipItem {
        val btObj = obj.optJSONObject("baseTransform")
        val baseTransform = if (btObj != null) {
            TransformState(
                positionX = btObj.optDouble("positionX", 0.0).toFloat(),
                positionY = btObj.optDouble("positionY", 0.0).toFloat(),
                positionZ = btObj.optDouble("positionZ", 0.0).toFloat(),
                scaleX = btObj.optDouble("scaleX", 1.0).toFloat(),
                scaleY = btObj.optDouble("scaleY", 1.0).toFloat(),
                flipX = btObj.optBoolean("flipX", false),
                flipY = btObj.optBoolean("flipY", false),
                rotation = btObj.optDouble("rotation", 0.0).toFloat(),
                skewX = btObj.optDouble("skewX", 0.0).toFloat(),
                skewY = btObj.optDouble("skewY", 0.0).toFloat(),
                opacity = btObj.optDouble("opacity", 1.0).toFloat(),
                pivotX = btObj.optDouble("pivotX", 0.0).toFloat(),
                pivotY = btObj.optDouble("pivotY", 0.0).toFloat()
            )
        } else TransformState()

        val kfMap = mutableMapOf<AnimatableProperty, KeyframeTrack>()
        val kfTracksObj = obj.optJSONObject("keyframeTracks")
        if (kfTracksObj != null) {
            val keys = kfTracksObj.keys()
            while (keys.hasNext()) {
                val propKey = keys.next()
                val prop = runCatching { AnimatableProperty.valueOf(propKey) }.getOrNull() ?: continue
                val arr = kfTracksObj.optJSONArray(propKey) ?: continue
                val list = mutableListOf<Keyframe>()
                for (i in 0 until arr.length()) {
                    val kfObj = arr.optJSONObject(i) ?: continue
                    list += Keyframe(
                        id = kfObj.optString("id"),
                        timeMs = kfObj.optLong("timeMs", 0L),
                        value = kfObj.optDouble("value", prop.defaultValue.toDouble()).toFloat(),
                        easing = kfObj.optJSONObject("easing")?.let { decodeEasing(it) }
                            ?: EasingType.CubicBezier(0.42f, 0f, 0.58f, 1f)
                    )
                }
                if (list.isNotEmpty()) {
                    kfMap[prop] = KeyframeTrack(property = prop, keyframes = list.sortedBy { it.timeMs })
                }
            }
        }

        val effects = mutableListOf<VideoEffect>()
        val effectsArr = obj.optJSONArray("effects")
        if (effectsArr != null) {
            for (i in 0 until effectsArr.length()) {
                val eObj = effectsArr.optJSONObject(i) ?: continue
                effects += VideoEffect(
                    id = eObj.optString("id"),
                    type = safeEnum(eObj.optString("type"), EffectType.GLOW),
                    isEnabled = eObj.optBoolean("isEnabled", true),
                    intensity = eObj.optDouble("intensity", 0.5).toFloat(),
                    speed = eObj.optDouble("speed", 1.0).toFloat(),
                    startOffsetMs = eObj.optLong("startOffsetMs", 0L).coerceAtLeast(0L),
                    durationMs = if (eObj.has("durationMs")) eObj.optLong("durationMs").takeIf { it > 0L } else null,
                    presetId = eObj.optString("presetId").ifBlank { null },
                    customName = eObj.optString("customName").ifBlank { null },
                    category = eObj.optString("category").ifBlank { null },
                    kernel = eObj.optString("kernel").takeIf { it.isNotBlank() }
                        ?.let { runCatching { EffectKernel.valueOf(it) }.getOrNull() },
                    paramA = eObj.optDouble("paramA", 0.5).toFloat(),
                    paramB = eObj.optDouble("paramB", 0.5).toFloat(),
                    colorHex = eObj.optLong("colorHex", 0xFF00E5FF),
                    paramALabel = eObj.optString("paramALabel", "Detail"),
                    paramBLabel = eObj.optString("paramBLabel", "Phase"),
                    paramC = eObj.optDouble("paramC", 0.5).toFloat(),
                    paramCLabel = eObj.optString("paramCLabel", "Softness"),
                    secondaryColorHex = eObj.optLong("secondaryColorHex", 0xFFFFFFFFL),
                    supportsSecondaryColor = eObj.optBoolean("supportsSecondaryColor", false),
                    variantEnabled = eObj.optBoolean("variantEnabled", false),
                    variantLabel = eObj.optString("variantLabel", "Alt Mode"),
                    motionCurve = eObj.optString("motionCurve", "Ease In-Out"),
                    playbackMode = eObj.optString("playbackMode", "Loop"),
                    depthTiltX = eObj.optDouble("depthTiltX", 18.0).toFloat(),
                    depthTiltY = eObj.optDouble("depthTiltY", -24.0).toFloat(),
                    depthExtrusion = eObj.optDouble("depthExtrusion", 0.55).toFloat(),
                    depthSlices = eObj.optInt("depthSlices", 12),
                    depthPerspective = eObj.optDouble("depthPerspective", 0.55).toFloat(),
                    depthShadowStrength = eObj.optDouble("depthShadowStrength", 0.60).toFloat(),
                    depthRimLight = eObj.optDouble("depthRimLight", 0.65).toFloat(),
                    depthAutoOrbit = eObj.optBoolean("depthAutoOrbit", false),
                    copyBgMirrorCount = eObj.optInt("copyBgMirrorCount", 2).coerceIn(1, 12),
                    copyBgLayoutMode = eObj.optString("copyBgLayoutMode", "Flip H").ifBlank { "Flip H" },
                    copyBgSpread = eObj.optDouble("copyBgSpread", 0.55).toFloat(),
                    copyBgScaleStep = eObj.optDouble("copyBgScaleStep", 0.90).toFloat(),
                    copyBgAngleDeg = eObj.optDouble("copyBgAngleDeg", 0.0).toFloat(),
                    copyBgOpacityDecay = eObj.optDouble("copyBgOpacityDecay", 0.68).toFloat(),
                    copyBgFlipAlternate = eObj.optBoolean("copyBgFlipAlternate", true),
                    copyBgTintMix = eObj.optDouble("copyBgTintMix", 0.24).toFloat(),
                    keyframes = eObj.optJSONArray("keyframes")?.let { arr ->
                        buildList {
                            for (k in 0 until arr.length()) {
                                val kfObj = arr.optJSONObject(k) ?: continue
                                add(
                                    Keyframe(
                                        id = kfObj.optString("id"),
                                        timeMs = kfObj.optLong("timeMs", 0L),
                                        value = kfObj.optDouble("value", 0.5).toFloat().coerceIn(0f, 1f),
                                        easing = kfObj.optJSONObject("easing")?.let { decodeEasing(it) }
                                            ?: EasingType.CubicBezier(0.42f, 0f, 0.58f, 1f)
                                    )
                                )
                            }
                        }.sortedBy { it.timeMs }
                    } ?: emptyList(),
                    paramKeyframes = eObj.optJSONObject("paramKeyframes")?.let { decodeParamKeyframeMap(it) } ?: emptyMap()
                )
            }
        }

        val masks = mutableListOf<MaskConfig>()
        val masksArr = obj.optJSONArray("masks")
        if (masksArr != null) {
            for (i in 0 until masksArr.length()) {
                val mObj = masksArr.optJSONObject(i) ?: continue
                masks += decodeMask(mObj)
            }
        }

        val textConfig = obj.optJSONObject("textConfig")?.let { tc ->
            TextConfig(
                text = tc.optString("text", "MOTION CUT"),
                fontSizeSp = tc.optDouble("fontSizeSp", 32.0).toFloat(),
                textColor = tc.optLong("textColor", 0xFFFFFFFF),
                isBold = tc.optBoolean("isBold", true),
                strokeColor = tc.optLong("strokeColor", 0xFF000000),
                strokeWidth = tc.optDouble("strokeWidth", 2.0).toFloat(),
                letterSpacing = tc.optDouble("letterSpacing", 2.0).toFloat(),
                fontChoice = safeEnum(tc.optString("fontChoice"), TextFontChoice.MONTSERRAT),
                animationType = safeEnum(tc.optString("animationType"), TextAnimationType.NONE),
                animationSpeed = tc.optDouble("animationSpeed", 1.0).toFloat(),
                hasBackgroundPill = tc.optBoolean("hasBackgroundPill", false),
                backgroundColor = tc.optLong("backgroundColor", 0xAA0A0E17),
                backgroundCornerRadius = tc.optDouble("backgroundCornerRadius", 14.0).toFloat(),
                shadowEnabled = tc.optBoolean("shadowEnabled", true),
                templateId = tc.optString("templateId").ifBlank { null }
            )
        }

        val shapeConfig = obj.optJSONObject("shapeConfig")?.let { sc ->
            ShapeConfig(
                type = safeEnum(sc.optString("type"), ShapeType.RECTANGLE),
                fillColor = sc.optLong("fillColor", 0xFF00E5FF),
                strokeColor = sc.optLong("strokeColor", 0xFFFFFFFF),
                strokeWidth = sc.optDouble("strokeWidth", 4.0).toFloat(),
                cornerRadius = sc.optDouble("cornerRadius", 16.0).toFloat()
            )
        }

        val gradientConfig = obj.optJSONObject("gradientConfig")?.let { gc ->
            GradientConfig(
                kind = safeEnum(gc.optString("kind"), GradientKind.LINEAR),
                startColorHex = gc.optLong("startColorHex", 0xFF7C3AEDL),
                midColorHex = gc.optLong("midColorHex", 0xFF00E5FFL),
                endColorHex = gc.optLong("endColorHex", 0xFFFF2E93L),
                useMidColor = gc.optBoolean("useMidColor", false),
                angleDeg = gc.optDouble("angleDeg", 45.0).toFloat(),
                midpoint = gc.optDouble("midpoint", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                opacity = gc.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
                animateSpeed = gc.optDouble("animateSpeed", 0.0).toFloat().coerceIn(0f, 3f)
            )
        }
        val outlineConfig = obj.optJSONObject("outlineConfig")?.let { oc ->
            ClipOutlineConfig(
                enabled = oc.optBoolean("enabled", false),
                colorHex = oc.optLong("colorHex", 0xFFFFFFFFL),
                widthDp = oc.optDouble("widthDp", 4.0).toFloat().coerceIn(0.5f, 32f),
                opacity = oc.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
                cornerRadiusDp = oc.optDouble("cornerRadiusDp", 0.0).toFloat().coerceIn(0f, 80f)
            )
        }
        val elementParamKeyframes = obj.optJSONObject("elementParamKeyframes")?.let {
            decodeParamKeyframeMap(it)
        } ?: emptyMap()

        val stickerConfig = obj.optJSONObject("stickerConfig")?.let { st ->
            val stType = safeEnum(st.optString("type"), StickerType.FLAME)
            StickerConfig(
                type = stType,
                primaryColorHex = st.optLong("primaryColorHex", stType.defaultPrimaryHex),
                accentColorHex = st.optLong("accentColorHex", stType.defaultAccentHex),
                badgeText = st.optString("badgeText", stType.defaultBadge),
                showOutline = st.optBoolean("showOutline", true)
            )
        }

        val nullConfig = obj.optJSONObject("nullConfig")?.let { nc ->
            NullConfig(
                markerStyle = safeEnum(nc.optString("markerStyle"), NullMarkerStyle.CROSSHAIR),
                markerColorHex = nc.optLong("markerColorHex", 0xFFFFFFFF),
                showGuide = nc.optBoolean("showGuide", true),
                showLinkLines = nc.optBoolean("showLinkLines", true),
                anchorOffsetX = nc.optDouble("anchorOffsetX", 0.0).toFloat(),
                anchorOffsetY = nc.optDouble("anchorOffsetY", 0.0).toFloat(),
                inheritPosition = nc.optBoolean("inheritPosition", true),
                inheritScale = nc.optBoolean("inheritScale", true),
                inheritRotation = nc.optBoolean("inheritRotation", true),
                influence = nc.optDouble("influence", 1.0).toFloat()
            )
        }

        val cameraConfig = obj.optJSONObject("cameraConfig")?.let { cc ->
            CameraConfig(
                zoom = cc.optDouble("zoom", 1.0).toFloat(),
                panX = cc.optDouble("panX", 0.0).toFloat(),
                panY = cc.optDouble("panY", 0.0).toFloat(),
                rollDegrees = cc.optDouble("rollDegrees", 0.0).toFloat(),
                fovDegrees = cc.optDouble("fovDegrees", 50.0).toFloat(),
                depthBlur = cc.optDouble("depthBlur", 0.0).toFloat(),
                handheldShake = cc.optDouble("handheldShake", 0.0).toFloat(),
                vignette = cc.optDouble("vignette", 0.15).toFloat(),
                isActive = cc.optBoolean("isActive", true),
                motionPreset = safeEnum(cc.optString("motionPreset"), CameraMotionPreset.PUSH_IN)
            )
        }

        val model3dConfig = obj.optJSONObject("model3dConfig")?.let { m3 ->
            Model3DConfig(
                source = safeEnum(m3.optString("source"), Model3DSource.PRIMITIVE),
                primitiveShape = safeEnum(m3.optString("primitiveShape"), Primitive3DShape.CUBE),
                libraryModel = safeEnum(m3.optString("libraryModel"), Library3DModel.ROCKET),
                importedUri = m3.optString("importedUri").ifBlank { null },
                importedFileName = m3.optString("importedFileName").ifBlank { null },
                extrudedText = m3.optString("extrudedText", "MOTION 3D"),
                fontChoice = safeEnum(m3.optString("fontChoice"), TextFontChoice.MONTSERRAT),
                imageUri = m3.optString("imageUri").ifBlank { null },
                textureMix = m3.optDouble("textureMix", 0.85).toFloat(),
                posX = m3.optDouble("posX", 0.0).toFloat(),
                posY = m3.optDouble("posY", 0.0).toFloat(),
                rotationX = m3.optDouble("rotationX", 18.0).toFloat(),
                rotationY = m3.optDouble("rotationY", -28.0).toFloat(),
                rotationZ = m3.optDouble("rotationZ", 0.0).toFloat(),
                depthZ = m3.optDouble("depthZ", 0.0).toFloat(),
                extrusionDepth = m3.optDouble("extrusionDepth", 0.40).toFloat(),
                modelScale = m3.optDouble("modelScale", 1.0).toFloat(),
                scaleX = m3.optDouble("scaleX", 1.0).toFloat(),
                scaleY = m3.optDouble("scaleY", 1.0).toFloat(),
                scaleZ = m3.optDouble("scaleZ", 1.0).toFloat(),
                fovDegrees = m3.optDouble("fovDegrees", 45.0).toFloat(),
                materialColorHex = m3.optLong("materialColorHex", 0xFF00E5FF),
                edgeColorHex = m3.optLong("edgeColorHex", 0x00000000L),
                metallic = m3.optDouble("metallic", 0.35).toFloat(),
                lightAzimuthDeg = m3.optDouble("lightAzimuthDeg", 40.0).toFloat(),
                lightElevationDeg = m3.optDouble("lightElevationDeg", 35.0).toFloat(),
                renderMode = safeEnum(m3.optString("renderMode"), RenderMode3D.SHADED),
                showEdges = m3.optBoolean("showEdges", true),
                skeleton = buildList {
                    val arr = m3.optJSONArray("skeleton")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val b = arr.optJSONObject(i) ?: continue
                            add(
                                Bone3DNode(
                                    id = b.optString("id"),
                                    name = b.optString("name", "Bone"),
                                    parentId = b.optString("parentId").ifBlank { null },
                                    length = b.optDouble("length", 0.45).toFloat(),
                                    rotX = b.optDouble("rotX", 0.0).toFloat(),
                                    rotY = b.optDouble("rotY", 0.0).toFloat(),
                                    rotZ = b.optDouble("rotZ", 0.0).toFloat()
                                )
                            )
                        }
                    }
                },
                envMap = m3.optJSONObject("envMap")?.let { em ->
                    EnvironmentMap3DConfig(
                        enabled = em.optBoolean("enabled", false),
                        preset = safeEnum(em.optString("preset"), EnvironmentHdrPreset.STUDIO_SOFTBOX),
                        customImageUri = em.optString("customImageUri").ifBlank { null },
                        intensity = em.optDouble("intensity", 0.7).toFloat(),
                        rotationDeg = em.optDouble("rotationDeg", 0.0).toFloat(),
                        backgroundBlur = em.optDouble("backgroundBlur", 0.35).toFloat()
                    )
                },
                cameraDof = m3.optJSONObject("cameraDof")?.let { dof ->
                    CameraDof3DConfig(
                        enabled = dof.optBoolean("enabled", false),
                        focalDistance = dof.optDouble("focalDistance", 3.2).toFloat(),
                        apertureFStop = dof.optDouble("apertureFStop", 2.8).toFloat(),
                        blurStrength = dof.optDouble("blurStrength", 0.6).toFloat(),
                        focusObjectId = dof.optString("focusObjectId").ifBlank { null }
                    )
                },
                lodSystem = m3.optJSONObject("lodSystem")?.let { lod ->
                    LodSystem3DConfig(
                        enabled = lod.optBoolean("enabled", false),
                        nearDistance = lod.optDouble("nearDistance", 2.5).toFloat(),
                        midDistance = lod.optDouble("midDistance", 5.0).toFloat(),
                        farDecimationRatio = lod.optDouble("farDecimationRatio", 0.35).toFloat(),
                        forcedTier = if (lod.has("forcedTier") && !lod.isNull("forcedTier")) lod.optInt("forcedTier") else null
                    )
                }
            )
        }

        val lightConfig = obj.optJSONObject("lightConfig")?.let { lc ->
            val legacyType = safeEnum(lc.optString("type"), LightType.POINT)
            val fallbackPreset = when (legacyType) {
                LightType.POINT -> LightPresetStyle.LENS_FLARE
                LightType.SPOTLIGHT -> LightPresetStyle.SPOTLIGHT
                LightType.SUNBEAM -> LightPresetStyle.LIGHT_RAYS
                LightType.LIGHT_LEAK -> LightPresetStyle.LIGHT_HAZE
                LightType.AMBIENT -> LightPresetStyle.AMBIENT_LIGHT
            }
            LightConfig(
                type = legacyType,
                colorHex = lc.optLong("colorHex", 0xFFFFB020),
                intensity = lc.optDouble("intensity", 1.0).toFloat(),
                radius = lc.optDouble("radius", 220.0).toFloat(),
                angleDegrees = lc.optDouble("angleDegrees", 45.0).toFloat(),
                coneSpreadDegrees = lc.optDouble("coneSpreadDegrees", 60.0).toFloat(),
                feather = lc.optDouble("feather", 0.65).toFloat(),
                pulsing = lc.optBoolean("pulsing", false),
                pulseSpeed = lc.optDouble("pulseSpeed", 1.0).toFloat(),
                blendAdd = lc.optBoolean("blendAdd", true),
                presetStyle = safeEnum(lc.optString("presetStyle"), fallbackPreset),
                rays = lc.optDouble("rays", 0.75).toFloat(),
                glowAmount = lc.optDouble("glowAmount", 0.60).toFloat(),
                falloff = lc.optDouble("falloff", 0.80).toFloat(),
                blendAmount = lc.optDouble("blendAmount", 1.0).toFloat(),
                positionAnchorIndex = lc.optInt("positionAnchorIndex", 1).coerceIn(0, 5),
                inAnimation = safeEnum(lc.optString("inAnimation"), LightTransitionAnim.FADE_IN),
                outAnimation = safeEnum(lc.optString("outAnimation"), LightTransitionAnim.FADE_OUT),
                animDurationSec = lc.optDouble("animDurationSec", 0.5).toFloat(),
                curveType = safeEnum(lc.optString("curveType"), LightEasingCurve.EASE_IN_OUT)
            )
        }

        val waveform = mutableListOf<Float>()
        val wfArr = obj.optJSONArray("waveformSamples")
        if (wfArr != null) {
            for (i in 0 until wfArr.length()) waveform += wfArr.optDouble(i, 0.0).toFloat()
        }

        val trackPts = mutableListOf<CameraTrackPoint>()
        val ctArr = obj.optJSONArray("cameraTrackPoints")
        if (ctArr != null) {
            for (i in 0 until ctArr.length()) {
                val pObj = ctArr.optJSONObject(i) ?: continue
                trackPts += CameraTrackPoint(
                    timeMs = pObj.optLong("timeMs", 0L),
                    x = pObj.optDouble("x", 0.0).toFloat(),
                    y = pObj.optDouble("y", 0.0).toFloat(),
                    scale = pObj.optDouble("scale", 1.0).toFloat(),
                    rotation = pObj.optDouble("rotation", 0.0).toFloat(),
                    confidence = pObj.optDouble("confidence", 1.0).toFloat()
                )
            }
        }

        val blendMode = safeEnum(obj.optString("blendMode"), ClipBlendMode.NORMAL)
        val inTransition = obj.optJSONObject("inTransition")?.let { tr ->
            ClipTransition(
                type = safeEnum(tr.optString("type"), TransitionType.CROSS_FADE),
                durationMs = tr.optLong("durationMs", 500L).coerceIn(100L, 3000L)
            )
        }
        val speedRampPoints = mutableListOf<SpeedRampPoint>()
        val srArr = obj.optJSONArray("speedRampPoints")
        if (srArr != null) {
            for (i in 0 until srArr.length()) {
                val pObj = srArr.optJSONObject(i) ?: continue
                speedRampPoints += SpeedRampPoint(
                    positionFraction = pObj.optDouble("positionFraction", 0.0).toFloat().coerceIn(0f, 1f),
                    speed = pObj.optDouble("speed", 1.0).toFloat().coerceIn(0.1f, 8.0f)
                )
            }
        }
        val motionBlur = obj.optJSONObject("motionBlur")?.let { mb ->
            MotionBlurConfig(
                enabled = mb.optBoolean("enabled", false),
                intensity = mb.optDouble("intensity", 0.55).toFloat().coerceIn(0f, 1f),
                shutterAngle = mb.optDouble("shutterAngle", 180.0).toFloat().coerceIn(45f, 360f)
            )
        } ?: MotionBlurConfig()
        val proxyStatus = safeEnum(obj.optString("proxyStatus"), ProxyStatus.NONE)
        val proxyUri = obj.optString("proxyUri").ifBlank { null }

        val beatMarkers = mutableListOf<Long>()
        val bmArr = obj.optJSONArray("beatMarkersMs")
        if (bmArr != null) {
            for (i in 0 until bmArr.length()) {
                beatMarkers += bmArr.optLong(i, 0L).coerceAtLeast(0L)
            }
        }

        val markers = buildList {
            val mArr = obj.optJSONArray("markers")
            if (mArr != null) {
                for (i in 0 until mArr.length()) {
                    val mObj = mArr.optJSONObject(i) ?: continue
                    add(
                        ClipMarker(
                            id = mObj.optString("id"),
                            timeMs = mObj.optLong("timeMs", 0L).coerceAtLeast(0L),
                            name = mObj.optString("name", "Marker"),
                            colorHex = mObj.optLong("colorHex", 0xFF00E5FFL)
                        )
                    )
                }
            }
        }

        val chromaKey = obj.optJSONObject("chromaKey")?.let { ck ->
            ChromaKeyConfig(
                enabled = ck.optBoolean("enabled", false),
                keyColorHex = ck.optLong("keyColorHex", 0xFF00B140L),
                similarity = ck.optDouble("similarity", 0.34).toFloat(),
                softness = ck.optDouble("softness", 0.16).toFloat(),
                spillSuppression = ck.optDouble("spillSuppression", 0.65).toFloat()
            )
        }

        val audioProcessing = obj.optJSONObject("audioProcessing")?.let { ap ->
            val env = buildList {
                val eArr = ap.optJSONArray("volumeEnvelope")
                if (eArr != null) {
                    for (i in 0 until eArr.length()) {
                        val pt = eArr.optJSONObject(i) ?: continue
                        add(
                            AudioEnvelopePoint(
                                timeFraction = pt.optDouble("t", 0.0).toFloat().coerceIn(0f, 1f),
                                gain = pt.optDouble("g", 1.0).toFloat().coerceIn(0f, 2f)
                            )
                        )
                    }
                }
            }
            AudioProcessingConfig(
                eqLowDb = ap.optDouble("eqLowDb", 0.0).toFloat(),
                eqMidDb = ap.optDouble("eqMidDb", 0.0).toFloat(),
                eqHighDb = ap.optDouble("eqHighDb", 0.0).toFloat(),
                pan = ap.optDouble("pan", 0.0).toFloat(),
                pitchSemitones = ap.optDouble("pitchSemitones", 0.0).toFloat(),
                duckingEnabled = ap.optBoolean("duckingEnabled", false),
                duckingReductionDb = ap.optDouble("duckingReductionDb", -12.0).toFloat(),
                isSpeechTrigger = ap.optBoolean("isSpeechTrigger", false),
                reverbMix = ap.optDouble("reverbMix", 0.0).toFloat(),
                reverbRoomSize = ap.optDouble("reverbRoomSize", 0.5).toFloat(),
                echoDelayMs = ap.optLong("echoDelayMs", 0L),
                echoFeedback = ap.optDouble("echoFeedback", 0.25).toFloat(),
                noiseGateThresholdDb = ap.optDouble("noiseGateThresholdDb", -60.0).toFloat(),
                noiseGateReduction = ap.optDouble("noiseGateReduction", 0.8).toFloat(),
                volumeEnvelope = env
            )
        } ?: AudioProcessingConfig()

        val beatVisualizerConfig = obj.optJSONObject("beatVisualizerConfig")?.let { bv ->
            BeatVisualizerConfig(
                style = safeEnum(bv.optString("style"), BeatVisualizerStyle.SPECTRUM_BARS),
                primaryColorHex = bv.optLong("primaryColorHex", 0xFF00E5FFL),
                secondaryColorHex = bv.optLong("secondaryColorHex", 0xFFFF2E93L),
                sensitivity = bv.optDouble("sensitivity", 0.75).toFloat(),
                barCount = bv.optInt("barCount", 28),
                glowIntensity = bv.optDouble("glowIntensity", 0.65).toFloat(),
                sourceAudioClipId = bv.optString("sourceAudioClipId").ifBlank { null }
            )
        }

        val nestedCompConfig = obj.optJSONObject("nestedCompConfig")?.let { nc ->
            NestedCompConfig(
                sourceProjectId = nc.optString("sourceProjectId"),
                sourceProjectTitle = nc.optString("sourceProjectTitle", "Nested Comp"),
                startOffsetMs = nc.optLong("startOffsetMs", 0L)
            )
        }

        val stabilizationConfig = obj.optJSONObject("stabilizationConfig")?.let { st ->
            val offsets = buildList {
                val oArr = st.optJSONArray("offsets")
                if (oArr != null) {
                    for (i in 0 until oArr.length()) {
                        val o = oArr.optJSONObject(i) ?: continue
                        add(
                            StabilizationOffsetPoint(
                                timeMs = o.optLong("t", 0L),
                                shiftX = o.optDouble("x", 0.0).toFloat(),
                                shiftY = o.optDouble("y", 0.0).toFloat()
                            )
                        )
                    }
                }
            }
            StabilizationConfig(
                enabled = st.optBoolean("enabled", false),
                strength = st.optDouble("strength", 0.7).toFloat(),
                cropZoom = st.optDouble("cropZoom", 1.08).toFloat(),
                horizonLock = st.optBoolean("horizonLock", false),
                offsets = offsets
            )
        }

        val multiCamConfig = obj.optJSONObject("multiCamConfig")?.let { mc ->
            val angles = buildList {
                val aArr = mc.optJSONArray("angles")
                if (aArr != null) {
                    for (i in 0 until aArr.length()) {
                        val a = aArr.optJSONObject(i) ?: continue
                        add(
                            MultiCamAngle(
                                label = a.optString("label", "Cam ${i + 1}"),
                                mediaUri = a.optString("mediaUri").ifBlank { null },
                                assetResId = if (a.has("assetResId")) a.optInt("assetResId") else null,
                                colorHex = a.optLong("colorHex", 0xFF1F2A44L),
                                syncOffsetMs = a.optLong("syncOffsetMs", 0L)
                            )
                        )
                    }
                }
            }
            MultiCamConfig(
                groupId = mc.optString("groupId"),
                activeAngleIndex = mc.optInt("activeAngleIndex", 0),
                angles = angles
            )
        }

        return ClipItem(
            id = obj.optString("id"),
            trackId = obj.optString("trackId"),
            title = obj.optString("title", "Clip"),
            type = safeEnum(obj.optString("type"), ClipType.VIDEO_SAMPLE),
            assetResId = if (obj.has("assetResId")) obj.optInt("assetResId") else null,
            mediaUri = obj.optString("mediaUri").ifBlank { null },
            colorHex = obj.optLong("colorHex", 0xFF121722),
            startTimeMs = obj.optLong("startTimeMs", 0L),
            durationMs = obj.optLong("durationMs", 3000L).coerceAtLeast(200L),
            speed = obj.optDouble("speed", 1.0).toFloat().coerceIn(0.1f, 8.0f),
            preserveAudioPitch = obj.optBoolean("preserveAudioPitch", true),
            isReversed = obj.optBoolean("isReversed", false),
            volume = obj.optDouble("volume", 1.0).toFloat(),
            isLocked = obj.optBoolean("isLocked", false),
            parentClipId = obj.optString("parentClipId").ifBlank { null },
            baseTransform = baseTransform,
            keyframeTracks = kfMap,
            colorGrading = obj.optJSONObject("colorGrading")?.let { decodeColorGrading(it) }
                ?: ColorGradingSettings(),
            effects = effects,
            masks = masks,
            textConfig = textConfig,
            shapeConfig = shapeConfig,
            stickerConfig = stickerConfig,
            nullConfig = nullConfig,
            cameraConfig = cameraConfig,
            model3dConfig = model3dConfig,
            lightConfig = lightConfig,
            blendMode = blendMode,
            inTransition = inTransition,
            speedRampPoints = speedRampPoints,
            motionBlur = motionBlur,
            proxyStatus = proxyStatus,
            proxyUri = proxyUri,
            waveformSamples = waveform,
            cameraTrackPoints = trackPts,
            beatMarkersMs = beatMarkers.distinct().sorted(),
            markers = markers.sortedBy { it.timeMs },
            chromaKey = chromaKey,
            audioProcessing = audioProcessing,
            beatVisualizerConfig = beatVisualizerConfig,
            nestedCompConfig = nestedCompConfig,
            stabilizationConfig = stabilizationConfig,
            multiCamConfig = multiCamConfig,
            gradientConfig = gradientConfig,
            outlineConfig = outlineConfig,
            elementParamKeyframes = elementParamKeyframes,
            zOrder = obj.optInt("zOrder", 0)
        )
    }

    private fun encodeParamKeyframeMap(map: Map<String, List<Keyframe>>): JSONObject {
        val root = JSONObject()
        for ((key, list) in map) {
            if (list.isEmpty()) continue
            val arr = JSONArray()
            list.forEach { kf ->
                arr.put(JSONObject().apply {
                    put("id", kf.id)
                    put("timeMs", kf.timeMs)
                    put("value", kf.value.toDouble())
                    put("easing", encodeEasing(kf.easing))
                })
            }
            root.put(key, arr)
        }
        return root
    }

    private fun decodeParamKeyframeMap(obj: JSONObject): Map<String, List<Keyframe>> {
        val out = mutableMapOf<String, List<Keyframe>>()
        val iter = obj.keys()
        while (iter.hasNext()) {
            val key = iter.next()
            val arr = obj.optJSONArray(key) ?: continue
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val kfObj = arr.optJSONObject(i) ?: continue
                    add(
                        Keyframe(
                            id = kfObj.optString("id"),
                            timeMs = kfObj.optLong("timeMs", 0L),
                            value = kfObj.optDouble("value", 0.0).toFloat(),
                            easing = kfObj.optJSONObject("easing")?.let { decodeEasing(it) }
                                ?: EasingType.CubicBezier(0.42f, 0f, 0.58f, 1f)
                        )
                    )
                }
            }.sortedBy { it.timeMs }
            if (list.isNotEmpty()) out[key] = list
        }
        return out
    }

    private fun encodeEasing(easing: EasingType): JSONObject {
        val obj = JSONObject()
        when (easing) {
            is EasingType.Linear -> obj.put("kind", "Linear")
            is EasingType.EaseIn -> obj.put("kind", "EaseIn")
            is EasingType.EaseOut -> obj.put("kind", "EaseOut")
            is EasingType.EaseInOut -> obj.put("kind", "EaseInOut")
            is EasingType.Bounce -> obj.put("kind", "Bounce")
            is EasingType.Elastic -> obj.put("kind", "Elastic")
            is EasingType.CubicBezier -> {
                obj.put("kind", "CubicBezier")
                obj.put("p1x", easing.p1x.toDouble())
                obj.put("p1y", easing.p1y.toDouble())
                obj.put("p2x", easing.p2x.toDouble())
                obj.put("p2y", easing.p2y.toDouble())
            }
            is EasingType.MultiPoint -> {
                obj.put("kind", "MultiPoint")
                val arr = JSONArray()
                easing.points.forEach { pt ->
                    arr.put(JSONObject().apply {
                        put("x", pt.x.toDouble())
                        put("y", pt.y.toDouble())
                    })
                }
                obj.put("points", arr)
            }
        }
        return obj
    }

    private fun decodeEasing(obj: JSONObject): EasingType {
        return when (obj.optString("kind")) {
            "Linear" -> EasingType.Linear
            "EaseIn" -> EasingType.EaseIn
            "EaseOut" -> EasingType.EaseOut
            "EaseInOut" -> EasingType.EaseInOut
            "Bounce" -> EasingType.Bounce
            "Elastic" -> EasingType.Elastic
            "MultiPoint" -> {
                val arr = obj.optJSONArray("points")
                val pts = mutableListOf<CurveBreakpoint>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val p = arr.optJSONObject(i) ?: continue
                        pts += CurveBreakpoint(
                            x = p.optDouble("x", 0.5).toFloat().coerceIn(0.02f, 0.98f),
                            y = p.optDouble("y", 0.5).toFloat().coerceIn(-0.4f, 1.4f)
                        )
                    }
                }
                EasingType.MultiPoint(pts.ifEmpty {
                    listOf(CurveBreakpoint(0.3f, 0.2f), CurveBreakpoint(0.7f, 0.8f))
                })
            }
            else -> EasingType.CubicBezier(
                p1x = obj.optDouble("p1x", 0.42).toFloat(),
                p1y = obj.optDouble("p1y", 0.0).toFloat(),
                p2x = obj.optDouble("p2x", 0.58).toFloat(),
                p2y = obj.optDouble("p2y", 1.0).toFloat()
            )
        }
    }

    private fun encodeColorGrading(cg: ColorGradingSettings): JSONObject {
        val obj = JSONObject()
        fun encWheel(w: ColorWheelValue) = JSONObject().apply {
            put("h", w.hue.toDouble())
            put("s", w.saturation.toDouble())
            put("l", w.luminance.toDouble())
        }
        fun encCurve(c: ChannelCurve) = JSONArray().apply {
            c.points.forEach { p ->
                put(JSONObject().apply {
                    put("x", p.x.toDouble())
                    put("y", p.y.toDouble())
                })
            }
        }
        obj.put("lift", encWheel(cg.lift))
        obj.put("gamma", encWheel(cg.gamma))
        obj.put("gain", encWheel(cg.gain))
        obj.put("offset", encWheel(cg.offset))
        obj.put("exposure", cg.exposure.toDouble())
        obj.put("contrast", cg.contrast.toDouble())
        obj.put("temperature", cg.temperature.toDouble())
        obj.put("tint", cg.tint.toDouble())
        obj.put("highlights", cg.highlights.toDouble())
        obj.put("shadows", cg.shadows.toDouble())
        obj.put("vibrance", cg.vibrance.toDouble())
        obj.put("saturation", cg.saturation.toDouble())
        obj.put("vignette", cg.vignette.toDouble())
        obj.put("sharpness", cg.sharpness.toDouble())
        obj.put("masterCurve", encCurve(cg.masterCurve))
        obj.put("redCurve", encCurve(cg.redCurve))
        obj.put("greenCurve", encCurve(cg.greenCurve))
        obj.put("blueCurve", encCurve(cg.blueCurve))
        val hslObj = JSONObject()
        cg.hslAdjustments.forEach { (band, adj) ->
            hslObj.put(band.name, JSONObject().apply {
                put("h", adj.hueShift.toDouble())
                put("s", adj.saturation.toDouble())
                put("l", adj.luminance.toDouble())
            })
        }
        obj.put("hsl", hslObj)
        obj.put("lutPreset", cg.lutPreset.name)
        obj.put("lutIntensity", cg.lutIntensity.toDouble())
        obj.put("opacity", cg.opacity.toDouble())
        return obj
    }

    private fun decodeColorGrading(obj: JSONObject): ColorGradingSettings {
        fun decWheel(key: String): ColorWheelValue {
            val w = obj.optJSONObject(key) ?: return ColorWheelValue()
            return ColorWheelValue(
                hue = w.optDouble("h", 0.0).toFloat(),
                saturation = w.optDouble("s", 0.0).toFloat(),
                luminance = w.optDouble("l", 0.0).toFloat()
            )
        }
        fun decCurve(key: String): ChannelCurve {
            val arr = obj.optJSONArray(key) ?: return ChannelCurve()
            val pts = mutableListOf<CurvePoint>()
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                pts += CurvePoint(p.optDouble("x", 0.0).toFloat(), p.optDouble("y", 0.0).toFloat())
            }
            return if (pts.size >= 2) ChannelCurve(pts) else ChannelCurve()
        }
        val hslObj = obj.optJSONObject("hsl")
        val hslMap = HslBand.entries.associateWith { band ->
            val bObj = hslObj?.optJSONObject(band.name)
            if (bObj != null) {
                HslAdjustment(
                    hueShift = bObj.optDouble("h", 0.0).toFloat(),
                    saturation = bObj.optDouble("s", 0.0).toFloat(),
                    luminance = bObj.optDouble("l", 0.0).toFloat()
                )
            } else HslAdjustment()
        }
        return ColorGradingSettings(
            lift = decWheel("lift"),
            gamma = decWheel("gamma"),
            gain = decWheel("gain"),
            offset = decWheel("offset"),
            exposure = obj.optDouble("exposure", 0.0).toFloat(),
            contrast = obj.optDouble("contrast", 1.0).toFloat(),
            temperature = obj.optDouble("temperature", 0.0).toFloat(),
            tint = obj.optDouble("tint", 0.0).toFloat(),
            highlights = obj.optDouble("highlights", 0.0).toFloat(),
            shadows = obj.optDouble("shadows", 0.0).toFloat(),
            vibrance = obj.optDouble("vibrance", 0.0).toFloat(),
            saturation = obj.optDouble("saturation", 1.0).toFloat(),
            vignette = obj.optDouble("vignette", 0.0).toFloat(),
            sharpness = obj.optDouble("sharpness", 0.0).toFloat(),
            masterCurve = decCurve("masterCurve"),
            redCurve = decCurve("redCurve"),
            greenCurve = decCurve("greenCurve"),
            blueCurve = decCurve("blueCurve"),
            hslAdjustments = hslMap,
            lutPreset = safeEnum(obj.optString("lutPreset"), LutPreset.NONE),
            lutIntensity = obj.optDouble("lutIntensity", 1.0).toFloat(),
            opacity = obj.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f)
        )
    }

    private fun encodeMask(mask: MaskConfig): JSONObject {
        val obj = JSONObject()
        obj.put("id", mask.id)
        obj.put("name", mask.name)
        obj.put("shapeType", mask.shapeType.name)
        obj.put("isEnabled", mask.isEnabled)
        obj.put("isInverted", mask.isInverted)
        obj.put("featherPx", mask.featherPx.toDouble())
        obj.put("opacity", mask.opacity.toDouble())
        obj.put("expansion", mask.expansion.toDouble())
        obj.put("cornerRadiusPx", mask.cornerRadiusPx.toDouble())
        obj.put("aspectWidth", mask.aspectWidth.toDouble())
        obj.put("aspectHeight", mask.aspectHeight.toDouble())
        obj.put("borderWidthPx", mask.borderWidthPx.toDouble())
        obj.put("borderColorHex", mask.borderColorHex)
        obj.put("positionX", mask.positionX.toDouble())
        obj.put("positionY", mask.positionY.toDouble())
        obj.put("scaleX", mask.scaleX.toDouble())
        obj.put("scaleY", mask.scaleY.toDouble())
        obj.put("rotation", mask.rotation.toDouble())
        obj.put("isAnimated", mask.isAnimated)
        val vertsArr = JSONArray()
        mask.vertices.forEach { v ->
            vertsArr.put(JSONObject().apply {
                put("id", v.id)
                put("x", v.x.toDouble())
                put("y", v.y.toDouble())
            })
        }
        obj.put("vertices", vertsArr)
        val kfsArr = JSONArray()
        mask.keyframes.forEach { k ->
            kfsArr.put(JSONObject().apply {
                put("id", k.id)
                put("timeMs", k.timeMs)
                put("positionX", k.positionX.toDouble())
                put("positionY", k.positionY.toDouble())
                put("scale", k.scale.toDouble())
                put("rotation", k.rotation.toDouble())
                put("featherPx", k.featherPx.toDouble())
            })
        }
        obj.put("keyframes", kfsArr)
        return obj
    }

    private fun decodeMask(obj: JSONObject): MaskConfig {
        val verts = mutableListOf<MaskVertex>()
        val vArr = obj.optJSONArray("vertices")
        if (vArr != null) {
            for (i in 0 until vArr.length()) {
                val v = vArr.optJSONObject(i) ?: continue
                verts += MaskVertex(
                    id = v.optString("id"),
                    x = v.optDouble("x", 0.0).toFloat(),
                    y = v.optDouble("y", 0.0).toFloat()
                )
            }
        }
        val kfs = mutableListOf<MaskKeyframe>()
        val kArr = obj.optJSONArray("keyframes")
        if (kArr != null) {
            for (i in 0 until kArr.length()) {
                val k = kArr.optJSONObject(i) ?: continue
                kfs += MaskKeyframe(
                    id = k.optString("id"),
                    timeMs = k.optLong("timeMs", 0L),
                    positionX = k.optDouble("positionX", 0.0).toFloat(),
                    positionY = k.optDouble("positionY", 0.0).toFloat(),
                    scale = k.optDouble("scale", 1.0).toFloat(),
                    rotation = k.optDouble("rotation", 0.0).toFloat(),
                    featherPx = k.optDouble("featherPx", 0.0).toFloat()
                )
            }
        }
        return MaskConfig(
            id = obj.optString("id"),
            name = obj.optString("name", "Mask"),
            shapeType = safeEnum(obj.optString("shapeType"), MaskShapeType.RECTANGLE),
            isEnabled = obj.optBoolean("isEnabled", true),
            isInverted = obj.optBoolean("isInverted", false),
            featherPx = obj.optDouble("featherPx", 0.0).toFloat(),
            opacity = obj.optDouble("opacity", 1.0).toFloat(),
            expansion = obj.optDouble("expansion", 0.0).toFloat(),
            cornerRadiusPx = obj.optDouble("cornerRadiusPx", 16.0).toFloat(),
            aspectWidth = obj.optDouble("aspectWidth", 1.0).toFloat(),
            aspectHeight = obj.optDouble("aspectHeight", 1.0).toFloat(),
            borderWidthPx = obj.optDouble("borderWidthPx", 0.0).toFloat(),
            borderColorHex = obj.optLong("borderColorHex", 0xFFFFFFFF),
            positionX = obj.optDouble("positionX", 0.0).toFloat(),
            positionY = obj.optDouble("positionY", 0.0).toFloat(),
            scaleX = obj.optDouble("scaleX", 1.0).toFloat(),
            scaleY = obj.optDouble("scaleY", 1.0).toFloat(),
            rotation = obj.optDouble("rotation", 0.0).toFloat(),
            vertices = if (verts.isNotEmpty()) verts else MaskConfig().vertices,
            isAnimated = obj.optBoolean("isAnimated", false),
            keyframes = kfs
        )
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String, default: T): T {
        if (name.isBlank()) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
