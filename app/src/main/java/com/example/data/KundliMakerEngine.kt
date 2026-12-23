package com.example.data

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class GhatiPalVipal(
    val ghati: Int,
    val pal: Int,
    val vipal: Int,
) {
    fun formatHindi(): String =
        "${ghati.toString().padStart(2, '0')} घटी : ${pal.toString().padStart(2, '0')} पल : ${vipal.toString().padStart(2, '0')} विपल"

    fun formatCompact(): String =
        "${ghati.toString().padStart(2, '0')}:${pal.toString().padStart(2, '0')}:${vipal.toString().padStart(2, '0')}"
}

data class PanchangaBirthDetails(
    val cityName: String,
    val utcOffsetLabel: String,
    val approxSunriseText: String,
    val birthTimeText: String,
    val isBeforeSunrise: Boolean,
    val ishtakaal: GhatiPalVipal,
    val moonNakshatraName: String,
    val moonNakshatraLord: String,
    val moonNakshatraPada: Int,
    val bhayat: GhatiPalVipal,
    val bhabhog: GhatiPalVipal,
    val bhashesh: GhatiPalVipal,
    val dashaBalanceLabel: String,
)

data class PlanetPlacement(
    val id: String,
    val nameHindi: String,
    val rashiIndex: Int,      // 0..11
    val approxDegree: Float = 15f,
    val isRetrograde: Boolean = false,
) {
    fun formatDMS(): String {
        val totalSeconds = (approxDegree.coerceIn(0f, 29.9999f).toDouble() * 3600.0).roundToInt()
            .coerceIn(0, 30 * 3600 - 1)
        val deg = totalSeconds / 3600
        val rem = totalSeconds % 3600
        val min = rem / 60
        val sec = rem % 60
        return String.format("%02d°%02d′%02d″", deg, min, sec)
    }

    fun nakshatraAndPada(): Pair<String, Int> {
        val absDeg = ((rashiIndex * 30.0) + approxDegree.toDouble()).mod360()
        val nakSpan = 360.0 / 27.0
        val nakIdx = floor(absDeg / nakSpan).toInt().coerceIn(0, 26)
        val pada = (floor((absDeg % nakSpan) / (nakSpan / 4.0)).toInt() + 1).coerceIn(1, 4)
        return AshtakootaMilanCalculator.all27Nakshatras[nakIdx].nameHindi to pada
    }
}

enum class ManglikSeverity(val labelHindi: String) {
    NONE("अमांगलिक"),
    CANCELLED("मांगलिक (दोष भंग / शांत)"),
    PARTIAL("आंशिक / न्यून मांगलिक"),
    FULL("प्रभावी मांगलिक"),
    DOUBLE_TRIPLE("तीव्र / द्वि-त्रिविध मांगलिक"),
}

data class ManglikAnchorCheck(
    val anchorName: String,
    val anchorRashi: String,
    val marsHouseFromAnchor: Int,
    val isDoshaHouse: Boolean,
    val isExtendedSecondOnly: Boolean,
    val statusNote: String,
)

data class ManglikAnalysis(
    val severity: ManglikSeverity,
    val marsRashiName: String,
    val marsHouseFromLagna: Int,
    val anchorChecks: List<ManglikAnchorCheck>,
    val cancellations: List<String>,
    val impactPoints: List<String>,
    val remedies: List<String>,
    val summaryText: String,
    val disclaimer: String,
)

data class CustomKundliChart(
    val personName: String,
    val lagnaRashiIndex: Int,
    val lagnaDegree: Float = 15f,
    val placements: List<PlanetPlacement>,
    val isApproxFromDob: Boolean = false,
    val panchanga: PanchangaBirthDetails? = null,
) {
    fun housePlanetsMap(): Map<Int, List<String>> {
        val map = mutableMapOf<Int, MutableList<String>>()
        placements.forEach { p ->
            val house = ((p.rashiIndex - lagnaRashiIndex + 12) % 12) + 1
            val label = if (p.isRetrograde && p.id !in listOf("rahu", "ketu")) "${p.nameHindi}(व)" else p.nameHindi
            map.getOrPut(house) { mutableListOf() }.add(label)
        }
        return map.mapValues { it.value.toList() }
    }

    fun formatLagnaDMS(): String = PlanetPlacement("lagna", "लग्न", lagnaRashiIndex, lagnaDegree).formatDMS()
}

private fun Double.mod360(): Double {
    val r = this % 360.0
    return if (r < 0) r + 360.0 else r
}

object KundliMakerEngine {

    val rashiNames: List<String> = AshtakootaMilanCalculator.rashiNames

    // Vimshottari Mahadasha cyclic order starting from Ashwini (index 0): 9 lords
    private val dashaLords: List<Pair<String, Int>> = listOf(
        "केतु" to 7,
        "शुक्र" to 20,
        "सूर्य" to 6,
        "चंद्र" to 10,
        "मंगल" to 7,
        "राहु" to 18,
        "गुरु" to 16,
        "शनि" to 19,
        "बुध" to 17,
    )

