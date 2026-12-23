package com.example.data

import kotlin.math.floor

enum class VargaChartType(
    val code: String,
    val titleHindi: String,
    val shortLabel: String,
    val significanceHindi: String,
    val divisionCount: Int,
) {
    D3_DREKKANA(
        code = "D-3",
        titleHindi = "द्रेष्काण चक्र (D-3)",
        shortLabel = "D-3 द्रेष्काण",
        significanceHindi = "पराक्रम, छोटे भाई-बहन, साहस व जीवन-ऊर्जा",
        divisionCount = 3,
    ),
    D1_RASHI(
        code = "D-1",
        titleHindi = "लग्न / राशि कुंडली (D-1)",
        shortLabel = "D-1 लग्न",
        significanceHindi = "संपूर्ण जीवन, देह, प्रकृति व मुख्य योग",
        divisionCount = 1,
    ),
    CHANDRA(
        code = "चंद्र",
        titleHindi = "चंद्र कुंडली",
        shortLabel = "चंद्र कुंडली",
        significanceHindi = "मन, भावनाएँ, जन-संबंध व गोचर फल आधार",
        divisionCount = 1,
    ),
    BHAVA_CHALIT(
        code = "चलित",
        titleHindi = "भाव चलित चक्र",
        shortLabel = "भाव चलित",
        significanceHindi = "सटीक भाव-संधि (±१५°) के अनुसार ग्रहों का वास्तविक भाव",
        divisionCount = 1,
    ),
    D2_HORA(
        code = "D-2",
        titleHindi = "होरा चक्र (D-2)",
        shortLabel = "D-2 होरा",
        significanceHindi = "धन, संचित संपत्ति, परिवार व वाणी",
        divisionCount = 2,
    ),
    D4_CHATURTHAMSA(
        code = "D-4",
        titleHindi = "चतुर्थांश चक्र (D-4)",
        shortLabel = "D-4 चतुर्थांश",
        significanceHindi = "भाग्य, भूमि, भवन, संपत्ति व गृह-सुख",
        divisionCount = 4,
    ),
    D7_SAPTAMSA(
        code = "D-7",
        titleHindi = "सप्तांश चक्र (D-7)",
        shortLabel = "D-7 सप्तांश",
        significanceHindi = "संतान सुख, सृजनशीलता व वंश वृद्धि",
        divisionCount = 7,
    ),
    D9_NAVAMSA(
        code = "D-9",
        titleHindi = "नवांश चक्र (D-9)",
        shortLabel = "D-9 नवांश",
        significanceHindi = "विवाह, दांपत्य, धर्म व ग्रहों का आंतरिक बल",
        divisionCount = 9,
    ),
    D10_DASHAMSA(
        code = "D-10",
        titleHindi = "दशमांश चक्र (D-10)",
        shortLabel = "D-10 दशमांश",
        significanceHindi = "करियर, व्यवसाय, पद-प्रतिष्ठा व कर्म क्षेत्र",
        divisionCount = 10,
    ),
    D12_DWADASHAMSA(
        code = "D-12",
        titleHindi = "द्वादशांश चक्र (D-12)",
        shortLabel = "D-12 द्वादशांश",
        significanceHindi = "माता-पिता, पूर्वज व पारिवारिक संस्कार",
        divisionCount = 12,
    ),
    D16_SHODASHAMSA(
        code = "D-16",
        titleHindi = "षोडशांश चक्र (D-16)",
        shortLabel = "D-16 षोडशांश",
        significanceHindi = "वाहन, सुख-सुविधाएँ, ऐश्वर्य व मानसिक आनंद",
        divisionCount = 16,
    ),
    D20_VIMSHAMSA(
        code = "D-20",
        titleHindi = "विंशांश चक्र (D-20)",
        shortLabel = "D-20 विंशांश",
        significanceHindi = "आध्यात्मिक साधना, भक्ति, उपासना व गुरु कृपा",
        divisionCount = 20,
    ),
    D24_CHATURVIMSHAMSA(
        code = "D-24",
        titleHindi = "चतुर्विंशांश चक्र (D-24)",
        shortLabel = "D-24 सिद्धांश",
        significanceHindi = "उच्च शिक्षा, विद्या, शोध व ज्ञान सिद्धि",
        divisionCount = 24,
    ),
    D27_SAPTAVIMSHAMSA(
        code = "D-27",
        titleHindi = "सप्तविंशांश चक्र (D-27)",
        shortLabel = "D-27 भांश",
        significanceHindi = "शारीरिक-मानसिक बल, सहनशक्ति व कमजोरियाँ",
        divisionCount = 27,
    ),
    D30_TRIMSHAMSA(
        code = "D-30",
        titleHindi = "त्रिंशांश चक्र (D-30)",
        shortLabel = "D-30 त्रिंशांश",
        significanceHindi = "अरिष्ट, चुनौतियाँ, चरित्र व सूक्ष्म दोष विचार",
        divisionCount = 30,
    ),
    D40_KHAVEDAMSA(
        code = "D-40",
        titleHindi = "खवेदांश चक्र (D-40)",
        shortLabel = "D-40 खवेदांश",
        significanceHindi = "मातृ पक्षीय संस्कार, शुभ-अशुभ संचित फल",
        divisionCount = 40,
    ),
    D45_AKSHAVEDAMSA(
        code = "D-45",
        titleHindi = "अक्षवेदांश चक्र (D-45)",
        shortLabel = "D-45 अक्षवेदांश",
        significanceHindi = "पितृ पक्षीय संस्कार, नैतिक आचरण व सूक्ष्म योग",
        divisionCount = 45,
    ),
    D60_SHASHTIAMSA(
        code = "D-60",
        titleHindi = "षष्ट्यंश चक्र (D-60)",
        shortLabel = "D-60 षष्ट्यंश",
        significanceHindi = "पूर्वजन्म कर्म, सूक्ष्मतम फल व निर्णायक भाग्य",
        divisionCount = 60,
    ),
}

