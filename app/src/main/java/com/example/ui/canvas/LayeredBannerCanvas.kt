package com.example.ui.canvas

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.engine.BilingualTypographyEngine
import com.example.model.BannerProjectDomain
import com.example.model.CanvasLayer
import com.example.model.FrameShape
import com.example.model.LayerBindingKey
import com.example.model.LayerType
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Interactive multi-layer medical banner canvas.
 * Renders every visible layer in zIndex order, supports direct touch selection and drag-to-move
 * with center alignment guide snapping, and uses BilingualTypographyEngine for mixed Bengali & English script.
 */
@Composable
fun LayeredBannerCanvas(
    project: BannerProjectDomain,
    selectedLayerId: String?,
    zoomScale: Float,
    showGridGuides: Boolean,
    onSelectLayer: (String) -> Unit,
    onMoveLayerDelta: (layerId: String, deltaXPercent: Float, deltaYPercent: Float) -> Unit,
    onDragStart: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bgColor = remember(project.backgroundColorHex) {
        BilingualTypographyEngine.parseColorSafe(project.backgroundColorHex, Color(0xFFF4FBF9))
    }
    val themeColor = remember(project.themeColorHex) {
        BilingualTypographyEngine.parseColorSafe(project.themeColorHex, Color(0xFF00796B))
    }
    val accentColor = remember(project.accentColorHex) {
        BilingualTypographyEngine.parseColorSafe(project.accentColorHex, Color(0xFFE53935))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E293B))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        val ratio = project.aspectRatio.ratioFloat.coerceAtLeast(0.5f)
        val availW = maxWidth
        val fitW = if (constraints.hasBoundedHeight && maxHeight > 0.dp) {
            minOf(availW, maxHeight * ratio)
        } else {
            availW
        }
        val clampedZoom = zoomScale.coerceIn(0.72f, 1.0f)
        val artboardW = (fitW * clampedZoom).coerceAtLeast(120.dp)
        val artboardH = (artboardW / ratio).coerceAtLeast(60.dp)

        // Banner artboard fitted cleanly inside BOTH available width and height
        Box(
            modifier = Modifier
                .width(artboardW)
                .height(artboardH)
                .shadow(10.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .border(1.5.dp, themeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .testTag("layered_banner_artboard")
        ) {
            val density = LocalDensity.current
            val canvasWidthPx = with(density) { artboardW.toPx() }.coerceAtLeast(1f)
            val canvasHeightPx = with(density) { artboardH.toPx() }.coerceAtLeast(1f)
            // Normalize font size relative to a 360dp reference banner width
            val fontScale = (artboardW.value / 360f).coerceIn(0.45f, 1.5f)

            // Decorative subtle medical gradient & grid lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            themeColor.copy(alpha = 0.07f),
                            Color.Transparent,
                            accentColor.copy(alpha = 0.05f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                if (showGridGuides) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    // Vertical & Horizontal center alignment guides
                    drawLine(
                        color = themeColor.copy(alpha = 0.35f),
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 1.5f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = themeColor.copy(alpha = 0.35f),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.5f,
                        pathEffect = dashEffect
                    )
                }
            }

            // Render visible layers sorted by zIndex
            val visibleLayers = remember(project.layers) {
                project.layers.filter { it.visible }.sortedBy { it.zIndex }
            }

            visibleLayers.forEach { layer ->
                val isSelected = layer.layerId == selectedLayerId
                val xDp = artboardW * layer.xPercent
                val yDp = artboardH * layer.yPercent
                val wDp = (artboardW * layer.widthPercent).coerceAtLeast(24.dp)
                val hDp = (artboardH * layer.heightPercent).coerceAtLeast(16.dp)

                CanvasLayerNode(
                    layer = layer,
                    isSelected = isSelected,
                    xOffsetPx = with(density) { xDp.toPx().roundToInt() },
                    yOffsetPx = with(density) { yDp.toPx().roundToInt() },
                    widthDp = wDp,
                    heightDp = hDp,
                    canvasWidthPx = canvasWidthPx,
                    canvasHeightPx = canvasHeightPx,
                    fontScale = fontScale,
                    themeColor = themeColor,
                    onSelect = { onSelectLayer(layer.layerId) },
                    onDragStart = onDragStart,
                    onDragDeltaPercent = { dxPct, dyPct ->
                        onMoveLayerDelta(layer.layerId, dxPct, dyPct)
                    }
                )
            }
        }
    }
}

