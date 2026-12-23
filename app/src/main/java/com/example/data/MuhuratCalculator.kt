package com.example.data

import java.util.Calendar
import java.util.Locale
import kotlin.math.floor

enum class MuhuratType(
    val id: String,
    val titleHindi: String,
    val subtitleHindi: String,
    val favoredVaras: Set<Int>, // Calendar.SUNDAY=1 .. Calendar.SATURDAY=7
    val avoidedVaras: Set<Int>,
    val favoredNakshatras: Set<Int>, // 0=Ashwini .. 26=Revati
    val favoredTithis: Set<Int>, // 1..15 (day number within paksha)
    val avoidKrishnaChaturdashiToAmavasya: Boolean,
    val classicalNote: String,
) {
    VIVAHA(
        id = "vivaha",
        titleHindi = "विवाह",
        subtitleHindi = "परिणय सूत्र एवं पाणिग्रहण",
        favoredVaras = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
        avoidedVaras = setOf(Calendar.TUESDAY, Calendar.SATURDAY),
        // Rohini(3), Mrigashira(4), Magha(9), U.Phalguni(11), Hasta(12), Swati(14), Anuradha(16), Mula(18), U.Ashadha(20), U.Bhadra(25), Revati(26)
        favoredNakshatras = setOf(3, 4, 9, 11, 12, 14, 16, 18, 20, 25, 26),
        favoredTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "गुरु–शुक्र अस्त काल, मलमास, चातुर्मास एवं दोनों पक्षों की तारा/चन्द्र शुद्धि का भी विचार अनिवार्य है।",
    ),
    GRIHA_PRAVESH(
        id = "griha_pravesh",
        titleHindi = "गृह प्रवेश",
        subtitleHindi = "नूतन गृह पूजन एवं वास्तु शांति",
        favoredVaras = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
        avoidedVaras = setOf(Calendar.SUNDAY, Calendar.TUESDAY),
        // Rohini(3), Mrigashira(4), U.Phalguni(11), Chitra(13), Anuradha(16), U.Ashadha(20), Dhanishtha(22), Shatabhisha(23), U.Bhadra(25), Revati(26)
        favoredNakshatras = setOf(3, 4, 11, 13, 16, 20, 22, 23, 25, 26),
        favoredTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "स्थिर लग्न (वृष, सिंह, वृश्चिक, कुंभ), कलश स्थापना एवं शुक्ल पक्ष गृह प्रवेश हेतु विशेष श्रेष्ठ माने जाते हैं।",
    ),
    UPNAYAN(
        id = "upnayan",
        titleHindi = "उपनयन",
        subtitleHindi = "यज्ञोपवीत एवं ब्रह्मचर्य संस्कार",
        favoredVaras = setOf(Calendar.SUNDAY, Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
        avoidedVaras = setOf(Calendar.TUESDAY, Calendar.SATURDAY),
        // Ashwini(0), Rohini(3), Mrigashira(4), Punarvasu(6), Pushya(7), U.Phalguni(11), Hasta(12), Chitra(13), Swati(14), Anuradha(16), Shravana(21), Dhanishtha(22), U.Bhadra(25), Revati(26)
        favoredNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 21, 22, 25, 26),
        favoredTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "उत्तरायण काल, शुक्ल पक्ष तथा गुरु/सूर्य बल की पुष्टि उपनयन हेतु शास्त्रीय रूप से आवश्यक मानी जाती है।",
    ),
    SHILANYAS(
        id = "shilanyas",
        titleHindi = "शिलान्यास",
        subtitleHindi = "भूमि पूजन एवं नींव निर्माण आरंभ",
        favoredVaras = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY),
        avoidedVaras = setOf(Calendar.TUESDAY),
        // Rohini(3), Mrigashira(4), Pushya(7), U.Phalguni(11), Hasta(12), Chitra(13), Anuradha(16), U.Ashadha(20), Shravana(21), Dhanishtha(22), U.Bhadra(25), Revati(26)
        favoredNakshatras = setOf(3, 4, 7, 11, 12, 13, 16, 20, 21, 22, 25, 26),
        favoredTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "भद्रा, रिक्ता तिथि (४, ९, १४) एवं राहु मुख दिशा का त्याग कर स्थिर लग्न में नींव पूजन शुभ होता है।",
    ),
    VAHAN_KHARID(
        id = "vahan_kharid",
        titleHindi = "वाहन खरीद",
        subtitleHindi = "नया वाहन क्रय एवं प्रथम पूजा",
        favoredVaras = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
        avoidedVaras = setOf(Calendar.TUESDAY, Calendar.SATURDAY),
        // Ashwini(0), Rohini(3), Mrigashira(4), Punarvasu(6), Pushya(7), Hasta(12), Chitra(13), Swati(14), Anuradha(16), Shravana(21), Dhanishtha(22), Shatabhisha(23), Revati(26)
        favoredNakshatras = setOf(0, 3, 4, 6, 7, 12, 13, 14, 16, 21, 22, 23, 26),
        favoredTithis = setOf(1, 2, 3, 5, 6, 7, 8, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "चर/लघु संज्ञक नक्षत्र (अश्विनी, पुनर्वसु, पुष्य, हस्त, स्वाति, श्रवण, रेवती) वाहन खरीदने हेतु सर्वोत्तम हैं।",
    ),
    NAMKARAN(
        id = "namkaran",
        titleHindi = "नामकरण",
        subtitleHindi = "शिशु नामकरण संस्कार",
        favoredVaras = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
        avoidedVaras = setOf(Calendar.TUESDAY, Calendar.SATURDAY),
        // Ashwini(0), Rohini(3), Mrigashira(4), Punarvasu(6), Pushya(7), U.Phalguni(11), Hasta(12), Chitra(13), Swati(14), Anuradha(16), U.Ashadha(20), Shravana(21), Dhanishtha(22), Shatabhisha(23), U.Bhadra(25), Revati(26)
        favoredNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 20, 21, 22, 23, 25, 26),
        favoredTithis = setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13),
        avoidKrishnaChaturdashiToAmavasya = true,
        classicalNote = "परंपरा अनुसार जन्म से ११वें, १२वें या १०१वें दिन शुभ वार–नक्षत्र में चंद्र शुद्धि देखकर नामकरण करें।",
    ),
}

