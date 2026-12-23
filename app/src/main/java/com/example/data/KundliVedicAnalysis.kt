package com.example.data

import com.example.ui.components.toDevanagariDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

enum class PdfDashaStatus(val labelHindi: String) {
    PAST("बीता"),
    CURRENT("वर्तमान"),
    UPCOMING("आगामी"),
}

data class PdfDatedAntardasha(
    val antarId: String,
    val antarNameHindi: String,
    val startMs: Long,
    val endMs: Long,
    val startLabel: String,
    val endLabel: String,
    val durationLabel: String,
    val relationLabel: String,
    val isChhidra: Boolean,
    val status: PdfDashaStatus,
    val eventHeadline: String,
)

data class PdfDatedMahadasha(
    val dashaId: String,
    val nameHindi: String,
    val fullYears: Int,
    val displayStartMs: Long,
    val endMs: Long,
    val rangeLabel: String,
    val isBirthBalance: Boolean,
    val status: PdfDashaStatus,
    val antardashas: List<PdfDatedAntardasha>,
)

data class YogaEvaluation(
    val nameHindi: String,
    val category: String, // राजयोग / धनयोग / शुभ योग / दोष संकेत
    val isActive: Boolean,
    val formationRule: String,
    val effectSummary: String,
)

data class LifeAreaForecast(
    val titleHindi: String,
    val houseRef: String,
    val lordSummary: String,
    val guidanceText: String,
    val strengthTag: String,
)

data class HouseDetailRow(
    val houseNum: Int,
    val houseTitle: String,
    val rashiIndex: Int,
    val rashiName: String,
    val lordId: String,
    val lordNameHindi: String,
    val lordPlacedHouse: Int,
    val occupants: List<String>,
)

data class PdfFullReportContext(
    val chart: CustomKundliChart,
    val analysis: ManglikAnalysis,
    val chandraChart: CustomKundliChart,
    val navamsaChart: CustomKundliChart,
    val gocharReport: GocharReport,
    val dashaTimeline: List<PdfDatedMahadasha>,
    val hasExactBirthDate: Boolean,
    val birthDateDisplay: String,
    val houseRows: List<HouseDetailRow>,
    val yogas: List<YogaEvaluation>,
    val lifeAreas: List<LifeAreaForecast>,
)

object KundliVedicAnalysis {

    private const val MS_PER_DAY = 86_400_000.0
    private const val DAYS_PER_YEAR = 365.2425

    val rashiLordIds: List<String> = listOf(
        "mars",    // 0 मेष
        "venus",   // 1 वृष
        "mercury", // 2 मिथुन
        "moon",    // 3 कर्क
        "sun",     // 4 सिंह
        "mercury", // 5 कन्या
        "venus",   // 6 तुला
        "mars",    // 7 वृश्चिक
        "jupiter", // 8 धनु
        "saturn",  // 9 मकर
        "saturn",  // 10 कुंभ
        "jupiter", // 11 मीन
    )

    val planetHindiById: Map<String, String> = mapOf(
        "sun" to "सूर्य",
        "moon" to "चंद्र",
        "mars" to "मंगल",
        "mercury" to "बुध",
        "jupiter" to "गुरु",
        "venus" to "शुक्र",
        "saturn" to "शनि",
        "rahu" to "राहु",
        "ketu" to "केतु",
        "lagna" to "लग्न",
    )

    private val houseNamesHindi = listOf(
        "तनु भाव (व्यक्तित्व, स्वास्थ्य)",
        "धन भाव (संचित धन, वाणी, कुटुंब)",
        "सहज भाव (पराक्रम, भाई-बहन, संवाद)",
        "सुख भाव (माता, गृह, वाहन, शांति)",
        "पुत्र भाव (विद्या, बुद्धि, संतान, पूर्वपुण्य)",
        "रिपु भाव (रोग, ऋण, शत्रु, सेवा)",
        "जाया भाव (विवाह, साझेदारी, व्यापार)",
        "आयु भाव (परिवर्तन, शोध, गुप्त ज्ञान)",
        "धर्म भाव (भाग्य, पिता, गुरु, तीर्थ)",
        "कर्म भाव (करियर, पद, प्रतिष्ठा, राज्य)",
        "लाभ भाव (आय, सिद्धि, मित्र, ज्येष्ठ भ्राता)",
        "व्यय भाव (खर्च, विदेश, एकांत, मोक्ष)",
    )

    private val ownSigns: Map<String, Set<Int>> = mapOf(
        "sun" to setOf(4),
        "moon" to setOf(3),
        "mars" to setOf(0, 7),
        "mercury" to setOf(2, 5),
        "jupiter" to setOf(8, 11),
        "venus" to setOf(1, 6),
        "saturn" to setOf(9, 10),
    )

