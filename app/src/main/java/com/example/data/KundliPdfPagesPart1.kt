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
import com.example.data.PdfTheme.drawSacredMandala
import com.example.data.PdfTheme.drawSouthIndianChart
import com.example.data.PdfTheme.drawStaticLayout
import com.example.data.PdfTheme.fillPaint
import com.example.data.PdfTheme.makeStaticLayout
import com.example.data.PdfTheme.strokePaint
import com.example.data.PdfTheme.textPaint
import com.example.ui.components.toDevanagariDigits

internal object KundliPdfPagesPart1 {

    fun drawPage1Cover(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        val chart = ctx.chart
        drawPageFrame(canvas, 1, genDate, sans)

        // Ornate Top Banner
        var y = MARGIN + 4f
        val topRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + 92f)
        canvas.drawRoundRect(topRect, 10f, 10f, fillPaint(colorParchment))
        canvas.drawRoundRect(topRect, 10f, 10f, strokePaint(colorGold, 1.5f))
        canvas.drawRoundRect(RectF(MARGIN + 5f, y + 5f, MARGIN + CONTENT_W - 5f, y + 87f), 7f, 7f, strokePaint(colorBorder, 0.7f))

        canvas.drawText(
            "॥ श्री गणेशाय नमः ॥     •     ॥ ॐ नमः शिवाय ॥",
            PAGE_WIDTH / 2f,
            y + 23f,
            textPaint(sansBold, 9.5f, colorSaffron, Paint.Align.CENTER),
        )
        canvas.drawText(
            "Mahadev jyotish kender",
            PAGE_WIDTH / 2f,
            y + 52f,
            textPaint(serifBold, 22f, colorDeepMaroon, Paint.Align.CENTER),
        )
        canvas.drawText(
            "ज्योतिषाचार्य: पं. नागिंदर शर्मा (Pandit Naginder Sharma)  •  संपर्क: 7529051071",
            PAGE_WIDTH / 2f,
            y + 73f,
            textPaint(sansBold, 9.5f, colorGold, Paint.Align.CENTER),
        )
        y += 108f

        // Sacred Vector Mandala Emblem
        drawSacredMandala(canvas, PAGE_WIDTH / 2f, y + 58f, 54f, serifBold)
        y += 126f

        // Grand Report Title
        canvas.drawText(
            "संपूर्ण जन्म कुंडली महाप्रतिवेदन",
            PAGE_WIDTH / 2f,
            y + 18f,
            textPaint(serifBold, 19f, colorSaffron, Paint.Align.CENTER),
        )
        canvas.drawText(
            "लग्न • नवमांश • नवग्रह विस्तृत फलादेश • योग विश्लेषण • विंशोत्तरी महादशा/अंतर्दशा • गोचर एवं उपाय (२० पृष्ठ)",
            PAGE_WIDTH / 2f,
            y + 34f,
            textPaint(sans, 8.4f, colorMuted, Paint.Align.CENTER),
        )
        y += 48f