data class VargaPlanetEntry(
    val id: String,
    val nameHindi: String,
    val isRetrograde: Boolean,
    val d1RashiIndex: Int,
    val d1RashiName: String,
    val d1Degree: Float,
    val d1AbsoluteDeg: Float,
    val d1House: Int,
    val partNumber: Int,
    val partLabel: String,
    val vargaRashiIndex: Int,
    val vargaRashiName: String,
    val vargaDegree: Float,
    val vargaAbsoluteDeg: Float,
    val vargaHouse: Int,
    val vargaLordName: String,
    val isVargottama: Boolean,
)

data class VargaChartAnalysis(
    val chartType: VargaChartType,
    val personName: String,
    val d1LagnaRashiIndex: Int,
    val d1LagnaRashiName: String,
    val d1LagnaDegree: Float,
    val vargaLagnaRashiIndex: Int,
    val vargaLagnaRashiName: String,
    val vargaLagnaDegree: Float,
    val vargaHousePlanets: Map<Int, List<String>>,
    val entries: List<VargaPlanetEntry>,
    val houseCusps: List<HouseCuspInfo>,
)

object VargaChartCalculator {

    private fun norm360(deg: Float): Float {
        var d = deg % 360f
        if (d < 0f) d += 360f
        return d
    }

    private fun isOddSign(rashiIndex: Int): Boolean = (rashiIndex % 2) == 0 // 0=Aries(odd), 1=Taurus(even)...

    private fun modality(rashiIndex: Int): Int = rashiIndex % 3 // 0=Movable(चर), 1=Fixed(स्थिर), 2=Dual(द्विस्वभाव)

    private fun element(rashiIndex: Int): Int = rashiIndex % 4 // 0=Fire, 1=Earth, 2=Air, 3=Water

    private data class MappedPos(
        val rashiIndex: Int,
        val degreeInSign: Float,
        val part: Int,
        val partLabel: String,
    )