    private val exaltSigns: Map<String, Int> = mapOf(
        "sun" to 0,
        "moon" to 1,
        "mars" to 9,
        "mercury" to 5,
        "jupiter" to 3,
        "venus" to 11,
        "saturn" to 6,
        "rahu" to 1,
        "ketu" to 7,
    )

    private val debilSigns: Map<String, Int> = mapOf(
        "sun" to 6,
        "moon" to 7,
        "mars" to 3,
        "mercury" to 11,
        "jupiter" to 9,
        "venus" to 5,
        "saturn" to 0,
        "rahu" to 7,
        "ketu" to 1,
    )

    private val naturalFriends: Map<String, Set<String>> = mapOf(
        "sun" to setOf("moon", "mars", "jupiter"),
        "moon" to setOf("sun", "mercury"),
        "mars" to setOf("sun", "moon", "jupiter"),
        "mercury" to setOf("sun", "venus"),
        "jupiter" to setOf("sun", "moon", "mars"),
        "venus" to setOf("mercury", "saturn"),
        "saturn" to setOf("mercury", "venus"),
        "rahu" to setOf("venus", "saturn", "mercury"),
        "ketu" to setOf("mars", "jupiter", "sun"),
    )

    private val naturalEnemies: Map<String, Set<String>> = mapOf(
        "sun" to setOf("venus", "saturn"),
        "moon" to emptySet(),
        "mars" to setOf("mercury"),
        "mercury" to setOf("moon"),
        "jupiter" to setOf("mercury", "venus"),
        "venus" to setOf("sun", "moon"),
        "saturn" to setOf("sun", "moon", "mars"),
        "rahu" to setOf("sun", "moon", "mars"),
        "ketu" to setOf("moon", "venus"),
    )

    fun houseBetween(fromRashi: Int, toRashi: Int): Int =
        ((toRashi - fromRashi + 12) % 12) + 1

    fun rashiLordHindi(rashiIndex: Int): String =
        planetHindiById[rashiLordIds[rashiIndex.coerceIn(0, 11)]] ?: ""

    fun navamsaRashiIndex(rashiIndex: Int, degInRashi: Float): Int {
        val total = ((rashiIndex * 30.0) + degInRashi.coerceIn(0f, 29.9999f)) % 360.0
        val navIdx = floor(total / (30.0 / 9.0)).toInt()
        return ((navIdx % 12) + 12) % 12
    }

    fun dignityLabel(planetId: String, rashiIndex: Int): String {
        if (planetId == "lagna") return "उदय लग्न"
        if (exaltSigns[planetId] == rashiIndex) return "उच्च"
        if (debilSigns[planetId] == rashiIndex) return "नीच"
        if (ownSigns[planetId]?.contains(rashiIndex) == true) return "स्वराशि"
        if (planetId == "rahu" && rashiIndex == 10) return "स्व-सम (कुंभ)"
        if (planetId == "ketu" && rashiIndex == 7) return "स्व-सम (वृश्चिक)"
        val signLord = rashiLordIds[rashiIndex.coerceIn(0, 11)]
        if (signLord == planetId) return "स्वराशि"
        return when {
            naturalFriends[planetId]?.contains(signLord) == true -> "मित्र राशि"
            naturalEnemies[planetId]?.contains(signLord) == true -> "शत्रु राशि"
            else -> "सम राशि"
        }
    }

    fun aspectsFromHouse(planetId: String, house: Int): List<Int> {
        val offsets = when (planetId) {
            "mars" -> listOf(4, 7, 8)
            "jupiter" -> listOf(5, 7, 9)
            "saturn" -> listOf(3, 7, 10)
            "rahu", "ketu" -> listOf(5, 7, 9)
            else -> listOf(7)
        }
        return offsets.map { ((house - 1 + it - 1) % 12) + 1 }.distinct().sorted()
    }