    val presetAriesManglik = CustomKundliChart(
        personName = "उदाहरण १ (मेष लग्न — सप्तम मंगल)",
        lagnaRashiIndex = 0,
        lagnaDegree = 12.5f,
        placements = listOf(
            PlanetPlacement("sun", "सूर्य", 0, 18.2f),
            PlanetPlacement("moon", "चंद्र", 3, 10.4f),
            PlanetPlacement("mars", "मंगल", 6, 14.8f),
            PlanetPlacement("mercury", "बुध", 11, 22.1f),
            PlanetPlacement("jupiter", "गुरु", 8, 9.6f),
            PlanetPlacement("venus", "शुक्र", 1, 26.3f),
            PlanetPlacement("saturn", "शनि", 9, 4.7f),
            PlanetPlacement("rahu", "राहु", 2, 16.0f, isRetrograde = true),
            PlanetPlacement("ketu", "केतु", 8, 16.0f, isRetrograde = true),
        ),
    )

    val presetCancerCancelled = CustomKundliChart(
        personName = "उदाहरण २ (कर्क लग्न — योगकारक मंगल भंग)",
        lagnaRashiIndex = 3,
        lagnaDegree = 8.3f,
        placements = listOf(
            PlanetPlacement("sun", "सूर्य", 4, 15.0f),
            PlanetPlacement("moon", "चंद्र", 1, 14.2f),
            PlanetPlacement("mars", "मंगल", 9, 27.9f),
            PlanetPlacement("mercury", "बुध", 4, 21.5f),
            PlanetPlacement("jupiter", "गुरु", 3, 25.0f),
            PlanetPlacement("venus", "शुक्र", 6, 11.8f),
            PlanetPlacement("saturn", "शनि", 10, 6.2f),
            PlanetPlacement("rahu", "राहु", 5, 12.4f, isRetrograde = true),
            PlanetPlacement("ketu", "केतु", 11, 12.4f, isRetrograde = true),
        ),
    )

    val presetNonManglik = CustomKundliChart(
        personName = "उदाहरण ३ (तुला लग्न — अमांगलिक)",
        lagnaRashiIndex = 6,
        lagnaDegree = 19.0f,
        placements = listOf(
            PlanetPlacement("sun", "सूर्य", 10, 12.0f),
            PlanetPlacement("moon", "चंद्र", 2, 17.5f),
            PlanetPlacement("mars", "मंगल", 4, 20.1f),
            PlanetPlacement("mercury", "बुध", 9, 28.4f),
            PlanetPlacement("jupiter", "गुरु", 6, 13.7f),
            PlanetPlacement("venus", "शुक्र", 8, 22.0f),
            PlanetPlacement("saturn", "शनि", 6, 8.9f),
            PlanetPlacement("rahu", "राहु", 3, 19.2f, isRetrograde = true),
            PlanetPlacement("ketu", "केतु", 9, 19.2f, isRetrograde = true),
        ),
    )

    fun defaultCleanChart(): CustomKundliChart = CustomKundliChart(
        personName = "",
        lagnaRashiIndex = 0,
        lagnaDegree = 15f,
        placements = listOf(
            PlanetPlacement("sun", "सूर्य", 0, 15f),
            PlanetPlacement("moon", "चंद्र", 1, 15f),
            PlanetPlacement("mars", "मंगल", 2, 15f),
            PlanetPlacement("mercury", "बुध", 0, 15f),
            PlanetPlacement("jupiter", "गुरु", 3, 15f),
            PlanetPlacement("venus", "शुक्र", 1, 15f),
            PlanetPlacement("saturn", "शनि", 9, 15f),
            PlanetPlacement("rahu", "राहु", 4, 15f, isRetrograde = true),
            PlanetPlacement("ketu", "केतु", 10, 15f, isRetrograde = true),
        ),
    )

    private fun houseBetween(fromRashi: Int, toRashi: Int): Int =
        ((toRashi - fromRashi + 12) % 12) + 1