    private fun mapToVarga(type: VargaChartType, rashiIndex: Int, degInSign: Float): MappedPos {
        val deg = degInSign.coerceIn(0f, 29.9999f)
        val odd = isOddSign(rashiIndex)
        val mod = modality(rashiIndex)
        val elem = element(rashiIndex)

        return when (type) {
            VargaChartType.D1_RASHI, VargaChartType.CHANDRA, VargaChartType.BHAVA_CHALIT ->
                MappedPos(rashiIndex, deg, 1, "मूल राशि अंश")

            VargaChartType.D2_HORA -> {
                val part = if (deg < 15f) 1 else 2
                val target = if (odd) {
                    if (part == 1) 4 else 3 // Odd: Sun(Leo), Moon(Cancer)
                } else {
                    if (part == 1) 3 else 4 // Even: Moon(Cancer), Sun(Leo)
                }
                val newDeg = ((deg % 15f) * 2f).coerceIn(0f, 29.9999f)
                val label = if (target == 4) "सूर्य होरा (सिंह)" else "चंद्र होरा (कर्क)"
                MappedPos(target, newDeg, part, label)
            }

            VargaChartType.D3_DREKKANA -> {
                val (r, d, p) = DrekkanaCalculator.drekkanaRashiAndDeg(rashiIndex, deg)
                val label = when (p) {
                    1 -> "प्रथम द्रेष्काण (०°–१०°)"
                    2 -> "द्वितीय द्रेष्काण (१०°–२०°)"
                    else -> "तृतीय द्रेष्काण (२०°–३०°)"
                }
                MappedPos(r, d, p, label)
            }

            VargaChartType.D4_CHATURTHAMSA -> {
                val part0 = floor(deg / 7.5f).toInt().coerceIn(0, 3)
                val target = (rashiIndex + part0 * 3) % 12
                val newDeg = ((deg - part0 * 7.5f) * 4f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "चतुर्थांश ${part0 + 1}/4")
            }

            VargaChartType.D7_SAPTAMSA -> {
                val span = 30f / 7f
                val part0 = floor(deg / span).toInt().coerceIn(0, 6)
                val start = if (odd) rashiIndex else (rashiIndex + 6) % 12
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 7f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "सप्तांश ${part0 + 1}/7")
            }

            VargaChartType.D9_NAVAMSA -> {
                val span = 30f / 9f
                val part0 = floor(deg / span).toInt().coerceIn(0, 8)
                val start = when (mod) {
                    0 -> rashiIndex
                    1 -> (rashiIndex + 8) % 12
                    else -> (rashiIndex + 4) % 12
                }
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 9f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "नवांश ${part0 + 1}/9")
            }