    fun functionalRoleForLagna(planetId: String, lagnaRashi: Int): String {
        if (planetId == "rahu" || planetId == "ketu") return "छाया ग्रह (भावेश अनुसार फल)"
        val ownedHouses = (0..11).filter { rashiLordIds[it] == planetId }
            .map { houseBetween(lagnaRashi, it) }
            .sorted()
        val hasTrikona = ownedHouses.any { it in listOf(1, 5, 9) }
        val hasKendra = ownedHouses.any { it in listOf(4, 7, 10) }
        val hasTrika = ownedHouses.any { it in listOf(6, 8, 12) }
        return when {
            hasKendra && hasTrikona -> "योगकारक (${ownedHouses.joinToString(",")} भाव स्वामी)"
            1 in ownedHouses -> "लग्नेश (अति शुभ)"
            hasTrikona && !hasTrika -> "त्रिकोणेश (शुभ)"
            hasTrikona -> "मिश्रित त्रिकोणेश (${ownedHouses.joinToString(",")})"
            hasKendra && !hasTrika -> "केंद्रेश (${ownedHouses.joinToString(",")})"
            hasTrika -> "त्रिक भाव संबद्ध (${ownedHouses.joinToString(",")})"
            else -> "सामान्य (${ownedHouses.joinToString(",")})"
        }
    }

    fun buildChandraChart(natal: CustomKundliChart): CustomKundliChart {
        val moon = natal.placements.find { it.id == "moon" }
        val moonRashi = moon?.rashiIndex ?: natal.lagnaRashiIndex
        val moonDeg = moon?.approxDegree ?: 15f
        return natal.copy(
            personName = "${natal.personName} (चंद्र कुंडली)",
            lagnaRashiIndex = moonRashi,
            lagnaDegree = moonDeg,
        )
    }

    fun buildNavamsaChart(natal: CustomKundliChart): CustomKundliChart {
        val d9Lagna = navamsaRashiIndex(natal.lagnaRashiIndex, natal.lagnaDegree)
        val d9Planets = natal.placements.map { p ->
            val d9R = navamsaRashiIndex(p.rashiIndex, p.approxDegree)
            p.copy(rashiIndex = d9R, approxDegree = ((p.approxDegree * 9f) % 30f))
        }
        return natal.copy(
            personName = "${natal.personName} (नवमांश D-9)",
            lagnaRashiIndex = d9Lagna,
            lagnaDegree = ((natal.lagnaDegree * 9f) % 30f),
            placements = d9Planets,
        )
    }

    fun buildHouseRows(chart: CustomKundliChart): List<HouseDetailRow> {
        val pMap = chart.placements.associateBy { it.id }
        val occMap = chart.housePlanetsMap()
        return (1..12).map { h ->
            val rIdx = (chart.lagnaRashiIndex + h - 1) % 12
            val lId = rashiLordIds[rIdx]
            val lPlaced = pMap[lId]?.let { houseBetween(chart.lagnaRashiIndex, it.rashiIndex) } ?: 1
            HouseDetailRow(
                houseNum = h,
                houseTitle = houseNamesHindi[h - 1],
                rashiIndex = rIdx,
                rashiName = KundliMakerEngine.rashiNames[rIdx],
                lordId = lId,
                lordNameHindi = planetHindiById[lId] ?: "",
                lordPlacedHouse = lPlaced,
                occupants = occMap[h].orEmpty(),
            )
        }
    }

