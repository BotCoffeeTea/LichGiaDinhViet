package vn.lichgiadinhviet.app.ui.wallpaper

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import vn.lichgiadinhviet.calendar.CanChiRules
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import java.time.LocalDate

data class WallpaperConfig(
    val template: String = "heritage",
    val background: Long = 0xFFE9D7B5,
    val accent: Long = 0xFFA83C32,
    val textColor: Long = 0xFF382B20,
    val illustration: String = "sen",
    val showSolar: Boolean = true,
    val showLunar: Boolean = true,
    val showEvents: Boolean = true,
    val events: List<String> = emptyList(),
)

/** Draws a calendar wallpaper ("Tờ Lịch Của Tôi") as a Bitmap. No network and no third-party artwork is used. */
object WallpaperRenderer {
    const val WIDTH = 1080
    const val HEIGHT = 2400

    fun render(context: Context, config: WallpaperConfig, date: LocalDate, engine: VietnameseCalendarEngine): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bg = config.background.toInt()
        val accent = config.accent.toInt()
        val ink = config.textColor.toInt()

        // Background with subtle vertical gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, HEIGHT.toFloat(), bg, darken(bg, 0.92f), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        // Frame
        val frame = Paint().apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = if (config.template == "minimal") 6f else 14f
            isAntiAlias = true
        }
        canvas.drawRect(48f, 48f, WIDTH - 48f, HEIGHT - 48f, frame)
        if (config.template == "heritage") {
            canvas.drawRect(72f, 72f, WIDTH - 72f, HEIGHT - 72f, Paint().apply {
                color = accent
                style = Paint.Style.STROKE
                strokeWidth = 3f
            })
        }

        // Illustration (original simple vector shapes)
        drawIllustration(canvas, config.illustration, accent, ink)

        // Top line: weekday + solar date
        val center = Paint.Align.CENTER
        val sans = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val serif = Typeface.create(Typeface.SERIF, Typeface.NORMAL)

        val weekday = when (date.dayOfWeek.value) {
            1 -> "THỨ HAI"; 2 -> "THỨ BA"; 3 -> "THỨ TƯ"; 4 -> "THỨ NĂM"; 5 -> "THỨ SÁU"; 6 -> "THỨ BẢY"; else -> "CHỦ NHẬT"
        }
        val lunar = engine.solarToLunar(date)
        val canChi = engine.getCanChi(date)

        var y = 420f
        canvas.drawText(weekday, WIDTH / 2f, y, Paint().apply { color = accent; textSize = 54f; typeface = sans; textAlign = Paint.Align.CENTER; letterSpacing = 0.15f })
        y += 90f

        if (config.showSolar) {
            // Month/year small above the big day
            val monthNames = listOf("THÁNG 1", "THÁNG 2", "THÁNG 3", "THÁNG 4", "THÁNG 5", "THÁNG 6", "THÁNG 7", "THÁNG 8", "THÁNG 9", "THÁNG 10", "THÁNG 11", "THÁNG 12")
            canvas.drawText("${monthNames[date.monthValue - 1]} • ${date.year}", WIDTH / 2f, y, Paint().apply { color = ink; textSize = 46f; typeface = sans; textAlign = Paint.Align.CENTER })
            y += 400f
            canvas.drawText("${date.dayOfMonth}", WIDTH / 2f, y, Paint().apply { color = accent; textSize = 380f; typeface = serifBold; textAlign = Paint.Align.CENTER })
            y += 120f
        }

        if (config.showLunar) {
            y += 20f
            val lunarText = "Âm lịch: ${lunar.day}/${lunar.month}" + (if (lunar.isLeapMonth) " nhuận" else "") + " • ${canChi.year.name}"
            canvas.drawText(lunarText, WIDTH / 2f, y, Paint().apply { color = ink; textSize = 54f; typeface = serif; textAlign = Paint.Align.CENTER })
            y += 70f
            val dayCanChi = "Ngày ${canChi.day.name} • Tháng ${canChi.month.name}"
            canvas.drawText(dayCanChi, WIDTH / 2f, y, Paint().apply { color = ink; textSize = 40f; typeface = sans; textAlign = Paint.Align.CENTER })
            y += 90f
            val hoangDao = engine.getHoangDaoHours(date).joinToString(", ") { it.branch }
            canvas.drawText("Giờ hoàng đạo: $hoangDao", WIDTH / 2f, y, Paint().apply { color = accent; textSize = 38f; typeface = sans; textAlign = Paint.Align.CENTER })
            y += 100f
        }

        if (config.showEvents && config.events.isNotEmpty()) {
            val titlePaint = Paint().apply { color = ink; textSize = 44f; typeface = serifBold; textAlign = Paint.Align.CENTER }
            canvas.drawText("Sự kiện hôm nay", WIDTH / 2f, y, titlePaint)
            y += 60f
            val eventPaint = Paint().apply { color = ink; textSize = 40f; typeface = sans; textAlign = Paint.Align.CENTER }
            config.events.take(5).forEach { ev ->
                canvas.drawText("• $ev", WIDTH / 2f, y, eventPaint)
                y += 54f
            }
        }

        // Footer
        canvas.drawText("Lịch Gia Đình Việt • Lịch Việt – Nếp nhà – Tình thân", WIDTH / 2f, HEIGHT - 110f, Paint().apply {
            color = ink; textSize = 30f; typeface = sans; textAlign = Paint.Align.CENTER; alpha = 170
        })
        return bitmap
    }

    private fun drawIllustration(canvas: Canvas, kind: String, accent: Int, ink: Int) {
        when (kind) {
            "sen" -> {
                val cx = WIDTH / 2f
                val cy = 1520f
                val petal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 200 }
                for (i in -3..3) {
                    val angle = i * 24f
                    canvas.save()
                    canvas.rotate(angle, cx, cy)
                    canvas.drawOval(RectF(cx - 34f, cy - 190f, cx + 34f, cy + 60f), petal)
                    canvas.restore()
                }
                canvas.drawCircle(cx, cy + 20f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD6B66D.toInt() })
                // Water ripples
                val ripple = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; alpha = 60; style = Paint.Style.STROKE; strokeWidth = 4f }
                canvas.drawOval(RectF(cx - 280f, cy + 80f, cx + 280f, cy + 150f), ripple)
                canvas.drawOval(RectF(cx - 180f, cy + 100f, cx + 180f, cy + 140f), ripple)
            }
            "tre" -> {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 150; strokeWidth = 14f; strokeCap = Paint.Cap.ROUND }
                val xs = listOf(180f, 300f, 780f, 900f)
                xs.forEachIndexed { idx, x ->
                    val top = 1150f + (idx % 2) * 60f
                    canvas.drawLine(x, top, x, 1700f, paint)
                    for (k in 0 until 3) {
                        val yy = top + 120f + k * 170f
                        canvas.drawLine(x, yy, x + 70f, yy - 40f, paint)
                        canvas.drawLine(x, yy + 30f, x - 70f, yy - 10f, paint)
                    }
                }
            }
            "nui" -> {
                val hill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; alpha = 70 }
                val hill2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 90 }
                canvas.drawOval(RectF(-200f, 1400f, 640f, 1800f), hill)
                canvas.drawOval(RectF(440f, 1380f, 1280f, 1800f), hill2)
                canvas.drawCircle(820f, 1280f, 80f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD6B66D.toInt() })
            }
        }
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    /** Saves the bitmap to Pictures/LichGiaDinhViet and returns a human-readable location or null. */
    fun saveToGallery(context: Context, bitmap: Bitmap, fileName: String): String? {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/LichGiaDinhViet")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "Ảnh đã lưu trong Thư viện ảnh / Pictures/LichGiaDinhViet" else "Đã lưu ảnh $fileName"
        }.getOrNull()
    }
}
