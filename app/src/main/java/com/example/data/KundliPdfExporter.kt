package com.example.data

import android.content.Context
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.PdfTheme.PAGE_HEIGHT
import com.example.data.PdfTheme.PAGE_WIDTH
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a print-ready, ornate 20-page A4 Devanagari Vedic Janam Kundli Grantha PDF:
 *  - Page 1: Cover page with sacred mandala emblem, native birth details & 20-page TOC
 *  - Page 2: North & South Indian Lagna charts, Panchanga (Ishtakaal/Bhayat/Bhabhog) & Graha Spashta
 *  - Page 3: Chandra Kundali & Navamsa (D-9) charts + Vargottama comparison table
 *  - Page 4: 12-House summary table & planetary dignity/functional role/aspect table
 *  - Page 5: Complete Manglik Dosha analysis, 3-chart check, Parihara & remedies
 *  - Pages 6–14: 9 dedicated Navagraha pages (personalized Phaladesh, Shubh/Ashubh, Shanti, Ratna, Mantra)
 *  - Page 15: 12 Classical Yogas & Doshas automated evaluation
 *  - Page 16: Full 120-year Vimshottari Mahadasha visual timeline & active period analysis
 *  - Pages 17–18: Complete chronological Antardasha (Bhukti) tables for all 9 Mahadashas + active insight
 *  - Page 19: Real-time Gochar (Transit) calculator, Sade Sati, Guru Bala, Vedha table & transit chart
 *  - Page 20: Synthesized Life-Area forecasts, weekly simple Upaya table & astrologer closing seal
 */
object KundliPdfExporter {

    private val navagrahaPageOrder: List<String> = listOf(
        "sun", "moon", "mars", "mercury", "jupiter", "venus", "saturn", "rahu", "ketu",
    )

    fun suggestedFileName(chart: CustomKundliChart): String {
        val clean = chart.personName
            .replace(Regex("[^a-zA-Z0-9\\u0900-\\u097F]+"), "_")
            .trim('_')
            .take(26)
            .ifBlank { "Janam_Kundli" }
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        return "Kundli_20Page_${clean}_$stamp.pdf"
    }

    /**
     * Writes the formatted 20-page PDF to any OutputStream (e.g., from CreateDocument SAF picker).
     */
    fun exportToStream(
        context: Context,
        chart: CustomKundliChart,
        analysis: ManglikAnalysis,
        outputStream: OutputStream,
        birthYear: Int? = null,
        birthMonth: Int? = null,
        birthDay: Int? = null,
        city: WorldCity = WorldCitiesData.allCities.first(),
    ) {
        val pdf = buildDocument(context, chart, analysis, birthYear, birthMonth, birthDay, city)
        try {
            pdf.writeTo(outputStream)
            outputStream.flush()
        } finally {
            pdf.close()
        }
    }