    fun evaluateYogas(chart: CustomKundliChart): List<YogaEvaluation> {
        val byId = chart.placements.associateBy { it.id }
        fun houseOf(id: String): Int = byId[id]?.let { houseBetween(chart.lagnaRashiIndex, it.rashiIndex) } ?: -1
        fun rashiOf(id: String): Int = byId[id]?.rashiIndex ?: -1
        fun lordOfHouse(h: Int): String = rashiLordIds[(chart.lagnaRashiIndex + h - 1) % 12]
        fun sameHouse(a: String, b: String): Boolean = rashiOf(a) >= 0 && rashiOf(a) == rashiOf(b)

        val moonR = rashiOf("moon")
        val jupR = rashiOf("jupiter")
        val gajaDist = if (moonR >= 0 && jupR >= 0) houseBetween(moonR, jupR) else 0
        val hasGajakesari = gajaDist in listOf(1, 4, 7, 10)

        val hasBudhaditya = sameHouse("sun", "mercury")
        val chandraMangalDist = if (moonR >= 0 && rashiOf("mars") >= 0) houseBetween(moonR, rashiOf("mars")) else 0
        val hasChandraMangal = chandraMangalDist in listOf(1, 7)

        // Pancha Mahapurusha
        val mahapurushaList = listOf(
            Triple("mars", "रुचक योग", setOf(0, 7, 9)),
            Triple("mercury", "भद्र योग", setOf(2, 5)),
            Triple("jupiter", "हंस योग", setOf(3, 8, 11)),
            Triple("venus", "मालव्य योग", setOf(1, 6, 11)),
            Triple("saturn", "शश योग", setOf(6, 9, 10)),
        )
        val activeMahapurusha = mahapurushaList.filter { (pid, _, signs) ->
            houseOf(pid) in listOf(1, 4, 7, 10) && rashiOf(pid) in signs
        }.map { it.second }

        // Kendra-Trikona Rajayoga (conjunction or same house between distinct lords)
        val kendraLords = listOf(1, 4, 7, 10).map { lordOfHouse(it) }.toSet()
        val trikonaLords = listOf(1, 5, 9).map { lordOfHouse(it) }.toSet()
        var ktPair: String? = null
        for (k in kendraLords) {
            for (t in trikonaLords) {
                if (k != t && sameHouse(k, t)) {
                    ktPair = "${planetHindiById[k]}–${planetHindiById[t]}"
                    break
                }
            }
            if (ktPair != null) break
        }

        // Dhana Yoga (2nd & 11th lord conjunct or placed in 1/2/5/9/11)
        val l2 = lordOfHouse(2)
        val l11 = lordOfHouse(11)
        val hasDhanaYoga = (l2 == l11) || sameHouse(l2, l11) ||
            (houseOf(l2) in listOf(1, 2, 5, 9, 11) && houseOf(l11) in listOf(1, 2, 5, 9, 11))

        // Viparita Rajayoga (6, 8 or 12 lord placed in 6, 8 or 12)
        val dusthanaLords = listOf(6, 8, 12).map { it to lordOfHouse(it) }
        val viparitaFound = dusthanaLords.filter { (h, l) -> houseOf(l) in listOf(6, 8, 12) && houseOf(l) != h }

        // Kaal Sarp check: all 7 physical planets strictly on one side of Rahu-Ketu axis
        val rahuH = houseOf("rahu")
        val sevenIds = listOf("sun", "moon", "mars", "mercury", "jupiter", "venus", "saturn")
        val relHouses = sevenIds.map { ((houseOf(it) - rahuH + 12) % 12) } // 0=with Rahu, 6=with Ketu
        val allOneSide = relHouses.all { it in 1..5 } || relHouses.all { it in 7..11 }

        val hasGuruChandal = sameHouse("jupiter", "rahu") || sameHouse("jupiter", "ketu")
        val hasVishShapit = sameHouse("saturn", "moon") || sameHouse("saturn", "rahu")
        val hasGrahan = sameHouse("sun", "rahu") || sameHouse("sun", "ketu") ||
            sameHouse("moon", "rahu") || sameHouse("moon", "ketu")
        val hasAngarak = sameHouse("mars", "rahu") || sameHouse("mars", "ketu")

        return listOf(
            YogaEvaluation(
                nameHindi = "गजकेसरी योग",
                category = "शुभ योग",
                isActive = hasGajakesari,
                formationRule = "चंद्रमा से गुरु केंद्र (१, ४, ७, १०) में स्थित होने पर (वर्तमान दूरी: ${toDevanagariDigits(gajaDist)}वाँ भाव)।",
                effectSummary = if (hasGajakesari) "उत्तम विवेक, मान-सम्मान, नेतृत्व क्षमता, धन-संपत्ति और संकट में दैवीय सुरक्षा प्रदान करता है।" else "प्रत्यक्ष गजकेसरी योग नहीं है, किंतु गुरु के बल और दशा अनुसार शुभ फल मिलेंगे।",
            ),
            YogaEvaluation(
                nameHindi = "बुधादित्य योग",
                category = "राजयोग",
                isActive = hasBudhaditya,
                formationRule = "सूर्य और बुध की एक ही राशि में युति होने पर।",
                effectSummary = if (hasBudhaditya) "तीक्ष्ण बुद्धि, प्रभावी संवाद, लेखन/गणना कौशल, प्रशासन व व्यापारिक सफलता देता है।" else "वर्तमान चक्र में सूर्य-बुध पृथक राशियों में हैं।",
            ),
            YogaEvaluation(
                nameHindi = "चंद्र–मंगल योग",
                category = "धनयोग",
                isActive = hasChandraMangal,
                formationRule = "चंद्रमा और मंगल की युति (१) अथवा समसप्तक दृष्टि (७) होने पर।",
                effectSummary = if (hasChandraMangal) "प्रबल आर्थिक ऊर्जा, साहस और उद्यमशीलता से धनार्जन (किंतु भावनात्मक आवेश पर नियंत्रण रखें)।" else "प्रत्यक्ष चंद्र-मंगल योग उपस्थित नहीं है।",
            ),
            YogaEvaluation(
                nameHindi = "पंचमहापुरुष योग",
                category = "राजयोग",
                isActive = activeMahapurusha.isNotEmpty(),
                formationRule = "मंगल/बुध/गुरु/शुक्र/शनि केंद्र में स्वराशि या उच्च राशि में होने पर (रुचक, भद्र, हंस, मालव्य, शश)।",
                effectSummary = if (activeMahapurusha.isNotEmpty()) "सक्रिय योग: ${activeMahapurusha.joinToString(", ")} — यह व्यक्तित्व, यश और जीवन-दिशा को अत्यंत प्रभावशाली बनाता है।" else "प्रत्यक्ष पंचमहापुरुष योग निर्मित नहीं है।",
            ),
            YogaEvaluation(
                nameHindi = "केंद्र–त्रिकोण राजयोग",
                category = "राजयोग",
                isActive = ktPair != null,
                formationRule = "केंद्रेश (१, ४, ७, १०) और त्रिकोणेश (१, ५, ९) की युति से महा-राजयोग बनता है।",
                effectSummary = if (ktPair != null) "युति संकेत ($ktPair): अपनी दशा-अंतर्दशा में उन्नति, पद-प्रतिष्ठा और सौभाग्य लाता है।" else "सीधी युति नहीं है; दृष्टि व नवमांश संबंध से राजयोग फल संभव हैं।",
            ),
            YogaEvaluation(
                nameHindi = "धन योग (२–११ भावेश संबंध)",
                category = "धनयोग",
                isActive = hasDhanaYoga,
                formationRule = "द्वितीयेश (${planetHindiById[l2]}) और एकादशेश (${planetHindiById[l11]}) का शुभ भावों (१,२,५,९,११) में स्थिति या युति।",
                effectSummary = if (hasDhanaYoga) "आर्थिक स्थिरता, बचत क्षमता और आय के विविध स्रोतों से लाभ के संकेत प्रबल हैं।" else "आय व बचत निरंतर परिश्रम और बजट अनुशासन से सुदृढ़ होंगी।",
            ),
            YogaEvaluation(
                nameHindi = "विपरीत राजयोग",
                category = "राजयोग",
                isActive = viparitaFound.isNotEmpty(),
                formationRule = "त्रिक भाव (६, ८, १२) का स्वामी किसी अन्य त्रिक भाव में स्थित होने पर (हर्ष/सरल/विमल)।",
                effectSummary = if (viparitaFound.isNotEmpty()) "सक्रिय (${viparitaFound.joinToString { "${toDevanagariDigits(it.first)}वाँ स्वामी ${planetHindiById[it.second]}" }}): संघर्ष और परीक्षा के उपरांत अप्रत्याशित उत्थान एवं विजय।" else "प्रत्यक्ष विपरीत राजयोग उपस्थित नहीं है।",
            ),
            YogaEvaluation(
                nameHindi = "कालसर्प योग संकेत",
                category = "दोष संकेत",
                isActive = allOneSide,
                formationRule = "सभी सात ग्रह (सूर्य से शनि) राहु–केतु अक्ष के एक ही ओर सिमटे होने पर।",
                effectSummary = if (allOneSide) "राहु-केतु अक्ष का प्रभाव प्रमुख है — जीवन में उतार-चढ़ाव के बाद दृढ़ संकल्प से बड़ी उपलब्धि संभव। शिव आराधना लाभप्रद है।" else "कालसर्प योग अनुपस्थित है — ग्रह अक्ष के दोनों ओर संतुलित हैं।",
            ),
            YogaEvaluation(
                nameHindi = "गुरु–चांडाल योग",
                category = "दोष संकेत",
                isActive = hasGuruChandal,
                formationRule = "बृहस्पति (गुरु) की राहु अथवा केतु के साथ युति होने पर।",
                effectSummary = if (hasGuruChandal) "विचारों में प्रयोगशीलता व पारंपरिक मान्यताओं से हटकर दृष्टिकोण — नैतिक विवेक और गुरु-सेवा से संतुलन रखें।" else "अनुपस्थित — गुरु राहु/केतु युति से मुक्त हैं।",
            ),
            YogaEvaluation(
                nameHindi = "विष / शापित योग",
                category = "दोष संकेत",
                isActive = hasVishShapit,
                formationRule = "शनि की चंद्रमा (विष योग) अथवा राहु (शापित योग) के साथ युति।",
                effectSummary = if (hasVishShapit) "मानसिक गंभीरता, भावनात्मक बोझ या कार्य में विलंब की प्रवृत्ति — नियमित ध्यान, शिव पूजा एवं अनुशासन सहायक।" else "अनुपस्थित — शनि चंद्र व राहु से पृथक हैं।",
            ),
            YogaEvaluation(
                nameHindi = "ग्रहण योग संकेत",
                category = "दोष संकेत",
                isActive = hasGrahan,
                formationRule = "सूर्य अथवा चंद्रमा की राहु/केतु के साथ युति होने पर।",
                effectSummary = if (hasGrahan) "आत्मबल या मानसिक शांति में उतार-चढ़ाव संभव — प्रातः सूर्य अर्घ्य, गायत्री जप और नियमित दिनचर्या से शुभता।" else "अनुपस्थित — सूर्य व चंद्र ग्रहण दोष से मुक्त हैं।",
            ),
            YogaEvaluation(
                nameHindi = "अंगारक योग संकेत",
                category = "दोष संकेत",
                isActive = hasAngarak,
                formationRule = "मंगल की राहु अथवा केतु के साथ युति होने पर।",
                effectSummary = if (hasAngarak) "प्रबल ऊर्जा व तीव्र निर्णय क्षमता; किंतु क्रोध, विवाद व जल्दबाज़ी से बचाव तथा हनुमान उपासना अत्यंत हितकर।" else "अनुपस्थित — मंगल राहु/केतु युति से मुक्त हैं।",
            ),
        )
    }

