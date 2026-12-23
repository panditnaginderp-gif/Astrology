package com.example.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.data.PdfTheme.CONTENT_W
import com.example.data.PdfTheme.MARGIN
import com.example.data.PdfTheme.PAGE_HEIGHT
import com.example.data.PdfTheme.PAGE_WIDTH
import com.example.data.PdfTheme.colorAmber
import com.example.data.PdfTheme.colorAmberBg
import com.example.data.PdfTheme.colorBlue
import com.example.data.PdfTheme.colorBlueBg
import com.example.data.PdfTheme.colorBorder
import com.example.data.PdfTheme.colorCardBg
import com.example.data.PdfTheme.colorDeepMaroon
import com.example.data.PdfTheme.colorGold
import com.example.data.PdfTheme.colorGreen
import com.example.data.PdfTheme.colorGreenBg
import com.example.data.PdfTheme.colorInk
import com.example.data.PdfTheme.colorMarsHouseFill
import com.example.data.PdfTheme.colorMuted
import com.example.data.PdfTheme.colorParchment
import com.example.data.PdfTheme.colorRed
import com.example.data.PdfTheme.colorRedBg
import com.example.data.PdfTheme.colorSaffron
import com.example.data.PdfTheme.colorTableAlt
import com.example.data.PdfTheme.drawBulletedSectionBox
import com.example.data.PdfTheme.drawNorthIndianChart
import com.example.data.PdfTheme.drawPageFrame
import com.example.data.PdfTheme.drawPageHeaderBanner
import com.example.data.PdfTheme.drawStaticLayout
import com.example.data.PdfTheme.fillPaint
import com.example.data.PdfTheme.makeStaticLayout
import com.example.data.PdfTheme.strokePaint
import com.example.data.PdfTheme.textPaint
import com.example.ui.components.toDevanagariDigits

internal object KundliPdfPagesPart3 {