    fun analyzeManglik(chart: CustomKundliChart): ManglikAnalysis {
        val lagna = chart.lagnaRashiIndex
        val marsRashi = chart.placements.find { it.id == "mars" }?.rashiIndex ?: lagna
        val moonRashi = chart.placements.find { it.id == "moon" }?.rashiIndex ?: lagna
        val venusRashi = chart.placements.find { it.id == "venus" }?.rashiIndex ?: lagna
        val jupiterRashi = chart.placements.find { it.id == "jupiter" }?.rashiIndex ?: -1
        val saturnRashi = chart.placements.find { it.id == "saturn" }?.rashiIndex ?: -1

        val primaryHouses = setOf(1, 4, 7, 8, 12)
        val allDoshaHouses = setOf(1, 2, 4, 7, 8, 12)

        fun buildCheck(name: String, anchorRashi: Int): ManglikAnchorCheck {
            val h = houseBetween(anchorRashi, marsRashi)
            val isPrimary = h in primaryHouses
            val isSecond = h == 2
            val status = when {
                isPrimary -> "${h}वाँ भाव — मांगलिक दोष क्षेत्र (प्रमुख)"
                isSecond -> "२रा भाव — दक्षिण/विस्तृत परंपरा में आंशिक मांगलिक"
                else -> "${h}वाँ भाव — अमांगलिक (दोष मुक्त)"
            }
            return ManglikAnchorCheck(name, rashiNames[anchorRashi], h, h in allDoshaHouses, isSecond, status)
        }

        val lagnaCheck = buildCheck("लग्न कुंडली से", lagna)
        val moonCheck = buildCheck("चंद्र कुंडली से", moonRashi)
        val venusCheck = buildCheck("शुक्र कुंडली से", venusRashi)
        val checks = listOf(lagnaCheck, moonCheck, venusCheck)

        val cancellations = mutableListOf<String>()
        if (marsRashi in listOf(0, 7)) {
            cancellations.add("स्वराशि मंगल (${rashiNames[marsRashi]}): मंगल अपनी राशि में होने से दोष का अशुभ प्रभाव काफी शांत हो जाता है।")
        }
        if (marsRashi == 9) {
            cancellations.add("उच्च राशि मंगल (मकर): उच्चस्थ मंगल दांपत्य व साहस को नियंत्रित ऊर्जा में बदलता है।")
        }
        if (lagna in listOf(3, 4)) {
            cancellations.add("योगकारक मंगल (${rashiNames[lagna]} लग्न): कर्क व सिंह लग्न के लिए मंगल केंद्र-त्रिकोण स्वामी होने से शुभ/योगकारक माना गया है।")
        }

        val marsH = lagnaCheck.marsHouseFromAnchor
        when {
            marsH == 1 && marsRashi in listOf(0, 4, 10) ->
                cancellations.add("प्रथम भाव अपवाद: मेष/सिंह/कुंभ राशि में प्रथमस्थ मंगल होने से दोष भंग माना जाता है।")
            marsH == 2 && marsRashi in listOf(2, 5) ->
                cancellations.add("द्वितीय भाव अपवाद: मिथुन या कन्या राशि में द्वितीयस्थ मंगल को दोष-मुक्त माना गया है।")
            marsH == 4 && marsRashi in listOf(0, 7) ->
                cancellations.add("चतुर्थ भाव अपवाद: मेष या वृश्चिक राशि में चतुर्थस्थ मंगल से परिहार माना जाता है।")
            marsH == 7 && marsRashi in listOf(3, 9) ->
                cancellations.add("सप्तम भाव अपवाद: कर्क या मकर राशि में सप्तमस्थ मंगल को शास्त्रीय परिहार प्राप्त है।")
            marsH == 8 && marsRashi in listOf(8, 11) ->
                cancellations.add("अष्टम भाव अपवाद: धनु या मीन राशि में अष्टमस्थ मंगल से दोष में न्यूनता आती है।")
            marsH == 12 && marsRashi in listOf(1, 6) ->
                cancellations.add("द्वादश भाव अपवाद: वृषभ या तुला राशि में द्वादशस्थ मंगल होने पर दोष शांत माना जाता है।")
        }

        if (jupiterRashi >= 0) {
            val distFromJup = houseBetween(jupiterRashi, marsRashi)
            if (distFromJup in setOf(1, 5, 7, 9)) {
                val rel = if (distFromJup == 1) "युति" else "${distFromJup}वीं शुभ दृष्टि"
                cancellations.add("गुरु का रक्षा कवच: बृहस्पति की मंगल पर $rel — यह प्रभावी शास्त्रीय परिहार है।")
            }
        }
        if (moonRashi == marsRashi) {
            cancellations.add("चन्द्र–मंगल युति: मन व ऊर्जा का समन्वय होने से उग्रता में संतुलन मिलता है।")
        }
        if (saturnRashi >= 0) {
            val distFromSat = houseBetween(saturnRashi, marsRashi)
            if (distFromSat in setOf(1, 3, 7, 10)) {
                val rel = if (distFromSat == 1) "युति" else "${distFromSat}वीं दृष्टि"
                cancellations.add("शनि प्रभाव ($rel): आवेग नियंत्रित होता है, किंतु धैर्य व संवाद आवश्यक होता है।")
            }
        }

        val primaryAnchorCount = checks.count { it.isDoshaHouse && !it.isExtendedSecondOnly }
        val anyDosha = checks.any { it.isDoshaHouse }
        val strongCancellation = cancellations.size >= 2 || lagna in listOf(3, 4) || marsRashi in listOf(0, 7, 9)

        val severity = when {
            !anyDosha -> ManglikSeverity.NONE
            strongCancellation && (lagnaCheck.isDoshaHouse || moonCheck.isDoshaHouse) -> ManglikSeverity.CANCELLED
            lagnaCheck.isExtendedSecondOnly && !moonCheck.isDoshaHouse && !venusCheck.isDoshaHouse -> ManglikSeverity.PARTIAL
            !lagnaCheck.isDoshaHouse && (moonCheck.isDoshaHouse || venusCheck.isDoshaHouse) -> ManglikSeverity.PARTIAL
            primaryAnchorCount >= 2 && !strongCancellation -> ManglikSeverity.DOUBLE_TRIPLE
            lagnaCheck.isDoshaHouse && !lagnaCheck.isExtendedSecondOnly -> ManglikSeverity.FULL
            else -> ManglikSeverity.PARTIAL
        }

        val impactPoints = when (marsH) {
            1 -> listOf("प्रथम भाव (लग्न): प्रबल आत्मबल, नेतृत्व और स्पष्टवादिता; जीवनसाथी के प्रति कोमलता व धैर्य लाभकारी।")
            2 -> listOf("द्वितीय भाव: वाणी में तीव्रता व स्पष्टता; पारिवारिक संवाद में संयम रखें।")
            4 -> listOf("चतुर्थ भाव: गृह-सुख व संपत्ति में उत्साह; घरेलू वातावरण में शांति और क्रोध नियंत्रण उपयोगी।")
            7 -> listOf("सप्तम भाव: ऊर्जावान साझेदारी; दांपत्य में अहं टकराव से बचें और परस्पर सम्मान रखें।")
            8 -> listOf("अष्टम भाव: गहन ऊर्जा और परिवर्तनशीलता; स्वास्थ्य, संवाद और वित्तीय निर्णयों में धैर्य रखें।")
            12 -> listOf("द्वादश भाव: उच्च महत्वाकांक्षा, विदेश/यात्रा झुकाव; विश्राम व समय प्रबंधन पर ध्यान दें।")
            else -> listOf("मंगल ${marsH}वें भाव में होने से यह पारंपरिक मांगलिक दोष क्षेत्र से बाहर है।")
        }

        val remedies = if (severity == ManglikSeverity.NONE) {
            listOf(
                "कोई मांगलिक दोष सक्रिय नहीं है — सप्तम भाव, शुक्र/गुरु और नवांश (D-9) की अनुकूलता देखें।",
                "आपसी सम्मान, पारदर्शी संवाद और विश्वास सुखी विवाह की सर्वश्रेष्ठ नींव हैं।",
            )
        } else {
            listOf(
                "समान मांगलिक मिलान से पारंपरिक रूप से दोष परस्पर शांत माना जाता है।",
                "हनुमान चालीसा पाठ, मंगलवार को लाल मसूर/गुड़ दान, अथवा \"ॐ क्रां क्रीं क्रौं सः भौमाय नमः\" मंत्र जाप।",
                "पारंपरिक मत में २८ वर्ष की आयु के बाद मंगल की उग्रता स्वाभाविक रूप से संतुलित मानी जाती है।",
                "व्यावहारिक उपाय: योग/व्यायाम और जीवनसाथी के साथ स्पष्ट, सम्मानजनक संवाद।",
            )
        }

        val summaryText = when (severity) {
            ManglikSeverity.NONE -> "लग्न, चंद्र और शुक्र — तीनों से मंगल दोष क्षेत्र से बाहर है। यह पूर्णतः अमांगलिक कुंडली है।"
            ManglikSeverity.CANCELLED -> "दोष क्षेत्र में होते हुए भी प्रबल शास्त्रीय परिहार (${cancellations.size} भंग संकेत) उपलब्ध हैं।"
            ManglikSeverity.PARTIAL -> "यह आंशिक या न्यून मांगलिक स्थिति है। सप्तम भाव व D-9 अनुकूल हों तो वैवाहिक जीवन सुखद रहता है।"
            ManglikSeverity.FULL -> "लग्न कुंडली से मंगल ${marsH}वें भाव में होने से प्रभावी मांगलिक योग बनता है।"
            ManglikSeverity.DOUBLE_TRIPLE -> "मंगल लग्न के साथ चंद्र/शुक्र से भी दोष क्षेत्र में है — संपूर्ण कुंडली, D-9 व परिहार अवश्य देखें।"
        }

        return ManglikAnalysis(
            severity = severity,
            marsRashiName = rashiNames[marsRashi],
            marsHouseFromLagna = marsH,
            anchorChecks = checks,
            cancellations = cancellations,
            impactPoints = impactPoints,
            remedies = remedies,
            summaryText = summaryText,
            disclaimer = "संतुलित नोट: मांगलिक दोष का अर्थ विवाह में निश्चित संकट नहीं है। अंतिम निर्णय से पूर्व संपूर्ण कुंडली, नवांश (D-9), सप्तम भाव, दशा और वास्तविक तालमेल अवश्य देखें।",
        )
    }