    fun buildLifeAreas(chart: CustomKundliChart): List<LifeAreaForecast> {
        val byId = chart.placements.associateBy { it.id }
        fun lord(h: Int): String = rashiLordIds[(chart.lagnaRashiIndex + h - 1) % 12]
        fun placedHouse(id: String): Int = byId[id]?.let { houseBetween(chart.lagnaRashiIndex, it.rashiIndex) } ?: 1
        fun dignityOf(id: String): String = byId[id]?.let { dignityLabel(id, it.rashiIndex) } ?: "सामान्य"
        fun strengthFor(h: Int): String {
            val lId = lord(h)
            val ph = placedHouse(lId)
            val d = dignityOf(lId)
            return when {
                d in listOf("उच्च", "स्वराशि") || ph in listOf(1, 4, 5, 7, 9, 10, 11) -> "अनुकूल / सबल"
                ph in listOf(6, 8, 12) || d == "नीच" -> "परिश्रम / उपाय अपेक्षित"
                else -> "संतुलित / मध्यम"
            }
        }

        val l1 = lord(1); val l5 = lord(5); val l7 = lord(7); val l9 = lord(9); val l10 = lord(10)
        return listOf(
            LifeAreaForecast(
                titleHindi = "१. व्यक्तित्व, स्वास्थ्य एवं आयु बल",
                houseRef = "लग्न (१), षष्ठ (६), अष्टम (८) भाव",
                lordSummary = "लग्नेश: ${planetHindiById[l1]} (${toDevanagariDigits(placedHouse(l1))}वाँ भाव, ${dignityOf(l1)})",
                guidanceText = "लग्नेश की स्थिति शरीर की जीवनी-शक्ति व आत्मविश्वास को निर्देशित करती है। नियमित व्यायाम, सूर्योदय से पूर्व जागरण व संतुलित आहार से रोग-प्रतिरोधक क्षमता उत्तम बनी रहती है।",
                strengthTag = strengthFor(1),
            ),
            LifeAreaForecast(
                titleHindi = "२. शिक्षा, बुद्धि एवं संतान सुख",
                houseRef = "चतुर्थ (४), पंचम (५) भाव • गुरु, बुध",
                lordSummary = "पंचमेश: ${planetHindiById[l5]} (${toDevanagariDigits(placedHouse(l5))}वाँ भाव, ${dignityOf(l5)}) • गुरु: ${toDevanagariDigits(placedHouse("jupiter"))}वाँ भाव",
                guidanceText = "विद्या, रचनात्मक निर्णय और संतान पक्ष के लिए पंचमेश एवं गुरु का बल महत्वपूर्ण है। स्वाध्याय, एकाग्रता व गुरुजनों के सम्मान से शैक्षणिक व बौद्धिक उपलब्धियाँ प्रबल होती हैं।",
                strengthTag = strengthFor(5),
            ),
            LifeAreaForecast(
                titleHindi = "३. करियर, व्यापार एवं आर्थिक समृद्धि",
                houseRef = "धन (२), दशम (१०), एकादश (११) भाव • शनि, सूर्य",
                lordSummary = "दशमेश: ${planetHindiById[l10]} (${toDevanagariDigits(placedHouse(l10))}वाँ भाव, ${dignityOf(l10)}) • शनि: ${toDevanagariDigits(placedHouse("saturn"))}वाँ भाव",
                guidanceText = "दशम भाव कर्म-दिशा और एकादश भाव आय को दर्शाता है। अपनी महादशा/अंतर्दशा के अनुकूल क्षेत्र का चयन करने से कार्यक्षेत्र में स्थायी पदोन्नति व आर्थिक संचय सुदृढ़ होता है।",
                strengthTag = strengthFor(10),
            ),
            LifeAreaForecast(
                titleHindi = "४. विवाह, दांपत्य सुख एवं साझेदारी",
                houseRef = "सप्तम (७) भाव • शुक्र, गुरु, मंगल",
                lordSummary = "सप्तमेश: ${planetHindiById[l7]} (${toDevanagariDigits(placedHouse(l7))}वाँ भाव, ${dignityOf(l7)}) • शुक्र: ${toDevanagariDigits(placedHouse("venus"))}वाँ भाव",
                guidanceText = "दांपत्य में सौहार्द और विश्वास के लिए सप्तमेश व नवमांश (D-9) लग्न का विचार अनिवार्य है। परस्पर सम्मान, धैर्यपूर्ण संवाद और मांगलिक परिहार के अनुरूप मिलान सुखद जीवन की नींव है।",
                strengthTag = strengthFor(7),
            ),
            LifeAreaForecast(
                titleHindi = "५. भाग्य, धर्म, विदेश यात्रा एवं मोक्ष",
                houseRef = "नवम (९), द्वादश (१२) भाव • गुरु, राहु, केतु",
                lordSummary = "नवमेश: ${planetHindiById[l9]} (${toDevanagariDigits(placedHouse(l9))}वाँ भाव, ${dignityOf(l9)}) • राहु: ${toDevanagariDigits(placedHouse("rahu"))}वाँ भाव",
                guidanceText = "धर्म, तीर्थ, उच्च चिंतन और विदेशी प्रवास नवम-द्वादश भावों से देखे जाते हैं। निष्काम सेवा, माता-पिता का आशीर्वाद व नियमित मंत्र-ध्यान भाग्य-द्वार को निरंतर प्रज्वलित रखते हैं।",
                strengthTag = strengthFor(9),
            ),
        )
    }