            VargaChartType.D10_DASHAMSA -> {
                val span = 3f
                val part0 = floor(deg / span).toInt().coerceIn(0, 9)
                val start = if (odd) rashiIndex else (rashiIndex + 8) % 12
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 10f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "दशमांश ${part0 + 1}/10")
            }

            VargaChartType.D12_DWADASHAMSA -> {
                val span = 2.5f
                val part0 = floor(deg / span).toInt().coerceIn(0, 11)
                val target = (rashiIndex + part0) % 12
                val newDeg = ((deg - part0 * span) * 12f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "द्वादशांश ${part0 + 1}/12")
            }

            VargaChartType.D16_SHODASHAMSA -> {
                val span = 30f / 16f
                val part0 = floor(deg / span).toInt().coerceIn(0, 15)
                val start = when (mod) { 0 -> 0; 1 -> 4; else -> 8 }
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 16f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "षोडशांश ${part0 + 1}/16")
            }

            VargaChartType.D20_VIMSHAMSA -> {
                val span = 30f / 20f
                val part0 = floor(deg / span).toInt().coerceIn(0, 19)
                val start = when (mod) { 0 -> 0; 1 -> 8; else -> 4 }
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 20f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "विंशांश ${part0 + 1}/20")
            }

            VargaChartType.D24_CHATURVIMSHAMSA -> {
                val span = 30f / 24f
                val part0 = floor(deg / span).toInt().coerceIn(0, 23)
                val start = if (odd) 4 else 3
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 24f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "सिद्धांश ${part0 + 1}/24")
            }

            VargaChartType.D27_SAPTAVIMSHAMSA -> {
                val span = 30f / 27f
                val part0 = floor(deg / span).toInt().coerceIn(0, 26)
                val start = when (elem) { 0 -> 0; 1 -> 3; 2 -> 6; else -> 9 }
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 27f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "भांश ${part0 + 1}/27")
            }

            VargaChartType.D30_TRIMSHAMSA -> {
                val (target, part, startDeg, span) = if (odd) {
                    when {
                        deg < 5f -> Quad(0, 1, 0f, 5f)     // Aries (Mars)
                        deg < 10f -> Quad(10, 2, 5f, 5f)   // Aquarius (Saturn)
                        deg < 18f -> Quad(8, 3, 10f, 8f)   // Sagittarius (Jupiter)
                        deg < 25f -> Quad(2, 4, 18f, 7f)   // Gemini (Mercury)
                        else -> Quad(6, 5, 25f, 5f)        // Libra (Venus)
                    }
                } else {
                    when {
                        deg < 5f -> Quad(1, 1, 0f, 5f)     // Taurus (Venus)
                        deg < 12f -> Quad(5, 2, 5f, 7f)    // Virgo (Mercury)
                        deg < 20f -> Quad(11, 3, 12f, 8f)  // Pisces (Jupiter)
                        deg < 25f -> Quad(9, 4, 20f, 5f)   // Capricorn (Saturn)
                        else -> Quad(7, 5, 25f, 5f)        // Scorpio (Mars)
                    }
                }
                val newDeg = (((deg - startDeg) / span) * 30f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part, "त्रिंशांश भाग $part/5")
            }

            VargaChartType.D40_KHAVEDAMSA -> {
                val span = 30f / 40f
                val part0 = floor(deg / span).toInt().coerceIn(0, 39)
                val start = if (odd) 0 else 6
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 40f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "खवेदांश ${part0 + 1}/40")
            }

            VargaChartType.D45_AKSHAVEDAMSA -> {
                val span = 30f / 45f
                val part0 = floor(deg / span).toInt().coerceIn(0, 44)
                val start = when (mod) { 0 -> 0; 1 -> 4; else -> 8 }
                val target = (start + part0) % 12
                val newDeg = ((deg - part0 * span) * 45f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "अक्षवेदांश ${part0 + 1}/45")
            }

            VargaChartType.D60_SHASHTIAMSA -> {
                val span = 0.5f
                val part0 = floor(deg / span).toInt().coerceIn(0, 59)
                val target = (rashiIndex + part0) % 12
                val newDeg = ((deg - part0 * span) * 60f).coerceIn(0f, 29.9999f)
                MappedPos(target, newDeg, part0 + 1, "षष्ट्यंश ${part0 + 1}/60")
            }
        }
    }

    private data class Quad(val a: Int, val b: Int, val c: Float, val d: Float)

    fun analyze(chart: CustomKundliChart, chartType: VargaChartType): VargaChartAnalysis {
        val d1LagnaAbs = norm360(chart.lagnaRashiIndex * 30f + chart.lagnaDegree)
        val moonPlacement = chart.placements.find { it.id == "moon" }

        val (vargaLagnaRashi, vargaLagnaDeg) = when (chartType) {
            VargaChartType.CHANDRA -> {
                val r = moonPlacement?.rashiIndex ?: chart.lagnaRashiIndex
                val d = moonPlacement?.approxDegree ?: chart.lagnaDegree
                r to d
            }
            else -> {
                val m = mapToVarga(chartType, chart.lagnaRashiIndex, chart.lagnaDegree)
                m.rashiIndex to m.degreeInSign
            }
        }
        val vargaLagnaAbs = norm360(vargaLagnaRashi * 30f + vargaLagnaDeg)
        val d1Bhava1Start = norm360(d1LagnaAbs - 15f)

        val housePlanetsMap = mutableMapOf<Int, MutableList<String>>()
        val entries = chart.placements.map { p ->
            val d1Abs = norm360(p.rashiIndex * 30f + p.approxDegree)
            val d1House = ((p.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1
            val mapped = mapToVarga(chartType, p.rashiIndex, p.approxDegree)
            val vargaAbs = norm360(mapped.rashiIndex * 30f + mapped.degreeInSign)

            val vargaHouse = if (chartType == VargaChartType.BHAVA_CHALIT) {
                val rel = norm360(d1Abs - d1Bhava1Start)
                (floor(rel / 30f).toInt().coerceIn(0, 11)) + 1
            } else {
                ((mapped.rashiIndex - vargaLagnaRashi + 12) % 12) + 1
            }

            val label = if (p.isRetrograde && p.id !in listOf("rahu", "ketu")) "${p.nameHindi}(व)" else p.nameHindi
            housePlanetsMap.getOrPut(vargaHouse) { mutableListOf() }.add(label)

            VargaPlanetEntry(
                id = p.id,
                nameHindi = p.nameHindi,
                isRetrograde = p.isRetrograde,
                d1RashiIndex = p.rashiIndex,
                d1RashiName = AshtakootaMilanCalculator.rashiNames[p.rashiIndex],
                d1Degree = p.approxDegree,
                d1AbsoluteDeg = d1Abs,
                d1House = d1House,
                partNumber = mapped.part,
                partLabel = mapped.partLabel,
                vargaRashiIndex = mapped.rashiIndex,
                vargaRashiName = AshtakootaMilanCalculator.rashiNames[mapped.rashiIndex],
                vargaDegree = mapped.degreeInSign,
                vargaAbsoluteDeg = vargaAbs,
                vargaHouse = vargaHouse,
                vargaLordName = AshtakootaMilanCalculator.planetNames[AshtakootaMilanCalculator.rashiLordIndex[mapped.rashiIndex]],
                isVargottama = chartType != VargaChartType.D1_RASHI &&
                    chartType != VargaChartType.CHANDRA &&
                    chartType != VargaChartType.BHAVA_CHALIT &&
                    mapped.rashiIndex == p.rashiIndex,
            )
        }

        // Exact equal-house cusp distribution anchored on active chart's Lagna Madhya (±15°)
        val cusps = (1..12).map { houseNum ->
            val midAbs = norm360(vargaLagnaAbs + (houseNum - 1) * 30f)
            val startAbs = norm360(midAbs - 15f)
            val endAbs = norm360(midAbs + 15f)
            val cuspRashi = (midAbs / 30f).toInt().coerceIn(0, 11)
            val lordName = AshtakootaMilanCalculator.planetNames[AshtakootaMilanCalculator.rashiLordIndex[cuspRashi]]

            val residing = entries.filter { e ->
                if (chartType == VargaChartType.BHAVA_CHALIT) {
                    e.vargaHouse == houseNum
                } else {
                    val rel = norm360(e.vargaAbsoluteDeg - startAbs)
                    rel < 30f
                }
            }.map { e ->
                val shownDeg = if (chartType == VargaChartType.BHAVA_CHALIT) e.d1Degree else e.vargaDegree
                "${e.nameHindi} (${DrekkanaCalculator.formatDMS(shownDeg)})"
            }

            HouseCuspInfo(
                houseNumber = houseNum,
                rashiIndex = cuspRashi,
                rashiName = AshtakootaMilanCalculator.rashiNames[cuspRashi],
                lordName = lordName,
                startAbsDeg = startAbs,
                midAbsDeg = midAbs,
                endAbsDeg = endAbs,
                startInSignDeg = startAbs % 30f,
                midInSignDeg = midAbs % 30f,
                endInSignDeg = endAbs % 30f,
                residingPlanets = residing,
            )
        }

        return VargaChartAnalysis(
            chartType = chartType,
            personName = chart.personName.ifBlank { "सक्रिय कुंडली" },
            d1LagnaRashiIndex = chart.lagnaRashiIndex,
            d1LagnaRashiName = AshtakootaMilanCalculator.rashiNames[chart.lagnaRashiIndex],
            d1LagnaDegree = chart.lagnaDegree,
            vargaLagnaRashiIndex = vargaLagnaRashi,
            vargaLagnaRashiName = AshtakootaMilanCalculator.rashiNames[vargaLagnaRashi],
            vargaLagnaDegree = vargaLagnaDeg,
            vargaHousePlanets = housePlanetsMap.mapValues { it.value.toList() },
            entries = entries,
            houseCusps = cusps,
        )
    }
}