enum class ChoghadiyaQuality(val labelHindi: String, val isAuspicious: Boolean) {
    AMRIT("अमृत (सर्वोत्तम)", true),
    SHUBH("शुभ (उत्तम)", true),
    LABH("लाभ (शुभ)", true),
    CHAR("चल (सामान्य शुभ)", true),
    UDVEG("उद्वेग (अशुभ)", false),
    KAAL("काल (अशुभ)", false),
    ROG("रोग (अशुभ)", false),
}

data class TimeSlotWindow(
    val title: String,
    val startTime: String,
    val endTime: String,
    val qualityLabel: String,
    val isAuspicious: Boolean,
    val overlapsRahuKaal: Boolean = false,
)

data class DailyPanchangSnapshot(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val dayOfWeek: Int, // Calendar.SUNDAY..SATURDAY
    val weekdayHindi: String,
    val dateLabel: String,
    val pakshaHindi: String,
    val tithiNumberInPaksha: Int, // 1..15
    val tithiName: String,
    val tithiEndTime: String,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val nakshatraLord: String,
    val nakshatraEndTime: String,
    val yogaIndex: Int,
    val yogaName: String,
    val karanaName: String,
    val hasBhadra: Boolean,
    val moonRashiName: String,
    val sunRashiName: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val abhijitWindow: TimeSlotWindow?,
    val rahuKaalWindow: TimeSlotWindow,
    val yamagandaWindow: TimeSlotWindow,
    val gulikaWindow: TimeSlotWindow,
    val dayChoghadiya: List<TimeSlotWindow>,
)

enum class MuhuratGrade(val labelHindi: String) {
    UTTAM("अति उत्तम"),
    SHUBH("शुभ"),
    MADHYAM("मध्यम"),
    AVOID("वर्जित"),
}

data class MuhuratCandidate(
    val panchang: DailyPanchangSnapshot,
    val type: MuhuratType,
    val score: Int, // 0..100
    val grade: MuhuratGrade,
    val reasons: List<String>,
    val cautions: List<String>,
    val bestWindows: List<TimeSlotWindow>,
)

object MuhuratCalculator {