    fun formatShareableSummary(chart: CustomKundliChart, analysis: ManglikAnalysis): String {
        val sb = StringBuilder()
        sb.appendLine("॥ Mahadev jyotish kender ॥")
        sb.appendLine("ज्योतिषाचार्य: पं. नागिंदर शर्मा | संपर्क: 7529051071")
        sb.appendLine("जन्म कुंडली, पंचांग एवं मांगलिक दोष रिपोर्ट")
        if (chart.personName.isNotBlank()) sb.appendLine("नाम: ${chart.personName}")
        sb.appendLine("लग्न: ${rashiNames[chart.lagnaRashiIndex]} (${chart.formatLagnaDMS()})")
        chart.panchanga?.let { p ->
            sb.appendLine("स्थान: ${p.cityName} (${p.utcOffsetLabel})")
            sb.appendLine("सूर्योदय: ${p.approxSunriseText} | जन्म समय: ${p.birthTimeText}")
            sb.appendLine("इष्टकाल: ${p.ishtakaal.formatHindi()}")
            sb.appendLine("जन्म नक्षत्र: ${p.moonNakshatraName} (पाद ${p.moonNakshatraPada}) • स्वामी: ${p.moonNakshatraLord}")
            sb.appendLine("भयात: ${p.bhayat.formatCompact()} | भभोग: ${p.bhabhog.formatCompact()} | भशेष: ${p.bhashesh.formatCompact()}")
            sb.appendLine("विंशोत्तरी दशा शेष: ${p.dashaBalanceLabel}")
        }
        sb.appendLine("मांगलिक स्थिति: ${analysis.severity.labelHindi}")
        sb.appendLine()
        sb.appendLine("ग्रह स्पष्ट:")
        chart.placements.forEach { p ->
            val house = houseBetween(chart.lagnaRashiIndex, p.rashiIndex)
            val (nak, pada) = p.nakshatraAndPada()
            val retro = if (p.isRetrograde && p.id !in listOf("rahu", "ketu")) " (वक्री)" else ""
            sb.appendLine("• ${p.nameHindi}$retro: ${rashiNames[p.rashiIndex]} ${p.formatDMS()} | भाव $house | $nak पाद $pada")
        }
        sb.appendLine()
        sb.appendLine("निष्कर्ष: ${analysis.summaryText}")
        return sb.toString().trim()
    }