    /**
     * Page 16: Full 120-Year Vimshottari Mahadasha Chronological Timeline.
     */
    fun drawPage16MahadashaTimeline(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, 16, genDate, sans, "विंशोत्तरी महादशा कालक्रम (१२० वर्ष)")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "६. विंशोत्तरी महादशा पूर्ण १२०-वर्षीय कालक्रम समयरेखा",
            if (ctx.hasExactBirthDate) {
                "जन्म तिथि (${ctx.birthDateDisplay}) व दशा शेष अनुसार बीती, वर्तमान एवं आगामी महादशाएँ"
            } else {
                "जन्म नक्षत्र आधार पर अनुमानित १२०-वर्षीय क्रम (सटीक तिथियों हेतु 'जन्म विवरण से बनाएँ' उपयोग करें)"
            },
            serifBold, sans,
        )

        // Visual Proportional Horizontal Bar Timeline
        val barCardH = 68f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + barCardH), 7f, 7f, fillPaint(colorParchment))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + barCardH), 7f, 7f, strokePaint(colorGold, 0.85f))
        canvas.drawText(
            "जीवन महादशा चक्र पट्टी (रंग संकेत: स्लेटी = बीता  •  केसरिया = वर्तमान सक्रिय  •  हरा/स्वर्णिम = आगामी)",
            MARGIN + 10f,
            y + 14f,
            textPaint(sansBold, 7.6f, colorSaffron),
        )

        val barLeft = MARGIN + 10f
        val barW = CONTENT_W - 20f
        val barTop = y + 23f
        val barH = 26f
        val totalSpanYears = ctx.dashaTimeline.sumOf { it.fullYears }.coerceAtLeast(1).toFloat()
        var cursorX = barLeft

        ctx.dashaTimeline.forEachIndexed { idx, item ->
            val segW = if (idx == ctx.dashaTimeline.lastIndex) (barLeft + barW - cursorX) else (barW * item.fullYears / totalSpanYears)
            val segFill = when (item.status) {
                PdfDashaStatus.PAST -> Color.rgb(218, 210, 198)
                PdfDashaStatus.CURRENT -> colorSaffron
                PdfDashaStatus.UPCOMING -> if (idx % 2 == 0) colorGold else Color.rgb(184, 148, 72)
            }
            val segTxtCol = if (item.status == PdfDashaStatus.PAST) colorInk else Color.WHITE
            canvas.drawRect(RectF(cursorX, barTop, cursorX + segW, barTop + barH), fillPaint(segFill))
            canvas.drawRect(RectF(cursorX, barTop, cursorX + segW, barTop + barH), strokePaint(Color.WHITE, 0.9f))

            if (segW >= 26f) {
                val shortName = item.nameHindi.removeSuffix(" महादशा")
                canvas.drawText(shortName, cursorX + segW / 2f, barTop + 12f, textPaint(sansBold, 6.8f, segTxtCol, Paint.Align.CENTER))
                canvas.drawText("${toDevanagariDigits(item.fullYears)}व", cursorX + segW / 2f, barTop + 22f, textPaint(sans, 6.2f, segTxtCol, Paint.Align.CENTER))
            }
            cursorX += segW
        }

        val firstStart = ctx.dashaTimeline.firstOrNull()?.rangeLabel?.substringBefore("–")?.trim().orEmpty()
        val lastEnd = ctx.dashaTimeline.lastOrNull()?.rangeLabel?.substringAfter("–")?.trim().orEmpty()
        canvas.drawText("प्रारंभ: $firstStart", barLeft, y + 60f, textPaint(sans, 7f, colorMuted))
        canvas.drawText("कुल चक्र: १२० वर्ष", PAGE_WIDTH / 2f, y + 60f, textPaint(sansBold, 7f, colorGold, Paint.Align.CENTER))
        canvas.drawText("समाप्ति: $lastEnd", barLeft + barW, y + 60f, textPaint(sans, 7f, colorMuted, Paint.Align.RIGHT))
        y += barCardH + 12f

        // 9-Row Chronological Table
        canvas.drawText("नवग्रह महादशा कालक्रम सारणी", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
        y += 15f

        val colW = floatArrayOf(82f, 44f, 114f, 54f, CONTENT_W - 294f)
        val hdr = listOf("महादशा स्वामी", "अवधि", "कब से – कब तक", "स्थिति", "मुख्य जीवन विषय")
        val rowH = 26f
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + 20f), fillPaint(colorSaffron))
        var hx = MARGIN
        hdr.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 13.5f, textPaint(sansBold, 7.8f, Color.WHITE))
            hx += colW[i]
        }
        y += 20f

        ctx.dashaTimeline.forEachIndexed { idx, dm ->
            val info = GrahaRemedyDashaData.dashaInfoFor(dm.dashaId)
            val bg = when {
                dm.status == PdfDashaStatus.CURRENT -> colorAmberBg
                idx % 2 == 1 -> colorTableAlt
                else -> colorCardBg
            }
            val borderC = if (dm.status == PdfDashaStatus.CURRENT) colorSaffron else colorBorder
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(borderC, if (dm.status == PdfDashaStatus.CURRENT) 1f else 0.5f))

            val themeLayout = makeStaticLayout(info.themeHeadline, sans, 7.1f, colorInk, (colW[4] - 10f).toInt(), 1.12f)
            canvas.drawText(
                dm.nameHindi + if (dm.isBirthBalance) " (शेष)" else "",
                MARGIN + 5f, y + 16f,
                textPaint(sansBold, 7.6f, if (dm.status == PdfDashaStatus.CURRENT) colorSaffron else colorInk),
            )
            canvas.drawText("${toDevanagariDigits(dm.fullYears)} वर्ष", MARGIN + colW[0] + 5f, y + 16f, textPaint(sans, 7.5f, colorInk))
            canvas.drawText(dm.rangeLabel, MARGIN + colW[0] + colW[1] + 5f, y + 16f, textPaint(sansBold, 7.3f, colorInk))
            val stCol = when (dm.status) {
                PdfDashaStatus.PAST -> colorMuted
                PdfDashaStatus.CURRENT -> colorSaffron
                PdfDashaStatus.UPCOMING -> colorGreen
            }
            canvas.drawText(dm.status.labelHindi, MARGIN + colW[0] + colW[1] + colW[2] + 5f, y + 16f, textPaint(sansBold, 7.4f, stCol))
            drawStaticLayout(canvas, themeLayout, MARGIN + colW[0] + colW[1] + colW[2] + colW[3] + 5f, y + 5f)
            y += rowH
        }
        y += 14f

        // Active / Current Mahadasha Deep Highlight Card
        val currentMaha = ctx.dashaTimeline.find { it.status == PdfDashaStatus.CURRENT } ?: ctx.dashaTimeline.first()
        val mInfo = GrahaRemedyDashaData.dashaInfoFor(currentMaha.dashaId)
        val deepLines = listOf(
            "अवधि: ${currentMaha.rangeLabel}  |  मुख्य विषय: ${mInfo.themeHeadline}",
            "प्रमुख संभावित घटनाएँ: ${mInfo.majorLifeEvents.joinToString(" ")}",
            "शुभ फल: ${mInfo.shubhEffects}",
            "सावधानी / चुनौती: ${mInfo.ashubhEffects}",
            "करियर • विवाह • स्वास्थ्य: ${mInfo.careerMarriageHealth}",
            "विशेष परामर्श एवं उपाय: ${mInfo.keyCaution} उपाय — ${mInfo.remedyTip}",
        )
        y = drawBulletedSectionBox(
            canvas, y,
            "वर्तमान सक्रिय महादशा विस्तृत विश्लेषण: ${currentMaha.nameHindi}",
            deepLines, colorSaffron, colorMarsHouseFill, sans, serifBold,
            maxBottom = PAGE_HEIGHT - 108f,
            fontSize = 8.0f,
        ) + 12f

        // Timing Formula Box
        drawBulletedSectionBox(
            canvas, y,
            "विंशोत्तरी दशा गणना सूत्र एवं सिद्धांत",
            listOf(
                "चक्र क्रम: केतु (७) → शुक्र (२०) → सूर्य (६) → चंद्र (१०) → मंगल (७) → राहु (१८) → गुरु (१६) → शनि (१९) → बुध (१७) = कुल १२० वर्ष।",
                "अंतर्दशा (भुक्ति) सूत्र: अंतर्दशा अवधि = (महादशा वर्ष × अंतर्दशा ग्रह वर्ष) ÷ १२० वर्ष। किसी भी महादशा की अंतिम अंतर्दशा को 'छिद्र दशा' कहते हैं।",
            ),
            colorGold, colorParchment, sans, serifBold,
            maxBottom = PAGE_HEIGHT - 44f,
            fontSize = 7.7f,
        )
    }

    /**
     * Pages 17 & 18: Detailed Chronological Antardasha (Bhukti) Tables for all 9 Mahadashas.
     */
    fun drawAntardashaPage(
        canvas: Canvas,
        pageNum: Int,
        ctx: PdfFullReportContext,
        mahaSlice: List<PdfDatedMahadasha>,
        partTitle: String,
        showCurrentInsight: Boolean,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, pageNum, genDate, sans, partTitle)
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            partTitle,
            "प्रत्येक महादशा में ९ अंतर्दशाएँ (भुक्ति), सटीक तिथियाँ, परस्पर नैसर्गिक मैत्री संबंध एवं छिद्र दशा संकेत",
            serifBold, sans,
        )

        val colW = floatArrayOf(72f, 98f, 52f, 68f, CONTENT_W - 290f)
        val headers = listOf("अंतर्दशा", "कब से – कब तक", "अवधि", "संबंध / स्थिति", "मुख्य प्रभाव संकेत")
        val rowH = 11.4f
        val hdrH = 13f
        val titleH = 16.5f
        val gap = if (showCurrentInsight) 7.5f else 6f

        mahaSlice.forEach { dm ->
            val isCurM = dm.status == PdfDashaStatus.CURRENT
            val blockColor = if (isCurM) colorSaffron else colorGold
            val blockFill = if (isCurM) colorAmberBg else colorParchment

            // Mahadasha Sub-header
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + titleH), 3f, 3f, fillPaint(blockFill))
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + titleH), 3f, 3f, strokePaint(blockColor, 0.8f))
            canvas.drawText(
                "${dm.nameHindi} (${dm.rangeLabel}) • ${dm.status.labelHindi}",
                MARGIN + 7f, y + 11.5f,
                textPaint(sansBold, 7.8f, blockColor),
            )
            if (dm.isBirthBalance) {
                canvas.drawText("जन्म दशा शेष", MARGIN + CONTENT_W - 8f, y + 11.5f, textPaint(sans, 6.8f, colorMuted, Paint.Align.RIGHT))
            }
            y += titleH

            // Column Header
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + hdrH), fillPaint(colorSaffron))
            var hx = MARGIN
            headers.forEachIndexed { i, h ->
                canvas.drawText(h, hx + 4f, y + 9.2f, textPaint(sansBold, 6.6f, Color.WHITE))
                hx += colW[i]
            }
            y += hdrH

            // Rows
            dm.antardashas.forEachIndexed { idx, ad ->
                val bg = when {
                    ad.status == PdfDashaStatus.CURRENT -> colorGreenBg
                    ad.isChhidra -> colorRedBg
                    idx % 2 == 1 -> colorTableAlt
                    else -> colorCardBg
                }
                canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
                canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.35f))

                val statusTag = when {
                    ad.status == PdfDashaStatus.CURRENT -> "★ ${ad.antarNameHindi}"
                    ad.isChhidra -> "${ad.antarNameHindi} (छिद्र)"
                    else -> ad.antarNameHindi
                }
                val relText = ad.relationLabel.take(12)
                val eventText = ad.eventHeadline.take(52)

                val rowVals = listOf(statusTag, "${ad.startLabel} – ${ad.endLabel}", ad.durationLabel, relText, eventText)
                var cx = MARGIN
                rowVals.forEachIndexed { ci, cell ->
                    val cCol = when {
                        ad.status == PdfDashaStatus.CURRENT && ci == 0 -> colorGreen
                        ad.isChhidra && ci == 0 -> colorRed
                        else -> colorInk
                    }
                    canvas.drawText(cell, cx + 4f, y + 8.3f, textPaint(if (ci == 0) sansBold else sans, 6.3f, cCol))
                    cx += colW[ci]
                }
                y += rowH
            }
            y += gap
        }

        if (showCurrentInsight && y < PAGE_HEIGHT - 80f) {
            val curM = ctx.dashaTimeline.find { it.status == PdfDashaStatus.CURRENT } ?: ctx.dashaTimeline.first()
            val curA = curM.antardashas.find { it.status == PdfDashaStatus.CURRENT } ?: curM.antardashas.firstOrNull()
            val insightText = if (curA != null) {
                GrahaRemedyDashaData.combinationInsight(curM.dashaId, curA.antarId, curA.isChhidra)
            } else {
                "वर्तमान महादशा एवं अंतर्दशा का संयुक्त प्रभाव ग्रह के भावाधिपत्य व नवमांश बल अनुसार विचारणीय है।"
            }
            val lines = insightText.split("\n").filter { it.isNotBlank() } + listOf(
                "संकेत: ★ = वर्तमान सक्रिय अंतर्दशा  •  लाल पट्टी '(छिद्र)' = महादशा की अंतिम संधिकाल अंतर्दशा (विशेष सावधानी अपेक्षित)।",
            )
            drawBulletedSectionBox(
                canvas, y + 4f,
                "वर्तमान सक्रिय महादशा–अंतर्दशा संयोग विश्लेषण (${curM.nameHindi.removeSuffix(" महादशा")} में ${curA?.antarNameHindi ?: ""})",
                lines, colorSaffron, colorMarsHouseFill, sans, serifBold,
                maxBottom = PAGE_HEIGHT - 44f,
                fontSize = 7.7f,
            )
        }
    }

    /**
     * Page 19: Real-time Gochar (Transit) Planetary Calculator + Natal Moon Overlay Chart.
     */
    fun drawPage19Gochar(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        val g = ctx.gocharReport
        drawPageFrame(canvas, 19, genDate, sans, "वर्तमान गोचर एवं साढ़ेसाती विश्लेषण")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "८. वर्तमान गोचर (Transit), साढ़ेसाती एवं वेध परीक्षण",
            "गोचर दिनांक: ${g.transitDateLabel}  •  जन्म चंद्र राशि: ${g.natalMoonRashiName}  •  जन्म लग्न: ${g.natalLagnaRashiName}",
            serifBold, sans,
        )

        // Overall Favourability Meter Card
        val scoreH = 44f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + scoreH), 7f, 7f, fillPaint(colorParchment))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + scoreH), 7f, 7f, strokePaint(colorGold, 0.9f))
        canvas.drawText("समग्र गोचर अनुकूलता सूचकांक", MARGIN + 12f, y + 16f, textPaint(sansBold, 8.8f, colorSaffron))
        canvas.drawText("${toDevanagariDigits(g.overallScorePercent)}%", MARGIN + CONTENT_W - 12f, y + 18f, textPaint(serifBold, 14f, if (g.overallScorePercent >= 60) colorGreen else colorAmber, Paint.Align.RIGHT))

        val meterX = MARGIN + 12f
        val meterW = CONTENT_W - 24f
        val meterY = y + 25f
        canvas.drawRoundRect(RectF(meterX, meterY, meterX + meterW, meterY + 10f), 5f, 5f, fillPaint(colorTableAlt))
        val fillCol = when {
            g.overallScorePercent >= 65 -> colorGreen
            g.overallScorePercent >= 45 -> colorGold
            else -> colorAmber
        }
        canvas.drawRoundRect(RectF(meterX, meterY, meterX + meterW * (g.overallScorePercent / 100f), meterY + 10f), 5f, 5f, fillPaint(fillCol))
        y += scoreH + 10f

        // Sade Sati & Guru Bala Side-by-Side Banners
        val halfGap = 10f
        val halfW = (CONTENT_W - halfGap) / 2f
        val ssBg = if (g.isSadeSatiActive || g.isDhaiyaActive) colorRedBg else colorGreenBg
        val ssCol = if (g.isSadeSatiActive || g.isDhaiyaActive) colorRed else colorGreen
        val ssLay = makeStaticLayout(g.sadeSatiDetail, sans, 7.6f, colorInk, (halfW - 18f).toInt(), 1.2f)
        val guruLay = makeStaticLayout(g.guruTransitNote, sans, 7.6f, colorInk, (halfW - 18f).toInt(), 1.2f)
        val cardH = maxOf(ssLay.height, guruLay.height) + 32f

        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + halfW, y + cardH), 7f, 7f, fillPaint(ssBg))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + halfW, y + cardH), 7f, 7f, strokePaint(ssCol, 0.85f))
        canvas.drawText(g.sadeSatiHeadline, MARGIN + 9f, y + 16f, textPaint(sansBold, 8.2f, ssCol))
        drawStaticLayout(canvas, ssLay, MARGIN + 9f, y + 23f)

        val rightX = MARGIN + halfW + halfGap
        canvas.drawRoundRect(RectF(rightX, y, rightX + halfW, y + cardH), 7f, 7f, fillPaint(colorBlueBg))
        canvas.drawRoundRect(RectF(rightX, y, rightX + halfW, y + cardH), 7f, 7f, strokePaint(colorBlue, 0.85f))
        canvas.drawText("गुरु गोचर बल (बृहस्पति संचरण)", rightX + 9f, y + 16f, textPaint(sansBold, 8.2f, colorBlue))
        drawStaticLayout(canvas, guruLay, rightX + 9f, y + 23f)
        y += cardH + 12f

        // 9-Planet Gochar Table
        canvas.drawText("नवग्रह गोचर स्थिति, वेध एवं तात्कालिक फल सारणी", MARGIN, y + 10f, textPaint(serifBold, 10.2f, colorSaffron))
        y += 15f

        val colW = floatArrayOf(50f, 80f, 50f, 68f, CONTENT_W - 248f)
        val hdr = listOf("ग्रह", "गोचर राशि / अंश", "चंद्र/लग्न से", "स्थिति / वेध", "गोचर फलादेश")
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + 19f), fillPaint(colorSaffron))
        var hx = MARGIN
        hdr.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 4f, y + 13f, textPaint(sansBold, 7.4f, Color.WHITE))
            hx += colW[i]
        }
        y += 19f

        g.planetResults.forEachIndexed { idx, pr ->
            val pLay = makeStaticLayout(pr.predictionText, sans, 6.9f, colorInk, (colW[4] - 8f).toInt(), 1.15f)
            val rH = maxOf(26f, pLay.height + 9f)
            val bg = if (idx % 2 == 1) colorTableAlt else colorCardBg
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rH), strokePaint(colorBorder, 0.45f))

            val stCol = when (pr.status) {
                GocharStatus.AUSPICIOUS -> colorGreen
                GocharStatus.VEDHA_BLOCKED -> colorAmber
                GocharStatus.MIXED -> colorBlue
                GocharStatus.CHALLENGING -> colorRed
            }

            canvas.drawText(pr.nameHindi + if (pr.isRetrograde) "(व)" else "", MARGIN + 4f, y + 15f, textPaint(sansBold, 7.4f, colorInk))
            canvas.drawText("${pr.transitRashiName} ${pr.transitDms.take(6)}", MARGIN + colW[0] + 4f, y + 15f, textPaint(sans, 6.9f, colorInk))
            canvas.drawText("चं:${toDevanagariDigits(pr.houseFromMoon)} • ल:${toDevanagariDigits(pr.houseFromLagna)}", MARGIN + colW[0] + colW[1] + 4f, y + 15f, textPaint(sansBold, 7f, colorSaffron))
            canvas.drawText(pr.status.labelHindi, MARGIN + colW[0] + colW[1] + colW[2] + 4f, y + 15f, textPaint(sansBold, 6.6f, stCol))
            drawStaticLayout(canvas, pLay, MARGIN + colW[0] + colW[1] + colW[2] + colW[3] + 4f, y + 4.5f)
            y += rH
        }
        y += 14f

        // Bottom: Transit Chart (relative to Natal Moon!) + Legend
        val chartSize = minOf(190f, PAGE_HEIGHT - 48f - y)
        if (chartSize >= 130f) {
            val natalMoonRashi = ctx.chart.placements.find { it.id == "moon" }?.rashiIndex ?: ctx.chart.lagnaRashiIndex
            val transitMoonChart = g.transitChart.copy(lagnaRashiIndex = natalMoonRashi)
            drawNorthIndianChart(
                canvas, MARGIN, y, chartSize, natalMoonRashi + 1,
                transitMoonChart.housePlanetsMap(), 1, setOf(4, 8, 12), sansBold,
            )
            val noteX = MARGIN + chartSize + 14f
            val noteW = CONTENT_W - chartSize - 14f
            canvas.drawRoundRect(RectF(noteX, y, noteX + noteW, y + chartSize), 7f, 7f, fillPaint(colorParchment))
            canvas.drawRoundRect(RectF(noteX, y, noteX + noteW, y + chartSize), 7f, 7f, strokePaint(colorBorder, 0.8f))
            canvas.drawText("गोचर चंद्र कुंडली (तात्कालिक स्थिति)", noteX + 10f, y + 18f, textPaint(serifBold, 9.5f, colorSaffron))
            val infoStr = "• यह चक्र आपकी जन्म चंद्र राशि (${g.natalMoonRashiName}) को लग्न (भा१) मानकर वर्तमान गोचर ग्रहों की स्थिति दर्शाता है।\n• वेध नियम: शुभ गोचर भाव में ग्रह होने पर भी उसके विपरीत वेध भाव में अन्य ग्रह आने से शुभ फल आंशिक रूप से बाधित होता है (सूर्य–शनि व चंद्र–बुध अपवाद हैं)।\n• महादशा स्वामी एवं अंतर्दशा स्वामी की अनुकूलता मिलने पर गोचर के शुभ फल तीव्रता से घटित होते हैं।"
            val iLay = makeStaticLayout(infoStr, sans, 7.6f, colorInk, (noteW - 20f).toInt(), 1.24f)
            drawStaticLayout(canvas, iLay, noteX + 10f, y + 28f)
        }
    }

    /**
     * Page 20: Life-Area Forecasts, Weekly Simple Remedies, and Grand Astrologer Closing Seal.
     */
    fun drawPage20ConclusionAndSeal(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, 20, genDate, sans, "समग्र जीवन क्षेत्र एवं आशीर्वचन")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "९. समग्र जीवन क्षेत्र फलादेश, दैनिक उपाय एवं समापन",
            "लग्न भाव-स्वामित्व आधारित मुख्य जीवन क्षेत्रों का सार एवं सरल साप्ताहिक नवग्रह आचरण मार्गदर्शिका",
            serifBold, sans,
        )

        // 5 Life-Area Cards
        ctx.lifeAreas.forEach { area ->
            val gLay = makeStaticLayout(area.guidanceText, sans, 7.7f, colorInk, (CONTENT_W - 24f).toInt(), 1.2f)
            val cardH = 38f + gLay.height + 6f
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + cardH), 6f, 6f, fillPaint(colorCardBg))
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + cardH), 6f, 6f, strokePaint(colorBorder, 0.8f))

            canvas.drawText(area.titleHindi, MARGIN + 10f, y + 14.5f, textPaint(serifBold, 9.5f, colorSaffron))
            val tagW = 92f
            val tagCol = if (area.strengthTag.startsWith("अनुकूल")) colorGreen else if (area.strengthTag.startsWith("परिश्रम")) colorAmber else colorBlue
            canvas.drawRoundRect(RectF(MARGIN + CONTENT_W - tagW - 8f, y + 4f, MARGIN + CONTENT_W - 8f, y + 17.5f), 3f, 3f, fillPaint(tagCol))
            canvas.drawText(area.strengthTag, MARGIN + CONTENT_W - tagW / 2f - 8f, y + 13.5f, textPaint(sansBold, 6.7f, Color.WHITE, Paint.Align.CENTER))

            canvas.drawText("${area.houseRef}  •  ${area.lordSummary}", MARGIN + 10f, y + 27f, textPaint(sansBold, 7.2f, colorGold))
            drawStaticLayout(canvas, gLay, MARGIN + 10f, y + 32f)
            y += cardH + 7f
        }
        y += 6f

        // Weekly Simple Upaya Table
        canvas.drawText("सरल साप्ताहिक नवग्रह शांति एवं शुभ आचरण सारणी", MARGIN, y + 10f, textPaint(serifBold, 10.2f, colorSaffron))
        y += 15f

        val wkW = floatArrayOf(64f, 64f, 150f, CONTENT_W - 278f)
        val wkHdr = listOf("वार", "अधिपति ग्रह", "सरल उपासना / मंत्र", "शुभ दान एवं दैनिक आचरण")
        val rowH = 20f
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(colorGold))
        var hx = MARGIN
        wkHdr.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 13.5f, textPaint(sansBold, 7.5f, Color.WHITE))
            hx += wkW[i]
        }
        y += rowH

        val weeklyRows = listOf(
            listOf("रविवार", "सूर्य", "प्रातः तांबे के लोटे से सूर्य अर्घ्य • ॐ सूर्याय नमः", "गुड़-गेहूँ दान • पिता का सम्मान"),
            listOf("सोमवार", "चंद्र", "शिवलिंग पर जल/दूध • ॐ नमः शिवाय", "चावल/दूध दान • माता की सेवा"),
            listOf("मंगलवार", "मंगल", "हनुमान चालीसा / सुंदरकांड पाठ", "मसूर/गुड़ दान • क्रोध पर नियंत्रण"),
            listOf("बुधवार", "बुध", "गणपति अथर्वशीर्ष / गणेश वंदना", "हरी मूंग / गौ चारा • मधुर वाणी"),
            listOf("गुरुवार", "गुरु", "विष्णु सहस्रनाम • केसर/हल्दी तिलक", "चना दाल/पीला वस्त्र • गुरु सेवा"),
            listOf("शुक्रवार", "शुक्र", "श्री सूक्त / महालक्ष्मी आराधना", "श्वेत दान • स्वच्छता एवं सम्मान"),
            listOf("शनिवार", "शनि / राहु", "पीपल तले सरसों तेल दीपक • शनि स्तोत्र", "तिल/तेल/कंबल • श्रमिक सेवा"),
        )
        weeklyRows.forEachIndexed { idx, row ->
            val bg = if (idx % 2 == 1) colorTableAlt else colorCardBg
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.45f))
            var cx = MARGIN
            row.forEachIndexed { ci, cell ->
                canvas.drawText(cell, cx + 5f, y + 13.5f, textPaint(if (ci <= 1) sansBold else sans, 7.1f, if (ci == 0) colorSaffron else colorInk))
                cx += wkW[ci]
            }
            y += rowH
        }
        y += 14f

        // Grand Closing Seal & Astrologer Contact Box
        val sealH = (PAGE_HEIGHT - 44f - y).coerceIn(104f, 150f)
        val sRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + sealH)
        canvas.drawRoundRect(sRect, 9f, 9f, fillPaint(colorParchment))
        canvas.drawRoundRect(sRect, 9f, 9f, strokePaint(colorGold, 1.5f))
        canvas.drawRoundRect(RectF(MARGIN + 4f, y + 4f, MARGIN + CONTENT_W - 4f, y + sealH - 4f), 6f, 6f, strokePaint(colorBorder, 0.7f))

        canvas.drawText("॥ शुभम् भवतु • सर्वे भवन्तु सुखिनः ॥", PAGE_WIDTH / 2f, y + 22f, textPaint(serifBold, 12f, colorSaffron, Paint.Align.CENTER))
        canvas.drawText("Mahadev jyotish kender", PAGE_WIDTH / 2f, y + 44f, textPaint(serifBold, 16f, colorDeepMaroon, Paint.Align.CENTER))
        canvas.drawText("ज्योतिषाचार्य: पं. नागिंदर शर्मा (Pandit Naginder Sharma)", PAGE_WIDTH / 2f, y + 61f, textPaint(sansBold, 9.2f, colorInk, Paint.Align.CENTER))
        canvas.drawText("संपर्क सूत्र / परामर्श: 7529051071", PAGE_WIDTH / 2f, y + 76f, textPaint(sansBold, 10f, colorSaffron, Paint.Align.CENTER))

        val discStr = "शास्त्रीय परामर्श एवं अस्वीकरण: यह २०-पृष्ठीय जन्म कुंडली महाप्रतिवेदन पारंपरिक वैदिक ज्योतिष एवं निरयण लाहिरि अयनांश पर आधारित है। ज्योतिषीय फल एवं उपाय आध्यात्मिक मार्गदर्शन, आत्मचिंतन और सकारात्मक जीवनशैली के लिए प्रस्तुत किए गए हैं; महत्वपूर्ण स्वास्थ्य, कानूनी, वित्तीय एवं वैवाहिक निर्णयों में सदैव व्यावहारिक विवेक एवं योग्य विशेषज्ञ से परामर्श लें।"
        val dLay = makeStaticLayout(discStr, sans, 7.0f, colorMuted, (CONTENT_W - 32f).toInt(), 1.2f)
        drawStaticLayout(canvas, dLay, MARGIN + 16f, y + 86f)
    }
}