    private val weekdayNames = mapOf(
        Calendar.SUNDAY to "रविवार",
        Calendar.MONDAY to "सोमवार",
        Calendar.TUESDAY to "मंगलवार",
        Calendar.WEDNESDAY to "बुधवार",
        Calendar.THURSDAY to "गुरुवार",
        Calendar.FRIDAY to "शुक्रवार",
        Calendar.SATURDAY to "शनिवार",
    )

    private val monthNamesHindi = listOf(
        "जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर",
    )

    private val shuklaTithis = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा",
    )

    private val krishnaTithis = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "अमावस्या",
    )

    private val yogaNames = listOf(
        "विष्कम्भ", "प्रीति", "आयुष्मान", "सौभाग्य", "शोभन", "अतिगण्ड", "सुकर्मा", "धृति", "शूल",
        "गण्ड", "वृद्धि", "ध्रुव", "व्याघात", "हर्षण", "वज्र", "सिद्धि", "व्यतीपात", "वरीयान",
        "परिघ", "शिव", "सिद्ध", "साध्य", "शुभ", "शुक्ल", "ब्रह्म", "ऐन्द्र", "वैधृति",
    )

    private val nakshatraLords = listOf("केतु", "शुक्र", "सूर्य", "चंद्र", "मंगल", "राहु", "गुरु", "शनि", "बुध")

    private val inauspiciousYogas = setOf(0, 5, 8, 9, 12, 14, 16, 18, 26)
    private val riktaTithis = setOf(4, 9, 14)

    // 7 repeating Karanas (starting from Bava at half-tithi #1)
    private val movableKaranas = listOf("बव", "बालव", "कौलव", "तैतिल", "गरज", "वणिज", "विष्टि (भद्रा)")

    // Rahu Kaal 1-based segment index out of 8 daytime segments (Sun..Sat)
    private val rahuKaalSegment = mapOf(
        Calendar.SUNDAY to 8,
        Calendar.MONDAY to 2,
        Calendar.TUESDAY to 7,
        Calendar.WEDNESDAY to 5,
        Calendar.THURSDAY to 6,
        Calendar.FRIDAY to 4,
        Calendar.SATURDAY to 3,
    )

    private val yamagandaSegment = mapOf(
        Calendar.SUNDAY to 5,
        Calendar.MONDAY to 4,
        Calendar.TUESDAY to 3,
        Calendar.WEDNESDAY to 2,
        Calendar.THURSDAY to 1,
        Calendar.FRIDAY to 7,
        Calendar.SATURDAY to 6,
    )

    private val gulikaSegment = mapOf(
        Calendar.SUNDAY to 7,
        Calendar.MONDAY to 6,
        Calendar.TUESDAY to 5,
        Calendar.WEDNESDAY to 4,
        Calendar.THURSDAY to 3,
        Calendar.FRIDAY to 2,
        Calendar.SATURDAY to 1,
    )

    // Classic day Choghadiya repeating sequence starting index per weekday
    private val choghadiyaCycle = listOf(
        ChoghadiyaQuality.UDVEG,
        ChoghadiyaQuality.CHAR,
        ChoghadiyaQuality.LABH,
        ChoghadiyaQuality.AMRIT,
        ChoghadiyaQuality.KAAL,
        ChoghadiyaQuality.SHUBH,
        ChoghadiyaQuality.ROG,
    )

    private val choghadiyaStartOffset = mapOf(
        Calendar.SUNDAY to 0,    // Udveg
        Calendar.MONDAY to 3,    // Amrit
        Calendar.TUESDAY to 6,   // Rog
        Calendar.WEDNESDAY to 2, // Labh
        Calendar.THURSDAY to 5,  // Shubh
        Calendar.FRIDAY to 1,    // Char
        Calendar.SATURDAY to 4,  // Kaal
    )

    private fun mod360(deg: Double): Double {
        val r = deg % 360.0
        return if (r < 0.0) r + 360.0 else r
    }

    private fun signedDiff(a: Double, b: Double): Double {
        var d = (a - b) % 360.0
        if (d > 180.0) d -= 360.0
        if (d <= -180.0) d += 360.0
        return d
    }

    private fun karanaNameFor(halfTithiIdx: Int): String = when (halfTithiIdx) {
        0 -> "किंस्तुघ्न"
        57 -> "शकुनि"
        58 -> "चतुष्पाद"
        59 -> "नाग"
        else -> movableKaranas[(halfTithiIdx - 1) % 7]
    }

    private fun findCrossingTimeLabel(
        startJd: Double,
        utcOffsetHours: Double,
        targetDeg: Double,
        valueAtJd: (Double) -> Double,
        maxLookaheadHours: Double = 30.0,
    ): String {
        val stepHours = 2.0
        var prevJd = startJd
        var prevVal = signedDiff(valueAtJd(prevJd), targetDeg)
        var t = stepHours
        while (t <= maxLookaheadHours) {
            val curJd = startJd + t / 24.0
            val curVal = signedDiff(valueAtJd(curJd), targetDeg)
            if (prevVal <= 0.0 && curVal >= 0.0) {
                var lo = prevJd
                var hi = curJd
                repeat(18) {
                    val mid = (lo + hi) * 0.5
                    if (signedDiff(valueAtJd(mid), targetDeg) < 0.0) lo = mid else hi = mid
                }
                val endJd = (lo + hi) * 0.5
                val hoursFromMidnight = (endJd - startJd) * 24.0 + 0.0 // relative offset from sunrise
                return formatRelativeTime(startJd, endJd, utcOffsetHours)
            }
            prevJd = curJd
            prevVal = curVal
            t += stepHours
        }
        return "अगले दिन तक"
    }

    private fun formatRelativeTime(sunriseJd: Double, targetJd: Double, utcOffsetHours: Double): String {
        // Fractional UT day -> local clock hours
        val localJd = targetJd + utcOffsetHours / 24.0
        val dayStart = floor(localJd - 0.5) + 0.5
        val clockHours = (localJd - dayStart) * 24.0
        val hhmm = KundliMakerEngine.formatHoursHHMM(clockHours)
        val sunriseLocalDay = floor((sunriseJd + utcOffsetHours / 24.0) - 0.5)
        val targetLocalDay = floor(localJd - 0.5)
        return if (targetLocalDay > sunriseLocalDay) "$hhmm (रात्रि/कल)" else hhmm
    }

    fun computeDailyPanchang(year: Int, month: Int, day: Int, city: WorldCity): DailyPanchangSnapshot {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val weekdayHindi = weekdayNames[dayOfWeek] ?: "रविवार"
        val dateLabel = "$day ${monthNamesHindi[(month - 1).coerceIn(0, 11)]} $year"

        val (sunriseHrs, sunsetHrs) = KundliMakerEngine.computeLocalSunTimes(year, month, day, city)
        val sunriseJd = KundliMakerEngine.julianDay(year, month, day, sunriseHrs - city.utcOffsetHours)

        val sunSid = KundliMakerEngine.siderealSunDeg(sunriseJd)
        val moonSid = KundliMakerEngine.siderealMoonDeg(sunriseJd)
        val diff = mod360(moonSid - sunSid)
        val sum = mod360(moonSid + sunSid)

        val tithiIdx = floor(diff / 12.0).toInt().coerceIn(0, 29)
        val isShukla = tithiIdx < 15
        val tithiInPaksha = (tithiIdx % 15) + 1
        val pakshaHindi = if (isShukla) "शुक्ल पक्ष" else "कृष्ण पक्ष"
        val tithiName = if (isShukla) shuklaTithis[tithiIdx] else krishnaTithis[tithiIdx - 15]
        val nextTithiDeg = ((tithiIdx + 1) % 30) * 12.0
        val tithiEndTime = findCrossingTimeLabel(
            startJd = sunriseJd,
            utcOffsetHours = city.utcOffsetHours,
            targetDeg = nextTithiDeg,
            valueAtJd = { j -> mod360(KundliMakerEngine.siderealMoonDeg(j) - KundliMakerEngine.siderealSunDeg(j)) },
        )

        val nakSpan = 360.0 / 27.0
        val nakIdx = floor(moonSid / nakSpan).toInt().coerceIn(0, 26)
        val nakInfo = AshtakootaMilanCalculator.all27Nakshatras[nakIdx]
        val nextNakDeg = mod360((nakIdx + 1) * nakSpan)
        val nakEndTime = findCrossingTimeLabel(
            startJd = sunriseJd,
            utcOffsetHours = city.utcOffsetHours,
            targetDeg = nextNakDeg,
            valueAtJd = { j -> KundliMakerEngine.siderealMoonDeg(j) },
        )

        val yogaIdx = floor(sum / nakSpan).toInt().coerceIn(0, 26)
        val yogaName = yogaNames[yogaIdx]

        val halfTithiIdx = floor(diff / 6.0).toInt().coerceIn(0, 59)
        val karanaName = karanaNameFor(halfTithiIdx)
        val hasBhadra = karanaName.contains("विष्टि") || karanaName.contains("भद्रा")

        val moonRashiName = AshtakootaMilanCalculator.rashiNames[floor(moonSid / 30.0).toInt().coerceIn(0, 11)]
        val sunRashiName = AshtakootaMilanCalculator.rashiNames[floor(sunSid / 30.0).toInt().coerceIn(0, 11)]

        val dayLenHrs = (sunsetHrs - sunriseHrs).let { if (it <= 0) it + 24.0 else it }
        val segLen = dayLenHrs / 8.0

        fun segmentWindow(title: String, seg1Based: Int, quality: String, isGood: Boolean): TimeSlotWindow {
            val s = sunriseHrs + (seg1Based - 1) * segLen
            val e = s + segLen
            return TimeSlotWindow(
                title = title,
                startTime = KundliMakerEngine.formatHoursHHMM(s),
                endTime = KundliMakerEngine.formatHoursHHMM(e),
                qualityLabel = quality,
                isAuspicious = isGood,
            )
        }

        val rahuSeg = rahuKaalSegment[dayOfWeek] ?: 8
        val yamaSeg = yamagandaSegment[dayOfWeek] ?: 5
        val gulikaSeg = gulikaSegment[dayOfWeek] ?: 7
        val rahuStart = sunriseHrs + (rahuSeg - 1) * segLen
        val rahuEnd = rahuStart + segLen

        val rahuWindow = segmentWindow("राहु काल", rahuSeg, "वर्जित समय", false)
        val yamaWindow = segmentWindow("यमगण्ड काल", yamaSeg, "अशुभ समय", false)
        val gulikaWindow = segmentWindow("गुलिक काल", gulikaSeg, "शुभ कार्य हेतु बचें", false)

        // Abhijit Muhurat = 8th of 15 muhurtas in daytime (traditionally skipped on Wednesday)
        val muhurtaLen = dayLenHrs / 15.0
        val abhijitStart = sunriseHrs + 7.0 * muhurtaLen
        val abhijitEnd = abhijitStart + muhurtaLen
        val abhijitOverlapsRahu = abhijitStart < rahuEnd && abhijitEnd > rahuStart
        val abhijitWindow = if (dayOfWeek == Calendar.WEDNESDAY) {
            null
        } else {
            TimeSlotWindow(
                title = "अभिजित मुहूर्त",
                startTime = KundliMakerEngine.formatHoursHHMM(abhijitStart),
                endTime = KundliMakerEngine.formatHoursHHMM(abhijitEnd),
                qualityLabel = if (abhijitOverlapsRahu) "राहुकाल स्पर्श" else "सर्वोत्तम सिद्ध मुहूर्त",
                isAuspicious = !abhijitOverlapsRahu,
                overlapsRahuKaal = abhijitOverlapsRahu,
            )
        }

        val startOff = choghadiyaStartOffset[dayOfWeek] ?: 0
        val choghadiyas = (0 until 8).map { i ->
            val q = choghadiyaCycle[(startOff + i) % 7]
            val s = sunriseHrs + i * segLen
            val e = s + segLen
            val overlapsRahu = (i + 1) == rahuSeg
            TimeSlotWindow(
                title = q.labelHindi.substringBefore(" "),
                startTime = KundliMakerEngine.formatHoursHHMM(s),
                endTime = KundliMakerEngine.formatHoursHHMM(e),
                qualityLabel = if (overlapsRahu && q.isAuspicious) "राहुकाल में (सावधानी)" else q.labelHindi,
                isAuspicious = q.isAuspicious && !overlapsRahu,
                overlapsRahuKaal = overlapsRahu,
            )
        }

        return DailyPanchangSnapshot(
            year = year,
            month = month,
            day = day,
            dayOfWeek = dayOfWeek,
            weekdayHindi = weekdayHindi,
            dateLabel = dateLabel,
            pakshaHindi = pakshaHindi,
            tithiNumberInPaksha = tithiInPaksha,
            tithiName = tithiName,
            tithiEndTime = tithiEndTime,
            nakshatraIndex = nakIdx,
            nakshatraName = nakInfo.nameHindi,
            nakshatraLord = nakshatraLords[nakIdx % 9],
            nakshatraEndTime = nakEndTime,
            yogaIndex = yogaIdx,
            yogaName = yogaName,
            karanaName = karanaName,
            hasBhadra = hasBhadra,
            moonRashiName = moonRashiName,
            sunRashiName = sunRashiName,
            sunriseTime = KundliMakerEngine.formatHoursHHMM(sunriseHrs),
            sunsetTime = KundliMakerEngine.formatHoursHHMM(sunsetHrs),
            abhijitWindow = abhijitWindow,
            rahuKaalWindow = rahuWindow,
            yamagandaWindow = yamaWindow,
            gulikaWindow = gulikaWindow,
            dayChoghadiya = choghadiyas,
        )
    }

    fun evaluateMuhurat(p: DailyPanchangSnapshot, type: MuhuratType): MuhuratCandidate {
        var score = 50
        val reasons = mutableListOf<String>()
        val cautions = mutableListOf<String>()

        // 1. Nakshatra evaluation (highest classical weight)
        if (p.nakshatraIndex in type.favoredNakshatras) {
            score += 26
            reasons.add("${p.nakshatraName} नक्षत्र ${type.titleHindi} हेतु शास्त्रीय रूप से श्रेष्ठ है।")
        } else {
            score -= 18
            cautions.add("${p.nakshatraName} नक्षत्र ${type.titleHindi} के प्रमुख शुभ नक्षत्रों में नहीं है।")
        }

        // 2. Vara (Weekday) evaluation
        when (p.dayOfWeek) {
            in type.favoredVaras -> {
                score += 14
                reasons.add("${p.weekdayHindi} शुभ वार के रूप में अनुकूल है।")
            }
            in type.avoidedVaras -> {
                score -= 18
                cautions.add("${p.weekdayHindi} ${type.titleHindi} हेतु प्रायः वर्जित माना जाता है।")
            }
            else -> {
                score += 4
                reasons.add("${p.weekdayHindi} मध्यम रूप से स्वीकार्य है।")
            }
        }

        // 3. Tithi evaluation
        val isAmavasya = p.pakshaHindi == "कृष्ण पक्ष" && p.tithiNumberInPaksha == 15
        val isKrishna14 = p.pakshaHindi == "कृष्ण पक्ष" && p.tithiNumberInPaksha == 14
        when {
            type.avoidKrishnaChaturdashiToAmavasya && (isAmavasya || isKrishna14) -> {
                score -= 35
                cautions.add("${p.pakshaHindi} ${p.tithiName} शुभ संस्कारों हेतु वर्जित है।")
            }
            p.tithiNumberInPaksha in riktaTithis -> {
                score -= 22
                cautions.add("रिक्ता तिथि (${p.tithiName}) का पारंपरिक रूप से त्याग किया जाता है।")
            }
            p.tithiNumberInPaksha in type.favoredTithis -> {
                score += 14
                reasons.add("${p.pakshaHindi} ${p.tithiName} तिथि उत्तम मानी जाती है।")
            }
            else -> {
                score += 2
            }
        }

        // Bonus for Shukla Paksha on Griha Pravesh / Upnayan / Vivaha
        if (p.pakshaHindi == "शुक्ल पक्ष" && type in setOf(MuhuratType.GRIHA_PRAVESH, MuhuratType.UPNAYAN, MuhuratType.VIVAHA)) {
            score += 6
            reasons.add("शुक्ल पक्ष की वृद्धिमान चंद्र कला विशेष शुभदायी है।")
        }

        // 4. Yoga & Bhadra Karana check
        if (p.yogaIndex in inauspiciousYogas) {
            score -= 12
            cautions.add("${p.yogaName} योग में शुभ कार्य प्रारंभ करने से पूर्व सावधानी बरतें।")
        } else {
            score += 5
            reasons.add("${p.yogaName} योग अनुकूल है।")
        }

        if (p.hasBhadra) {
            score -= 18
            cautions.add("प्रातःकाल विष्टि (भद्रा) करण है — भद्रा समाप्त होने के बाद ही संकल्प लें।")
        }

        // Best auspicious windows (Abhijit + Rahu-free Amrit/Shubh/Labh Choghadiya)
        val bestWindows = buildList {
            p.abhijitWindow?.takeIf { it.isAuspicious }?.let { add(it) }
            addAll(p.dayChoghadiya.filter { it.isAuspicious && it.title in setOf("अमृत", "शुभ", "लाभ") })
            if (isEmpty()) {
                addAll(p.dayChoghadiya.filter { it.isAuspicious })
            }
        }.distinctBy { "${it.startTime}-${it.endTime}" }.take(4)

        val clampedScore = score.coerceIn(0, 100)
        val grade = when {
            clampedScore >= 82 -> MuhuratGrade.UTTAM
            clampedScore >= 66 -> MuhuratGrade.SHUBH
            clampedScore >= 48 -> MuhuratGrade.MADHYAM
            else -> MuhuratGrade.AVOID
        }

        return MuhuratCandidate(
            panchang = p,
            type = type,
            score = clampedScore,
            grade = grade,
            reasons = reasons,
            cautions = cautions,
            bestWindows = bestWindows,
        )
    }

    /**
     * Scans [daysAhead] days starting from [startCal] and returns evaluated Muhurat candidates
     * filtered to auspicious/usable dates (or all if [includeAvoid] is true).
     */
    fun findUpcomingMuhurats(
        type: MuhuratType,
        city: WorldCity,
        daysAhead: Int = 45,
        startCal: Calendar = Calendar.getInstance(),
        includeAvoid: Boolean = false,
    ): List<MuhuratCandidate> {
        val results = mutableListOf<MuhuratCandidate>()
        val cursor = (startCal.clone() as Calendar)
        repeat(daysAhead.coerceIn(1, 120)) {
            val y = cursor.get(Calendar.YEAR)
            val m = cursor.get(Calendar.MONTH) + 1
            val d = cursor.get(Calendar.DAY_OF_MONTH)
            val panchang = computeDailyPanchang(y, m, d, city)
            val candidate = evaluateMuhurat(panchang, type)
            if (includeAvoid || candidate.grade != MuhuratGrade.AVOID) {
                results.add(candidate)
            }
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }
        return results
    }

    fun formatShareableMuhurat(candidate: MuhuratCandidate, city: WorldCity): String {
        val p = candidate.panchang
        return buildString {
            appendLine("॥ Mahadev jyotish kender — शुभ मुहूर्त पत्रिका ॥")
            appendLine("ज्योतिषाचार्य: पं. नागिंदर शर्मा | संपर्क: 7529051071")
            appendLine()
            appendLine("संस्कार / कार्य: ${candidate.type.titleHindi} (${candidate.type.subtitleHindi})")
            appendLine("तिथि एवं वार: ${p.dateLabel} (${p.weekdayHindi})")
            appendLine("स्थान: ${city.nameHindi}, ${city.countryHindi}")
            appendLine("शुभता श्रेणी: ${candidate.grade.labelHindi} (अंक ${candidate.score}/100)")
            appendLine()
            appendLine("पंचांग विवरण:")
            appendLine("• पक्ष/तिथि: ${p.pakshaHindi} ${p.tithiName} (समाप्त ~${p.tithiEndTime})")
            appendLine("• नक्षत्र: ${p.nakshatraName} (स्वामी ${p.nakshatraLord}, समाप्त ~${p.nakshatraEndTime})")
            appendLine("• योग: ${p.yogaName} | करण: ${p.karanaName}")
            appendLine("• चंद्र राशि: ${p.moonRashiName} | सूर्य राशि: ${p.sunRashiName}")
            appendLine("• सूर्योदय: ${p.sunriseTime} | सूर्यास्त: ${p.sunsetTime}")
            appendLine("• राहु काल (वर्जित): ${p.rahuKaalWindow.startTime} – ${p.rahuKaalWindow.endTime}")
            if (candidate.bestWindows.isNotEmpty()) {
                appendLine()
                appendLine("सर्वश्रेष्ठ शुभ समय:")
                candidate.bestWindows.forEach { w ->
                    appendLine("• ${w.title}: ${w.startTime} – ${w.endTime} (${w.qualityLabel})")
                }
            }
            appendLine()
            appendLine("नोट: ${candidate.type.classicalNote}")
        }.trim()
    }
}
