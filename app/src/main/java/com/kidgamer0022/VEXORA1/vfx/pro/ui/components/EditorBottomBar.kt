package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BorderOuter
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.HearingDisabled
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.VideoCameraBack
import androidx.compose.material.icons.filled.VideoStable
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.R
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig
import java.util.Locale

enum class EditorDockOption(
    val tag: String,
    val clipSelectedOnly: Boolean = false,
    val alwaysShown: Boolean = false
) {
    // Shared always-visible dock button
    ADD("add", alwaysShown = true),

    // Default dock (when no clip is selected) - AI Auto Captions placed last
    EDIT("edit"),
    EFFECTS("effects"),
    FILTERS("filters"),
    CAPTIONS("captions"),

    // Dedicated Simple Mode top-level creation actions
    TEXT("text"),
    AUDIO("audio"),
    STICKERS("stickers"),

    // Clip-selected dock (when a clip is selected on the timeline) - standard tools first, AI tools last
    CLIP_EDIT("clip_edit", clipSelectedOnly = true),
    CLIP_FX_OPTIONS("clip_fx_options", clipSelectedOnly = true),
    LAYOUT("layout", clipSelectedOnly = true),
    SPLIT_PARTS("split_parts", clipSelectedOnly = true),
    CLIP_SPLIT("clip_split", clipSelectedOnly = true),
    CLIP_TRANSFORM("clip_transform", clipSelectedOnly = true),
    CLIP_LAYER_UP("clip_layer_up", clipSelectedOnly = true),
    CLIP_VOLUME("clip_volume", clipSelectedOnly = true),
    CLIP_ANIMATIONS("clip_animations", clipSelectedOnly = true),
    CLIP_EFFECTS("clip_effects", clipSelectedOnly = true),
    CLIP_DELETE("clip_delete", clipSelectedOnly = true),
    CLIP_SPEED("clip_speed", clipSelectedOnly = true),
    CLIP_CROP("clip_crop", clipSelectedOnly = true),
    CLIP_MASK("clip_mask", clipSelectedOnly = true),
    CLIP_OUTLINE("clip_outline", clipSelectedOnly = true),
    CLIP_DUPLICATE("clip_duplicate", clipSelectedOnly = true),
    CLIP_REPLACE("clip_replace", clipSelectedOnly = true),
    CLIP_FREEZE("clip_freeze", clipSelectedOnly = true),
    CLIP_REVERSE("clip_reverse", clipSelectedOnly = true),
    LINK("link", clipSelectedOnly = true),
    CLIP_UNLINK("clip_unlink", clipSelectedOnly = true),

    // AI-assisted features placed last on the bottom row
    REMOVE_BG("remove_bg", clipSelectedOnly = true),
    UPSCALE("upscale", clipSelectedOnly = true),
    COLORIZE("colorize", clipSelectedOnly = true),
    DEPTH_CLOUD("depth_cloud", clipSelectedOnly = true),

    // Dedicated Video Tools (unique, integrated on the same row as Add — Freeze/Reverse reuse CLIP_FREEZE/CLIP_REVERSE)
    VIDEO_STABILIZE("video_stabilize"),
    VIDEO_MULTICAM("video_multicam"),
    VIDEO_LOOP("video_loop"),
    VIDEO_CHROMA_KEY("video_chroma_key"),
    VIDEO_COMPARE("video_compare"),
    VIDEO_MARKERS("video_markers"),
    VIDEO_NESTED_COMP("video_nested_comp"),
    VIDEO_SCENE_DETECT("video_scene_detect"),

    // Dedicated Audio FX (integrated on the same row as Add when an audio clip is selected)
    AUDIO_EQ("audio_eq"),
    AUDIO_DUCKING("audio_ducking"),
    AUDIO_REVERB("audio_reverb"),
    AUDIO_PAN("audio_pan"),
    AUDIO_GATE("audio_gate"),
    AUDIO_PITCH("audio_pitch"),
    AUDIO_ENVELOPE("audio_envelope"),
    AUDIO_BEAT_VIZ("audio_beat_viz");

    companion object {
        val videoToolsDeck: List<EditorDockOption> = listOf(
            VIDEO_STABILIZE,
            VIDEO_MULTICAM,
            VIDEO_LOOP,
            VIDEO_CHROMA_KEY,
            VIDEO_COMPARE,
            VIDEO_MARKERS,
            CLIP_FREEZE,
            CLIP_REVERSE,
            VIDEO_NESTED_COMP,
            VIDEO_SCENE_DETECT
        )

        val audioFxDeck: List<EditorDockOption> = listOf(
            AUDIO_EQ,
            AUDIO_DUCKING,
            AUDIO_REVERB,
            AUDIO_PAN,
            AUDIO_GATE,
            AUDIO_PITCH,
            AUDIO_ENVELOPE,
            AUDIO_BEAT_VIZ
        )

        private val standardDefaultOrder = listOf(
            ADD,
            EDIT,
            EFFECTS,
            FILTERS,
            CAPTIONS
        )

        private val standardClipSelectedOrder = listOf(
            ADD,
            LAYOUT,
            SPLIT_PARTS,
            CLIP_SPLIT,
            CLIP_TRANSFORM,
            CLIP_MASK,
            CLIP_OUTLINE,
            CLIP_LAYER_UP,
            CLIP_VOLUME,
            CLIP_ANIMATIONS,
            CLIP_EFFECTS,
            CLIP_DELETE,
            CLIP_SPEED,
            CLIP_DUPLICATE,
            CLIP_REPLACE,
            CLIP_FREEZE,
            CLIP_REVERSE,
            LINK,
            VIDEO_STABILIZE,
            VIDEO_MULTICAM,
            VIDEO_LOOP,
            VIDEO_CHROMA_KEY,
            VIDEO_COMPARE,
            VIDEO_MARKERS,
            VIDEO_NESTED_COMP,
            VIDEO_SCENE_DETECT,
            REMOVE_BG,
            UPSCALE,
            COLORIZE,
            DEPTH_CLOUD
        )

        private val simpleDefaultOrder = listOf(
            ADD,
            TEXT,
            AUDIO,
            STICKERS,
            FILTERS,
            EFFECTS,
            CAPTIONS
        )

        private val simpleClipSelectedOrder = listOf(
            ADD,
            CLIP_SPLIT,
            CLIP_TRANSFORM,
            CLIP_MASK,
            CLIP_OUTLINE,
            CLIP_VOLUME,
            CLIP_SPEED,
            FILTERS,
            CLIP_CROP,
            CLIP_DELETE,
            CLIP_FREEZE,
            CLIP_REVERSE,
            VIDEO_STABILIZE,
            VIDEO_MULTICAM,
            VIDEO_LOOP,
            VIDEO_CHROMA_KEY,
            VIDEO_COMPARE,
            VIDEO_MARKERS,
            VIDEO_NESTED_COMP,
            VIDEO_SCENE_DETECT,
            REMOVE_BG
        )

        private val audioClipSelectedOrder = listOf(
            ADD,
            CLIP_SPLIT,
            CLIP_VOLUME,
            CLIP_SPEED,
            CLIP_DUPLICATE,
            CLIP_DELETE,
            CLIP_REVERSE,
            AUDIO_EQ,
            AUDIO_DUCKING,
            AUDIO_REVERB,
            AUDIO_PAN,
            AUDIO_GATE,
            AUDIO_PITCH,
            AUDIO_ENVELOPE,
            AUDIO_BEAT_VIZ
        )

        fun forSelectionState(
            hasSelectedClip: Boolean,
            isSimpleMode: Boolean = false,
            selectedClipType: ClipType? = null,
            isQuickEditableOverride: Boolean = false,
            hasEffects: Boolean = false,
            includeAddButton: Boolean = true
        ): List<EditorDockOption> {
            val raw = when {
                hasSelectedClip && selectedClipType == ClipType.AUDIO -> {
                    if (hasEffects) listOf(ADD, CLIP_FX_OPTIONS) + audioClipSelectedOrder.drop(1) else audioClipSelectedOrder
                }
                else -> {
                    val supportsQuickEdit = hasSelectedClip && (isQuickEditableOverride || selectedClipType?.isQuickEditableRigOrGraphic() == true)
                    val prefix = buildList {
                        add(ADD)
                        if (supportsQuickEdit) add(CLIP_EDIT)
                        if (hasSelectedClip && hasEffects) add(CLIP_FX_OPTIONS)
                    }
                    when {
                        isSimpleMode && !hasSelectedClip -> simpleDefaultOrder
                        isSimpleMode -> prefix + simpleClipSelectedOrder.drop(1)
                        !hasSelectedClip -> standardDefaultOrder
                        else -> prefix + standardClipSelectedOrder.drop(1)
                    }
                }
            }
            return if (includeAddButton) raw else raw.filterNot { it == ADD }
        }
    }
}