    private data class KeplerElements(
        val a0: Double, val da: Double,
        val e0: Double, val de: Double,
        val i0: Double, val di: Double,
        val l0: Double, val dl: Double,
        val peri0: Double, val dPeri: Double,
        val node0: Double, val dNode: Double,
    )

    // JPL Standish J2000.0 Keplerian orbital elements & secular rates per Julian century
    private val jplElements: Map<String, KeplerElements> = mapOf(
        "mercury" to KeplerElements(0.38709927, 0.00000037, 0.20563593, 0.00001906, 7.00497902, -0.00594749, 252.25032350, 149472.67411175, 77.45779628, 0.16047689, 48.33076593, -0.12534081),
        "venus" to KeplerElements(0.72333566, 0.00000390, 0.00677672, -0.00004107, 3.39467605, -0.00078890, 181.97909950, 58517.81538729, 131.60246718, 0.00268329, 76.67984255, -0.27769418),
        "earth" to KeplerElements(1.00000261, 0.00000562, 0.01671123, -0.00004392, -0.00001531, -0.01294668, 100.46457166, 35999.37244981, 102.93768193, 0.32327364, 0.0, 0.0),
        "mars" to KeplerElements(1.52371034, 0.00001847, 0.09339410, 0.00007882, 1.84969142, -0.00813131, -4.55343205, 19140.30268499, -23.94362959, 0.44441088, 49.55953891, -0.29257343),
        "jupiter" to KeplerElements(5.20288700, -0.00011607, 0.04838624, -0.00013253, 1.30439695, -0.00183714, 34.39644051, 3034.74612775, 14.72847983, 0.21252668, 100.47390909, 0.20469106),
        "saturn" to KeplerElements(9.53667594, -0.00125060, 0.05386179, -0.00050991, 2.48599187, 0.00193609, 49.95424423, 1222.49362201, 92.59887831, -0.41897216, 113.66242448, -0.28867794),
    )

    private data class RawLongitudes(
        val sunTrop: Double,
        val moonTrop: Double,
        val mercuryTrop: Double,
        val venusTrop: Double,
        val marsTrop: Double,
        val jupiterTrop: Double,
        val saturnTrop: Double,
        val rahuTrop: Double,
        val ketuTrop: Double,
        val ascTrop: Double,
        val ayanamsa: Double,
        val obliquityDeg: Double,
    )

    private fun solveKepler(meanAnomalyDeg: Double, e: Double): Double {
        val mRad = Math.toRadians(meanAnomalyDeg.mod360())
        var eccentric = mRad + e * sin(mRad)
        repeat(8) {
            val delta = (eccentric - e * sin(eccentric) - mRad) / (1.0 - e * cos(eccentric))
            eccentric -= delta
            if (kotlin.math.abs(delta) < 1e-10) return eccentric
        }
        return eccentric
    }

    private fun helioXyzJ2000(el: KeplerElements, t: Double): Triple<Double, Double, Double> {
        val a = el.a0 + el.da * t
        val e = el.e0 + el.de * t
        val inc = Math.toRadians(el.i0 + el.di * t)
        val lDeg = (el.l0 + el.dl * t).mod360()
        val periDeg = (el.peri0 + el.dPeri * t).mod360()
        val nodeDeg = (el.node0 + el.dNode * t).mod360()
        val omega = Math.toRadians((periDeg - nodeDeg).mod360())
        val node = Math.toRadians(nodeDeg)
        val eccAnom = solveKepler((lDeg - periDeg).mod360(), e)

        val xp = a * (cos(eccAnom) - e)
        val yp = a * kotlin.math.sqrt(1.0 - e * e) * sin(eccAnom)
        val cw = cos(omega)
        val sw = sin(omega)
        val co = cos(node)
        val so = sin(node)
        val ci = cos(inc)
        val si = sin(inc)

        val x = (cw * co - sw * so * ci) * xp + (-sw * co - cw * so * ci) * yp
        val y = (cw * so + sw * co * ci) * xp + (-sw * so + cw * co * ci) * yp
        val z = (sw * si) * xp + (cw * si) * yp
        return Triple(x, y, z)
    }

    private fun lahiriAyanamsa(t: Double): Double =
        23.8570922 + (5029.0966 * t + 1.11113 * t * t) / 3600.0

    internal fun siderealSunDeg(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val precession = (5028.796195 * t + 1.1054348 * t * t) / 3600.0
        val ayanamsa = lahiriAyanamsa(t)
        val (ex, ey, _) = helioXyzJ2000(jplElements.getValue("earth"), t)
        val sunTrop = (Math.toDegrees(atan2(-ey, -ex)) + precession).mod360()
        return (sunTrop - ayanamsa).mod360()
    }