@Composable
private fun CanvasLayerNode(
    layer: CanvasLayer,
    isSelected: Boolean,
    xOffsetPx: Int,
    yOffsetPx: Int,
    widthDp: androidx.compose.ui.unit.Dp,
    heightDp: androidx.compose.ui.unit.Dp,
    canvasWidthPx: Float,
    canvasHeightPx: Float,
    fontScale: Float,
    themeColor: Color,
    onSelect: () -> Unit,
    onDragStart: () -> Unit,
    onDragDeltaPercent: (Float, Float) -> Unit
) {
    val currentOnDrag by rememberUpdatedState(onDragDeltaPercent)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnDragStart by rememberUpdatedState(onDragStart)

    val layerShape: Shape = when (layer.frameShape) {
        FrameShape.CIRCLE -> CircleShape
        FrameShape.PILL -> RoundedCornerShape(percent = 50)
        FrameShape.ARCH -> RoundedCornerShape(
            topStartPercent = 45,
            topEndPercent = 45,
            bottomStartPercent = 10,
            bottomEndPercent = 10
        )
        FrameShape.ROUNDED_RECT -> RoundedCornerShape(6.dp)
    }

    val bgColor = remember(layer.backgroundColorHex) {
        BilingualTypographyEngine.parseColorSafe(layer.backgroundColorHex, Color.Transparent)
    }
    val txtColor = remember(layer.textColorHex) {
        BilingualTypographyEngine.parseColorSafe(layer.textColorHex, Color(0xFF0F172A))
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(xOffsetPx, yOffsetPx) }
            .width(widthDp)
            .height(heightDp)
            .clip(layerShape)
            .background(bgColor, layerShape)
            .then(
                if (layer.type == LayerType.TREATMENT_LIST_BOX) {
                    Modifier.border(1.dp, themeColor.copy(alpha = 0.4f), layerShape)
                } else {
                    Modifier
                }
            )
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = if (layer.locked) Color(0xFFF59E0B) else Color(0xFFE53935),
                        shape = layerShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable { currentOnSelect() }
            .pointerInput(layer.layerId, layer.locked, canvasWidthPx, canvasHeightPx) {
                if (!layer.locked) {
                    detectDragGestures(
                        onDragStart = {
                            currentOnSelect()
                            currentOnDragStart()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val dxPct = dragAmount.x / canvasWidthPx
                            val dyPct = dragAmount.y / canvasHeightPx
                            if (abs(dxPct) > 0.0005f || abs(dyPct) > 0.0005f) {
                                currentOnDrag(dxPct, dyPct)
                            }
                        }
                    )
                }
            }
            .testTag("canvas_layer_${layer.layerId}")
    ) {
        when (layer.type) {
            LayerType.DOCTOR_PHOTO, LayerType.LOGO_BADGE -> {
                RenderImageOrBadgeLayer(
                    layer = layer,
                    layerShape = layerShape,
                    themeColor = themeColor,
                    txtColor = txtColor,
                    fontScale = fontScale
                )
            }
            else -> {
                RenderBilingualTextLayer(
                    layer = layer,
                    txtColor = txtColor,
                    fontScale = fontScale
                )
            }
        }

        // Selection badge overlay in top-right corner when selected
        if (isSelected) {
            Surface(
                color = if (layer.locked) Color(0xFFF59E0B) else Color(0xFFE53935),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(16.dp)
            ) {
                Icon(
                    imageVector = if (layer.locked) Icons.Default.Lock else Icons.Default.OpenWith,
                    contentDescription = if (layer.locked) "Locked Layer" else "Draggable Layer",
                    tint = Color.White,
                    modifier = Modifier.padding(2.dp)
                )
            }
        }
    }
}

@Composable
private fun RenderImageOrBadgeLayer(
    layer: CanvasLayer,
    layerShape: Shape,
    themeColor: Color,
    txtColor: Color,
    fontScale: Float
) {
    val fallbackRes = when {
        layer.type == LayerType.LOGO_BADGE || layer.avatarPreset == 1 ->
            R.drawable.img_medical_caduceus_badge_1796437771014
        else ->
            R.drawable.img_doctor_portrait_placeholder_1796437768244
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(1.5.dp, themeColor, layerShape)
    ) {
        if (layer.customImageUri.isNotBlank()) {
            AsyncImage(
                model = Uri.parse(layer.customImageUri),
                contentDescription = layer.name,
                placeholder = painterResource(id = fallbackRes),
                error = painterResource(id = fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = layer.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Optional specialty ribbon overlay at the bottom of the doctor portrait
        if (layer.type == LayerType.DOCTOR_PHOTO && layer.customText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(themeColor.copy(alpha = 0.90f))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                val annotated = remember(
                    layer.customText,
                    layer.bengaliFont,
                    layer.englishFont,
                    fontScale
                ) {
                    BilingualTypographyEngine.buildBilingualAnnotatedString(
                        text = layer.customText,
                        bengaliFont = layer.bengaliFont,
                        englishFont = layer.englishFont,
                        baseFontSizeSp = (9.5f * fontScale).coerceIn(7f, 16f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = annotated,
                    color = txtColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = (11f * fontScale).sp
                )
            }
        }
    }
}

@Composable
private fun RenderBilingualTextLayer(
    layer: CanvasLayer,
    txtColor: Color,
    fontScale: Float
) {
    val isHeaderOrDoctor = layer.type == LayerType.SHAPE_BANNER ||
        layer.bindingKey == LayerBindingKey.DOCTOR_NAME
    val scaledSp = (layer.fontSizeSp * fontScale).coerceIn(7.5f, 34f)

    val annotated = remember(
        layer.customText,
        layer.bengaliFont,
        layer.englishFont,
        scaledSp,
        isHeaderOrDoctor
    ) {
        BilingualTypographyEngine.buildBilingualAnnotatedString(
            text = layer.customText,
            bengaliFont = layer.bengaliFont,
            englishFont = layer.englishFont,
            baseFontSizeSp = scaledSp,
            fontWeight = if (isHeaderOrDoctor) FontWeight.Bold else FontWeight.SemiBold
        )
    }

    val isCentered = layer.type == LayerType.SHAPE_BANNER ||
        layer.type == LayerType.SCHEDULE_CARD ||
        layer.frameShape == FrameShape.PILL

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = if (isCentered) Alignment.Center else Alignment.CenterStart
    ) {
        Text(
            text = annotated,
            color = txtColor,
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
            lineHeight = (scaledSp * 1.24f).sp,
            overflow = TextOverflow.Ellipsis
        )
    }
}