        // Native Details Card
        val pBoxH = 114f
        val pRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + pBoxH)
        canvas.drawRoundRect(pRect, 8f, 8f, fillPaint(colorCardBg))
        canvas.drawRoundRect(pRect, 8f, 8f, strokePaint(colorGold, 1.2f))
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + 23f), fillPaint(colorSaffron))
        canvas.drawText(
            "जातक / जातिका का मुख्य जन्म विवरण",
            PAGE_WIDTH / 2f,
            y + 15.5f,
            textPaint(serifBold, 10.5f, Color.WHITE, Paint.Align.CENTER),
        )

        val moonP = chart.placements.find { it.id == "moon" }
        val moonRashi = moonP?.let { KundliMakerEngine.rashiNames[it.rashiIndex] } ?: "-"
        val moonNak = moonP?.let {
            val (n, pd) = it.nakshatraAndPada()
            "$n (पाद ${toDevanagariDigits(pd)})"
        } ?: "-"
        val lagnaName = KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]
        val d9LagnaName = KundliMakerEngine.rashiNames[ctx.navamsaChart.lagnaRashiIndex]

        val infoLeft = listOf(
            "नाम" to chart.personName.ifBlank { "जन्म कुंडली" },
            "जन्म तिथि" to ctx.birthDateDisplay,
            "जन्म समय" to (chart.panchanga?.birthTimeText ?: "मैनुअल प्रविष्टि"),
            "जन्म स्थान" to (chart.panchanga?.cityName ?: "चयनित निर्देशांक नहीं"),
        )
        val infoRight = listOf(
            "जन्म लग्न" to "$lagnaName (${chart.formatLagnaDMS()})",
            "नवमांश लग्न (D-9)" to d9LagnaName,
            "चंद्र राशि / नक्षत्र" to "$moonRashi • $moonNak",
            "मंगल / मांगलिक स्थिति" to "${toDevanagariDigits(ctx.analysis.marsHouseFromLagna)}वाँ भाव • ${ctx.analysis.severity.labelHindi}",
        )

        var ry = y + 40f
        infoLeft.forEachIndexed { idx, (k, v) ->
            canvas.drawText("$k:", MARGIN + 14f, ry, textPaint(sansBold, 8.3f, colorSaffron))
            canvas.drawText(v.take(32), MARGIN + 72f, ry, textPaint(sans, 8.3f, colorInk))

            val (rk, rv) = infoRight[idx]
            val rx = MARGIN + CONTENT_W / 2f + 10f
            canvas.drawText("$rk:", rx, ry, textPaint(sansBold, 8.3f, colorSaffron))
            canvas.drawText(rv.take(34), rx + 82f, ry, textPaint(sans, 8.3f, colorInk))
            ry += 19f
        }
        y += pBoxH + 16f

        // Table of Contents (20 Pages)
        val tocH = 290f
        val tocRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + tocH)
        canvas.drawRoundRect(tocRect, 8f, 8f, fillPaint(colorParchment))
        canvas.drawRoundRect(tocRect, 8f, 8f, strokePaint(colorBorder, 1f))
        canvas.drawText(
            "विषय-सूची (२० पृष्ठीय संपूर्ण अनुक्रमणिका)",
            PAGE_WIDTH / 2f,
            y + 20f,
            textPaint(serifBold, 11.5f, colorSaffron, Paint.Align.CENTER),
        )
        canvas.drawLine(MARGIN + 18f, y + 27f, MARGIN + CONTENT_W - 18f, y + 27f, strokePaint(colorGold, 0.8f))

        val tocCol1 = listOf(
            "पृ. ०१" to "मुख पृष्ठ, जातक विवरण व विषय-सूची",
            "पृ. ०२" to "लग्न चक्र, पंचांग एवं ग्रह स्पष्ट सारणी",
            "पृ. ०३" to "चंद्र कुंडली एवं नवमांश (D-9) चक्र",
            "पृ. ०४" to "द्वादश भाव विवरण एवं ग्रह बल-स्वामित्व",
            "पृ. ०५" to "मांगलिक दोष विश्लेषण व परिहार",
            "पृ. ०६" to "सूर्य ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. ०७" to "चंद्र ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. ०८" to "मंगल ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. ०९" to "बुध ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. १०" to "गुरु ग्रह — फलादेश, रत्न व शांति उपाय",
        )
        val tocCol2 = listOf(
            "पृ. ११" to "शुक्र ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. १२" to "शनि ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. १३" to "राहु ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. १४" to "केतु ग्रह — फलादेश, रत्न व शांति उपाय",
            "पृ. १५" to "प्रमुख राजयोग, धनयोग एवं दोष परीक्षण",
            "पृ. १६" to "विंशोत्तरी महादशा १२०-वर्ष कालक्रम",
            "पृ. १७" to "अंतर्दशा (भुक्ति) सारणी — भाग १ (५ दशा)",
            "पृ. १८" to "अंतर्दशा (भुक्ति) सारणी — भाग २ (४ दशा)",
            "पृ. १९" to "वर्तमान गोचर, साढ़ेसाती एवं वेध फल",
            "पृ. २०" to "समग्र जीवन क्षेत्र फल एवं साप्ताहिक उपाय",
        )

        val colW = CONTENT_W / 2f
        canvas.drawLine(MARGIN + colW, y + 36f, MARGIN + colW, y + tocH - 16f, strokePaint(colorBorder, 0.7f))

        var ty = y + 48f
        tocCol1.forEachIndexed { idx, (pg, title) ->
            canvas.drawText(pg, MARGIN + 14f, ty, textPaint(sansBold, 8.2f, colorGold))
            canvas.drawText(title, MARGIN + 48f, ty, textPaint(sans, 8.2f, colorInk))

            val (pg2, title2) = tocCol2[idx]
            val rx = MARGIN + colW + 14f
            canvas.drawText(pg2, rx, ty, textPaint(sansBold, 8.2f, colorGold))
            canvas.drawText(title2, rx + 34f, ty, textPaint(sans, 8.2f, colorInk))
            ty += 23.5f
        }
        y += tocH + 14f

        // Bottom Seal Strip
        val sealRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + 52f)
        canvas.drawRoundRect(sealRect, 7f, 7f, fillPaint(colorMarsHouseFill))
        canvas.drawRoundRect(sealRect, 7f, 7f, strokePaint(colorSaffron, 1f))
        canvas.drawText(
            "गणना पद्धति: JPL/Meeus निरयण लाहिरि अयनांश (पारंपरिक पराशरी सिद्धांत)",
            PAGE_WIDTH / 2f,
            y + 20f,
            textPaint(sansBold, 8.5f, colorSaffron, Paint.Align.CENTER),
        )
        canvas.drawText(
            "व्यक्तिगत परामर्श एवं सटीक जन्मपत्री मिलान हेतु संपर्क: पं. नागिंदर शर्मा • 7529051071",
            PAGE_WIDTH / 2f,
            y + 38f,
            textPaint(sans, 8.5f, colorInk, Paint.Align.CENTER),
        )
    }

    fun drawPage2LagnaAndSpashta(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        val chart = ctx.chart
        val analysis = ctx.analysis
        val housePlanets = chart.housePlanetsMap()
        drawPageFrame(canvas, 2, genDate, sans, "लग्न कुंडली, पंचांग व ग्रह स्पष्ट")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "१. लग्न कुंडली चक्र, पंचांग एवं ग्रह स्पष्ट सारणी",
            "${chart.personName.ifBlank { "जन्म कुंडली" }}  •  लग्न: ${KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]} (${chart.formatLagnaDMS()})  •  उत्तर एवं दक्षिण भारतीय प्रारूप",
            serifBold, sans,
        )

        val chartGap = 19f
        val chartSize = (CONTENT_W - chartGap) / 2f
        val chartTitlePaint = textPaint(sansBold, 8.5f, colorGold, Paint.Align.CENTER)
        canvas.drawText("उत्तर भारतीय (हीरा चक्र)", MARGIN + chartSize / 2f, y + 8f, chartTitlePaint)
        canvas.drawText("दक्षिण भारतीय (वर्ग चक्र)", MARGIN + chartSize + chartGap + chartSize / 2f, y + 8f, chartTitlePaint)
        y += 13f

        val doshaHouses = setOf(1, 4, 7, 8, 12)
        drawNorthIndianChart(canvas, MARGIN, y, chartSize, chart.lagnaRashiIndex + 1, housePlanets, analysis.marsHouseFromLagna, doshaHouses, sansBold)
        drawSouthIndianChart(canvas, MARGIN + chartSize + chartGap, y, chartSize, chart.lagnaRashiIndex + 1, housePlanets, analysis.marsHouseFromLagna, doshaHouses, "लग्न चक्र", "दक्षिण भारतीय प्रारूप", sans, sansBold, serifBold)
        y += chartSize + 9f

        // Legend
        val legRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + 18f)
        canvas.drawRoundRect(legRect, 4f, 4f, fillPaint(colorTableAlt))
        canvas.drawRoundRect(legRect, 4f, 4f, strokePaint(colorBorder, 0.6f))
        canvas.drawText(
            "संकेत: १–१२ = राशि संख्या  •  भा१–भा१२ = भाव संख्या  •  (व) = वक्री ग्रह  •  लाल भाव = मंगल स्थिति  •  क्रीम = मांगलिक परीक्षण भाव",
            PAGE_WIDTH / 2f,
            y + 12f,
            textPaint(sans, 7.1f, colorMuted, Paint.Align.CENTER),
        )
        y += 26f

        // Panchanga Block
        val panchanga = chart.panchanga
        if (panchanga != null) {
            canvas.drawText("पंचांग विवरण (इष्टकाल, भयात, भभोग एवं दशा शेष)", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
            y += 15f
            val boxH = 66f
            val bRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + boxH)
            canvas.drawRoundRect(bRect, 6f, 6f, fillPaint(colorParchment))
            canvas.drawRoundRect(bRect, 6f, 6f, strokePaint(colorBorder, 0.8f))

            val colW = CONTENT_W / 4f
            val items = listOf(
                Triple("सूर्योदय / जन्म समय", "${panchanga.approxSunriseText} / ${panchanga.birthTimeText}", if (panchanga.isBeforeSunrise) "पूर्व सूर्योदय से गणना" else panchanga.utcOffsetLabel),
                Triple("इष्टकाल (घ:प:वि)", panchanga.ishtakaal.formatCompact(), "सूर्योदय से जन्म तक"),
                Triple("जन्म नक्षत्र / पाद", panchanga.moonNakshatraName, "पाद ${toDevanagariDigits(panchanga.moonNakshatraPada)} • स्वामी ${panchanga.moonNakshatraLord}"),
                Triple("विंशोत्तरी दशा शेष", panchanga.dashaBalanceLabel, "भशेष/भभोग अनुपात"),
            )
            items.forEachIndexed { idx, (lbl, v, sub) ->
                val cx = MARGIN + idx * colW + colW / 2f
                if (idx > 0) canvas.drawLine(MARGIN + idx * colW, y + 6f, MARGIN + idx * colW, y + 39f, strokePaint(colorBorder, 0.5f))
                canvas.drawText(lbl, cx, y + 14f, textPaint(sans, 7.1f, colorMuted, Paint.Align.CENTER))
                canvas.drawText(v, cx, y + 27f, textPaint(sansBold, if (idx == 3) 7.9f else 8.8f, colorInk, Paint.Align.CENTER))
                canvas.drawText(sub, cx, y + 37f, textPaint(sans, 6.7f, colorGold, Paint.Align.CENTER))
            }
            canvas.drawLine(MARGIN + 8f, y + 43f, MARGIN + CONTENT_W - 8f, y + 43f, strokePaint(colorBorder, 0.6f))
            canvas.drawText(
                "भयात (बीता मान): ${panchanga.bhayat.formatCompact()}   |   भभोग (कुल मान): ${panchanga.bhabhog.formatCompact()}   |   भशेष (शेष मान): ${panchanga.bhashesh.formatCompact()}   (घटी:पल:विपल)",
                PAGE_WIDTH / 2f,
                y + 57f,
                textPaint(sansBold, 8.0f, colorSaffron, Paint.Align.CENTER),
            )
            y += boxH + 14f
        } else {
            val noteRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + 32f)
            canvas.drawRoundRect(noteRect, 6f, 6f, fillPaint(colorParchment))
            canvas.drawRoundRect(noteRect, 6f, 6f, strokePaint(colorBorder, 0.7f))
            canvas.drawText(
                "नोट: यह कुंडली मैनुअल/उदाहरण मोड से निर्मित है। इष्टकाल, भयात, भभोग व सटीक सूर्योदय हेतु 'जन्म विवरण से बनाएँ' का उपयोग करें।",
                PAGE_WIDTH / 2f,
                y + 19.5f,
                textPaint(sans, 7.6f, colorMuted, Paint.Align.CENTER),
            )
            y += 42f
        }

        // Graha Spashta Table
        canvas.drawText("ग्रह स्पष्ट सारणी (लग्न एवं नवग्रह)", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
        y += 16f

        val colW = floatArrayOf(68f, 40f, 58f, 80f, 96f, 32f, 70f, CONTENT_W - 444f)
        val headers = listOf("ग्रह", "भाव", "राशि", "स्पष्ट अंश", "नक्षत्र", "पाद", "स्थिति", "अवस्था / बल")
        val rowH = 22f
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(colorSaffron))
        var hx = MARGIN
        headers.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 14.5f, textPaint(sansBold, 7.8f, Color.WHITE))
            hx += colW[i]
        }
        y += rowH

        val allEntries = buildList {
            add(PlanetPlacement("lagna", "लग्न", chart.lagnaRashiIndex, chart.lagnaDegree, false))
            addAll(chart.placements)
        }
        allEntries.forEachIndexed { idx, p ->
            val bg = when {
                p.id == "mars" -> colorMarsHouseFill
                idx % 2 == 1 -> colorTableAlt
                else -> colorCardBg
            }
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.5f))

            val houseNum = if (p.id == "lagna") 1 else KundliVedicAnalysis.houseBetween(chart.lagnaRashiIndex, p.rashiIndex)
            val (nakName, pada) = p.nakshatraAndPada()
            val motion = when {
                p.id == "lagna" -> "उदय"
                p.id in listOf("rahu", "ketu") -> "सदा वक्री"
                p.isRetrograde -> "वक्री (व)"
                else -> "मार्गी"
            }
            val dig = KundliVedicAnalysis.dignityLabel(p.id, p.rashiIndex)

            val vals = listOf(p.nameHindi, "${toDevanagariDigits(houseNum)}वाँ", KundliMakerEngine.rashiNames[p.rashiIndex], p.formatDMS(), nakName, toDevanagariDigits(pada), motion, dig)
            var cx = MARGIN
            vals.forEachIndexed { ci, cell ->
                val cColor = when {
                    p.id == "mars" && ci == 0 -> colorRed
                    p.id == "lagna" && ci == 0 -> colorSaffron
                    motion.startsWith("वक्री") && ci == 6 -> colorAmber
                    dig == "उच्च" && ci == 7 -> colorGreen
                    dig == "नीच" && ci == 7 -> colorRed
                    else -> colorInk
                }
                val tf = if (ci == 0) sansBold else sans
                canvas.drawText(cell, cx + 5f, y + 14.5f, textPaint(tf, 7.6f, cColor))
                cx += colW[ci]
            }
            y += rowH
        }
    }

    fun drawPage3ChandraAndNavamsa(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, 3, genDate, sans, "चंद्र कुंडली एवं नवमांश (D-9)")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "२. चंद्र कुंडली एवं नवमांश कुंडली (D-9 वर्ग चक्र)",
            "मानसिक बल हेतु चंद्र चक्र  •  विवाह, धर्म एवं ग्रह के आंतरिक बल हेतु पारंपरिक नवमांश (D-9) चक्र",
            serifBold, sans,
        )

        val chartGap = 19f
        val chartSize = (CONTENT_W - chartGap) / 2f
        val titleP = textPaint(sansBold, 8.6f, colorGold, Paint.Align.CENTER)
        canvas.drawText("चंद्र कुंडली (राशि चक्र)", MARGIN + chartSize / 2f, y + 8f, titleP)
        canvas.drawText("नवमांश कुंडली (D-9 चक्र)", MARGIN + chartSize + chartGap + chartSize / 2f, y + 8f, titleP)
        y += 13f

        val chandraPlanets = ctx.chandraChart.housePlanetsMap()
        val d9Planets = ctx.navamsaChart.housePlanetsMap()
        drawNorthIndianChart(canvas, MARGIN, y, chartSize, ctx.chandraChart.lagnaRashiIndex + 1, chandraPlanets, null, setOf(1, 4, 7, 8, 12), sansBold)
        drawNorthIndianChart(canvas, MARGIN + chartSize + chartGap, y, chartSize, ctx.navamsaChart.lagnaRashiIndex + 1, d9Planets, 7, setOf(1, 7), sansBold)
        y += chartSize + 18f

        // Comparison Table: Lagna (D-1) vs Navamsa (D-9) + Vargottama
        canvas.drawText("लग्न (D-1) एवं नवमांश (D-9) तुलनात्मक सारणी (वर्गोत्तम परीक्षण)", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
        y += 16f

        val colW = floatArrayOf(70f, 70f, 70f, 64f, 82f, CONTENT_W - 356f)
        val headers = listOf("ग्रह", "लग्न राशि (D-1)", "नवमांश (D-9)", "D-9 भाव", "नवमांश स्थिति", "विशेष वर्ग संकेत")
        val rowH = 22f
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(colorSaffron))
        var hx = MARGIN
        headers.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 14.5f, textPaint(sansBold, 7.8f, Color.WHITE))
            hx += colW[i]
        }
        y += rowH

        val d1Entries = buildList {
            add(PlanetPlacement("lagna", "लग्न", ctx.chart.lagnaRashiIndex, ctx.chart.lagnaDegree))
            addAll(ctx.chart.placements)
        }
        val d9Map = ctx.navamsaChart.placements.associateBy { it.id }

        d1Entries.forEachIndexed { idx, p ->
            val d9Rashi = if (p.id == "lagna") ctx.navamsaChart.lagnaRashiIndex else d9Map[p.id]?.rashiIndex ?: p.rashiIndex
            val isVargottama = d9Rashi == p.rashiIndex
            val d9House = if (p.id == "lagna") 1 else KundliVedicAnalysis.houseBetween(ctx.navamsaChart.lagnaRashiIndex, d9Rashi)
            val d9Dignity = KundliVedicAnalysis.dignityLabel(p.id, d9Rashi)
            val bg = when {
                isVargottama -> colorGreenBg
                idx % 2 == 1 -> colorTableAlt
                else -> colorCardBg
            }
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.5f))

            val note = when {
                isVargottama -> "वर्गोत्तम (अति बली)"
                d9Dignity == "उच्च" -> "नवमांश उच्च (उत्तम)"
                d9Dignity == "नीच" -> "नवमांश नीच (उपाय अपेक्षित)"
                d9Dignity == "स्वराशि" -> "नवमांश स्वराशि (स्थिर)"
                else -> "सामान्य वर्ग बल"
            }

            val vals = listOf(
                p.nameHindi,
                KundliMakerEngine.rashiNames[p.rashiIndex],
                KundliMakerEngine.rashiNames[d9Rashi],
                "${toDevanagariDigits(d9House)}वाँ",
                d9Dignity,
                note,
            )
            var cx = MARGIN
            vals.forEachIndexed { ci, cell ->
                val cCol = when {
                    isVargottama && ci == 5 -> colorGreen
                    d9Dignity == "नीच" && ci == 5 -> colorRed
                    else -> colorInk
                }
                canvas.drawText(cell, cx + 5f, y + 14.5f, textPaint(if (ci == 0 || (isVargottama && ci == 5)) sansBold else sans, 7.6f, cCol))
                cx += colW[ci]
            }
            y += rowH
        }
        y += 18f

        drawBulletedSectionBox(
            canvas, y,
            "चंद्र कुंडली एवं नवमांश (D-9) का शास्त्रीय महत्व",
            listOf(
                "चंद्र कुंडली: जातक के मन, भावनाओं, वर्तमान गोचर, साढ़ेसाती व समाज के प्रति अनुभव को चंद्रमा से देखा जाता है। यदि लग्न व चंद्र दोनों से कोई योग दिखे तो वह अत्यंत प्रभावी होता है।",
                "नवमांश कुंडली (D-9): इसे लग्न कुंडली का 'आत्मिक फल' कहा जाता है — जैसे बीज से फल। विशेषकर विवाह, जीवनसाथी का स्वभाव, भाग्य व जीवन के उत्तरार्ध (३२–३५ वर्ष पश्चात्) का फल नवमांश से स्पष्ट होता है।",
                "वर्गोत्तम ग्रह: जो ग्रह लग्न (D-1) और नवमांश (D-9) दोनों में एक ही राशि में हो, वह 'वर्गोत्तम' कहलाता है और उच्च राशि के समान शुभ व स्थायी बल प्रदान करता है।",
            ),
            colorGold, colorParchment, sans, serifBold,
        )
    }

    fun drawPage4HousesAndStrength(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        drawPageFrame(canvas, 4, genDate, sans, "द्वादश भाव विवरण एवं ग्रह बल")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "३. द्वादश भाव विवरण एवं ग्रह कारकत्व सारणी",
            "सभी १२ भावों की राशियाँ, भावाधिपति, स्वामी स्थिति एवं लग्न के अनुसार ग्रहों का कार्यात्मक स्वरूप",
            serifBold, sans,
        )

        canvas.drawText("द्वादश भाव (१ से १२) स्वामी एवं स्थिति सारणी", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
        y += 15f

        val cW = floatArrayOf(40f, 160f, 56f, 54f, 64f, CONTENT_W - 374f)
        val hdr = listOf("भाव", "मुख्य विषय", "राशि", "भावाधिपति", "स्वामी भाव", "भावस्थ ग्रह")
        val rowH = 22f
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(colorSaffron))
        var hx = MARGIN
        hdr.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 14.5f, textPaint(sansBold, 7.8f, Color.WHITE))
            hx += cW[i]
        }
        y += rowH

        ctx.houseRows.forEachIndexed { idx, hr ->
            val bg = if (idx % 2 == 1) colorTableAlt else colorCardBg
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.5f))

            val occTxt = if (hr.occupants.isEmpty()) "—" else hr.occupants.joinToString(", ")
            val vals = listOf(
                "भा${toDevanagariDigits(hr.houseNum)}",
                hr.houseTitle,
                hr.rashiName,
                hr.lordNameHindi,
                "${toDevanagariDigits(hr.lordPlacedHouse)}वाँ भाव",
                occTxt,
            )
            var cx = MARGIN
            vals.forEachIndexed { ci, cell ->
                val fSize = if (ci == 1) 7.1f else 7.6f
                val tf = if (ci == 0 || ci == 3) sansBold else sans
                canvas.drawText(cell, cx + 5f, y + 14.5f, textPaint(tf, fSize, if (ci == 0) colorSaffron else colorInk))
                cx += cW[ci]
            }
            y += rowH
        }
        y += 18f

        // Functional Role & Aspects Table
        canvas.drawText("नवग्रह कार्यात्मक स्वरूप, दृष्टि (Aspect) एवं मैत्री बल", MARGIN, y + 10f, textPaint(serifBold, 10.5f, colorSaffron))
        y += 15f

        val pW = floatArrayOf(58f, 64f, 80f, 152f, CONTENT_W - 354f)
        val pHdr = listOf("ग्रह", "स्थिति / बल", "पूर्ण दृष्टि भाव", "लग्न अनुसार कार्यात्मक भूमिका", "स्वाभाविक स्वभाव")
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(colorGold))
        hx = MARGIN
        pHdr.forEachIndexed { i, h ->
            canvas.drawText(h, hx + 5f, y + 14.5f, textPaint(sansBold, 7.8f, Color.WHITE))
            hx += pW[i]
        }
        y += rowH

        ctx.chart.placements.forEachIndexed { idx, p ->
            val bg = if (idx % 2 == 1) colorTableAlt else colorCardBg
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rowH), strokePaint(colorBorder, 0.5f))

            val house = KundliVedicAnalysis.houseBetween(ctx.chart.lagnaRashiIndex, p.rashiIndex)
            val dig = KundliVedicAnalysis.dignityLabel(p.id, p.rashiIndex)
            val asp = KundliVedicAnalysis.aspectsFromHouse(p.id, house).joinToString(", ") { toDevanagariDigits(it) }
            val role = KundliVedicAnalysis.functionalRoleForLagna(p.id, ctx.chart.lagnaRashiIndex)
            val nature = when (p.id) {
                "jupiter", "venus" -> "नैसर्गिक शुभ"
                "moon", "mercury" -> "साहचर्य अनुसार"
                "rahu", "ketu" -> "छाया ग्रह"
                else -> "क्रूर / उग्र ग्रह"
            }

            val vals = listOf(p.nameHindi, dig, asp, role, nature)
            var cx = MARGIN
            vals.forEachIndexed { ci, cell ->
                val cCol = when {
                    dig == "उच्च" && ci == 1 -> colorGreen
                    dig == "नीच" && ci == 1 -> colorRed
                    role.startsWith("योगकारक") && ci == 3 -> colorGreen
                    else -> colorInk
                }
                canvas.drawText(cell.take(30), cx + 5f, y + 14.5f, textPaint(if (ci == 0) sansBold else sans, 7.3f, cCol))
                cx += pW[ci]
            }
            y += rowH
        }
        y += 16f

        drawBulletedSectionBox(
            canvas, y,
            "ग्रह बल एवं भाव विश्लेषण का मूल सूत्र",
            listOf(
                "केंद्र भाव (१, ४, ७, १०) जीवन के आधार स्तंभ (विष्णु स्थान) हैं तथा त्रिकोण भाव (१, ५, ९) भाग्य व धर्म के स्तंभ (लक्ष्मी स्थान) हैं।",
                "जो ग्रह एक केंद्र और एक त्रिकोण दोनों का स्वामी हो (जैसे कर्क/सिंह के लिए मंगल, वृष/तुला के लिए शनि, मकर/कुंभ के लिए शुक्र) वह 'योगकारक' बनकर अत्यंत शुभ फल देता है।",
                "ग्रहों की विशेष दृष्टि: मंगल (४, ७, ८), गुरु एवं राहु/केतु (५, ७, ९), शनि (३, ७, १०) तथा अन्य सभी ग्रह केवल ७वें भाव पर पूर्ण दृष्टि डालते हैं।",
            ),
            colorSaffron, colorParchment, sans, serifBold,
        )
    }

    fun drawPage5ManglikAnalysis(
        canvas: Canvas,
        ctx: PdfFullReportContext,
        sans: Typeface,
        sansBold: Typeface,
        serifBold: Typeface,
        genDate: String,
    ) {
        val chart = ctx.chart
        val analysis = ctx.analysis
        drawPageFrame(canvas, 5, genDate, sans, "मांगलिक दोष विश्लेषण")
        var y = drawPageHeaderBanner(
            canvas, MARGIN + 2f,
            "४. मांगलिक दोष पूर्ण विश्लेषण एवं पारंपरिक परिहार",
            "${chart.personName.ifBlank { "जन्म कुंडली" }}  •  लग्न: ${KundliMakerEngine.rashiNames[chart.lagnaRashiIndex]}  •  मंगल: ${analysis.marsRashiName} (${toDevanagariDigits(analysis.marsHouseFromLagna)}वाँ भाव)",
            serifBold, sans,
        )

        val (badgeColor, badgeBg) = when (analysis.severity) {
            ManglikSeverity.NONE, ManglikSeverity.CANCELLED -> colorGreen to colorGreenBg
            ManglikSeverity.PARTIAL -> colorAmber to colorAmberBg
            ManglikSeverity.FULL, ManglikSeverity.DOUBLE_TRIPLE -> colorRed to colorRedBg
        }

        val summaryLayout = makeStaticLayout(analysis.summaryText, sans, 9f, colorInk, (CONTENT_W - 24f).toInt(), 1.25f)
        val bannerH = 38f + summaryLayout.height + 10f
        val bannerRect = RectF(MARGIN, y, MARGIN + CONTENT_W, y + bannerH)
        canvas.drawRoundRect(bannerRect, 8f, 8f, fillPaint(badgeBg))
        canvas.drawRoundRect(bannerRect, 8f, 8f, strokePaint(badgeColor, 1.2f))
        canvas.drawText("मुख्य निष्कर्ष: ${analysis.severity.labelHindi}", MARGIN + 12f, y + 20f, textPaint(serifBold, 12.2f, badgeColor))
        drawStaticLayout(canvas, summaryLayout, MARGIN + 12f, y + 30f)
        y += bannerH + 16f

        canvas.drawText("त्रि-कुंडली परीक्षण (लग्न, चंद्र एवं शुक्र कुंडली से मंगल की स्थिति)", MARGIN, y + 10f, textPaint(serifBold, 10.6f, colorSaffron))
        y += 16f

        val cW = floatArrayOf(102f, 68f, 68f, CONTENT_W - 238f)
        canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + 22f), fillPaint(colorSaffron))
        var hx = MARGIN
        listOf("आधार कुंडली", "आधार राशि", "मंगल भाव", "स्थिति एवं टिप्पणी").forEachIndexed { i, title ->
            canvas.drawText(title, hx + 6f, y + 14.5f, textPaint(sansBold, 8.1f, Color.WHITE))
            hx += cW[i]
        }
        y += 22f

        analysis.anchorChecks.forEachIndexed { idx, chk ->
            val noteLayout = makeStaticLayout(chk.statusNote, sans, 8f, colorInk, (cW[3] - 12f).toInt(), 1.2f)
            val rH = maxOf(28f, noteLayout.height + 12f)
            val bg = if (idx % 2 == 1) colorTableAlt else colorCardBg
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rH), fillPaint(bg))
            canvas.drawRect(RectF(MARGIN, y, MARGIN + CONTENT_W, y + rH), strokePaint(colorBorder, 0.5f))

            canvas.drawText(chk.anchorName, MARGIN + 6f, y + 16f, textPaint(sansBold, 8.1f, colorInk))
            canvas.drawText(chk.anchorRashi, MARGIN + cW[0] + 6f, y + 16f, textPaint(sans, 8.1f, colorInk))
            val statusLabel = if (chk.isDoshaHouse) "भाव ${toDevanagariDigits(chk.marsHouseFromAnchor)} (दोष)" else "भाव ${toDevanagariDigits(chk.marsHouseFromAnchor)} (मुक्त)"
            val sCol = if (chk.isDoshaHouse) (if (chk.isExtendedSecondOnly) colorAmber else colorRed) else colorGreen
            canvas.drawText(statusLabel, MARGIN + cW[0] + cW[1] + 6f, y + 16f, textPaint(sansBold, 7.9f, sCol))
            drawStaticLayout(canvas, noteLayout, MARGIN + cW[0] + cW[1] + cW[2] + 6f, y + 6f)
            y += rH
        }
        y += 16f

        if (analysis.cancellations.isNotEmpty() && y < PAGE_HEIGHT - 210f) {
            y = drawBulletedSectionBox(canvas, y, "मांगलिक दोष परिहार (भंग) संकेत", analysis.cancellations, colorGreen, colorGreenBg, sans, serifBold) + 14f
        }
        if (y < PAGE_HEIGHT - 160f) {
            y = drawBulletedSectionBox(canvas, y, "भाव प्रभाव विश्लेषण", analysis.impactPoints, colorSaffron, colorParchment, sans, serifBold) + 14f
        }
        if (y < PAGE_HEIGHT - 120f) {
            y = drawBulletedSectionBox(canvas, y, "पारंपरिक शांति एवं कल्याणकारी उपाय", analysis.remedies, colorGold, colorCardBg, sans, serifBold) + 14f
        }

        val discLayout = makeStaticLayout("महत्वपूर्ण शास्त्रीय परामर्श: ${analysis.disclaimer}", sans, 7.8f, colorMuted, (CONTENT_W - 22f).toInt(), 1.24f)
        val discH = discLayout.height + 16f
        val discTop = minOf(y + 4f, PAGE_HEIGHT - 44f - discH)
        canvas.drawRoundRect(RectF(MARGIN, discTop, MARGIN + CONTENT_W, discTop + discH), 6f, 6f, fillPaint(colorTableAlt))
        canvas.drawRoundRect(RectF(MARGIN, discTop, MARGIN + CONTENT_W, discTop + discH), 6f, 6f, strokePaint(colorBorder, 0.7f))
        drawStaticLayout(canvas, discLayout, MARGIN + 11f, discTop + 8f)
    }
}
