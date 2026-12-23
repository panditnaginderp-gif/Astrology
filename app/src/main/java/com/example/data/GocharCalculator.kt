package com.example.data

import java.util.Calendar
import java.util.Locale

enum class GocharStatus(val labelHindi: String) {
    AUSPICIOUS("शुभ गोचर"),
    VEDHA_BLOCKED("वेध प्रभावित"),
    MIXED("मिश्रित / सावधानी"),
    CHALLENGING("चुनौतीपूर्ण गोचर"),
}

data class GocharPlanetResult(
    val planetId: String,
    val nameHindi: String,
    val transitRashiIndex: Int,
    val transitRashiName: String,
    val transitDms: String,
    val transitNakshatra: String,
    val transitPada: Int,
    val isRetrograde: Boolean,
    val houseFromMoon: Int,
    val houseFromLagna: Int,
    val status: GocharStatus,
    val vedhaByPlanet: String?,
    val predictionText: String,
)

data class GocharReport(
    val transitDateLabel: String,
    val natalMoonRashiName: String,
    val natalLagnaRashiName: String,
    val overallScorePercent: Int,
    val sadeSatiHeadline: String,
    val sadeSatiDetail: String,
    val isSadeSatiActive: Boolean,
    val isDhaiyaActive: Boolean,
    val guruTransitNote: String,
    val planetResults: List<GocharPlanetResult>,
    val transitChart: CustomKundliChart,
)

object GocharCalculator {

    // Classical Phaladeepika / Brihat Samhita benefic transit houses from Natal Moon
    private val beneficFromMoon: Map<String, Set<Int>> = mapOf(
        "sun" to setOf(3, 6, 10, 11),
        "moon" to setOf(1, 3, 6, 7, 10, 11),
        "mars" to setOf(3, 6, 11),
        "mercury" to setOf(2, 4, 6, 8, 10, 11),
        "jupiter" to setOf(2, 5, 7, 9, 11),
        "venus" to setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
        "saturn" to setOf(3, 6, 11),
        "rahu" to setOf(3, 6, 11),
        "ketu" to setOf(3, 6, 11),
    )

    // Classical Vedha (obstruction) house mapping: planet -> (beneficHouse -> vedhaHouse)
    private val vedhaMap: Map<String, Map<Int, Int>> = mapOf(
        "sun" to mapOf(3 to 9, 6 to 12, 10 to 4, 11 to 5),
        "moon" to mapOf(1 to 5, 3 to 9, 6 to 12, 7 to 2, 10 to 4, 11 to 8),
        "mars" to mapOf(3 to 12, 6 to 9, 11 to 5),
        "mercury" to mapOf(2 to 5, 4 to 3, 6 to 9, 8 to 1, 10 to 8, 11 to 12),
        "jupiter" to mapOf(2 to 12, 5 to 4, 7 to 3, 9 to 10, 11 to 8),
        "venus" to mapOf(1 to 8, 2 to 7, 3 to 1, 4 to 10, 5 to 9, 8 to 5, 9 to 11, 11 to 6, 12 to 3),
        "saturn" to mapOf(3 to 12, 6 to 9, 11 to 5),
    )

    private fun houseBetween(fromRashi: Int, toRashi: Int): Int =
        ((toRashi - fromRashi + 12) % 12) + 1

