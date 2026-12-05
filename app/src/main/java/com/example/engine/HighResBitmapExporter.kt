package com.example.engine

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.R
import com.example.model.BannerProjectDomain
import com.example.model.CanvasLayer
import com.example.model.FrameShape
import com.example.model.LayerType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ExportImageFormat(val label: String, val extension: String, val mimeType: String) {
    PNG("PNG (Lossless Print Quality)", "png", "image/png"),
    JPEG("JPEG (High Compatibility 95%)", "jpg", "image/jpeg")
}

data class ExportedBannerResult(
    val file: File,
    val shareUri: Uri,
    val gallerySaved: Boolean,
    val widthPx: Int,
    val heightPx: Int,
    val format: ExportImageFormat
)

/**
 * Renders the multi-layer medical banner onto a high-resolution offscreen Android Bitmap
 * using native StaticLayout + BilingualTypographyEngine Typeface spans for crisp Bengali
 * ligatures and English typography, then saves to Gallery or shares via FileProvider.
 */
object HighResBitmapExporter {

    private const val MAX_DECODED_IMAGE_EDGE_PX = 2048
    private const val MAX_CACHED_EXPORT_FILES = 6

    suspend fun renderAndExportBanner(
        context: Context,
        project: BannerProjectDomain,
        format: ExportImageFormat,
        saveToGallery: Boolean
    ): Result<ExportedBannerResult> = withContext(Dispatchers.IO) {
        try {
            val width = project.aspectRatio.widthPx
            val height = project.aspectRatio.heightPx
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)

                // 1. Draw Background with subtle clinical gradient & outer frame border
                val bgInt = BilingualTypographyEngine.parseAndroidColorIntSafe(
                    project.backgroundColorHex,
                    android.graphics.Color.parseColor("#F4FBF9")
                )
                val themeInt = BilingualTypographyEngine.parseAndroidColorIntSafe(
                    project.themeColorHex,
                    android.graphics.Color.parseColor("#00796B")
                )
                val accentInt = BilingualTypographyEngine.parseAndroidColorIntSafe(
                    project.accentColorHex,
                    android.graphics.Color.parseColor("#E53935")
                )

                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = bgInt
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                val decorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        adjustAlpha(themeInt, 18),
                        adjustAlpha(accentInt, 12),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), decorPaint)

                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = adjustAlpha(themeInt, 70)
                    style = Paint.Style.STROKE
                    strokeWidth = (width * 0.004f).coerceAtLeast(3f)
                }
                val inset = borderPaint.strokeWidth
                canvas.drawRect(inset, inset, width - inset, height - inset, borderPaint)

                // Match 360dp reference width used by LayeredBannerCanvas for WYSIWYG parity
                val scaleFactor = width / 360f

                // 2. Render each visible layer in zIndex order
                val sortedLayers = project.layers.filter { it.visible }.sortedBy { it.zIndex }
                for (layer in sortedLayers) {
                    drawLayerOnCanvas(
                        context = context,
                        canvas = canvas,
                        layer = layer,
                        canvasWidth = width.toFloat(),
                        canvasHeight = height.toFloat(),
                        scaleFactor = scaleFactor,
                        themeInt = themeInt
                    )
                }

                // 3. Write to cache directory for FileProvider sharing & prune stale files
                val exportDir = File(context.cacheDir, "exported_banners").apply { mkdirs() }
                pruneOldExports(exportDir)
                val safeTitle = project.title
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .take(30)
                    .ifBlank { "medbanner" }
                val outFile = File(exportDir, "${safeTitle}_${System.currentTimeMillis()}.${format.extension}")
                FileOutputStream(outFile).use { out ->
                    val compressFormat = if (format == ExportImageFormat.PNG) {
                        Bitmap.CompressFormat.PNG
                    } else {
                        Bitmap.CompressFormat.JPEG
                    }
                    bitmap.compress(compressFormat, 95, out)
                    out.flush()
                }

                // 4. Optionally save to device MediaStore Gallery (zero storage permissions needed on API 29+)
                var savedInGallery = false
                if (saveToGallery) {
                    savedInGallery = saveBitmapToMediaStore(
                        context = context,
                        bitmap = bitmap,
                        displayName = "${safeTitle}_${System.currentTimeMillis()}.${format.extension}",
                        format = format
                    )
                }

                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )

                Result.success(
                    ExportedBannerResult(
                        file = outFile,
                        shareUri = shareUri,
                        gallerySaved = savedInGallery,
                        widthPx = width,
                        heightPx = height,
                        format = format
                    )
                )
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchShareIntent(context: Context, exported: ExportedBannerResult): Boolean {
        return try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = exported.format.mimeType
                putExtra(Intent.EXTRA_STREAM, exported.shareUri)
                putExtra(Intent.EXTRA_SUBJECT, "Medical Banner (${exported.widthPx}x${exported.heightPx})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Medical Banner").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun pruneOldExports(exportDir: File) {
        try {
            val files = exportDir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
            if (files.size > MAX_CACHED_EXPORT_FILES) {
                files.drop(MAX_CACHED_EXPORT_FILES).forEach { it.delete() }
            }
        } catch (_: Exception) {
            // Non-fatal cache cleanup
        }
    }

    private fun buildFrameShapePath(rect: RectF, shape: FrameShape, scaleFactor: Float): Path {
        return Path().apply {
            when (shape) {
                FrameShape.CIRCLE -> {
                    val radius = minOf(rect.width(), rect.height()) / 2f
                    addCircle(rect.centerX(), rect.centerY(), radius, Path.Direction.CW)
                }
                FrameShape.PILL -> {
                    val radius = minOf(rect.width(), rect.height()) / 2f
                    addRoundRect(rect, radius, radius, Path.Direction.CW)
                }
                FrameShape.ARCH -> {
                    val topR = minOf(rect.width(), rect.height()) * 0.45f
                    val botR = minOf(rect.width(), rect.height()) * 0.10f
                    val radii = floatArrayOf(
                        topR, topR, // top-left
                        topR, topR, // top-right
                        botR, botR, // bottom-right
                        botR, botR  // bottom-left
                    )
                    addRoundRect(rect, radii, Path.Direction.CW)
                }
                FrameShape.ROUNDED_RECT -> {
                    val r = 6f * scaleFactor
                    addRoundRect(rect, r, r, Path.Direction.CW)
                }
            }
        }
    }

    private fun drawLayerOnCanvas(
        context: Context,
        canvas: Canvas,
        layer: CanvasLayer,
        canvasWidth: Float,
        canvasHeight: Float,
        scaleFactor: Float,
        themeInt: Int
    ) {
        val left = layer.xPercent * canvasWidth
        val top = layer.yPercent * canvasHeight
        val rectWidth = (layer.widthPercent * canvasWidth).coerceAtLeast(28f * scaleFactor)
        val rectHeight = (layer.heightPercent * canvasHeight).coerceAtLeast(18f * scaleFactor)
        val rect = RectF(left, top, left + rectWidth, top + rectHeight)

        val bgColorInt = BilingualTypographyEngine.parseAndroidColorIntSafe(
            layer.backgroundColorHex,
            android.graphics.Color.TRANSPARENT
        )
        val textColorInt = BilingualTypographyEngine.parseAndroidColorIntSafe(
            layer.textColorHex,
            android.graphics.Color.BLACK
        )

        val shapePath = buildFrameShapePath(rect, layer.frameShape, scaleFactor)

        // Draw Layer Background / Container if non-transparent
        if (android.graphics.Color.alpha(bgColorInt) > 5) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgColorInt
                style = Paint.Style.FILL
            }
            canvas.drawPath(shapePath, fillPaint)

            if (layer.type == LayerType.TREATMENT_LIST_BOX) {
                val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = adjustAlpha(themeInt, 110)
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f * scaleFactor
                }
                canvas.drawPath(shapePath, boxStroke)
            }
        }

        when (layer.type) {
            LayerType.DOCTOR_PHOTO, LayerType.LOGO_BADGE -> {
                drawImageLayer(
                    context = context,
                    canvas = canvas,
                    layer = layer,
                    rect = rect,
                    shapePath = shapePath,
                    scaleFactor = scaleFactor,
                    textColorInt = textColorInt,
                    themeInt = themeInt
                )
            }
            else -> {
                drawBilingualTextInRect(
                    context = context,
                    canvas = canvas,
                    layer = layer,
                    rect = rect,
                    scaleFactor = scaleFactor,
                    textColorInt = textColorInt
                )
            }
        }
    }

    private fun drawImageLayer(
        context: Context,
        canvas: Canvas,
        layer: CanvasLayer,
        rect: RectF,
        shapePath: Path,
        scaleFactor: Float,
        textColorInt: Int,
        themeInt: Int
    ) {
        val bitmap: Bitmap? = loadLayerBitmap(context, layer)
        try {
            val saveCount = canvas.save()
            canvas.clipPath(shapePath)

            if (bitmap != null && bitmap.width > 0 && bitmap.height > 0) {
                // Center-crop scale
                val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
                val dstRatio = rect.width() / rect.height()
                val drawRect = if (srcRatio > dstRatio) {
                    val scaledW = rect.height() * srcRatio
                    val dx = (scaledW - rect.width()) / 2f
                    RectF(rect.left - dx, rect.top, rect.right + dx, rect.bottom)
                } else {
                    val scaledH = rect.width() / srcRatio
                    val dy = (scaledH - rect.height()) / 2f
                    RectF(rect.left, rect.top - dy, rect.right, rect.bottom + dy)
                }
                canvas.drawBitmap(bitmap, null, drawRect, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            // If DOCTOR_PHOTO has a subtitle caption, render a bottom ribbon clipped inside the frame
            if (layer.type == LayerType.DOCTOR_PHOTO && layer.customText.isNotBlank()) {
                val captionHeight = (rect.height() * 0.24f).coerceAtLeast(22f * scaleFactor)
                val captionRect = RectF(rect.left, rect.bottom - captionHeight, rect.right, rect.bottom)
                val captionBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = adjustAlpha(themeInt, 230)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(captionRect, captionBgPaint)
                drawBilingualTextInRect(
                    context = context,
                    canvas = canvas,
                    layer = layer.copy(fontSizeSp = 10),
                    rect = captionRect,
                    scaleFactor = scaleFactor,
                    textColorInt = textColorInt
                )
            }

            canvas.restoreToCount(saveCount)

            // Draw crisp frame border matching Compose canvas
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = themeInt
                style = Paint.Style.STROKE
                strokeWidth = 2f * scaleFactor
            }
            canvas.drawPath(shapePath, framePaint)
        } finally {
            if (bitmap != null && !bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    private fun loadLayerBitmap(context: Context, layer: CanvasLayer): Bitmap? {
        if (layer.customImageUri.isNotBlank()) {
            try {
                val uri = Uri.parse(layer.customImageUri)
                // First pass: measure bounds without allocating full camera photo in memory
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val sampleSize = computeInSampleSize(
                    boundsOpts.outWidth,
                    boundsOpts.outHeight,
                    MAX_DECODED_IMAGE_EDGE_PX
                )
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)?.let { return it }
                }
            } catch (_: Exception) {
                // Fall back to bundled preset drawable
            }
        }
        val resId = when {
            layer.type == LayerType.LOGO_BADGE || layer.avatarPreset == 1 ->
                R.drawable.img_medical_caduceus_badge_1796437771014
            else ->
                R.drawable.img_doctor_portrait_placeholder_1796437768244
        }
        return try {
            BitmapFactory.decodeResource(context.resources, resId)
        } catch (_: Exception) {
            null
        }
    }

    private fun computeInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var inSampleSize = 1
        if (width <= 0 || height <= 0) return inSampleSize
        var halfW = width / 2
        var halfH = height / 2
        while (halfW / inSampleSize >= maxEdge || halfH / inSampleSize >= maxEdge) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun drawBilingualTextInRect(
        context: Context,
        canvas: Canvas,
        layer: CanvasLayer,
        rect: RectF,
        scaleFactor: Float,
        textColorInt: Int
    ) {
        val text = layer.customText.trim()
        if (text.isEmpty()) return

        val padding = 6f * scaleFactor
        val availableWidth = (rect.width() - padding * 2).toInt().coerceAtLeast(20)
        val isHeaderOrDoctor = layer.type == LayerType.SHAPE_BANNER ||
            layer.bindingKey == com.example.model.LayerBindingKey.DOCTOR_NAME

        val spanned = BilingualTypographyEngine.buildNativeBilingualSpanned(
            context = context,
            text = text,
            bengaliFont = layer.bengaliFont,
            englishFont = layer.englishFont,
            bold = isHeaderOrDoctor
        )

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorInt
            textSize = layer.fontSizeSp * scaleFactor
        }

        val isCentered = layer.type == LayerType.SHAPE_BANNER ||
            layer.type == LayerType.SCHEDULE_CARD ||
            layer.type == LayerType.DOCTOR_PHOTO ||
            layer.frameShape == FrameShape.PILL

        val alignment = if (isCentered) {
            Layout.Alignment.ALIGN_CENTER
        } else {
            Layout.Alignment.ALIGN_NORMAL
        }

        val staticLayout = StaticLayout.Builder
            .obtain(spanned, 0, spanned.length, textPaint, availableWidth)
            .setAlignment(alignment)
            .setLineSpacing(2f * scaleFactor, 1.05f)
            .setIncludePad(false)
            .build()

        val saveCount = canvas.save()
        canvas.clipRect(rect)
        val verticalOffset = ((rect.height() - staticLayout.height) / 2f).coerceAtLeast(padding * 0.5f)
        canvas.translate(rect.left + padding, rect.top + verticalOffset)
        staticLayout.draw(canvas)
        canvas.restoreToCount(saveCount)
    }

    private fun saveBitmapToMediaStore(
        context: Context,
        bitmap: Bitmap,
        displayName: String,
        format: ExportImageFormat
    ): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, format.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/MedBannerStudio"
                    )
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            val wrote = resolver.openOutputStream(uri)?.use { stream ->
                val compressFormat = if (format == ExportImageFormat.PNG) {
                    Bitmap.CompressFormat.PNG
                } else {
                    Bitmap.CompressFormat.JPEG
                }
                bitmap.compress(compressFormat, 95, stream)
            } ?: false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            wrote
        } catch (_: Exception) {
            false
        }
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int {
        return android.graphics.Color.argb(
            alpha.coerceIn(0, 255),
            android.graphics.Color.red(color),
            android.graphics.Color.green(color),
            android.graphics.Color.blue(color)
        )
    }
}