    fun buildChronologicalDashas(
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        startingLordHindi: String,
        balanceLabel: String,
    ): List<PdfDatedMahadasha> {
        val todayMs = System.currentTimeMillis()
        val fmtShort = SimpleDateFormat("MMM yyyy", Locale.US)
        val fmtFull = SimpleDateFormat("dd/MM/yy", Locale.US)

        val startId = GrahaRemedyDashaData.idForHindiName(startingLordHindi)
        val startIdx = GrahaRemedyDashaData.vimshottariOrder.indexOf(startId).takeIf { it >= 0 } ?: 0

        val nums = Regex("\\d+").findAll(balanceLabel).mapNotNull { it.value.toIntOrNull() }.toList()
        val balY = nums.getOrElse(0) { GrahaRemedyDashaData.dashaInfoFor(startId).years }
        val balM = nums.getOrElse(1) { 0 }
        val balD = nums.getOrElse(2) { 0 }
        val balanceDays = balY * DAYS_PER_YEAR + balM * 30.437 + balD

        val birthCal = Calendar.getInstance().apply {
            set(birthYear, (birthMonth - 1).coerceIn(0, 11), birthDay.coerceIn(1, 28), 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val birthMs = birthCal.timeInMillis
        var curStartMs = birthMs

        return (0 until 9).map { step ->
            val mId = GrahaRemedyDashaData.vimshottariOrder[(startIdx + step) % 9]
            val mInfo = GrahaRemedyDashaData.dashaInfoFor(mId)
            val fullDays = mInfo.years * DAYS_PER_YEAR
            val spanDays = if (step == 0) balanceDays.coerceAtLeast(30.0) else fullDays
            val endMs = curStartMs + (spanDays * MS_PER_DAY).toLong()
            val theoreticalStartMs = if (step == 0) endMs - (fullDays * MS_PER_DAY).toLong() else curStartMs

            val mStatus = when {
                todayMs < curStartMs -> PdfDashaStatus.UPCOMING
                todayMs > endMs -> PdfDashaStatus.PAST
                else -> PdfDashaStatus.CURRENT
            }

            val aStartIdx = GrahaRemedyDashaData.vimshottariOrder.indexOf(mId).takeIf { it >= 0 } ?: 0
            var aCursorMs = theoreticalStartMs
            val datedAntars = (0 until 9).mapNotNull { aOffset ->
                val aId = GrahaRemedyDashaData.vimshottariOrder[(aStartIdx + aOffset) % 9]
                val aInfo = GrahaRemedyDashaData.dashaInfoFor(aId)
                val aDays = (mInfo.years * aInfo.years) / 120.0 * DAYS_PER_YEAR
                val aEndMs = aCursorMs + (aDays * MS_PER_DAY).toLong()
                val rawStart = aCursorMs
                aCursorMs = aEndMs

                if (step == 0 && aEndMs <= birthMs) return@mapNotNull null

                val shownStart = if (step == 0 && rawStart < birthMs) birthMs else rawStart
                val aStatus = when {
                    todayMs < shownStart -> PdfDashaStatus.UPCOMING
                    todayMs > aEndMs -> PdfDashaStatus.PAST
                    else -> PdfDashaStatus.CURRENT
                }
                val totalRounded = ((mInfo.years * aInfo.years) / 10.0 * 30.0).roundToInt()
                val dy = totalRounded / 360
                val dm = (totalRounded % 360) / 30
                val dd = totalRounded % 30
                val durStr = buildString {
                    if (dy > 0) append("${dy}व ")
                    if (dm > 0) append("${dm}मा ")
                    if (dd > 0 || (dy == 0 && dm == 0)) append("${dd}दि")
                }.trim()

                PdfDatedAntardasha(
                    antarId = aId,
                    antarNameHindi = aInfo.nameHindi.removeSuffix(" महादशा"),
                    startMs = shownStart,
                    endMs = aEndMs,
                    startLabel = fmtFull.format(shownStart),
                    endLabel = fmtFull.format(aEndMs),
                    durationLabel = durStr,
                    relationLabel = GrahaRemedyDashaData.relationLabel(mId, aId),
                    isChhidra = aOffset == 8,
                    status = aStatus,
                    eventHeadline = aInfo.themeHeadline,
                )
            }

            val item = PdfDatedMahadasha(
                dashaId = mId,
                nameHindi = mInfo.nameHindi,
                fullYears = mInfo.years,
                displayStartMs = curStartMs,
                endMs = endMs,
                rangeLabel = "${fmtShort.format(curStartMs)} – ${fmtShort.format(endMs)}",
                isBirthBalance = step == 0,
                status = mStatus,
                antardashas = datedAntars,
            )
            curStartMs = endMs
            item
        }
    }

    fun buildFullContext(
        chart: CustomKundliChart,
        analysis: ManglikAnalysis,
        birthYear: Int? = null,
        birthMonth: Int? = null,
        birthDay: Int? = null,
        city: WorldCity = WorldCitiesData.allCities.first(),
    ): PdfFullReportContext {
        val chandra = buildChandraChart(chart)
        val navamsa = buildNavamsaChart(chart)
        val gochar = GocharCalculator.computeCurrentGochar(chart, city = city)
        val panchanga = chart.panchanga

        val hasExact = birthYear != null && birthMonth != null && birthDay != null && panchanga != null
        val y = birthYear ?: Calendar.getInstance().get(Calendar.YEAR) - 25
        val m = birthMonth ?: 1
        val d = birthDay ?: 1
        val lord = panchanga?.moonNakshatraLord ?: run {
            val moon = chart.placements.find { it.id == "moon" }
            val (nakName, _) = (moon ?: chart.placements.first()).nakshatraAndPada()
            val idx = AshtakootaMilanCalculator.all27Nakshatras.indexOfFirst { it.nameHindi == nakName }.coerceAtLeast(0)
            val lords = listOf("केतु", "शुक्र", "सूर्य", "चंद्र", "मंगल", "राहु", "गुरु", "शनि", "बुध")
            lords[idx % 9]
        }
        val bal = panchanga?.dashaBalanceLabel ?: run {
            val info = GrahaRemedyDashaData.dashaInfoFor(lord)
            "$lord: ${info.years} वर्ष 0 माह 0 दिन"
        }
        val timeline = buildChronologicalDashas(y, m, d, lord, bal)
        val birthDisp = if (birthYear != null && birthMonth != null && birthDay != null) {
            String.format(Locale.US, "%02d/%02d/%04d", birthDay, birthMonth, birthYear)
        } else {
            "अनुमानित (मैनुअल कुंडली)"
        }

        return PdfFullReportContext(
            chart = chart,
            analysis = analysis,
            chandraChart = chandra,
            navamsaChart = navamsa,
            gocharReport = gochar,
            dashaTimeline = timeline,
            hasExactBirthDate = hasExact,
            birthDateDisplay = birthDisp,
            houseRows = buildHouseRows(chart),
            yogas = evaluateYogas(chart),
            lifeAreas = buildLifeAreas(chart),
        )
    }
}