    fun computeCurrentGochar(
        natalChart: CustomKundliChart,
        year: Int? = null,
        month: Int? = null,
        day: Int? = null,
        hour: Int? = null,
        minute: Int? = null,
        city: WorldCity = WorldCitiesData.allCities.first(),
    ): GocharReport {
        val cal = Calendar.getInstance()
        val y = year ?: cal.get(Calendar.YEAR)
        val m = month ?: (cal.get(Calendar.MONTH) + 1)
        val d = day ?: cal.get(Calendar.DAY_OF_MONTH)
        val h = hour ?: cal.get(Calendar.HOUR_OF_DAY)
        val min = minute ?: cal.get(Calendar.MINUTE)

        val transitChart = KundliMakerEngine.computeApproxChart(
            personName = "गोचर कुंडली ($d/$m/$y)",
            day = d,
            month = m,
            year = y,
            hour = h,
            minute = min,
            city = city,
        )

        val natalMoonRashi = natalChart.placements.find { it.id == "moon" }?.rashiIndex ?: natalChart.lagnaRashiIndex
        val natalLagnaRashi = natalChart.lagnaRashiIndex

        // Map transit houseFromMoon -> list of transiting planets there (for Vedha check)
        val moonHouseOccupants = mutableMapOf<Int, MutableList<PlanetPlacement>>()
        transitChart.placements.forEach { p ->
            val hMoon = houseBetween(natalMoonRashi, p.rashiIndex)
            moonHouseOccupants.getOrPut(hMoon) { mutableListOf() }.add(p)
        }

        var goodPoints = 0
        val results = transitChart.placements.map { p ->
            val hMoon = houseBetween(natalMoonRashi, p.rashiIndex)
            val hLagna = houseBetween(natalLagnaRashi, p.rashiIndex)
            val isBenefic = beneficFromMoon[p.id]?.contains(hMoon) == true

            // Check classical Vedha obstruction (Sun-Saturn & Moon-Mercury are mutual exceptions!)
            val vedhaHouse = vedhaMap[p.id]?.get(hMoon)
            val obstructingPlanet = if (isBenefic && vedhaHouse != null) {
                moonHouseOccupants[vedhaHouse]?.firstOrNull { other ->
                    other.id != p.id && !isVedhaException(p.id, other.id)
                }
            } else {
                null
            }

            val status = when {
                isBenefic && obstructingPlanet == null -> {
                    goodPoints += 100
                    GocharStatus.AUSPICIOUS
                }
                isBenefic && obstructingPlanet != null -> {
                    goodPoints += 60
                    GocharStatus.VEDHA_BLOCKED
                }
                hMoon in setOf(4, 8, 12) -> {
                    goodPoints += 25
                    GocharStatus.CHALLENGING
                }
                else -> {
                    goodPoints += 45
                    GocharStatus.MIXED
                }
            }

            val (nak, pada) = p.nakshatraAndPada()
            val pred = buildTransitPrediction(p.id, hMoon, hLagna, status, obstructingPlanet?.nameHindi)

            GocharPlanetResult(
                planetId = p.id,
                nameHindi = p.nameHindi,
                transitRashiIndex = p.rashiIndex,
                transitRashiName = KundliMakerEngine.rashiNames[p.rashiIndex],
                transitDms = p.formatDMS(),
                transitNakshatra = nak,
                transitPada = pada,
                isRetrograde = p.isRetrograde && p.id !in listOf("rahu", "ketu"),
                houseFromMoon = hMoon,
                houseFromLagna = hLagna,
                status = status,
                vedhaByPlanet = obstructingPlanet?.nameHindi,
                predictionText = pred,
            )
        }

        // Shani Sade Sati & Dhaiya Analysis
        val saturnH = results.find { it.planetId == "saturn" }?.houseFromMoon ?: 1
        val (ssHeadline, ssDetail, isSS, isDhaiya) = when (saturnH) {
            12 -> Quad(
                "शनि साढ़ेसाती सक्रिय — प्रथम चरण (उदय)",
                "गोचर शनि जन्म चंद्र से १२वें भाव में हैं। खर्चों में वृद्धि, यात्रा/स्थान परिवर्तन और अनुशासन की आवश्यकता रहती है।",
                true,
                false,
            )
            1 -> Quad(
                "शनि साढ़ेसाती सक्रिय — द्वितीय चरण (शिखर)",
                "गोचर शनि जन्म चंद्र के ऊपर से संचरण कर रहे हैं। यह आत्ममंथन, कठिन परिश्रम, स्वास्थ्य व मानसिक धैर्य की मुख्य परीक्षा का काल है।",
                true,
                false,
            )
            2 -> Quad(
                "शनि साढ़ेसाती सक्रिय — तृतीय चरण (अस्त)",
                "गोचर शनि जन्म चंद्र से २रे भाव में हैं। अब दबाव क्रमशः कम होता है; वाणी, कुटुंब व आर्थिक बचत पर ध्यान दें।",
                true,
                false,
            )
            4 -> Quad(
                "कंटक शनि / छोटी ढैय्या सक्रिय (४था भाव)",
                "गोचर शनि चंद्र से चतुर्थ भाव में हैं। घर-परिवार, माता के स्वास्थ्य व कार्यस्थल पर धैर्यपूर्ण प्रयास शुभ रहेंगे।",
                false,
                true,
            )
            8 -> Quad(
                "अष्टम शनि / छोटी ढैय्या सक्रिय (८वाँ भाव)",
                "गोचर शनि चंद्र से अष्टम भाव में हैं। स्वास्थ्य, अचानक खर्च और बड़े जोखिम वाले निर्णयों में विशेष सतर्कता रखें।",
                false,
                true,
            )
            else -> Quad(
                "साढ़ेसाती व ढैय्या से मुक्त",
                "वर्तमान में शनि जन्म चंद्र से ${saturnH}वें भाव में हैं — न साढ़ेसाती है और न ही ढैय्या।",
                false,
                false,
            )
        }

        // Guru Gochar Note
        val jupH = results.find { it.planetId == "jupiter" }?.houseFromMoon ?: 1
        val guruNote = if (jupH in setOf(2, 5, 7, 9, 11)) {
            "गुरु बल अनुकूल (चंद्र से ${jupH}वाँ भाव): ज्ञान, धन, विवाह, संतान व शुभ कार्यों के लिए अत्यंत सहायक समय।"
        } else {
            "गुरु मध्यम गोचर (चंद्र से ${jupH}वाँ भाव): प्रयासों से प्रगति होगी; विशेष शुभ कार्यों में दशा व लग्न बल का विचार करें।"
        }

        val dateLabel = String.format(Locale.US, "%02d/%02d/%04d • %02d:%02d", d, m, y, h, min)
        val overallScore = (goodPoints / results.size.coerceAtLeast(1)).coerceIn(0, 100)

        return GocharReport(
            transitDateLabel = dateLabel,
            natalMoonRashiName = KundliMakerEngine.rashiNames[natalMoonRashi],
            natalLagnaRashiName = KundliMakerEngine.rashiNames[natalLagnaRashi],
            overallScorePercent = overallScore,
            sadeSatiHeadline = ssHeadline,
            sadeSatiDetail = ssDetail,
            isSadeSatiActive = isSS,
            isDhaiyaActive = isDhaiya,
            guruTransitNote = guruNote,
            planetResults = results,
            transitChart = transitChart,
        )
    }

