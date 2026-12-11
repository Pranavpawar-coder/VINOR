package com.example.aura.ui.moments

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.core.content.FileProvider
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.aura.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object MomentCardBitmapRenderer {

    enum class CardType {
        DAILY_SOUNDTRACK,
        WEEKLY_REWIND,
        TOP_TRACK,
        TOP_ARTIST,
        DISCOVERY
    }

    suspend fun renderAndShareCard(
        context: Context,
        cardType: CardType,
        title: String,
        subtitle: String,
        statPrimary: String,
        statPrimaryLabel: String,
        statSecondary: String,
        statSecondaryLabel: String,
        accentColorArgb: Int = 0xFF7C4DFF.toInt(),
        artworkSong: Song? = null
    ) = withContext(Dispatchers.IO) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Dark Base Background
        canvas.drawColor(Color.parseColor("#090A0F"))

        // 2. Fetch song artwork if available
        var artworkBitmap: Bitmap? = null
        if (artworkSong != null && artworkSong.mediaUri.isNotBlank()) {
            try {
                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(Uri.parse(artworkSong.mediaUri))
                    .allowHardware(false)
                    .build()
                val result = (imageLoader.execute(request) as? SuccessResult)?.drawable
                artworkBitmap = (result as? BitmapDrawable)?.bitmap
            } catch (_: Exception) {
                // Graceful fallback to gradient
            }
        }

        // 3. Ambient Glow Shader
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val glowShader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat() * 0.7f,
            intArrayOf(
                adjustAlpha(accentColorArgb, 0.40f),
                Color.parseColor("#150A24"),
                Color.parseColor("#090A0F")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        glowPaint.shader = glowShader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        // 4. Glass Surface Container
        val cardMargin = 64f
        val cardRect = RectF(cardMargin, cardMargin, width - cardMargin, height - cardMargin)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)
        canvas.drawRoundRect(cardRect, 56f, 56f, cardStrokePaint)

        // 5. Header Branding: "VINOR MOMENTS"
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A0A5B5")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.25f
        }
        canvas.drawText("V I N O R   M O M E N T S", cardMargin + 50f, cardMargin + 90f, brandPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorArgb
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val badgeText = when (cardType) {
            CardType.DAILY_SOUNDTRACK -> "DAILY SOUNDTRACK"
            CardType.WEEKLY_REWIND -> "WEEKLY REWIND"
            CardType.TOP_TRACK -> "ON REPEAT"
            CardType.TOP_ARTIST -> "ARTIST SPOTLIGHT"
            CardType.DISCOVERY -> "MUSICAL HORIZON"
        }
        val badgeWidth = badgePaint.measureText(badgeText)
        canvas.drawText(badgeText, width - cardMargin - 50f - badgeWidth, cardMargin + 90f, badgePaint)

        // 6. Artwork or Visual Hero
        val artBoxTop = cardMargin + 140f
        val artBoxSize = 540f
        val artBoxLeft = (width - artBoxSize) / 2f
        val artRect = RectF(artBoxLeft, artBoxTop, artBoxLeft + artBoxSize, artBoxTop + artBoxSize)

        if (artworkBitmap != null) {
            val clipPath = Path().apply {
                addRoundRect(artRect, 44f, 44f, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(
                artworkBitmap,
                null,
                artRect,
                Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            )
            canvas.restore()

            // Subtle outer border
            val artBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(80, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRoundRect(artRect, 44f, 44f, artBorderPaint)
        } else {
            // Elegant geometric disc placeholder
            val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    artRect.left, artRect.top, artRect.right, artRect.bottom,
                    intArrayOf(accentColorArgb, Color.parseColor("#1B1E2E")),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(artRect, 44f, 44f, discPaint)

            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 120f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("♪", artRect.centerX(), artRect.centerY() + 40f, notePaint)
        }

        // 7. Title & Subtitle Typography
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val safeTitle = if (title.length > 28) title.take(25) + "..." else title
        canvas.drawText(safeTitle, width / 2f, artBoxTop + artBoxSize + 90f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B0B5C6")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val safeSubtitle = if (subtitle.length > 38) subtitle.take(35) + "..." else subtitle
        canvas.drawText(safeSubtitle, width / 2f, artBoxTop + artBoxSize + 155f, subPaint)

        // 8. Stats Ribbon Glass Cards
        val statY = artBoxTop + artBoxSize + 240f
        val statWidth = (width - (cardMargin * 2) - 140f) / 2f
        val statHeight = 160f

        // Left Stat Card
        val leftStatRect = RectF(cardMargin + 50f, statY, cardMargin + 50f + statWidth, statY + statHeight)
        val statBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, 255, 255, 255)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(leftStatRect, 28f, 28f, statBgPaint)

        val statValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val statLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E92A4")
            textSize = 26f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(statPrimary, leftStatRect.centerX(), leftStatRect.top + 70f, statValuePaint)
        canvas.drawText(statPrimaryLabel.uppercase(Locale.getDefault()), leftStatRect.centerX(), leftStatRect.top + 118f, statLabelPaint)

        // Right Stat Card
        val rightStatRect = RectF(width - cardMargin - 50f - statWidth, statY, width - cardMargin - 50f, statY + statHeight)
        canvas.drawRoundRect(rightStatRect, 28f, 28f, statBgPaint)
        canvas.drawText(statSecondary, rightStatRect.centerX(), rightStatRect.top + 70f, statValuePaint)
        canvas.drawText(statSecondaryLabel.uppercase(Locale.getDefault()), rightStatRect.centerX(), rightStatRect.top + 118f, statLabelPaint)

        // 9. Footer Tagline: "Your Life, Soundtracked."
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5A5F72")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Your Life, Soundtracked • Offline & Private", width / 2f, height - cardMargin - 45f, footerPaint)

        // 10. Save to cache directory & dispatch share intent
        val momentsDir = File(context.cacheDir, "moments").apply { if (!exists()) mkdirs() }
        val shareFile = File(momentsDir, "moment_${System.currentTimeMillis()}.jpg")
        FileOutputStream(shareFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }

        val shareUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            shareFile
        )

        withContext(Dispatchers.Main) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, "$title — VINOR Moments")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Music Moment").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
        val red = Color.red(color)
        val green = Color.green(color)
        val blue = Color.blue(color)
        return Color.argb(alpha, red, green, blue)
    }

    /**
     * Renders and shares a high-resolution cinematic music card for a specific track.
     * Conforms to Phase 2 Feature 9 (Shareable Music Cards).
     */
    suspend fun renderAndShareTrackCard(
        context: Context,
        song: Song
    ) = withContext(Dispatchers.IO) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Base Deep Black
        canvas.drawColor(Color.parseColor("#090A0F"))

        // 2. Fetch song artwork if available
        var artworkBitmap: Bitmap? = null
        if (song.artworkUri != null && song.artworkUri.isNotBlank()) {
            try {
                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(Uri.parse(song.artworkUri))
                    .allowHardware(false)
                    .build()
                val result = (imageLoader.execute(request) as? SuccessResult)?.drawable
                artworkBitmap = (result as? BitmapDrawable)?.bitmap
            } catch (_: Exception) {}
        }

        // 3. Ambient Glow from artwork or purple accent
        val accentColor = 0xFF7C4DFF.toInt()
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val glowShader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat() * 0.7f,
            intArrayOf(
                adjustAlpha(accentColor, 0.35f),
                Color.parseColor("#140A26"),
                Color.parseColor("#090A0F")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        glowPaint.shader = glowShader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        // 4. Glass Surface Container
        val cardMargin = 64f
        val cardRect = RectF(cardMargin, cardMargin, width - cardMargin, height - cardMargin)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)
        canvas.drawRoundRect(cardRect, 56f, 56f, cardStrokePaint)

        // 5. Header Branding
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9D71FD")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.25f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("A U R A   M U S I C", width / 2f, cardMargin + 85f, headerPaint)

        // 6. Large Centered Artwork Card
        val artSize = 640f
        val artLeft = (width - artSize) / 2f
        val artTop = cardMargin + 130f
        val artRect = RectF(artLeft, artTop, artLeft + artSize, artTop + artSize)

        if (artworkBitmap != null) {
            val artPath = Path().apply {
                addRoundRect(artRect, 44f, 44f, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(artPath)
            canvas.drawBitmap(artworkBitmap, null, artRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        } else {
            // Elegant gradient placeholder
            val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    artLeft, artTop, artLeft + artSize, artTop + artSize,
                    intArrayOf(Color.parseColor("#261C40"), Color.parseColor("#100C1F")),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(artRect, 44f, 44f, placeholderPaint)
        }

        // Artwork border stroke
        val artStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(artRect, 44f, 44f, artStrokePaint)

        // 7. Track Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val safeTitle = if (song.title.length > 28) song.title.take(26) + "…" else song.title
        canvas.drawText(safeTitle, width / 2f, artTop + artSize + 85f, titlePaint)

        // 8. Artist & Album Subtitle
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A4A9C0")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val subText = "${song.artist} • ${song.album}"
        val safeSub = if (subText.length > 36) subText.take(34) + "…" else subText
        canvas.drawText(safeSub, width / 2f, artTop + artSize + 140f, subPaint)

        // 9. Audio Fidelity Specs Badge Pill
        val specs = song.technicalSpecs
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 124, 77, 255)
            style = Paint.Style.FILL
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 124, 77, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C4B5FD")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.05f
            textAlign = Paint.Align.CENTER
        }
        val pillWidth = (pillTextPaint.measureText(specs) + 50f).coerceAtLeast(240f)
        val pillHeight = 54f
        val pillY = artTop + artSize + 185f
        val pillRect = RectF((width - pillWidth) / 2f, pillY, (width + pillWidth) / 2f, pillY + pillHeight)
        canvas.drawRoundRect(pillRect, 27f, 27f, pillPaint)
        canvas.drawRoundRect(pillRect, 27f, 27f, pillStroke)
        canvas.drawText(specs, width / 2f, pillY + 36f, pillTextPaint)

        // 10. Waveform Visualizer simulation bars
        val waveY = pillY + 95f
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val barCount = 36
        val barWidth = 6f
        val barSpacing = 14f
        val totalWaveWidth = barCount * (barWidth + barSpacing)
        val waveStartX = (width - totalWaveWidth) / 2f
        val rand = java.util.Random(song.id.hashCode().toLong())
        for (i in 0 until barCount) {
            val barH = 14f + rand.nextFloat() * 48f
            val bx = waveStartX + i * (barWidth + barSpacing)
            canvas.drawRoundRect(RectF(bx, waveY - barH / 2f, bx + barWidth, waveY + barH / 2f), 3f, 3f, wavePaint)
        }

        // 11. Footer Tagline
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5A5F72")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Pure Offline Sound • Cinematic Vinyl Experience", width / 2f, height - cardMargin - 45f, footerPaint)

        // 12. Save to cache & launch share chooser
        val momentsDir = File(context.cacheDir, "moments").apply { if (!exists()) mkdirs() }
        val shareFile = File(momentsDir, "vinor_track_${System.currentTimeMillis()}.jpg")
        FileOutputStream(shareFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }

        val shareUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            shareFile
        )

        withContext(Dispatchers.Main) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, "Listening to \"${song.title}\" by ${song.artist} on VINOR")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Music Card").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }
}