    /**
     * Writes the formatted 20-page PDF to cacheDir/exports/ and returns a shareable FileProvider URI.
     */
    fun exportToCacheUri(
        context: Context,
        chart: CustomKundliChart,
        analysis: ManglikAnalysis,
        birthYear: Int? = null,
        birthMonth: Int? = null,
        birthDay: Int? = null,
        city: WorldCity = WorldCitiesData.allCities.first(),
    ): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportDir, "kundli_20page_report.pdf")
        FileOutputStream(pdfFile).use { fos ->
            exportToStream(context, chart, analysis, fos, birthYear, birthMonth, birthDay, city)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile,
        )
    }

    private fun buildDocument(
        context: Context,
        chart: CustomKundliChart,
        analysis: ManglikAnalysis,
        birthYear: Int?,
        birthMonth: Int?,
        birthDay: Int?,
        city: WorldCity,
    ): PdfDocument {
        val sansBase = ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) ?: Typeface.DEFAULT
        val serifBase = ResourcesCompat.getFont(context, R.font.noto_serif_devanagari) ?: Typeface.SERIF
        val sansBold = Typeface.create(sansBase, Typeface.BOLD)
        val serifBold = Typeface.create(serifBase, Typeface.BOLD)
        val genDate = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())

        val ctx = KundliVedicAnalysis.buildFullContext(
            chart = chart,
            analysis = analysis,
            birthYear = birthYear,
            birthMonth = birthMonth,
            birthDay = birthDay,
            city = city,
        )

        val doc = PdfDocument()

        fun renderPage(pageNumber: Int, block: (android.graphics.Canvas) -> Unit) {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = doc.startPage(info)
            block(page.canvas)
            doc.finishPage(page)
        }

        // Page 1: Title Cover & Table of Contents
        renderPage(1) { KundliPdfPagesPart1.drawPage1Cover(it, ctx, sansBase, sansBold, serifBold, genDate) }
        // Page 2: Lagna Charts, Panchanga & Graha Spashta
        renderPage(2) { KundliPdfPagesPart1.drawPage2LagnaAndSpashta(it, ctx, sansBase, sansBold, serifBold, genDate) }
        // Page 3: Chandra & Navamsa (D-9) Charts & Vargottama
        renderPage(3) { KundliPdfPagesPart1.drawPage3ChandraAndNavamsa(it, ctx, sansBase, sansBold, serifBold, genDate) }
        // Page 4: 12-House Summary & Planetary Functional Role
        renderPage(4) { KundliPdfPagesPart1.drawPage4HousesAndStrength(it, ctx, sansBase, sansBold, serifBold, genDate) }
        // Page 5: Manglik Dosha Analysis & Remedies
        renderPage(5) { KundliPdfPagesPart1.drawPage5ManglikAnalysis(it, ctx, sansBase, sansBold, serifBold, genDate) }

        // Pages 6–14: 9 Dedicated Navagraha Pages
        navagrahaPageOrder.forEachIndexed { idx, planetId ->
            renderPage(6 + idx) {
                KundliPdfPagesPart2.drawGrahaDetailPage(
                    canvas = it,
                    pageNum = 6 + idx,
                    planetId = planetId,
                    ctx = ctx,
                    sans = sansBase,
                    sansBold = sansBold,
                    serifBold = serifBold,
                    genDate = genDate,
                )
            }
        }

        // Page 15: 12 Classical Yogas & Doshas
        renderPage(15) { KundliPdfPagesPart2.drawPage15YogasAndDoshas(it, ctx, sansBase, sansBold, serifBold, genDate) }

        // Page 16: Full 120-Year Vimshottari Mahadasha Timeline
        renderPage(16) { KundliPdfPagesPart3.drawPage16MahadashaTimeline(it, ctx, sansBase, sansBold, serifBold, genDate) }

        // Page 17: Antardasha Tables — Part 1 (First 5 Mahadashas)
        renderPage(17) {
            KundliPdfPagesPart3.drawAntardashaPage(
                canvas = it,
                pageNum = 17,
                ctx = ctx,
                mahaSlice = ctx.dashaTimeline.take(5),
                partTitle = "७. अंतर्दशा (भुक्ति) सारणियाँ — भाग १ (प्रथम ५ महादशाएँ)",
                showCurrentInsight = false,
                sans = sansBase,
                sansBold = sansBold,
                serifBold = serifBold,
                genDate = genDate,
            )
        }

        // Page 18: Antardasha Tables — Part 2 (Remaining 4 Mahadashas + Active Insight)
        renderPage(18) {
            KundliPdfPagesPart3.drawAntardashaPage(
                canvas = it,
                pageNum = 18,
                ctx = ctx,
                mahaSlice = ctx.dashaTimeline.drop(5),
                partTitle = "७. अंतर्दशा (भुक्ति) सारणियाँ — भाग २ (अंतिम ४ महादशाएँ)",
                showCurrentInsight = true,
                sans = sansBase,
                sansBold = sansBold,
                serifBold = serifBold,
                genDate = genDate,
            )
        }

        // Page 19: Real-time Gochar (Transit) Analysis + Chart
        renderPage(19) { KundliPdfPagesPart3.drawPage19Gochar(it, ctx, sansBase, sansBold, serifBold, genDate) }

        // Page 20: Life-Area Forecasts, Weekly Upaya & Grand Closing Seal
        renderPage(20) { KundliPdfPagesPart3.drawPage20ConclusionAndSeal(it, ctx, sansBase, sansBold, serifBold, genDate) }

        return doc
    }
}