    private fun isVedhaException(a: String, b: String): Boolean {
        val pair = setOf(a, b)
        return pair == setOf("sun", "saturn") || pair == setOf("moon", "mercury")
    }

    private fun buildTransitPrediction(
        planetId: String,
        hMoon: Int,
        hLagna: Int,
        status: GocharStatus,
        vedhaBy: String?,
    ): String {
        val base = when (planetId) {
            "sun" -> if (status == GocharStatus.AUSPICIOUS) "मान-सम्मान, सरकारी कार्यों व आत्मबल में वृद्धि के प्रबल योग।" else "थकान, अधिकारियों से मतभेद या पिता संबंधी विषयों में संयम रखें।"
            "moon" -> if (status == GocharStatus.AUSPICIOUS) "मन प्रसन्न, दैनिक कार्य सुगम और भावनात्मक संतुलन अच्छा रहेगा।" else "मन में चंचलता, व्यर्थ चिंता या अनावश्यक खर्च बढ़ सकता है।"
            "mars" -> if (status == GocharStatus.AUSPICIOUS) "साहस, भूमि-कार्यों में लाभ, प्रतियोगिता सफलता व ऊर्जा में वृद्धि।" else "क्रोध, जल्दबाज़ी, विवाद या चोट से सावधानी बरतें।"
            "mercury" -> if (status == GocharStatus.AUSPICIOUS) "व्यापार, संचार, लेखन, पढ़ाई व वित्तीय निर्णयों में अनुकूलता।" else "कागज़ी कार्यों व संवाद में भ्रम या जल्दबाज़ी से बचें।"
            "jupiter" -> if (status == GocharStatus.AUSPICIOUS) "भाग्य वृद्धि, धन, शिक्षा, संतान/विवाह व गुरुजनों का आशीर्वाद।" else "अति-विश्वास से बचें, बजट व स्वास्थ्य अनुशासन बनाए रखें।"
            "venus" -> if (status == GocharStatus.AUSPICIOUS) "सुख-सुविधा, प्रेम/दांपत्य मधुरता, कला व धन लाभ में शुभता।" else "अनावश्यक भोग-व्यय या संबंधों में गलतफहमी से सावधान रहें।"
            "saturn" -> if (status == GocharStatus.AUSPICIOUS) "परिश्रम से स्थायी सफलता, लाभ व करियर में सुदृढ़ विस्तार।" else "धीमी प्रगति, जिम्मेदारी का दबाव व जोड़ों/थकान का ध्यान रखें।"
            "rahu" -> if (status == GocharStatus.AUSPICIOUS) "अचानक अवसर, आधुनिक/विदेशी कार्यों व तकनीकी लाभ का समय।" else "भ्रम, अनिश्चितता व अनावश्यक जोखिम से दूर रहें।"
            "ketu" -> if (status == GocharStatus.AUSPICIOUS) "अंतर्दृष्टि, आध्यात्मिक शांति व गूढ़ कार्यों में सफलता।" else "अलगाव की भावना, अनिर्णय या स्थान परिवर्तन की स्थिति।"
            else -> "दशा व ग्रह बल के साथ संयुक्त विश्लेषण करें।"
        }
        val vedhaTxt = if (vedhaBy != null) " (वेध: $vedhaBy के कारण शुभ फल आंशिक रूप से बाधित)।" else ""
        return "चंद्र से ${hMoon}वाँ • लग्न से ${hLagna}वाँ: $base$vedhaTxt"
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
