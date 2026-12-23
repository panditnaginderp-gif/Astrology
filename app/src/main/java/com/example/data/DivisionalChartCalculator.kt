package com.example.data

import kotlin.math.floor

data class DivisionalCalcResult(
    val d30Rashi: String,
    val d30Lord: String,
    val d30Element: String,
    val d30Vice: String,
    val d27Part: Int,
    val d27Rashi: String,
    val d20Part: Int,
    val d20Rashi: String,
    val d20Deity: String,
    val d18Part: Int,
    val d18Rashi: String,
    val d17Part: Int,
    val d17Rashi: String,
    val d13Part: Int,
    val d13Rashi: String,
    val d10Part: Int,
    val d10Rashi: String,
)

/**
 * Pure exact mathematical calculator for D-30 (Trimsamsa), D-27 (Saptavimshamsha),
 * D-20 (Vimshamsha), D-18 (Ashtadashamsha), D-17 (Saptadashamsha), D-13 (Trayodashamsha),
 * and D-10 (Dashamsha) directly implementing the classical formulas from the treatises.
 */
object DivisionalChartCalculator {

    val rashiNames = YogaAndGrahaData.rashiNames

    private val d20OddDeities = listOf(
        "काली", "गौरी", "जया", "लक्ष्मी", "विजया",
        "विमला", "सती", "तारा", "ज्वालामुखी", "श्वेता",
        "ललिता", "बगलामुखी", "प्रत्यंगिरा", "शची", "रौद्री",
        "भवानी", "वरदा", "जयंती", "त्रिपुरा", "सुमुखी",
    )

    private val d20EvenDeities = listOf(
        "दया", "मेधा", "छिन्नमस्ता", "पिशाचिनी", "धूमावती",
        "मातंगी", "बाला", "भद्रा", "अरुणा", "अनला",
        "पिंगला", "छुच्छुका", "घोरा", "वाराही", "वैष्णवी",
        "सीता", "भुवनेश्वरी", "भैरवी", "मंगला", "अपराजिता",
    )

    data class PindayuEntry(
        val planet: String,
        val baseYears: Int,
        val combustNote: String,
    )

    val pindayuTable = listOf(
        PindayuEntry("सूर्य", 18, "स्वयं प्रकाश स्रोत"),
        PindayuEntry("चन्द्रमा", 25, "अस्त होने पर आधी"),
        PindayuEntry("मंगल", 15, "अस्त होने पर आधी"),
        PindayuEntry("बुध", 12, "अस्त होने पर आधी"),
        PindayuEntry("गुरु", 15, "अस्त होने पर आधी"),
        PindayuEntry("शुक्र", 21, "अस्त होने पर भी ह्रास नहीं"),
        PindayuEntry("शनि", 20, "अस्त होने पर भी ह्रास नहीं"),
    )

    fun calculate(rashiIndex0: Int, degreeInRashi: Float): DivisionalCalcResult {
        val rIdx = rashiIndex0.coerceIn(0, 11)
        val deg = degreeInRashi.coerceIn(0f, 29.99f)
        val isOdd = (rIdx % 2 == 0) // Mesha (0)=1st(Odd), Vrishabha (1)=2nd(Even)...

        // D-30 Trimsamsa (Parashara Odd/Even rule from user text)
        val (d30Lord, d30RashiIdx, d30Element, d30Vice) = if (isOdd) {
            when {
                deg < 5f -> Quad("मंगल", 0, "अग्नि", "क्रोध")
                deg < 10f -> Quad("शनि", 10, "वायु", "मोह")
                deg < 18f -> Quad("गुरु", 8, "आकाश", "मद")
                deg < 25f -> Quad("बुध", 2, "पृथ्वी", "मत्सर")
                else -> Quad("शुक्र", 6, "जल", "काम")
            }
        } else {
            when {
                deg < 5f -> Quad("शुक्र", 1, "जल", "काम")
                deg < 12f -> Quad("बुध", 5, "पृथ्वी", "मत्सर")
                deg < 20f -> Quad("गुरु", 11, "आकाश", "मद")
                deg < 25f -> Quad("शनि", 9, "वायु", "मोह")
                else -> Quad("मंगल", 7, "अग्नि", "क्रोध")
            }
        }

        // D-27 Saptavimshamsha (Cyclical Division by Element)
        val d27PartIndex = floor((deg * 27f) / 30f).toInt().coerceIn(0, 26)
        val d27Start = when (rIdx % 4) {
            0 -> 0 // Fire (Mesha, Simha, Dhanu) -> Mesha
            1 -> 9 // Earth (Vrisha, Kanya, Makara) -> Makara
            2 -> 6 // Air (Mithuna, Tula, Kumbha) -> Tula
            else -> 3 // Water (Karka, Vrishchika, Meena) -> Karka
        }
        val d27RashiIdx = (d27Start + d27PartIndex) % 12

        // D-20 Vimshamsha (30 / 20 = 1°30' each; movable->Aries, fixed->Leo, dual->Sagittarius)
        val d20PartIndex = floor((deg * 20f) / 30f).toInt().coerceIn(0, 19)
        val d20Start = when (rIdx % 3) {
            0 -> 0 // Movable -> Mesha
            1 -> 4 // Fixed -> Simha
            else -> 8 // Dual -> Dhanu
        }
        val d20RashiIdx = (d20Start + d20PartIndex) % 12
        val d20Deity = if (isOdd) d20OddDeities[d20PartIndex] else d20EvenDeities[d20PartIndex]

        // D-18 Ashtadashamsha (30 / 18 = 1°40' each, counting from the sign itself)
        val d18PartIndex = floor((deg * 18f) / 30f).toInt().coerceIn(0, 17)
        val d18RashiIdx = (rIdx + d18PartIndex) % 12

        // D-17 Saptadashamsha (30 / 17 = 1°45'52.94" each, counting from the sign itself)
        val d17PartIndex = floor((deg * 17f) / 30f).toInt().coerceIn(0, 16)
        val d17RashiIdx = (rIdx + d17PartIndex) % 12

        // D-13 Trayodashamsha (30 / 13 = 2°18'27.69" each; odd direct, even reverse)
        val d13PartIndex = floor((deg * 13f) / 30f).toInt().coerceIn(0, 12)
        val d13RashiIdx = if (isOdd) {
            (rIdx + d13PartIndex) % 12
        } else {
            (rIdx - d13PartIndex + 120) % 12
        }

        // D-10 Dashamsha (30 / 10 = 3° each; odd same sign, even 9th sign from itself)
        val d10PartIndex = floor((deg * 10f) / 30f).toInt().coerceIn(0, 9)
        val d10Start = if (isOdd) rIdx else (rIdx + 8) % 12
        val d10RashiIdx = (d10Start + d10PartIndex) % 12

        return DivisionalCalcResult(
            d30Rashi = rashiNames[d30RashiIdx],
            d30Lord = d30Lord,
            d30Element = d30Element,
            d30Vice = d30Vice,
            d27Part = d27PartIndex + 1,
            d27Rashi = rashiNames[d27RashiIdx],
            d20Part = d20PartIndex + 1,
            d20Rashi = rashiNames[d20RashiIdx],
            d20Deity = d20Deity,
            d18Part = d18PartIndex + 1,
            d18Rashi = rashiNames[d18RashiIdx],
            d17Part = d17PartIndex + 1,
            d17Rashi = rashiNames[d17RashiIdx],
            d13Part = d13PartIndex + 1,
            d13Rashi = rashiNames[d13RashiIdx],
            d10Part = d10PartIndex + 1,
            d10Rashi = rashiNames[d10RashiIdx],
        )
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
