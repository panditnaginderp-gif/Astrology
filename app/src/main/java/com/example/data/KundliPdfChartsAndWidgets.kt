package com.example.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.ui.components.NorthIndianHouses
import com.example.ui.components.SouthIndianCells
import com.example.ui.components.toDevanagariDigits
import kotlin.math.cos
import kotlin.math.sin

internal object PdfTheme {
    const val PAGE_WIDTH = 595 // A4 pt (72 dpi)
    const val PAGE_HEIGHT = 842
    const val MARGIN = 30f
    const val CONTENT_W = PAGE_WIDTH - MARGIN * 2
    const val TOTAL_PAGES = 20

    val colorInk = Color.rgb(34, 27, 22)
    val colorMuted = Color.rgb(98, 86, 74)
    val colorGold = Color.rgb(168, 120, 34)
    val colorSaffron = Color.rgb(164, 62, 24)
    val colorDeepMaroon = Color.rgb(112, 32, 20)
    val colorParchment = Color.rgb(252, 247, 236)
    val colorCardBg = Color.rgb(255, 253, 248)
    val colorTableAlt = Color.rgb(248, 242, 228)
    val colorBorder = Color.rgb(212, 189, 146)
    val colorGreen = Color.rgb(28, 108, 66)
    val colorGreenBg = Color.rgb(232, 246, 237)
    val colorAmber = Color.rgb(166, 98, 10)
    val colorAmberBg = Color.rgb(254, 243, 222)
    val colorRed = Color.rgb(168, 34, 34)
    val colorRedBg = Color.rgb(253, 234, 234)
    val colorBlue = Color.rgb(32, 82, 152)
    val colorBlueBg = Color.rgb(232, 241, 252)
    val colorMarsHouseFill = Color.rgb(252, 230, 224)
    val colorDoshaHouseFill = Color.rgb(250, 244, 232)
    val colorHouseBadgeBg = Color.rgb(244, 236, 218)

    fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

    fun strokePaint(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
    }

    fun textPaint(
        tf: Typeface,
        size: Float,
        color: Int,
        align: Paint.Align = Paint.Align.LEFT,
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = tf
        textSize = size
        this.color = color
        textAlign = align
    }