    internal fun siderealMoonDeg(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = (218.3164477 + 481267.88123421 * t - 0.0015786 * t * t).mod360()
        val d = (297.8501921 + 445267.1114034 * t - 0.0018819 * t * t).mod360()
        val m = (357.5291092 + 35999.0502909 * t - 0.0001536 * t * t).mod360()
        val mp = (134.9633964 + 477198.8675055 * t + 0.0087414 * t * t).mod360()
        val f = (93.2720950 + 483202.0175233 * t - 0.0036539 * t * t).mod360()
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t

        // Meeus Ch. 47 (24 primary periodic terms — accuracy ~0.01° / <1′)
        val sl = (
            6288774.0 * sinDeg(mp) +
                1274027.0 * sinDeg(2 * d - mp) +
                658314.0 * sinDeg(2 * d) +
                213618.0 * sinDeg(2 * mp) -
                185116.0 * e * sinDeg(m) -
                114332.0 * sinDeg(2 * f) +
                58793.0 * sinDeg(2 * d - 2 * mp) +
                57066.0 * e * sinDeg(2 * d - m - mp) +
                53322.0 * sinDeg(2 * d + mp) +
                45758.0 * e * sinDeg(2 * d - m) -
                40923.0 * e * sinDeg(m - mp) -
                34720.0 * sinDeg(d) -
                30383.0 * e * sinDeg(m + mp) +
                15327.0 * sinDeg(2 * d - 2 * f) -
                12528.0 * sinDeg(mp + 2 * f) +
                10980.0 * sinDeg(mp - 2 * f) +
                10675.0 * sinDeg(4 * d - mp) +
                10034.0 * sinDeg(3 * mp) +
                8548.0 * sinDeg(4 * d - 2 * mp) -
                7888.0 * e * sinDeg(2 * d + m - mp) -
                6766.0 * e * sinDeg(2 * d + m) -
                5163.0 * sinDeg(d - mp) +
                4987.0 * e * sinDeg(d + m) +
                4036.0 * e * sinDeg(2 * d - m + mp)
            ) / 1_000_000.0
        val moonTrop = (lp + sl).mod360()
        return (moonTrop - lahiriAyanamsa(t)).mod360()
    }

    private fun computeRaw(jd: Double, city: WorldCity): RawLongitudes {
        val dd = jd - 2451545.0
        val t = dd / 36525.0
        val precession = (5028.796195 * t + 1.1054348 * t * t) / 3600.0
        val ayanamsa = lahiriAyanamsa(t)

        val (ex, ey, _) = helioXyzJ2000(jplElements.getValue("earth"), t)

        fun geoTrop(planetKey: String): Double {
            val (px, py, _) = helioXyzJ2000(jplElements.getValue(planetKey), t)
            return (Math.toDegrees(atan2(py - ey, px - ex)) + precession).mod360()
        }

        val sunTrop = (Math.toDegrees(atan2(-ey, -ex)) + precession).mod360()
        val moonSid = siderealMoonDeg(jd)
        val moonTrop = (moonSid + ayanamsa).mod360()
        val rahuTrop = (125.0445479 - 1934.1362891 * t + 0.0020754 * t * t).mod360()
        val ketuTrop = (rahuTrop + 180.0).mod360()

        // Meeus Ch. 12 GMST & Ch. 22 obliquity -> Exact spherical-trig Ascendant (Lagna)
        val gmst = (280.46061837 + 360.98564736629 * dd + 0.000387933 * t * t - t * t * t / 38_710_000.0).mod360()
        val lst = (gmst + city.longitude).mod360()
        val eps = 23.43929111 - 0.013004167 * t
        val ascTrop = Math.toDegrees(
            atan2(
                cosDeg(lst),
                -(sinDeg(lst) * cosDeg(eps) + tan(Math.toRadians(city.latitude)) * sinDeg(eps)),
            ),
        ).mod360()

        return RawLongitudes(
            sunTrop = sunTrop,
            moonTrop = moonTrop,
            mercuryTrop = geoTrop("mercury"),
            venusTrop = geoTrop("venus"),
            marsTrop = geoTrop("mars"),
            jupiterTrop = geoTrop("jupiter"),
            saturnTrop = geoTrop("saturn"),
            rahuTrop = rahuTrop,
            ketuTrop = ketuTrop,
            ascTrop = ascTrop,
            ayanamsa = ayanamsa,
            obliquityDeg = eps,
        )
    }

