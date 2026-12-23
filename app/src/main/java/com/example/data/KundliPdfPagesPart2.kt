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
import com.example.data.PdfTheme.colorBorder
import com.example.data.PdfTheme.colorCardBg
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
import com.example.data.PdfTheme.drawPageFrame
import com.example.data.PdfTheme.drawPageHeaderBanner
import com.example.data.PdfTheme.drawStaticLayout
import com.example.data.PdfTheme.fillPaint
import com.example.data.PdfTheme.makeStaticLayout
import com.example.data.PdfTheme.strokePaint
import com.example.data.PdfTheme.textPaint
import com.example.ui.components.toDevanagariDigits

internal object KundliPdfPagesPart2 {

    /**
     * Draws one dedicated full A4 page for a single Graha (Pages 6..14).
     */
    fun drawGrahaDetailPage(
        canvas: Canvas,
        pageNum: Int,
        planetId: String,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        val profile = GrahaRemedyDashaData.profileFor(planetId)
        val placement = ctx.chart.placements.find { it.id == planetId }
            ?: PlanetPlacement(planetId, profile.nameHindi, ctx.chart.lagnaRashiIndex, 15f)
        val d9RashiIdx = ctx.navamsaChart.placements.find { it.id == planetId }?.rashiIndex
            ?: KundliVedicAnalysis.navamsaRashiIndex(placement.rashiIndex, placement.approxDegree)

        val house = KundliVedicAnalysis.houseBetween(ctx.chart.lagnaRashiIndex, placement.rashiIndex)
        val rashiName = KundliMakerEngine.rashiNames[placement.rashiIndex]
        val d9Name = KundliMakerEngine.rashiNames[d9RashiIdx]
        val (nakName, pada) = placement.nakshatraAndPada()
        val dignity = KundliVedicAnalysis.dignityLabel(planetId, placement.rashiIndex)
        val aspects = KundliVedicAnalysis.aspectsFromHouse(planetId, house)
        val role = KundliVedicAnalysis.functionalRoleForLagna(planetId, ctx.chart.lagnaRashiIndex)
        val motion = when {
            planetId in listOf("rahu", "ketu") -> "सदा वक्री"
            placement.isRetrograde -> "वक्री (व)"
            else -> "मार्गी"
        }
        val accent = Color.rgb(
            ((profile.colorHex shr 16) and 0xFF).toInt(),
            ((profile.colorHex shr 8) and 0xFF).toInt(),
            (profile.colorHex and 0xFF).toInt(),
        )
        // Darken very bright yellow for readable print text
        val textAccent = if (planetId == "jupiter" || planetId == "moon") colorGold else accent

        drawPageFrame(canvas, pageNum, genDate, sans, "नवग्रह फलादेश — ${profile.nameHindi} ग्रह")
        var y = MARGIN + 2f

        // Styled Graha Header Banner
        val hdrH = 56f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + hdrH), 8f, 8f, fillPaint(colorParchment))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + hdrH), 8f, 8f, strokePaint(textAccent, 1.3f))

        // Symbol Medallion
        canvas.drawCircle(MARGIN + 30f, y + hdrH / 2f, 20f, fillPaint(textAccent))
        canvas.drawCircle(MARGIN + 30f, y + hdrH / 2f, 17f, strokePaint(Color.WHITE, 0.9f))
        canvas.drawText(profile.symbol, MARGIN + 30f, y + hdrH / 2f + 6f, textPaint(serifBold, 15f, Color.WHITE, Paint.Align.CENTER))

        canvas.drawText(
            "${profile.nameHindi} ग्रह — विस्तृत फलादेश, रत्न एवं शांति उपाय",
            MARGIN + 60f,
            y + 21f,
            textPaint(serifBold, 13.5f, textAccent),
        )
        canvas.drawText(
            "संस्कृत नाम: ${profile.sanskritName}   •   ${profile.natureTag}",
            MARGIN + 60f,
            y + 36f,
            textPaint(sans, 8.2f, colorMuted),
        )
        canvas.drawText(
            "विंशोत्तरी महादशा अवधि: ${toDevanagariDigits(profile.dashaYears)} वर्ष   •   लग्न भूमिका: $role",
            MARGIN + 60f,
            y + 49f,
            textPaint(sansBold, 7.8f, colorInk),
        )
        y += hdrH + 10f

        // Personalized Placement Grid (2 rows x 4 cols)
        val gridH = 56f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + gridH), 6f, 6f, fillPaint(colorCardBg))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + gridH), 6f, 6f, strokePaint(colorBorder, 0.85f))

        val colW = CONTENT_W / 4f
        val topCells = listOf(
            "स्थिति भाव" to "${toDevanagariDigits(house)}वाँ भाव",
            "राशि एवं स्पष्ट अंश" to "$rashiName (${placement.formatDMS()})",
            "नक्षत्र / पाद" to "$nakName • पाद ${toDevanagariDigits(pada)}",
            "अवस्था / गति" to "$dignity • $motion",
        )
        val botCells = listOf(
            "नवमांश (D-9) राशि" to d9Name,
            "वर्गोत्तम स्थिति" to if (d9RashiIdx == placement.rashiIndex) "हाँ (अति बली)" else "सामान्य",
            "पूर्ण दृष्टि भाव" to aspects.joinToString(", ") { "${toDevanagariDigits(it)}वाँ" },
            "महादशा स्वामी वर्ष" to "${toDevanagariDigits(profile.dashaYears)} वर्ष",
        )

        canvas.drawLine(MARGIN + 6f, y + gridH / 2f, MARGIN + CONTENT_W - 6f, y + gridH / 2f, strokePaint(colorBorder, 0.55f))
        for (i in 0..3) {
            if (i > 0) canvas.drawLine(MARGIN + i * colW, y + 4f, MARGIN + i * colW, y + gridH - 4f, strokePaint(colorBorder, 0.5f))
            val cx = MARGIN + i * colW + colW / 2f
            canvas.drawText(topCells[i].first, cx, y + 11f, textPaint(sans, 6.8f, colorMuted, Paint.Align.CENTER))
            canvas.drawText(topCells[i].second, cx, y + 22.5f, textPaint(sansBold, 7.9f, colorInk, Paint.Align.CENTER))
            canvas.drawText(botCells[i].first, cx, y + 39f, textPaint(sans, 6.8f, colorMuted, Paint.Align.CENTER))
            val bCol = if (i == 1 && d9RashiIdx == placement.rashiIndex) colorGreen else colorSaffron
            canvas.drawText(botCells[i].second, cx, y + 50.5f, textPaint(sansBold, 7.9f, bCol, Paint.Align.CENTER))
        }
        y += gridH + 10f

        // House-Specific Phaladesh Card
        val houseRes = GrahaRemedyDashaData.houseSpecificResult(planetId, house)
        val dashaTheme = GrahaRemedyDashaData.dashaInfoFor(planetId).themeHeadline
        val combinedHouseText = "$houseRes\n\nजन्म कुंडली विशेष टिप्पणी: ${profile.nameHindi} ग्रह $rashiName राशि में '$dignity' अवस्था में होकर ${toDevanagariDigits(house)}वें भाव में स्थित हैं और ${aspects.joinToString(", ") { "${toDevanagariDigits(it)}वें" }} भाव पर पूर्ण दृष्टि डालते हैं। इनकी महादशा का मुख्य विषय '$dashaTheme' है।"
        val hLayout = makeStaticLayout(combinedHouseText, sans, 8.2f, colorInk, (CONTENT_W - 24f).toInt(), 1.24f)
        val hBoxH = 26f + hLayout.height + 8f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + hBoxH), 7f, 7f, fillPaint(colorParchment))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + hBoxH), 7f, 7f, strokePaint(colorGold, 0.9f))
        canvas.drawText("१. भाव-विशिष्ट व्यक्तिगत फलादेश (${toDevanagariDigits(house)}वें भाव में ${profile.nameHindi})", MARGIN + 11f, y + 16.5f, textPaint(serifBold, 9.8f, colorSaffron))
        drawStaticLayout(canvas, hLayout, MARGIN + 12f, y + 23f)
        y += hBoxH + 10f

        // Side-by-side Shubh & Ashubh Phala Cards
        val halfGap = 10f
        val halfW = (CONTENT_W - halfGap) / 2f
        val shubhText = profile.shubhPhala.joinToString("\n") { "• $it" }
        val ashubhText = profile.ashubhPhala.joinToString("\n") { "• $it" }
        val shubhLayout = makeStaticLayout(shubhText, sans, 8.0f, colorInk, (halfW - 20f).toInt(), 1.22f)
        val ashubhLayout = makeStaticLayout(ashubhText, sans, 8.0f, colorInk, (halfW - 20f).toInt(), 1.22f)
        val phalaH = maxOf(shubhLayout.height, ashubhLayout.height) + 32f

        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + halfW, y + phalaH), 7f, 7f, fillPaint(colorGreenBg))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + halfW, y + phalaH), 7f, 7f, strokePaint(colorGreen, 0.85f))
        canvas.drawText("२. शुभ फल (बलवान होने पर)", MARGIN + 10f, y + 16.5f, textPaint(serifBold, 9.6f, colorGreen))
        drawStaticLayout(canvas, shubhLayout, MARGIN + 10f, y + 23f)

        val rLeft = MARGIN + halfW + halfGap
        canvas.drawRoundRect(RectF(rLeft, y, rLeft + halfW, y + phalaH), 7f, 7f, fillPaint(colorRedBg))
        canvas.drawRoundRect(RectF(rLeft, y, rLeft + halfW, y + phalaH), 7f, 7f, strokePaint(colorRed, 0.85f))
        canvas.drawText("३. अशुभ / सावधानी फल (पीड़ित होने पर)", rLeft + 10f, y + 16.5f, textPaint(serifBold, 9.6f, colorRed))
        drawStaticLayout(canvas, ashubhLayout, rLeft + 10f, y + 23f)
        y += phalaH + 10f

        // Graha Shanti, Charity, Vrata & Behavior
        val shantiLines = listOf(
            "प्रमुख वार / अनुकूल दिवस: ${profile.shantiDay}",
            "आराध्य देव / उपासना: ${profile.shantiDeity}",
            "दान सामग्री: ${profile.shantiCharity}",
            "व्रत एवं पाठ: ${profile.shantiVrata}",
            "सदाचार एवं दैनिक आचरण: ${profile.shantiBehavior}",
        ).joinToString("\n") { "• $it" }
        val sLayout = makeStaticLayout(shantiLines, sans, 8.1f, colorInk, (CONTENT_W - 24f).toInt(), 1.24f)
        val sBoxH = 26f + sLayout.height + 9f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + sBoxH), 7f, 7f, fillPaint(colorCardBg))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + sBoxH), 7f, 7f, strokePaint(colorGold, 0.85f))
        canvas.drawText("४. ग्रह शांति, दान, व्रत एवं सदाचार उपाय", MARGIN + 11f, y + 16.5f, textPaint(serifBold, 9.8f, colorGold))
        drawStaticLayout(canvas, sLayout, MARGIN + 12f, y + 23f)
        y += sBoxH + 10f

        // Ratna Dharana Box
        val ratnaLines = listOf(
            "मुख्य रत्न: ${profile.ratnaPrimary}   |   उपरत्न: ${profile.ratnaSub}",
            "रत्न भार: ${profile.ratnaWeight}   |   धातु: ${profile.ratnaMetal}   |   अंगुली: ${profile.ratnaFinger}",
            "धारण मुहूर्त / समय: ${profile.ratnaTime}",
            "आवश्यक सावधानी: ${profile.ratnaCaution}",
        ).joinToString("\n") { "• $it" }
        val rLayout = makeStaticLayout(ratnaLines, sans, 8.0f, colorInk, (CONTENT_W - 24f).toInt(), 1.23f)
        val rBoxH = 26f + rLayout.height + 9f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rBoxH), 7f, 7f, fillPaint(colorAmberBg))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rBoxH), 7f, 7f, strokePaint(colorAmber, 0.85f))
        canvas.drawText("५. रत्न धारण विधान एवं शास्त्रीय सावधानी", MARGIN + 11f, y + 16.5f, textPaint(serifBold, 9.8f, colorAmber))
        drawStaticLayout(canvas, rLayout, MARGIN + 12f, y + 23f)
        y += rBoxH + 10f

        // Vedic & Beej Mantra Anushthana Box
        val mantraText = "वैदिक मंत्र:\n${profile.vedicMantra}\n\nबीज मंत्र: ${profile.beejMantra}\nकुल मूल जप संख्या: ${toDevanagariDigits(profile.japaCount)}   |   हवन समिधा: ${profile.havanSamidha}\n\nअनुष्ठान विधि: ${profile.anushthanaNote}"
        val mLayout = makeStaticLayout(mantraText, sans, 8.0f, colorInk, (CONTENT_W - 24f).toInt(), 1.24f)
        val mMaxH = (PAGE_HEIGHT - 44f - y).coerceAtLeast(60f)
        val mBoxH = minOf(28f + mLayout.height + 10f, mMaxH)
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + mBoxH), 7f, 7f, fillPaint(colorMarsHouseFill))
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + mBoxH), 7f, 7f, strokePaint(colorSaffron, 0.95f))
        canvas.drawText("६. वैदिक मंत्र, बीज मंत्र एवं हवन अनुष्ठान विधान", MARGIN + 11f, y + 16.5f, textPaint(serifBold, 9.8f, colorSaffron))
        drawStaticLayout(canvas, mLayout, MARGIN + 12f, y + 23f)
    }

    /**
     * Page 15: 12 Classical Yogas & Doshas Check.
     */
    fun drawPage15YogasAndDoshas(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, 15, genDate, sans, "प्रमुख योग एवं दोष विश्लेषण")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "५. प्रमुख राजयोग, धनयोग एवं दोष परीक्षण",
            "जन्म कुंडली में ग्रहों की वास्तविक स्थिति के आधार पर १२ प्रमुख शास्त्रीय योगों का स्वतः परीक्षण",
            serifBold, sans,
        )

        val activeGood = ctx.yogas.count { it.isActive && it.category != "दोष संकेत" }
        val activeDosha = ctx.yogas.count { it.isActive && it.category == "दोष संकेत" }
        val sumRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + 24f)
        canvas.drawRoundRect(sumRect, 5f, 5f, fillPaint(colorTableAlt))
        canvas.drawRoundRect(sumRect, 5f, 5f, strokePaint(colorBorder, 0.7f))
        canvas.drawText(
            "सक्रिय शुभ/राजयोग: ${toDevanagariDigits(activeGood)}   •   सक्रिय दोष संकेत: ${toDevanagariDigits(activeDosha)}   •   कुल परीक्षित योग: ${toDevanagariDigits(ctx.yogas.size)}",
            PAGE_WIDTH / 2f,
            y + 15.5f,
            textPaint(sansBold, 8.6f, colorSaffron, Paint.Align.CENTER),
        )
        y += 32f

        val cardGap = 5.5f
        val availH = PAGE_HEIGHT - 84f - y
        val cardH = ((availH - (ctx.yogas.size - 1) * cardGap) / ctx.yogas.size).coerceIn(40f, 56f)

        ctx.yogas.forEach { yg ->
            val isDosha = yg.category == "दोष संकेत"
            val (bg, borderC, badgeTxt) = when {
                yg.isActive && !isDosha -> Triple(colorGreenBg, colorGreen, "✓ सक्रिय")
                yg.isActive && isDosha -> Triple(colorRedBg, colorRed, "⚠ सक्रिय")
                else -> Triple(colorCardBg, colorBorder, "अनुपस्थित")
            }

            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + cardH), 5f, 5f, fillPaint(bg))
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + cardH), 5f, 5f, strokePaint(borderC, 0.75f))

            canvas.drawText(
                "${yg.nameHindi} (${yg.category})",
                MARGIN + 10f,
                y + 13.5f,
                textPaint(sansBold, 8.4f, if (yg.isActive) borderC else colorInk),
            )
            // Badge pill on top-right
            val bw = 62f
            val bRect = RectF(MARGIN + CONTENT_W - bw - 8f, y + 4f, MARGIN + CONTENT_W - 8f, y + 17f)
            canvas.drawRoundRect(bRect, 3f, 3f, fillPaint(if (yg.isActive) borderC else colorTableAlt))
            canvas.drawText(
                badgeTxt,
                bRect.centerX(),
                bRect.centerY() + 2.5f,
                textPaint(sansBold, 6.8f, if (yg.isActive) Color.WHITE else colorMuted, Paint.Align.CENTER),
            )

            val ruleLayout = makeStaticLayout(
                "${yg.formationRule} ${yg.effectSummary}",
                sans,
                7.2f,
                colorInk,
                (CONTENT_W - 20f).toInt(),
                1.14f,
            )
            drawStaticLayout(canvas, ruleLayout, MARGIN + 10f, y + 18.5f)
            y += cardH + cardGap
        }

        val footRect = RectF(MARGIN, y + 4f, MARGIN + CONTENT_W, PAGE_HEIGHT - 44f)
        if (footRect.height() >= 24f) {
            canvas.drawRoundRect(footRect, 5f, 5f, fillPaint(colorParchment))
            canvas.drawRoundRect(footRect, 5f, 5f, strokePaint(colorBorder, 0.6f))
            canvas.drawText(
                "नोट: योगों का वास्तविक फल ग्रह के अंश, नवमांश बल, अस्त/वक्री स्थिति एवं चल रही महादशा–अंतर्दशा पर निर्भर करता है।",
                PAGE_WIDTH / 2f,
                footRect.centerY() + 2.8f,
                textPaint(sans, 7.5f, colorMuted, Paint.Align.CENTER),
            )
        }
    }
}