    fun makeStaticLayout(
        text: String,
        tf: Typeface,
        textSize: Float,
        color: Int,
        widthPx: Int,
        lineSpacingMult: Float = 1.22f,
    ): StaticLayout {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            this.textSize = textSize
            this.color = color
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, tp, widthPx.coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineSpacingMult)
            .build()
    }

    fun drawStaticLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun drawPageFrame(
        canvas: Canvas,
        pageNum: Int,
        genDate: String,
        sans: Typeface,
        sectionTitle: String = "",
    ) {
        canvas.drawColor(Color.WHITE)
        canvas.drawRect(16f, 16f, PAGE_WIDTH - 16f, PAGE_HEIGHT - 16f, strokePaint(colorGold, 1.4f))
        canvas.drawRect(20f, 20f, PAGE_WIDTH - 20f, PAGE_HEIGHT - 20f, strokePaint(colorBorder, 0.7f))

        // Tiny ornamental diamonds in four corners
        val corners = listOf(16f to 16f, PAGE_WIDTH - 16f to 16f, 16f to PAGE_HEIGHT - 16f, PAGE_WIDTH - 16f to PAGE_HEIGHT - 16f)
        corners.forEach { (cx, cy) ->
            val d = Path().apply {
                moveTo(cx, cy - 3.5f)
                lineTo(cx + 3.5f, cy)
                lineTo(cx, cy + 3.5f)
                lineTo(cx - 3.5f, cy)
                close()
            }
            canvas.drawPath(d, fillPaint(colorSaffron))
        }

        if (sectionTitle.isNotBlank() && pageNum > 1) {
            val topRun = textPaint(sans, 7.2f, colorMuted, Paint.Align.RIGHT)
            canvas.drawText(sectionTitle, PAGE_WIDTH - MARGIN, 13f, topRun)
        }

        val footPaint = textPaint(sans, 7.2f, colorMuted)
        canvas.drawText(
            "Mahadev jyotish kender • पं. नागिंदर शर्मा (7529051071) • दिनांक: $genDate",
            MARGIN,
            PAGE_HEIGHT - 25f,
            footPaint,
        )
        footPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            "पृष्ठ ${toDevanagariDigits(pageNum)} / ${toDevanagariDigits(TOTAL_PAGES)}",
            PAGE_WIDTH - MARGIN,
            PAGE_HEIGHT - 25f,
            footPaint,
        )
    }

    fun drawPageHeaderBanner(
        canvas: Canvas,
        top: Float,
        title: String,
        subtitle: String,
        serifBold: Typeface,
        sans: Typeface,
    ): Float {
        val h = 38f
        val rect = RectF(MARGIN, top, MARGIN + CONTENT_W, top + h)
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint(colorParchment))
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint(colorGold, 1f))
        // Left saffron accent bar
        canvas.drawRoundRect(RectF(MARGIN, top, MARGIN + 5f, top + h), 3f, 3f, fillPaint(colorSaffron))
        canvas.drawText(title, MARGIN + 14f, top + 16.5f, textPaint(serifBold, 11.8f, colorSaffron))
        canvas.drawText(subtitle, MARGIN + 14f, top + 30f, textPaint(sans, 7.9f, colorMuted))
        return top + h + 12f
    }

    fun drawBulletedSectionBox(
        canvas: Canvas,
        top: Float,
        title: String,
        items: List<String>,
        accent: Int,
        bg: Int,
        sans: Typeface,
        serifBold: Typeface,
        maxBottom: Float = PAGE_HEIGHT - 44f,
        fontSize: Float = 8.4f,
    ): Float {
        val textW = (CONTENT_W - 26f).toInt()
        val layouts = items.map { item ->
            val cleaned = if (item.startsWith("•")) item else "• $item"
            makeStaticLayout(cleaned, sans, fontSize, colorInk, textW, 1.22f)
        }
        val maxH = (maxBottom - top).coerceAtLeast(48f)
        val totalTextH = layouts.sumOf { it.height + 4 }.toFloat()
        val boxH = minOf(26f + totalTextH + 8f, maxH)

        val rect = RectF(MARGIN, top, MARGIN + CONTENT_W, top + boxH)
        canvas.drawRoundRect(rect, 7f, 7f, fillPaint(bg))
        canvas.drawRoundRect(rect, 7f, 7f, strokePaint(accent, 0.85f))
        canvas.drawText(title, MARGIN + 11f, top + 17f, textPaint(serifBold, 10f, accent))

        var curY = top + 24f
        for (layout in layouts) {
            if (curY + layout.height > top + boxH - 4f) break
            drawStaticLayout(canvas, layout, MARGIN + 13f, curY)
            curY += layout.height + 4f
        }
        return top + boxH
    }

    fun drawSacredMandala(canvas: Canvas, cx: Float, cy: Float, radius: Float, serifBold: Typeface) {
        canvas.drawCircle(cx, cy, radius, fillPaint(colorParchment))
        canvas.drawCircle(cx, cy, radius, strokePaint(colorGold, 1.8f))
        canvas.drawCircle(cx, cy, radius * 0.84f, strokePaint(colorBorder, 0.9f))
        canvas.drawCircle(cx, cy, radius * 0.62f, strokePaint(colorSaffron, 1.0f))

        // 12 lotus rays representing the 12 zodiac signs
        val rayPaint = strokePaint(colorGold, 0.85f)
        for (i in 0 until 12) {
            val ang = Math.toRadians((i * 30.0) - 90.0)
            val x1 = cx + (radius * 0.62f * cos(ang)).toFloat()
            val y1 = cy + (radius * 0.62f * sin(ang)).toFloat()
            val x2 = cx + (radius * 0.96f * cos(ang)).toFloat()
            val y2 = cy + (radius * 0.96f * sin(ang)).toFloat()
            canvas.drawLine(x1, y1, x2, y2, rayPaint)
        }

        // Inner diamond / Swastika-inspired geometric star (two overlapping squares)
        val sq = radius * 0.42f
        canvas.drawRect(cx - sq, cy - sq, cx + sq, cy + sq, strokePaint(colorGold, 1.1f))
        val d = Path().apply {
            moveTo(cx, cy - radius * 0.59f)
            lineTo(cx + radius * 0.59f, cy)
            lineTo(cx, cy + radius * 0.59f)
            lineTo(cx - radius * 0.59f, cy)
            close()
        }
        canvas.drawPath(d, strokePaint(colorSaffron, 1.1f))
        canvas.drawCircle(cx, cy, radius * 0.28f, fillPaint(colorMarsHouseFill))
        canvas.drawCircle(cx, cy, radius * 0.28f, strokePaint(colorSaffron, 1.1f))
        canvas.drawText("ॐ", cx, cy + radius * 0.13f, textPaint(serifBold, radius * 0.36f, colorDeepMaroon, Paint.Align.CENTER))
    }

    fun drawNorthIndianChart(
        canvas: Canvas,
        left: Float,
        top: Float,
        size: Float,
        lagnaRashiNumber: Int,
        housePlanets: Map<Int, List<String>>,
        highlightHouse: Int?,
        doshaHouses: Set<Int> = emptySet(),
        sansBold: Typeface,
    ) {
        fun ptX(fx: Float) = left + fx * size
        fun ptY(fy: Float) = top + fy * size

        canvas.drawRect(left, top, left + size, top + size, fillPaint(colorCardBg))

        NorthIndianHouses.forEach { h ->
            val fill = when {
                highlightHouse != null && h.house == highlightHouse -> colorMarsHouseFill
                h.house in doshaHouses -> colorDoshaHouseFill
                else -> null
            }
            if (fill != null) {
                val path = Path().apply {
                    moveTo(ptX(h.polygon.first().first), ptY(h.polygon.first().second))
                    h.polygon.drop(1).forEach { (fx, fy) -> lineTo(ptX(fx), ptY(fy)) }
                    close()
                }
                canvas.drawPath(path, fillPaint(fill))
            }
        }

        canvas.drawRect(left, top, left + size, top + size, strokePaint(colorGold, 1.4f))
        canvas.drawRect(left + 2.5f, top + 2.5f, left + size - 2.5f, top + size - 2.5f, strokePaint(colorBorder, 0.7f))
        val lineP = strokePaint(colorGold, 0.95f)
        canvas.drawLine(ptX(0f), ptY(0f), ptX(1f), ptY(1f), lineP)
        canvas.drawLine(ptX(1f), ptY(0f), ptX(0f), ptY(1f), lineP)
        val diamond = Path().apply {
            moveTo(ptX(0.5f), ptY(0f))
            lineTo(ptX(1f), ptY(0.5f))
            lineTo(ptX(0.5f), ptY(1f))
            lineTo(ptX(0f), ptY(0.5f))
            close()
        }
        canvas.drawPath(diamond, lineP)

        val scale = size / 258f
        val rashiP = textPaint(sansBold, 8.2f * scale.coerceAtLeast(0.75f), colorGold, Paint.Align.CENTER)
        val badgeP = textPaint(sansBold, 5.5f * scale.coerceAtLeast(0.75f), colorSaffron, Paint.Align.CENTER)
        val planetP = textPaint(sansBold, 7.5f * scale.coerceAtLeast(0.75f), colorInk, Paint.Align.CENTER)

        NorthIndianHouses.forEach { h ->
            val rashiNum = ((lagnaRashiNumber - 1 + (h.house - 1)) % 12) + 1
            canvas.drawText(
                toDevanagariDigits(rashiNum),
                ptX(h.rashiPos.first),
                ptY(h.rashiPos.second) + 2.5f,
                rashiP,
            )

            val bText = if (h.house == 1) "लग्न·भा१" else "भा${toDevanagariDigits(h.house)}"
            val bw = badgeP.measureText(bText) + 4.5f
            val bh = 8.2f * scale.coerceAtLeast(0.8f)
            val bx = ptX(h.houseBadgePos.first)
            val by = ptY(h.houseBadgePos.second)
            val pRect = RectF(bx - bw / 2f, by - bh / 2f, bx + bw / 2f, by + bh / 2f)
            canvas.drawRoundRect(pRect, 2.5f, 2.5f, fillPaint(if (h.house == 1) colorMarsHouseFill else colorHouseBadgeBg))
            canvas.drawRoundRect(pRect, 2.5f, 2.5f, strokePaint(if (h.house == 1) colorSaffron else colorBorder, 0.45f))
            canvas.drawText(bText, bx, by + 2f, badgeP)

            val planets = housePlanets[h.house].orEmpty()
            if (planets.isNotEmpty()) {
                val lines = if (planets.size >= 4) planets.chunked(2).map { it.joinToString(" ") } else planets
                val lh = 9.2f * scale.coerceAtLeast(0.78f)
                val totalH = lines.size * lh
                var py = ptY(h.labelCenter.second) - totalH / 2f + 6.5f * scale.coerceAtLeast(0.8f)
                lines.forEach { line ->
                    canvas.drawText(line, ptX(h.labelCenter.first), py, planetP)
                    py += lh
                }
            }
        }
    }

    fun drawSouthIndianChart(
        canvas: Canvas,
        left: Float,
        top: Float,
        size: Float,
        lagnaRashiNumber: Int,
        housePlanets: Map<Int, List<String>>,
        highlightHouse: Int?,
        doshaHouses: Set<Int> = emptySet(),
        centerTitle: String = "राशि चक्र",
        centerSubtitle: String = "दक्षिण भारतीय प्रारूप",
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
    ) {
        val cell = size / 4f
        fun houseFor(rashiNum: Int): Int = ((rashiNum - lagnaRashiNumber + 12) % 12) + 1

        canvas.drawRect(left, top, left + size, top + size, fillPaint(colorCardBg))

        SouthIndianCells.forEach { c ->
            val house = houseFor(c.rashiNumber)
            val fill = when {
                highlightHouse != null && house == highlightHouse -> colorMarsHouseFill
                house in doshaHouses -> colorDoshaHouseFill
                else -> null
            }
            if (fill != null) {
                canvas.drawRect(left + c.col * cell, top + c.row * cell, left + (c.col + 1) * cell, top + (c.row + 1) * cell, fillPaint(fill))
            }
        }

        canvas.drawRect(left + cell, top + cell, left + cell * 3f, top + cell * 3f, fillPaint(colorParchment))
        canvas.drawRect(left, top, left + size, top + size, strokePaint(colorGold, 1.4f))
        SouthIndianCells.forEach { c ->
            canvas.drawRect(left + c.col * cell, top + c.row * cell, left + (c.col + 1) * cell, top + (c.row + 1) * cell, strokePaint(colorGold, 0.85f))
        }
        canvas.drawRect(left + cell + 3f, top + cell + 3f, left + cell * 3f - 3f, top + cell * 3f - 3f, strokePaint(colorBorder, 0.7f))

        val rashiP = textPaint(sans, 6.2f, colorGold, Paint.Align.LEFT)
        val badgeP = textPaint(sansBold, 5.2f, colorSaffron, Paint.Align.CENTER)
        val planetP = textPaint(sansBold, 7.1f, colorInk, Paint.Align.CENTER)

        SouthIndianCells.forEach { c ->
            val house = houseFor(c.rashiNumber)
            val isLagna = house == 1
            val cx = left + c.col * cell
            val cy = top + c.row * cell

            if (isLagna) {
                canvas.drawLine(cx + 1.5f, cy + cell * 0.24f, cx + cell * 0.24f, cy + 1.5f, strokePaint(colorSaffron, 1.2f))
                canvas.drawLine(cx + 1.5f, cy + cell * 0.34f, cx + cell * 0.34f, cy + 1.5f, strokePaint(colorSaffron, 0.9f))
            }

            canvas.drawText("${c.rashiShortHindi} ${toDevanagariDigits(c.rashiNumber)}", cx + if (isLagna) 9f else 3.5f, cy + 8.5f, rashiP)

            val bText = if (isLagna) "लग्न·भा१" else "भा${toDevanagariDigits(house)}"
            val bw = badgeP.measureText(bText) + 4f
            val bh = 7.8f
            val pRect = RectF(cx + cell - bw - 2.5f, cy + cell - bh - 2.5f, cx + cell - 2.5f, cy + cell - 2.5f)
            canvas.drawRoundRect(pRect, 2f, 2f, fillPaint(if (isLagna) colorMarsHouseFill else colorHouseBadgeBg))
            canvas.drawRoundRect(pRect, 2f, 2f, strokePaint(if (isLagna) colorSaffron else colorBorder, 0.45f))
            canvas.drawText(bText, pRect.centerX(), pRect.centerY() + 2f, badgeP)

            val planets = housePlanets[house].orEmpty()
            if (planets.isNotEmpty()) {
                val lines = if (planets.size >= 3) planets.chunked(2).map { it.joinToString(" ") } else planets
                val lh = 8.8f
                val totalH = lines.size * lh
                var py = cy + cell * 0.50f - totalH / 2f + 6.5f
                lines.forEach { line ->
                    canvas.drawText(line, cx + cell / 2f, py, planetP)
                    py += lh
                }
            }
        }

        val lagnaName = KundliMakerEngine.rashiNames[(lagnaRashiNumber - 1).coerceIn(0, 11)]
        val midX = left + size / 2f
        val midY = top + size / 2f
        canvas.drawText(centerTitle, midX, midY - 6f, textPaint(serifBold, 11f, colorGold, Paint.Align.CENTER))
        canvas.drawText(centerSubtitle, midX, midY + 7f, textPaint(sans, 7.1f, colorMuted, Paint.Align.CENTER))
        canvas.drawText("लग्न: $lagnaName (${toDevanagariDigits(lagnaRashiNumber)})", midX, midY + 19f, textPaint(sansBold, 7.6f, colorSaffron, Paint.Align.CENTER))
    }
}
