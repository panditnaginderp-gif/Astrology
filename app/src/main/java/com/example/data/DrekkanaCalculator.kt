package com.example.data

import kotlin.math.floor
import kotlin.math.roundToInt

data class DrekkanaPlanetEntry(
    val id: String,
    val nameHindi: String,
    val isRetrograde: Boolean,
    val d1RashiIndex: Int,
    val d1RashiName: String,
    val d1Degree: Float,
    val d1AbsoluteDeg: Float,
    val d1House: Int,
    val drekkanaPart: Int, // 1 (0-10°), 2 (10-20°), 3 (20-30°)
    val drekkanaSpanLabel: String,
    val d3RashiIndex: Int,
    val d3RashiName: String,
    val d3Degree: Float,
    val d3House: Int,
    val d3LordName: String,
)

data class HouseCuspInfo(
    val houseNumber: Int,
    val rashiIndex: Int,
    val rashiName: String,
    val lordName: String,
    val startAbsDeg: Float,
    val midAbsDeg: Float,
    val endAbsDeg: Float,
    val startInSignDeg: Float,
    val midInSignDeg: Float,
    val endInSignDeg: Float,
    val residingPlanets: List<String>,
)

data class DrekkanaChartAnalysis(
    val personName: String,
    val lagnaRashiIndex: Int,
    val lagnaRashiName: String,
    val lagnaDegree: Float,
    val d3LagnaRashiIndex: Int,
    val d3LagnaRashiName: String,
    val d3HousePlanets: Map<Int, List<String>>,
    val entries: List<DrekkanaPlanetEntry>,
    val houseCusps: List<HouseCuspInfo>,
)

object DrekkanaCalculator {

    private fun norm360(deg: Float): Float {
        var d = deg % 360f
        if (d < 0f) d += 360f
        return d
    }

    fun formatDMS(degInSign: Float): String {
        val totalSeconds = (degInSign.coerceIn(0f, 29.9999f).toDouble() * 3600.0).roundToInt()
            .coerceIn(0, 30 * 3600 - 1)
        val d = totalSeconds / 3600
        val rem = totalSeconds % 3600
        val m = rem / 60
        val s = rem % 60
        return String.format("%02d°%02d′%02d″", d, m, s)
    }

    fun formatShortDeg(deg: Float): String = String.format("%.1f°", norm360(deg))

    /**
     * Classical Parashari D-3 (Drekkana) sign:
     * 0°–10° -> same sign, 10°–20° -> 5th from sign, 20°–30° -> 9th from sign.
     */
    fun drekkanaRashiAndDeg(rashiIndex: Int, degInRashi: Float): Triple<Int, Float, Int> {
        val clamped = degInRashi.coerceIn(0f, 29.9999f)
        val part = (floor(clamped / 10f).toInt() + 1).coerceIn(1, 3)
        val offset = when (part) {
            1 -> 0
            2 -> 4
            else -> 8
        }
        val d3Rashi = (rashiIndex + offset) % 12
        val d3Deg = (clamped - (part - 1) * 10f) * 3f
        return Triple(d3Rashi, d3Deg.coerceIn(0f, 29.9999f), part)
    }

    fun analyze(chart: CustomKundliChart): DrekkanaChartAnalysis {
        val lagnaAbs = norm360(chart.lagnaRashiIndex * 30f + chart.lagnaDegree)
        val (d3LagnaRashi, _, _) = drekkanaRashiAndDeg(chart.lagnaRashiIndex, chart.lagnaDegree)

        val d3HouseMap = mutableMapOf<Int, MutableList<String>>()
        val entries = chart.placements.map { p ->
            val absDeg = norm360(p.rashiIndex * 30f + p.approxDegree)
            val d1House = ((p.rashiIndex - chart.lagnaRashiIndex + 12) % 12) + 1
            val (d3Rashi, d3Deg, part) = drekkanaRashiAndDeg(p.rashiIndex, p.approxDegree)
            val d3House = ((d3Rashi - d3LagnaRashi + 12) % 12) + 1
            val shortLabel = if (p.isRetrograde && p.id !in listOf("rahu", "ketu")) "${p.nameHindi}(व)" else p.nameHindi
            d3HouseMap.getOrPut(d3House) { mutableListOf() }.add(shortLabel)

            val spanLabel = when (part) {
                1 -> "प्रथम (०°–१०°)"
                2 -> "द्वितीय (१०°–२०°)"
                else -> "तृतीय (२०°–३०°)"
            }
            DrekkanaPlanetEntry(
                id = p.id,
                nameHindi = p.nameHindi,
                isRetrograde = p.isRetrograde,
                d1RashiIndex = p.rashiIndex,
                d1RashiName = AshtakootaMilanCalculator.rashiNames[p.rashiIndex],
                d1Degree = p.approxDegree,
                d1AbsoluteDeg = absDeg,
                d1House = d1House,
                drekkanaPart = part,
                drekkanaSpanLabel = spanLabel,
                d3RashiIndex = d3Rashi,
                d3RashiName = AshtakootaMilanCalculator.rashiNames[d3Rashi],
                d3Degree = d3Deg,
                d3House = d3House,
                d3LordName = AshtakootaMilanCalculator.planetNames[AshtakootaMilanCalculator.rashiLordIndex[d3Rashi]],
            )
        }

        // Exact equal-house cusp distribution anchored on Lagna Madhya (Bhava Madhya ± 15°)
        val cusps = (1..12).map { houseNum ->
            val midAbs = norm360(lagnaAbs + (houseNum - 1) * 30f)
            val startAbs = norm360(midAbs - 15f)
            val endAbs = norm360(midAbs + 15f)
            val cuspRashi = (midAbs / 30f).toInt().coerceIn(0, 11)
            val lordName = AshtakootaMilanCalculator.planetNames[AshtakootaMilanCalculator.rashiLordIndex[cuspRashi]]

            val planetsInCusp = entries.filter { e ->
                val rel = norm360(e.d1AbsoluteDeg - startAbs)
                rel < 30f
            }.map { "${it.nameHindi} (${formatDMS(it.d1Degree)})" }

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
                residingPlanets = planetsInCusp,
            )
        }

        return DrekkanaChartAnalysis(
            personName = chart.personName.ifBlank { "सक्रिय कुंडली" },
            lagnaRashiIndex = chart.lagnaRashiIndex,
            lagnaRashiName = AshtakootaMilanCalculator.rashiNames[chart.lagnaRashiIndex],
            lagnaDegree = chart.lagnaDegree,
            d3LagnaRashiIndex = d3LagnaRashi,
            d3LagnaRashiName = AshtakootaMilanCalculator.rashiNames[d3LagnaRashi],
            d3HousePlanets = d3HouseMap.mapValues { it.value.toList() },
            entries = entries,
            houseCusps = cusps,
        )
    }
}