@Composable
fun EditorBottomBar(
    hasSelectedClip: Boolean = false,
    selectedClipType: ClipType? = null,
    selectedClipIsQuickEditable: Boolean = false,
    activeClipEffects: List<VideoEffect> = emptyList(),
    selectedEffectId: String? = null,
    clipLocalMs: Long = 0L,
    showInlineFxOptions: Boolean = false,
    onToggleInlineFxOptions: ((Boolean) -> Unit)? = null,
    onSelectEffect: ((String) -> Unit)? = null,
    onUpdateEffect: ((VideoEffect) -> Unit)? = null,
    onToggleEffectOptionKeyframe: ((String, String) -> Unit)? = null,
    onToggleAllEffectKeyframes: ((String) -> Unit)? = null,
    isSelectedClipLinked: Boolean,
    isSelectedClipReversed: Boolean = false,
    isTransformActive: Boolean = false,
    isMaskActive: Boolean = false,
    isOutlineActive: Boolean = false,
    is4kUpscaled: Boolean,
    isAiProcessing: Boolean,
    isSimpleMode: Boolean = false,
    includeAddButton: Boolean = true,
    onOptionClick: (EditorDockOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = EditorDockOption.forSelectionState(
        hasSelectedClip = hasSelectedClip,
        isSimpleMode = isSimpleMode,
        selectedClipType = selectedClipType,
        isQuickEditableOverride = selectedClipIsQuickEditable,
        hasEffects = activeClipEffects.isNotEmpty(),
        includeAddButton = includeAddButton
    )
    val palette = studioPalette()
    val dockBackground = palette.dockBg
    val dockIconSlate = palette.dockForeground.copy(alpha = 0.78f)
    val dockAccent = palette.accentPrimary
    val activeFx = activeClipEffects.firstOrNull { it.id == selectedEffectId } ?: activeClipEffects.firstOrNull()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = dockBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            AnimatedVisibility(visible = showInlineFxOptions && activeFx != null && onUpdateEffect != null) {
                if (activeFx != null && onUpdateEffect != null) {
                    InlineEffectOptionsStrip(
                        effects = activeClipEffects,
                        activeEffect = activeFx,
                        clipLocalMs = clipLocalMs,
                        onSelectEffect = { id -> onSelectEffect?.invoke(id) },
                        onUpdateEffect = onUpdateEffect,
                        onToggleOptionKeyframe = { fxId, key -> onToggleEffectOptionKeyframe?.invoke(fxId, key) },
                        onToggleAllKeyframes = { fxId -> onToggleAllEffectKeyframes?.invoke(fxId) },
                        onClose = { onToggleInlineFxOptions?.invoke(false) }
                    )
                }
            }
            HorizontalDivider(color = palette.divider, thickness = 1.dp)

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_bottom_dock"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(options, key = { it.name }) { option ->
                    when (option) {
                        EditorDockOption.ADD -> {
                            AddDockItem(
                                label = stringResource(R.string.dock_add),
                                onClick = { onOptionClick(EditorDockOption.ADD) }
                            )
                        }
                        EditorDockOption.LINK -> {
                            val linkTint by animateColorAsState(
                                targetValue = if (isSelectedClipLinked) dockAccent else dockIconSlate,
                                label = "LinkTint"
                            )
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(
                                    if (isSelectedClipLinked) R.string.dock_linked else R.string.dock_link
                                ),
                                icon = if (isSelectedClipLinked) Icons.Default.Link else Icons.Default.LinkOff,
                                tint = linkTint,
                                isActive = isSelectedClipLinked,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.CLIP_EDIT -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_edit),
                                icon = Icons.Default.Edit,
                                tint = dockAccent,
                                isActive = true,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.CLIP_FX_OPTIONS -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = "FX Options",
                                icon = Icons.Default.Tune,
                                tint = if (showInlineFxOptions) dockAccent else dockIconSlate,
                                isActive = showInlineFxOptions,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.LAYOUT -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_layout),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                LayoutMosaicGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.REMOVE_BG -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_remove_bg),
                                icon = Icons.Default.AutoFixHigh,
                                tint = dockIconSlate,
                                showBusySpinner = isAiProcessing,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.SPLIT_PARTS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_split_parts),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                SplitPartsGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.UPSCALE -> {
                            val upscaleTint by animateColorAsState(
                                targetValue = if (is4kUpscaled) dockAccent else dockIconSlate,
                                label = "UpscaleTint"
                            )
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_upscale),
                                icon = Icons.Default.Hd,
                                tint = upscaleTint,
                                isActive = is4kUpscaled,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.COLORIZE -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_colorize),
                                icon = Icons.Default.Palette,
                                tint = dockAccent,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.DEPTH_CLOUD -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_depth_cloud),
                                tint = if (isAiProcessing) dockAccent else dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                DepthMountainsGlyph(color = glyphColor, modifier = Modifier.size(24.dp))
                            }
                        }
                        EditorDockOption.EDIT -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_edit),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                EditScissorsGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.EFFECTS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_effects),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                EffectsStarWandGlyph(color = glyphColor, modifier = Modifier.size(23.dp))
                            }
                        }
                        EditorDockOption.CAPTIONS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_captions),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                CaptionsBoxGlyph(color = glyphColor, modifier = Modifier.size(23.dp))
                            }
                        }
                        EditorDockOption.FILTERS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_filters),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                FiltersVennGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.TEXT -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_text),
                                icon = Icons.Default.Title,
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.AUDIO -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_audio),
                                icon = Icons.Default.MusicNote,
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.STICKERS -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_stickers),
                                icon = Icons.Default.EmojiEmotions,
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.CLIP_SPLIT -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_split),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipSplitGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_TRANSFORM -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_transform),
                                tint = dockIconSlate,
                                isActive = isTransformActive,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                MoveTransformCrossGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_LAYER_UP -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_layer_up),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipLayerUpGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_OUTLINE -> {
                            StandardDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_outline),
                                icon = Icons.Default.BorderOuter,
                                tint = if (isOutlineActive) dockAccent else dockIconSlate,
                                isActive = isOutlineActive,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.CLIP_VOLUME -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_volume),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipVolumeGlyph(color = glyphColor, modifier = Modifier.size(23.dp))
                            }
                        }
                        EditorDockOption.CLIP_ANIMATIONS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_animations),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipAnimationsGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_EFFECTS -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_effects),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                EffectsStarWandGlyph(color = glyphColor, modifier = Modifier.size(23.dp))
                            }
                        }
                        EditorDockOption.CLIP_DELETE -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_delete),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipDeleteGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_SPEED -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_speed),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipSpeedGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_CROP -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_crop),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipCropGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_MASK -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_mask),
                                tint = dockIconSlate,
                                isActive = isMaskActive,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipMaskGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_DUPLICATE -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_duplicate),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipDuplicateGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_REPLACE -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_replace),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipReplaceGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_FREEZE -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_freeze),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipFreezeGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_REVERSE -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_reverse),
                                tint = dockIconSlate,
                                isActive = isSelectedClipReversed,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipReverseGlyph(color = glyphColor, modifier = Modifier.size(22.dp))
                            }
                        }
                        EditorDockOption.CLIP_UNLINK -> {
                            CustomGlyphDockItem(
                                tag = option.tag,
                                label = stringResource(R.string.dock_clip_unlink),
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            ) { glyphColor ->
                                ClipUnlinkGlyph(
                                    color = glyphColor,
                                    backgroundColor = dockBackground,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        EditorDockOption.VIDEO_STABILIZE,
                        EditorDockOption.VIDEO_MULTICAM,
                        EditorDockOption.VIDEO_LOOP,
                        EditorDockOption.VIDEO_CHROMA_KEY,
                        EditorDockOption.VIDEO_COMPARE,
                        EditorDockOption.VIDEO_MARKERS,
                        EditorDockOption.VIDEO_NESTED_COMP,
                        EditorDockOption.VIDEO_SCENE_DETECT -> {
                            val (label, icon) = dockMetaForContextualTool(option)
                            StandardDockItem(
                                tag = option.tag,
                                label = label,
                                icon = icon,
                                tint = dockIconSlate,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        EditorDockOption.AUDIO_EQ,
                        EditorDockOption.AUDIO_DUCKING,
                        EditorDockOption.AUDIO_REVERB,
                        EditorDockOption.AUDIO_PAN,
                        EditorDockOption.AUDIO_GATE,
                        EditorDockOption.AUDIO_PITCH,
                        EditorDockOption.AUDIO_ENVELOPE,
                        EditorDockOption.AUDIO_BEAT_VIZ -> {
                            val (label, icon) = dockMetaForContextualTool(option)
                            StandardDockItem(
                                tag = option.tag,
                                label = label,
                                icon = icon,
                                tint = palette.accentSecondary,
                                onClick = { onOptionClick(option) }
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

fun dockMetaForContextualTool(option: EditorDockOption): Pair<String, ImageVector> = when (option) {
    EditorDockOption.VIDEO_STABILIZE -> "Stabilize" to Icons.Default.VideoStable
    EditorDockOption.VIDEO_MULTICAM -> "Multi-Cam" to Icons.Default.VideoCameraBack
    EditorDockOption.VIDEO_LOOP -> "Loop" to Icons.Default.Loop
    EditorDockOption.VIDEO_CHROMA_KEY -> "Chroma" to Icons.Default.AutoFixHigh
    EditorDockOption.VIDEO_COMPARE -> "Compare" to Icons.Default.Compare
    EditorDockOption.VIDEO_MARKERS -> "Markers" to Icons.Default.Bookmark
    EditorDockOption.CLIP_FREEZE -> "Freeze" to Icons.Default.PauseCircle
    EditorDockOption.CLIP_REVERSE -> "Reverse" to Icons.Default.FastRewind
    EditorDockOption.VIDEO_NESTED_COMP -> "Nested" to Icons.Default.Layers
    EditorDockOption.VIDEO_SCENE_DETECT -> "Scenes" to Icons.Default.ContentCut
    EditorDockOption.AUDIO_EQ -> "EQ" to Icons.Default.Equalizer
    EditorDockOption.AUDIO_DUCKING -> "Ducking" to Icons.Default.VolumeDown
    EditorDockOption.AUDIO_REVERB -> "Reverb" to Icons.Default.SurroundSound
    EditorDockOption.AUDIO_PAN -> "Pan" to Icons.Default.GraphicEq
    EditorDockOption.AUDIO_GATE -> "Gate" to Icons.Default.HearingDisabled
    EditorDockOption.AUDIO_PITCH -> "Pitch" to Icons.Default.MusicNote
    EditorDockOption.AUDIO_ENVELOPE -> "Envelope" to Icons.Default.Timeline
    EditorDockOption.AUDIO_BEAT_VIZ -> "Beat Viz" to Icons.Default.GraphicEq
    else -> "Tool" to Icons.Default.Edit
}

@Composable
private fun AddDockItem(
    label: String,
    onClick: () -> Unit
) {
    val palette = studioPalette()
    val uiConfig = studioUiConfig()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .widthIn(min = uiConfig.scaledDp(52f))
            .clip(uiConfig.buttonShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .semantics { contentDescription = label }
            .testTag("bottom_bar_add")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(uiConfig.scaledDp(40f))
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.accentPrimary.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        ),
                        radius = size.maxDimension * 0.72f
                    )
                }
                .clip(uiConfig.buttonShape)
                .background(palette.accentPrimary)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = palette.onAccentPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.accentPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun StandardDockItem(
    tag: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    isActive: Boolean = false,
    showBusySpinner: Boolean = false,
    onClick: () -> Unit
) {
    val palette = studioPalette()
    CustomGlyphDockItem(
        tag = tag,
        label = label,
        tint = tint,
        isActive = isActive,
        onClick = onClick
    ) { glyphColor ->
        if (showBusySpinner) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = palette.accentPrimary
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = glyphColor,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun CustomGlyphDockItem(
    tag: String,
    label: String,
    tint: Color,
    isActive: Boolean = false,
    onClick: () -> Unit,
    glyph: @Composable (Color) -> Unit
) {
    val palette = studioPalette()
    val uiConfig = studioUiConfig()
    val labelColor = if (isActive) palette.accentPrimary else palette.dockForeground.copy(alpha = 0.78f)
    val effectiveTint = if (isActive) palette.accentPrimary else tint
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .widthIn(min = uiConfig.scaledDp(54f))
            .clip(uiConfig.buttonShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .semantics { contentDescription = label }
            .testTag("bottom_bar_$tag")
    ) {
        Surface(
            color = if (isActive) palette.accentPrimary.copy(alpha = 0.14f) else Color.Transparent,
            shape = uiConfig.buttonShape,
            border = if (isActive) BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.45f)) else null
        ) {
            Box(
                modifier = Modifier.size(uiConfig.scaledDp(34f)),
                contentAlignment = Alignment.Center
            ) {
                glyph(effectiveTint)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InlineEffectOptionsStrip(
    effects: List<VideoEffect>,
    activeEffect: VideoEffect,
    clipLocalMs: Long,
    onSelectEffect: (String) -> Unit,
    onUpdateEffect: (VideoEffect) -> Unit,
    onToggleOptionKeyframe: (String, String) -> Unit,
    onToggleAllKeyframes: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    val evalFx = activeEffect.evaluateAt(clipLocalMs)
    val kfCount = activeEffect.allKeyframeTimesMs().size
    val hasAllAtHead = activeEffect.hasKeyframeAt(clipLocalMs)

    Surface(
        color = palette.surface,
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_fx_options_strip")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(effects, key = { it.id }) { fx ->
                        val sel = fx.id == activeEffect.id
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) palette.accentContainer else palette.cardBg,
                            border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectEffect(fx.id) }
                                .testTag("inline_fx_chip_${fx.id}")
                        ) {
                            Text(
                                text = fx.effectiveName,
                                color = if (sel) palette.onAccentContainer else palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasAllAtHead) palette.accentTertiary.copy(alpha = 0.22f) else palette.cardBg,
                    border = BorderStroke(1.dp, if (hasAllAtHead) palette.accentTertiary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleAllKeyframes(activeEffect.id) }
                        .testTag("inline_fx_kf_all")
                ) {
                    Text(
                        text = if (kfCount > 0) "◆ All ($kfCount)" else "◆ All",
                        color = if (hasAllAtHead) palette.accentTertiary else palette.textPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("inline_fx_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Effect Options",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "mix") {
                    InlineFxParamPill(
                        label = "Mix",
                        value = evalFx.intensity,
                        range = 0f..1f,
                        display = "${(evalFx.intensity * 100).toInt()}%",
                        hasKf = activeEffect.hasParamKeyframeAt(VideoEffect.KEY_INTENSITY, clipLocalMs),
                        onToggleKf = { onToggleOptionKeyframe(activeEffect.id, VideoEffect.KEY_INTENSITY) },
                        onChange = { onUpdateEffect(activeEffect.copy(intensity = it)) },
                        testTag = "inline_fx_mix"
                    )
                }
                item(key = "speed") {
                    InlineFxParamPill(
                        label = "Speed",
                        value = evalFx.speed,
                        range = 0.1f..3.0f,
                        display = String.format(Locale.US, "%.1fx", evalFx.speed),
                        hasKf = activeEffect.hasParamKeyframeAt(VideoEffect.KEY_SPEED, clipLocalMs),
                        onToggleKf = { onToggleOptionKeyframe(activeEffect.id, VideoEffect.KEY_SPEED) },
                        onChange = { onUpdateEffect(activeEffect.copy(speed = it)) },
                        testTag = "inline_fx_speed"
                    )
                }
                item(key = "paramA") {
                    InlineFxParamPill(
                        label = activeEffect.paramALabel,
                        value = evalFx.paramA,
                        range = 0f..1f,
                        display = "${(evalFx.paramA * 100).toInt()}%",
                        hasKf = activeEffect.hasParamKeyframeAt(VideoEffect.KEY_PARAM_A, clipLocalMs),
                        onToggleKf = { onToggleOptionKeyframe(activeEffect.id, VideoEffect.KEY_PARAM_A) },
                        onChange = { onUpdateEffect(activeEffect.copy(paramA = it)) },
                        testTag = "inline_fx_paramA"
                    )
                }
                item(key = "paramB") {
                    InlineFxParamPill(
                        label = activeEffect.paramBLabel,
                        value = evalFx.paramB,
                        range = 0f..1f,
                        display = "${(evalFx.paramB * 100).toInt()}%",
                        hasKf = activeEffect.hasParamKeyframeAt(VideoEffect.KEY_PARAM_B, clipLocalMs),
                        onToggleKf = { onToggleOptionKeyframe(activeEffect.id, VideoEffect.KEY_PARAM_B) },
                        onChange = { onUpdateEffect(activeEffect.copy(paramB = it)) },
                        testTag = "inline_fx_paramB"
                    )
                }
                item(key = "paramC") {
                    InlineFxParamPill(
                        label = activeEffect.paramCLabel,
                        value = evalFx.paramC,
                        range = 0f..1f,
                        display = "${(evalFx.paramC * 100).toInt()}%",
                        hasKf = activeEffect.hasParamKeyframeAt(VideoEffect.KEY_PARAM_C, clipLocalMs),
                        onToggleKf = { onToggleOptionKeyframe(activeEffect.id, VideoEffect.KEY_PARAM_C) },
                        onChange = { onUpdateEffect(activeEffect.copy(paramC = it)) },
                        testTag = "inline_fx_paramC"
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineFxParamPill(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    hasKf: Boolean,
    onToggleKf: () -> Unit,
    onChange: (Float) -> Unit,
    testTag: String
) {
    val palette = studioPalette()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, if (hasKf) palette.accentTertiary.copy(alpha = 0.7f) else palette.border),
        modifier = Modifier
            .width(156.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = display,
                    color = palette.accentPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (hasKf) palette.accentTertiary.copy(alpha = 0.22f) else palette.surfaceVariant,
                    border = BorderStroke(1.dp, if (hasKf) palette.accentTertiary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onToggleKf() }
                        .testTag("${testTag}_kf")
                ) {
                    Text(
                        text = "◆",
                        color = if (hasKf) palette.accentTertiary else palette.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accentPrimary,
                    activeTrackColor = palette.accentPrimary,
                    inactiveTrackColor = palette.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            )
        }
    }
}