    // Signed angular delta (cur - target) in (-180, +180]
    private fun signedAngleDiff(a: Double, b: Double): Double {
        var diff = (a - b) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff <= -180.0) diff += 360.0
        return diff
    }

    // Exact bisection root-finder for when sidereal Moon crosses targetDeg near jdSeed
    private fun findMoonCrossingJd(targetDeg: Double, jdSeed: Double): Double {
        var lo = jdSeed - 1.5
        var hi = jdSeed + 1.5
        // Narrow bracket safely around targetDeg
        val d0 = signedAngleDiff(siderealMoonDeg(jdSeed), targetDeg)
        val estJd = jdSeed - d0 / 13.176358
        lo = estJd - 0.45
        hi = estJd + 0.45
        repeat(28) {
            val mid = (lo + hi) * 0.5
            if (signedAngleDiff(siderealMoonDeg(mid), targetDeg) < 0.0) lo = mid else hi = mid
        }
        return (lo + hi) * 0.5
    }

    fun computeApproxChart(
        personName: String,
        day: Int,
        month: Int,
        year: Int,
        hour: Int,
        minute: Int,
        city: WorldCity,
    ): CustomKundliChart {
        val safeDay = day.coerceIn(1, 31)
        val safeMonth = month.coerceIn(1, 12)
        val safeYear = year.coerceIn(1900, 2100)
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)

        val localHours = safeHour + safeMinute / 60.0
        val utHours = localHours - city.utcOffsetHours
        val jd = julianDay(safeYear, safeMonth, safeDay, utHours)
        val raw = computeRaw(jd, city)
        val rawNext = computeRaw(jd + 0.25, city)

        fun isRetro(cur: Double, next: Double): Boolean =
            signedAngleDiff(next, cur) < 0.0

        fun toPlacement(id: String, name: String, tropCur: Double, tropNext: Double, alwaysRetro: Boolean = false): PlanetPlacement {
            val sid = (tropCur - raw.ayanamsa).mod360()
            val rIdx = floor(sid / 30.0).toInt().coerceIn(0, 11)
            val degIn = (sid % 30.0).toFloat()
            val retro = alwaysRetro || isRetro(tropCur, tropNext)
            return PlanetPlacement(id, name, rIdx, degIn, retro)
        }

        val sidLagna = (raw.ascTrop - raw.ayanamsa).mod360()
        val lagnaIdx = floor(sidLagna / 30.0).toInt().coerceIn(0, 11)
        val lagnaDeg = (sidLagna % 30.0).toFloat()

        // Accurate Local Sunrise (uses previous calendar day's sunrise if birth is pre-sunrise!)
        val todaySunriseHours = computeLocalSunriseHours(safeYear, safeMonth, safeDay, city)
        val isBeforeSunrise = localHours < todaySunriseHours
        val sunriseJdUsed = if (isBeforeSunrise) {
            val prevNoonJd = julianDay(safeYear, safeMonth, safeDay, 12.0 - city.utcOffsetHours) - 1.0
            val (py, pm, pd) = jdToCalendarDate(prevNoonJd + city.utcOffsetHours / 24.0)
            val prevRiseHrs = computeLocalSunriseHours(py, pm, pd, city)
            julianDay(py, pm, pd, prevRiseHrs - city.utcOffsetHours)
        } else {
            julianDay(safeYear, safeMonth, safeDay, todaySunriseHours - city.utcOffsetHours)
        }
        val elapsedHours = ((jd - sunriseJdUsed) * 24.0).coerceAtLeast(0.0)
        val ishtakaal = hoursToGhatiPalVipal(elapsedHours)
        val riseText = if (isBeforeSunrise) {
            val prevNoonJd = julianDay(safeYear, safeMonth, safeDay, 12.0 - city.utcOffsetHours) - 1.0
            val (py, pm, pd) = jdToCalendarDate(prevNoonJd + city.utcOffsetHours / 24.0)
            formatHoursHHMM(computeLocalSunriseHours(py, pm, pd, city))
        } else {
            formatHoursHHMM(todaySunriseHours)
        }

        // Exact Nakshatra Entry/Exit root-finding for Bhayat, Bhabhog, Bhashesh & Vimshottari Dasha Balance
        val sidMoon = siderealMoonDeg(jd)
        val nakSpan = 360.0 / 27.0 // 13°20′
        val nakIdx = floor(sidMoon / nakSpan).toInt().coerceIn(0, 26)
        val nakStartDeg = nakIdx * nakSpan
        val nakEndDeg = (nakStartDeg + nakSpan).mod360()
        val degInNak = (sidMoon - nakStartDeg).mod360()
        val pada = (floor(degInNak / (nakSpan / 4.0)).toInt() + 1).coerceIn(1, 4)

        val jdNakEntry = findMoonCrossingJd(nakStartDeg, jd)
        val jdNakExit = findMoonCrossingJd(nakEndDeg, jd)

        val bhayatGhatiTotal = ((jd - jdNakEntry) * 60.0).coerceAtLeast(0.0)
        val bhabhogGhatiTotal = ((jdNakExit - jdNakEntry) * 60.0).coerceAtLeast(1.0)
        val bhasheshGhatiTotal = ((jdNakExit - jd) * 60.0).coerceAtLeast(0.0)

        val (lordName, lordYears) = dashaLords[nakIdx % 9]
        val balanceYearsFrac = (bhasheshGhatiTotal / bhabhogGhatiTotal).coerceIn(0.0, 1.0) * lordYears
        val balY = floor(balanceYearsFrac).toInt()
        val remMonths = (balanceYearsFrac - balY) * 12.0
        val balM = floor(remMonths).toInt()
        val balD = ((remMonths - balM) * 30.0).roundToInt().coerceIn(0, 29)

        val panchanga = PanchangaBirthDetails(
            cityName = "${city.nameHindi}, ${city.countryHindi}",
            utcOffsetLabel = WorldCitiesData.formatUtcOffset(city.utcOffsetHours),
            approxSunriseText = riseText,
            birthTimeText = formatHoursHHMM(localHours),
            isBeforeSunrise = isBeforeSunrise,
            ishtakaal = ishtakaal,
            moonNakshatraName = AshtakootaMilanCalculator.all27Nakshatras[nakIdx].nameHindi,
            moonNakshatraLord = lordName,
            moonNakshatraPada = pada,
            bhayat = ghatiTotalToGPV(bhayatGhatiTotal),
            bhabhog = ghatiTotalToGPV(bhabhogGhatiTotal),
            bhashesh = ghatiTotalToGPV(bhasheshGhatiTotal),
            dashaBalanceLabel = "$lordName: $balY वर्ष $balM माह $balD दिन",
        )

        return CustomKundliChart(
            personName = personName.trim().ifBlank { "${city.nameHindi} • $safeDay/$safeMonth/$safeYear" },
            lagnaRashiIndex = lagnaIdx,
            lagnaDegree = lagnaDeg,
            placements = listOf(
                toPlacement("sun", "सूर्य", raw.sunTrop, rawNext.sunTrop),
                toPlacement("moon", "चंद्र", raw.moonTrop, rawNext.moonTrop),
                toPlacement("mars", "मंगल", raw.marsTrop, rawNext.marsTrop),
                toPlacement("mercury", "बुध", raw.mercuryTrop, rawNext.mercuryTrop),
                toPlacement("jupiter", "गुरु", raw.jupiterTrop, rawNext.jupiterTrop),
                toPlacement("venus", "शुक्र", raw.venusTrop, rawNext.venusTrop),
                toPlacement("saturn", "शनि", raw.saturnTrop, rawNext.saturnTrop),
                toPlacement("rahu", "राहु", raw.rahuTrop, rawNext.rahuTrop, alwaysRetro = true),
                toPlacement("ketu", "केतु", raw.ketuTrop, rawNext.ketuTrop, alwaysRetro = true),
            ),
            isApproxFromDob = true,
            panchanga = panchanga,
        )
    }

    internal fun computeLocalSunriseHours(year: Int, month: Int, day: Int, city: WorldCity): Double =
        computeLocalSunTimes(year, month, day, city).first

    internal fun computeLocalSunTimes(year: Int, month: Int, day: Int, city: WorldCity): Pair<Double, Double> {
        // Compute using true solar longitude at local morning (06:00 local)
        val jdMorning = julianDay(year, month, day, 6.0 - city.utcOffsetHours)
        val t = (jdMorning - 2451545.0) / 36525.0
        val raw = computeRaw(jdMorning, city)
        val sunLonRad = Math.toRadians(raw.sunTrop)
        val epsRad = Math.toRadians(raw.obliquityDeg)
        val decl = asin(sin(epsRad) * sin(sunLonRad))
        val raDeg = Math.toDegrees(atan2(cos(epsRad) * sin(sunLonRad), cos(sunLonRad))).mod360()

        // Equation of time = Mean Sun - RA (in degrees -> minutes -> hours)
        val meanSun = (280.4664567 + 36000.76982779 * t).mod360()
        val eqTimeHours = signedAngleDiff(meanSun, raDeg) / 15.0

        val latRad = Math.toRadians(city.latitude.coerceIn(-66.0, 66.0))
        val zenith = Math.toRadians(90.833)
        val cosH = ((cos(zenith) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))).coerceIn(-1.0, 1.0)
        val halfDayHours = Math.toDegrees(acos(cosH)) / 15.0
        val solarNoonLocal = 12.0 - (city.longitude / 15.0) + city.utcOffsetHours - eqTimeHours
        val sunrise = ((solarNoonLocal - halfDayHours) % 24.0 + 24.0) % 24.0
        val sunset = ((solarNoonLocal + halfDayHours) % 24.0 + 24.0) % 24.0
        return sunrise to sunset
    }

    private fun jdToCalendarDate(jdLocal: Double): Triple<Int, Int, Int> {
        val z = floor(jdLocal + 0.5).toInt()
        val a = if (z < 2299161) z else {
            val alpha = floor((z - 1867216.25) / 36524.25).toInt()
            z + 1 + alpha - alpha / 4
        }
        val b = a + 1524
        val c = floor((b - 122.1) / 365.25).toInt()
        val d = floor(365.25 * c).toInt()
        val e = floor((b - d) / 30.6001).toInt()
        val day = b - d - floor(30.6001 * e).toInt()
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715
        return Triple(year, month, day)
    }

    private fun hoursToGhatiPalVipal(hours: Double): GhatiPalVipal =
        ghatiTotalToGPV((hours.coerceAtLeast(0.0)) * 2.5) // 24 hrs = 60 ghati

    private fun ghatiTotalToGPV(totalGhati: Double): GhatiPalVipal {
        val totalVipal = (totalGhati.coerceAtLeast(0.0) * 3600.0).roundToInt()
        val g = totalVipal / 3600
        val rem = totalVipal % 3600
        val p = rem / 60
        val v = rem % 60
        return GhatiPalVipal(g, p, v)
    }

    internal fun formatHoursHHMM(hours: Double): String {
        val totalMinutes = (((hours % 24.0) + 24.0) % 24.0 * 60.0).roundToInt() % (24 * 60)
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return String.format("%02d:%02d", h, m)
    }

    internal fun julianDay(year: Int, month: Int, day: Int, utHours: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + utHours / 24.0 + b - 1524.5
    }

    private fun sinDeg(deg: Double): Double = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double): Double = cos(Math.toRadians(deg))
}
