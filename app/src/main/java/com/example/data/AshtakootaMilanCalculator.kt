package com.example.data

data class MilanNakshatra(
    val index: Int,
    val nameHindi: String,
    val nameEnglish: String,
    val yoniIndex: Int,      // 0..13
    val ganaIndex: Int,      // 0=देव, 1=मनुष्य, 2=राक्षस
    val nadiIndex: Int,      // 0=आदि, 1=मध्य, 2=अंत्य
    val primaryRashiIndex: Int,
    val validRashiIndices: List<Int>,
)

data class KootaScore(
    val key: String,
    val nameHindi: String,
    val maxScore: Float,
    val earnedScore: Float,
    val brideAttribute: String,
    val groomAttribute: String,
    val detail: String,
    val hasDosha: Boolean = false,
    val doshaLabel: String? = null,
    val cancellationNote: String? = null,
)

enum class MilanCompatibilityBand {
    UTTAM,     // 25..36
    MADHYAM,   // 18..24.5
    ALPA,      // < 18
}

data class MilanResult(
    val kootas: List<KootaScore>,
    val totalScore: Float,
    val maxTotal: Float = 36f,
    val band: MilanCompatibilityBand,
    val verdictTitle: String,
    val verdictSummary: String,
    val doshaHighlights: List<String>,
    val classicalNote: String,
)

enum class MutualManglikStatus(val labelHindi: String) {
    BOTH_CLEAR("दोनों अमांगलिक — शुभ"),
    MUTUAL_CANCELLED("दोनों मांगलिक — परस्पर परिहार"),
    ONE_CANCELLED("दोष भंग / आंशिक — मान्य"),
    NEEDS_REVIEW("मांगलिक असंतुलन — विशेषज्ञ विचार अपेक्षित"),
}

data class DualChartMilanResult(
    val brideChart: CustomKundliChart,
    val groomChart: CustomKundliChart,
    val brideMoonRashiIdx: Int,
    val brideMoonNakIdx: Int,
    val brideMoonPada: Int,
    val groomMoonRashiIdx: Int,
    val groomMoonNakIdx: Int,
    val groomMoonPada: Int,
    val brideManglik: ManglikAnalysis,
    val groomManglik: ManglikAnalysis,
    val mutualManglikStatus: MutualManglikStatus,
    val mutualManglikNote: String,
    val brideD9LagnaName: String,
    val groomD9LagnaName: String,
    val navamsaNote: String,
    val ashtakoota: MilanResult,
)

object AshtakootaMilanCalculator {

    val rashiNames: List<String> = listOf(
        "मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या",
        "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन",
    )

    // 0=सूर्य, 1=चंद्र, 2=मंगल, 3=बुध, 4=गुरु, 5=शुक्र, 6=शनि
    val planetNames: List<String> = listOf(
        "सूर्य", "चंद्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि",
    )

    val rashiLordIndex: List<Int> = listOf(
        2, // मेष → मंगल
        5, // वृषभ → शुक्र
        3, // मिथुन → बुध
        1, // कर्क → चंद्र
        0, // सिंह → सूर्य
        3, // कन्या → बुध
        5, // तुला → शुक्र
        2, // वृश्चिक → मंगल
        4, // धनु → गुरु
        6, // मकर → शनि
        6, // कुंभ → शनि
        4, // मीन → गुरु
    )

    // Varna order: 1=शूद्र, 2=वैश्य, 3=क्षत्रिय, 4=ब्राह्मण
    private val rashiVarnaRank: List<Int> = listOf(
        3, 2, 1, 4, 3, 2, 1, 4, 3, 2, 1, 4,
    )
    private val varnaNames: Map<Int, String> = mapOf(
        1 to "शूद्र (वायु)",
        2 to "वैश्य (पृथ्वी)",
        3 to "क्षत्रिय (अग्नि)",
        4 to "ब्राह्मण (जल)",
    )

    // Vashya group (Rashi-level classical primary): 0=चतुष्पद, 1=मानव, 2=जलचर, 3=वनचर, 4=कीट
    private val rashiVashyaGroup: List<Int> = listOf(
        0, // मेष → चतुष्पद
        0, // वृषभ → चतुष्पद
        1, // मिथुन → मानव
        2, // कर्क → जलचर
        3, // सिंह → वनचर
        1, // कन्या → मानव
        1, // तुला → मानव
        4, // वृश्चिक → कीट
        1, // धनु → मानव (०-१५° मानव / १५-३०° चतुष्पद)
        0, // मकर → चतुष्पद (०-१५° चतुष्पद / १५-३०° जलचर)
        1, // कुंभ → मानव
        2, // मीन → जलचर
    )
    private val vashyaNames: List<String> = listOf(
        "चतुष्पद", "मानव (द्विपद)", "जलचर", "वनचर", "कीट",
    )

    // Classical 5x5 Vashya matrix (Bride row vs Groom column)
    private val vashyaMatrix: List<List<Float>> = listOf(
        //       चतुष्पद मानव  जलचर  वनचर  कीट
        listOf(  2.0f,  1.0f, 1.0f, 0.5f, 1.0f), // चतुष्पद
        listOf(  1.0f,  2.0f, 0.5f, 0.0f, 1.0f), // मानव
        listOf(  1.0f,  0.5f, 2.0f, 0.0f, 1.0f), // जलचर
        listOf(  0.5f,  0.0f, 0.0f, 2.0f, 0.0f), // वनचर
        listOf(  1.0f,  1.0f, 1.0f, 0.0f, 2.0f), // कीट
    )

    private val taraNames: List<String> = listOf(
        "जन्म", "संपत", "विपत", "क्षेम", "प्रत्यक", "साधक", "वध", "मित्र", "अतिमित्र",
    )

    // 14 Classical Animal Yonis
    val yoniNames: List<String> = listOf(
        "अश्व",   // 0
        "गज",    // 1
        "मेष",   // 2
        "सर्प",   // 3
        "श्वान",  // 4
        "मार्जार", // 5
        "मूषक",  // 6
        "गौ",    // 7
        "महिष",  // 8
        "व्याघ्र", // 9
        "मृग",   // 10
        "वानर",  // 11
        "नकुल",  // 12
        "सिंह",   // 13
    )

    // Classical 14x14 Yoni compatibility score matrix (Muhurta Chintamani)
    private val yoniMatrix: List<List<Int>> = listOf(
        //       अश्व गज मेष सर्प श्वा मार् मूष गौ महि व्या मृग वान नकु सिंह
        listOf(  4,  2,  2,  3,  2,  2,  2,  1,  0,  1,  3,  3,  2,  1), // अश्व (0)
        listOf(  2,  4,  3,  3,  2,  2,  2,  2,  3,  1,  2,  3,  2,  0), // गज (1)
        listOf(  2,  3,  4,  2,  1,  2,  1,  3,  3,  1,  2,  0,  3,  1), // मेष (2)
        listOf(  3,  3,  2,  4,  2,  1,  1,  1,  1,  2,  2,  2,  0,  2), // सर्प (3)
        listOf(  2,  2,  1,  2,  4,  2,  1,  2,  2,  1,  0,  2,  1,  1), // श्वान (4)
        listOf(  2,  2,  2,  1,  2,  4,  0,  2,  2,  1,  3,  3,  2,  1), // मार्जार (5)
        listOf(  2,  2,  1,  1,  1,  0,  4,  2,  2,  2,  2,  2,  1,  2), // मूषक (6)
        listOf(  1,  2,  3,  1,  2,  2,  2,  4,  3,  0,  3,  2,  2,  1), // गौ (7)
        listOf(  0,  3,  3,  1,  2,  2,  2,  3,  4,  1,  2,  2,  2,  1), // महिष (8)
        listOf(  1,  1,  1,  2,  1,  1,  2,  0,  1,  4,  1,  1,  2,  1), // व्याघ्र (9)
        listOf(  3,  2,  2,  2,  0,  3,  2,  3,  2,  1,  4,  2,  2,  1), // मृग (10)
        listOf(  3,  3,  0,  2,  2,  3,  2,  2,  2,  1,  2,  4,  3,  2), // वानर (11)
        listOf(  2,  2,  3,  0,  1,  2,  1,  2,  2,  2,  2,  3,  4,  2), // नकुल (12)
        listOf(  1,  0,  1,  2,  1,  1,  2,  1,  1,  1,  1,  2,  2,  4), // सिंह (13)
    )

    // Natural planetary relationships (Parashari): 1=मित्र, 0=सम, -1=शत्रु
    private val naturalRelation: List<List<Int>> = listOf(
        //      सूर्य चंद्र मंगल बुध गुरु शुक्र शनि
        listOf(  1,  1,  1,  0,  1, -1, -1), // सूर्य (0)
        listOf(  1,  1,  0,  1,  0,  0,  0), // चंद्र (1)
        listOf(  1,  1,  1, -1,  1,  0,  0), // मंगल (2)
        listOf(  1, -1,  0,  1,  0,  1,  0), // बुध (3)
        listOf(  1,  1,  1, -1,  1, -1,  0), // गुरु (4)
        listOf( -1, -1,  0,  1,  0,  1,  1), // शुक्र (5)
        listOf( -1, -1, -1,  1,  0,  1,  1), // शनि (6)
    )

    val ganaNames: List<String> = listOf("देव", "मनुष्य", "राक्षस")
    val nadiNames: List<String> = listOf("आदि (वात)", "मध्य (पित्त)", "अंत्य (कफ)")

    private fun nadiForIndex(nakIdx: Int): Int {
        val row = nakIdx / 3
        val col = nakIdx % 3
        return if (row % 2 == 0) col else 2 - col
    }

    val all27Nakshatras: List<MilanNakshatra> = listOf(
        MilanNakshatra(0, "अश्विनी", "Ashwini", 0, 0, nadiForIndex(0), 0, listOf(0)),
        MilanNakshatra(1, "भरणी", "Bharani", 1, 1, nadiForIndex(1), 0, listOf(0)),
        MilanNakshatra(2, "कृत्तिका", "Krittika", 2, 2, nadiForIndex(2), 1, listOf(0, 1)),
        MilanNakshatra(3, "रोहिणी", "Rohini", 3, 1, nadiForIndex(3), 1, listOf(1)),
        MilanNakshatra(4, "मृगशिरा", "Mrigashira", 3, 0, nadiForIndex(4), 1, listOf(1, 2)),
        MilanNakshatra(5, "आर्द्रा", "Ardra", 4, 1, nadiForIndex(5), 2, listOf(2)),
        MilanNakshatra(6, "पुनर्वसु", "Punarvasu", 5, 0, nadiForIndex(6), 2, listOf(2, 3)),
        MilanNakshatra(7, "पुष्य", "Pushya", 2, 0, nadiForIndex(7), 3, listOf(3)),
        MilanNakshatra(8, "आश्लेषा", "Ashlesha", 5, 2, nadiForIndex(8), 3, listOf(3)),
        MilanNakshatra(9, "मघा", "Magha", 6, 2, nadiForIndex(9), 4, listOf(4)),
        MilanNakshatra(10, "पूर्वाफाल्गुनी", "Purva Phalguni", 6, 1, nadiForIndex(10), 4, listOf(4)),
        MilanNakshatra(11, "उत्तराफाल्गुनी", "Uttara Phalguni", 7, 1, nadiForIndex(11), 5, listOf(4, 5)),
        MilanNakshatra(12, "हस्त", "Hasta", 8, 0, nadiForIndex(12), 5, listOf(5)),
        MilanNakshatra(13, "चित्रा", "Chitra", 9, 2, nadiForIndex(13), 6, listOf(5, 6)),
        MilanNakshatra(14, "स्वाति", "Swati", 8, 0, nadiForIndex(14), 6, listOf(6)),
        MilanNakshatra(15, "विशाखा", "Vishakha", 9, 2, nadiForIndex(15), 6, listOf(6, 7)),
        MilanNakshatra(16, "अनुराधा", "Anuradha", 10, 0, nadiForIndex(16), 7, listOf(7)),
        MilanNakshatra(17, "ज्येष्ठा", "Jyeshtha", 10, 2, nadiForIndex(17), 7, listOf(7)),
        MilanNakshatra(18, "मूल", "Mula", 4, 2, nadiForIndex(18), 8, listOf(8)),
        MilanNakshatra(19, "पूर्वाषाढ़ा", "Purva Ashadha", 11, 1, nadiForIndex(19), 8, listOf(8)),
        MilanNakshatra(20, "उत्तराषाढ़ा", "Uttara Ashadha", 12, 1, nadiForIndex(20), 9, listOf(8, 9)),
        MilanNakshatra(21, "श्रवण", "Shravana", 11, 0, nadiForIndex(21), 9, listOf(9)),
        MilanNakshatra(22, "धनिष्ठा", "Dhanishta", 13, 2, nadiForIndex(22), 10, listOf(9, 10)),
        MilanNakshatra(23, "शतभिषा", "Shatabhisha", 0, 2, nadiForIndex(23), 10, listOf(10)),
        MilanNakshatra(24, "पूर्वाभाद्रपद", "Purva Bhadrapada", 13, 1, nadiForIndex(24), 10, listOf(10, 11)),
        MilanNakshatra(25, "उत्तराभाद्रपद", "Uttara Bhadrapada", 7, 1, nadiForIndex(25), 11, listOf(11)),
        MilanNakshatra(26, "रेवती", "Revati", 1, 0, nadiForIndex(26), 11, listOf(11)),
    )

    private fun vashyaGroupFor(rashiIdx: Int, moonDeg: Float?): Int {
        if (moonDeg != null) {
            if (rashiIdx == 8) return if (moonDeg < 15f) 1 else 0 // धनु: 0-15° मानव, 15-30° चतुष्पद
            if (rashiIdx == 9) return if (moonDeg < 15f) 0 else 2 // मकर: 0-15° चतुष्पद, 15-30° जलचर
        }
        return rashiVashyaGroup[rashiIdx]
    }

    fun evaluate(
        brideRashiIdx: Int,
        brideNakIdx: Int,
        groomRashiIdx: Int,
        groomNakIdx: Int,
        brideMoonDeg: Float? = null,
        groomMoonDeg: Float? = null,
        bridePada: Int? = null,
        groomPada: Int? = null,
    ): MilanResult {
        val bRashi = brideRashiIdx.coerceIn(0, 11)
        val gRashi = groomRashiIdx.coerceIn(0, 11)
        val bNak = all27Nakshatras[brideNakIdx.coerceIn(0, 26)]
        val gNak = all27Nakshatras[groomNakIdx.coerceIn(0, 26)]

        val doshaHighlights = mutableListOf<String>()

        // 1. Varna (1 pt)
        val bVarna = rashiVarnaRank[bRashi]
        val gVarna = rashiVarnaRank[gRashi]
        val varnaScore = if (gVarna >= bVarna) 1f else 0f
        val varnaKoota = KootaScore(
            key = "varna",
            nameHindi = "१. वर्ण कूट",
            maxScore = 1f,
            earnedScore = varnaScore,
            brideAttribute = varnaNames[bVarna].orEmpty(),
            groomAttribute = varnaNames[gVarna].orEmpty(),
            detail = if (varnaScore == 1f) {
                "वर का वर्ण वधू के समकक्ष या उच्च है — वैचारिक संतुलन व कार्य-संस्कार अनुकूल।"
            } else {
                "वर्ण क्रम विपरीत है; इसे केवल अहं-संतुलन के रूप में देखें, विवाह-अवरोधक नहीं।"
            },
        )

        // 2. Vashya (2 pts — degree-accurate for Sagittarius/Capricorn when Moon degree is provided)
        val bVashya = vashyaGroupFor(bRashi, brideMoonDeg)
        val gVashya = vashyaGroupFor(gRashi, groomMoonDeg)
        val vashyaScore = vashyaMatrix[bVashya][gVashya]
        val hasExactDeg = brideMoonDeg != null && groomMoonDeg != null
        val vashyaCaveat = if (!hasExactDeg && (bRashi in listOf(8, 9) || gRashi in listOf(8, 9))) {
            " (नोट: धनु व मकर १५° पर वश्य वर्ग बदलता है; जन्म कुंडली से सटीक गणना करें।)"
        } else {
            ""
        }
        val vashyaKoota = KootaScore(
            key = "vashya",
            nameHindi = "२. वश्य कूट",
            maxScore = 2f,
            earnedScore = vashyaScore,
            brideAttribute = vashyaNames[bVashya],
            groomAttribute = vashyaNames[gVashya],
            detail = when {
                vashyaScore >= 2f -> "समान वश्य वर्ग — पारस्परिक आकर्षण, सहयोग व समझ में सहजता।"
                vashyaScore >= 1f -> "मध्यम वश्य तालमेल — आपसी संवाद से संबंध सुदृढ़ रहता है।"
                else -> "भिन्न वश्य प्रकृति — एक-दूसरे की स्वतंत्रता व अपेक्षाओं का सम्मान आवश्यक।"
            } + vashyaCaveat,
        )

        // 3. Tara (3 pts)
        val bToGRem = ((gNak.index - bNak.index + 27) % 27) % 9 + 1 // 1..9
        val gToBRem = ((bNak.index - gNak.index + 27) % 27) % 9 + 1 // 1..9
        val badTaras = setOf(3, 5, 7) // विपत, प्रत्यक, वध
        val bToGOk = bToGRem !in badTaras
        val gToBOk = gToBRem !in badTaras
        val taraScore = (if (bToGOk) 1.5f else 0f) + (if (gToBOk) 1.5f else 0f)
        val taraKoota = KootaScore(
            key = "tara",
            nameHindi = "३. तारा कूट",
            maxScore = 3f,
            earnedScore = taraScore,
            brideAttribute = "वधू→वर: ${taraNames[bToGRem - 1]}",
            groomAttribute = "वर→वधू: ${taraNames[gToBRem - 1]}",
            detail = when {
                taraScore == 3f -> "दोनों ओर शुभ तारा — सौभाग्य, स्वास्थ्य और मानसिक अनुकूलता का संकेत।"
                taraScore == 1.5f -> "एक पक्ष में शुभ व एक पक्ष में अशुभ तारा — मिश्रित परिणाम; शांति-समन्वय लाभकारी।"
                else -> "दोनों ओर विपत/प्रत्यक/वध तारा — ग्रह बल व दशा की विशेष परीक्षा आवश्यक।"
            },
            hasDosha = taraScore == 0f,
            doshaLabel = if (taraScore == 0f) "तारा बाधा" else null,
        )

        // 4. Yoni (4 pts)
        val yoniScore = yoniMatrix[bNak.yoniIndex][gNak.yoniIndex].toFloat()
        val yoniKoota = KootaScore(
            key = "yoni",
            nameHindi = "४. योनि कूट",
            maxScore = 4f,
            earnedScore = yoniScore,
            brideAttribute = yoniNames[bNak.yoniIndex],
            groomAttribute = yoniNames[gNak.yoniIndex],
            detail = when {
                yoniScore >= 4f -> "समान योनि — प्रबल स्वाभाविक आकर्षण व शारीरिक-भावात्मक सामंजस्य।"
                yoniScore >= 3f -> "मित्र योनि — स्नेह और दांपत्य तालमेल अच्छा।"
                yoniScore >= 2f -> "सम/मध्यम योनि — सामान्य व संतुलित आकर्षण।"
                yoniScore >= 1f -> "असमान योनि — संवेदनशीलता व धैर्य की आवश्यकता।"
                else -> "महावैर योनि युग्म — वैचारिक व शारीरिक तालमेल हेतु सप्तम व शुक्र बल अवश्य देखें।"
            },
            hasDosha = yoniScore == 0f,
            doshaLabel = if (yoniScore == 0f) "योनि वैर" else null,
        )

        // 5. Graha Maitri (5 pts)
        val bLord = rashiLordIndex[bRashi]
        val gLord = rashiLordIndex[gRashi]
        val relBG = naturalRelation[bLord][gLord]
        val relGB = naturalRelation[gLord][bLord]
        val maitriScore = if (bLord == gLord) {
            5f
        } else {
            when {
                relBG == 1 && relGB == 1 -> 5f
                (relBG == 1 && relGB == 0) || (relBG == 0 && relGB == 1) -> 4f
                relBG == 0 && relGB == 0 -> 3f
                (relBG == 1 && relGB == -1) || (relBG == -1 && relGB == 1) -> 1f
                (relBG == 0 && relGB == -1) || (relBG == -1 && relGB == 0) -> 0.5f
                else -> 0f
            }
        }
        val maitriKoota = KootaScore(
            key = "maitri",
            nameHindi = "५. ग्रह मैत्री",
            maxScore = 5f,
            earnedScore = maitriScore,
            brideAttribute = "राशि स्वामी: ${planetNames[bLord]}",
            groomAttribute = "राशि स्वामी: ${planetNames[gLord]}",
            detail = when {
                bLord == gLord -> "समान चंद्र राशि स्वामी — गहरी मानसिक समझ, समान दृष्टिकोण व मित्रता।"
                maitriScore >= 5f -> "दोनों राशि स्वामियों में परस्पर मित्रता — संवाद और पारिवारिक सामंजस्य उत्तम।"
                maitriScore >= 4f -> "एक मित्र व एक सम भाव — सुखद व सहयोगात्मक संबंध।"
                maitriScore >= 3f -> "दोनों सम भाव — संतुलित मानसिक तालमेल।"
                else -> "स्वामियों में वैर भाव — तत्कालिक मैत्री (पंचधा मैत्री) व नवांश से परीक्षण करें।"
            },
        )

        // 6. Gana (6 pts)
        val ganaScore = when (bNak.ganaIndex to gNak.ganaIndex) {
            0 to 0, 1 to 1, 2 to 2 -> 6f
            0 to 1 -> 6f
            1 to 0 -> 5f
            0 to 2 -> 1f
            else -> 0f
        }
        val hasGanaDosha = ganaScore <= 1f
        if (hasGanaDosha) {
            doshaHighlights.add("गण दोष: ${ganaNames[bNak.ganaIndex]} व ${ganaNames[gNak.ganaIndex]} गण — स्वभावगत भिन्नता हेतु ग्रह मैत्री (≥4) व गुरु दृष्टि देखें।")
        }
        val ganaKoota = KootaScore(
            key = "gana",
            nameHindi = "६. गण कूट",
            maxScore = 6f,
            earnedScore = ganaScore,
            brideAttribute = "${ganaNames[bNak.ganaIndex]} गण",
            groomAttribute = "${ganaNames[gNak.ganaIndex]} गण",
            detail = when {
                ganaScore == 6f -> "समान/उत्तम गण मेल — जीवनशैली, स्वभाव और प्रतिक्रियाओं में स्वाभाविक एकता।"
                ganaScore == 5f -> "देव–मनुष्य अनुकूल मेल — व्यवहार में सहज संतुलन।"
                else -> "स्वभाव में स्पष्ट अंतर; सहिष्णुता व स्पष्ट संवाद से जीवन सुखी बन सकता है।"
            },
            hasDosha = hasGanaDosha,
            doshaLabel = if (hasGanaDosha) "गण दोष" else null,
            cancellationNote = if (hasGanaDosha && maitriScore >= 4f) {
                "परिहार संकेत: ग्रह मैत्री उत्तम (${formatScore(maitriScore)}/5) होने से गण दोष की तीव्रता कम मानी जाती है।"
            } else {
                null
            },
        )

        // 7. Bhakoot (7 pts)
        val rashiDiff = ((gRashi - bRashi + 12) % 12) + 1 // 1..12
        val pairLabel = when (rashiDiff) {
            1 -> "१/१ (समान राशि)"
            2, 12 -> "२/१२ (द्विर्द्वादश)"
            3, 11 -> "३/११ (तृतीय-एकादश)"
            4, 10 -> "४/१० (चतुर्थ-दशम)"
            5, 9 -> "५/९ (नवपंचम)"
            6, 8 -> "६/८ (षडाष्टक)"
            else -> "१/७ (समसप्तक)"
        }
        val hasBhakootDosha = rashiDiff in setOf(2, 5, 6, 8, 9, 12)
        val bhakootScore = if (hasBhakootDosha) 0f else 7f
        val bhakootCancelled = hasBhakootDosha && (bLord == gLord || maitriScore >= 4f)
        val bhakootCancelText = if (bhakootCancelled) {
            if (bLord == gLord) {
                "परिहार उपलब्ध: दोनों राशियों के स्वामी एक ही ग्रह (${planetNames[bLord]}) होने से भकूट दोष भंग माना जाता है।"
            } else {
                "परिहार संकेत: राशि स्वामियों में शुभ मैत्री (${formatScore(maitriScore)}/5) से भकूट दोष का प्रभाव शांत होता है।"
            }
        } else if (hasBhakootDosha) {
            "नोट: नवांश कुंडली के सप्तमेश व राशि स्वामियों में मित्रता होने पर परिहार संभव है; योग्य विद्वान से संपूर्ण कुंडली दिखवाएँ।"
        } else {
            null
        }
        if (hasBhakootDosha) {
            val tag = if (bhakootCancelled) "भकूट दोष (परिहार संकेत)" else "भकूट दोष ($pairLabel)"
            doshaHighlights.add("$tag — भावनात्मक, आर्थिक व पारिवारिक अपेक्षाओं के लिए सप्तम भाव एवं D-9 की पुष्टि करें।")
        }
        val bhakootKoota = KootaScore(
            key = "bhakoot",
            nameHindi = "७. भकूट कूट",
            maxScore = 7f,
            earnedScore = bhakootScore,
            brideAttribute = rashiNames[bRashi],
            groomAttribute = "${rashiNames[gRashi]} ($pairLabel)",
            detail = if (!hasBhakootDosha) {
                "शुभ $pairLabel संबंध — समृद्धि, स्नेह और दीर्घकालिक पारिवारिक स्थिरता में सहायक।"
            } else {
                "$pairLabel अशुभ भकूट माना जाता है — विशेषकर षडाष्टक (६/८) और द्विर्द्वादश (२/१२) में परिहार देखना आवश्यक।"
            },
            hasDosha = hasBhakootDosha,
            doshaLabel = if (hasBhakootDosha) {
                if (bhakootCancelled) "भकूट (परिहार)" else "भकूट दोष"
            } else null,
            cancellationNote = bhakootCancelText,
        )

        // 8. Nadi (8 pts)
        val hasNadiDosha = bNak.nadiIndex == gNak.nadiIndex
        val nadiScore = if (hasNadiDosha) 0f else 8f
        val hasPadaDifference = bridePada != null && groomPada != null && bNak.index == gNak.index && bridePada != groomPada
        val nadiCancelled = hasNadiDosha && (
            hasPadaDifference ||
                (bRashi == gRashi && bNak.index != gNak.index) ||
                (bRashi != gRashi && bNak.index == gNak.index) ||
                bLord == gLord ||
                maitriScore >= 5f
            )
        val nadiCancelText = if (hasNadiDosha) {
            when {
                hasPadaDifference ->
                    "परिहार संकेत (चरण भेद): समान नक्षत्र किंतु भिन्न चरण (वधू पाद $bridePada, वर पाद $groomPada) होने से नाड़ी दोष का परिहार माना जाता है।"
                bRashi == gRashi && bNak.index != gNak.index ->
                    "परिहार संकेत: एक राशि पर भिन्न नक्षत्र होने से पारंपरिक ग्रंथों में नाड़ी दोष भंग माना गया है।"
                bRashi != gRashi && bNak.index == gNak.index ->
                    "परिहार संकेत: समान नक्षत्र किंतु भिन्न चंद्र राशि होने पर नाड़ी दोष का अपवाद माना जाता है।"
                bLord == gLord || maitriScore >= 5f ->
                    "परिहार संकेत: राशि स्वामी समान/अतिमित्र हैं; भिन्न नक्षत्र चरण (पाद) व D-9 की भी जाँच करें।"
                else ->
                    "नाड़ी दोष के अनेक शास्त्रीय अपवाद होते हैं (पाद-भेद, नवमांश, महामृत्युंजय एवं चिकित्सा परामर्श) — केवल स्कोर से भयभीत न हों।"
            }
        } else {
            null
        }
        if (hasNadiDosha) {
            val tag = if (nadiCancelled) "नाड़ी दोष (परिहार संकेत)" else "नाड़ी दोष (${nadiNames[bNak.nadiIndex]})"
            doshaHighlights.add("$tag — परंपरा में इसे स्वास्थ्य व संतान से जोड़ा जाता है; आधुनिक समय में चिकित्सकीय परामर्श व संपूर्ण कुंडली परीक्षण भी आवश्यक है।")
        }
        val nadiKoota = KootaScore(
            key = "nadi",
            nameHindi = "८. नाड़ी कूट",
            maxScore = 8f,
            earnedScore = nadiScore,
            brideAttribute = nadiNames[bNak.nadiIndex],
            groomAttribute = nadiNames[gNak.nadiIndex],
            detail = if (!hasNadiDosha) {
                "भिन्न नाड़ी — परंपरागत रूप से उत्तम स्वास्थ्य, मानसिक ऊर्जा और वंश-वृद्धि के लिए शुभ।"
            } else {
                "समान नाड़ी (${nadiNames[bNak.nadiIndex]}) — अष्टकूट में सर्वाधिक ८ अंक होने से शास्त्रीय परिहार व चिकित्सा पक्ष दोनों विचारणीय।"
            },
            hasDosha = hasNadiDosha,
            doshaLabel = if (hasNadiDosha) {
                if (nadiCancelled) "नाड़ी (परिहार)" else "नाड़ी दोष"
            } else null,
            cancellationNote = nadiCancelText,
        )

        val kootas = listOf(
            varnaKoota, vashyaKoota, taraKoota, yoniKoota,
            maitriKoota, ganaKoota, bhakootKoota, nadiKoota,
        )
        val total = kootas.sumOf { it.earnedScore.toDouble() }.toFloat()

        val (band, verdictTitle, verdictSummary) = when {
            total >= 33f -> Triple(
                MilanCompatibilityBand.UTTAM,
                "अत्युत्तम मिलान (${formatScore(total)} / ३६)",
                "पारंपरिक अष्टकूट में सर्वोच्च सामंजस्य। फिर भी सप्तम भाव, नवांश (D-9), मंगल दोष व दशा का समन्वित परीक्षण आवश्यक है।",
            )
            total >= 25f -> Triple(
                MilanCompatibilityBand.UTTAM,
                "उत्तम मिलान (${formatScore(total)} / ३६)",
                "वैचारिक, भावनात्मक व पारिवारिक तालमेल अनुकूल माना जाता है। किसी विशेष दोष (जैसे नाड़ी/भकूट) की स्थिति अलग से अवश्य देखें।",
            )
            total >= 18f -> Triple(
                MilanCompatibilityBand.MADHYAM,
                "मध्यम / मान्य मिलान (${formatScore(total)} / ३६)",
                "अष्टकूट के अनुसार स्वीकार्य मिलान। सप्तमेश बल, शुक्र/गुरु स्थिति, नवांश व आपसी समझ पर विशेष ध्यान दें।",
            )
            else -> Triple(
                MilanCompatibilityBand.ALPA,
                "न्यून गुण मिलान (${formatScore(total)} / ३६)",
                "केवल अष्टकूट अंक कम हैं — परंतु कई सफल विवाहों में D-9, सप्तम भाव व पारस्परिक सम्मान निर्णायक होते हैं। संपूर्ण कुंडली परीक्षण कराएँ।",
            )
        }

        return MilanResult(
            kootas = kootas,
            totalScore = total,
            band = band,
            verdictTitle = verdictTitle,
            verdictSummary = verdictSummary,
            doshaHighlights = doshaHighlights,
            classicalNote = "संतुलित दृष्टिकोण: गुण मिलान केवल जन्म-चंद्र आधारित एक प्रारंभिक पारंपरिक संकेतक है। किसी एक संख्या से विवाह का भविष्य तय नहीं होता — नवांश (D-9), सप्तम भाव, मंगल दोष, दशा-अंतर्दशा, पारस्परिक सम्मान और स्वास्थ्य जागरूकता सबसे महत्वपूर्ण हैं।",
        )
    }

    fun formatScore(value: Float): String {
        return if (value % 1f == 0f) value.toInt().toString() else String.format("%.1f", value)
    }

    fun evaluateBirthCharts(
        brideChart: CustomKundliChart,
        groomChart: CustomKundliChart,
    ): DualChartMilanResult {
        val bMoon = brideChart.placements.find { it.id == "moon" } ?: brideChart.placements.first()
        val gMoon = groomChart.placements.find { it.id == "moon" } ?: groomChart.placements.first()

        val (bNakName, bPada) = bMoon.nakshatraAndPada()
        val (gNakName, gPada) = gMoon.nakshatraAndPada()
        val bNakIdx = all27Nakshatras.indexOfFirst { it.nameHindi == bNakName }.coerceAtLeast(0)
        val gNakIdx = all27Nakshatras.indexOfFirst { it.nameHindi == gNakName }.coerceAtLeast(0)

        val milan = evaluate(
            brideRashiIdx = bMoon.rashiIndex,
            brideNakIdx = bNakIdx,
            groomRashiIdx = gMoon.rashiIndex,
            groomNakIdx = gNakIdx,
            brideMoonDeg = bMoon.approxDegree,
            groomMoonDeg = gMoon.approxDegree,
            bridePada = bPada,
            groomPada = gPada,
        )

        val bManglik = KundliMakerEngine.analyzeManglik(brideChart)
        val gManglik = KundliMakerEngine.analyzeManglik(groomChart)
        val bActive = bManglik.severity in listOf(ManglikSeverity.FULL, ManglikSeverity.DOUBLE_TRIPLE)
        val gActive = gManglik.severity in listOf(ManglikSeverity.FULL, ManglikSeverity.DOUBLE_TRIPLE)
        val bAny = bManglik.severity != ManglikSeverity.NONE
        val gAny = gManglik.severity != ManglikSeverity.NONE

        val (mStatus, mNote) = when {
            !bAny && !gAny -> MutualManglikStatus.BOTH_CLEAR to
                "वर व वधू दोनों कुंडलियाँ मांगलिक दोष से मुक्त हैं। मंगल सामंजस्य पूर्णतः अनुकूल है।"
            bActive && gActive -> MutualManglikStatus.MUTUAL_CANCELLED to
                "दोनों कुंडलियाँ प्रभावी मांगलिक हैं — पारंपरिक नियम अनुसार परस्पर मांगलिक प्रभाव शांत/संतुलित (भंग) माना जाता है।"
            !bActive && !gActive -> MutualManglikStatus.ONE_CANCELLED to
                "दोनों कुंडलियों में दोष भंग या आंशिक स्थिति है — गुरु दृष्टि व शुक्र बल की पुष्टि के साथ यह मिलान मान्य है।"
            else -> MutualManglikStatus.NEEDS_REVIEW to
                "एक कुंडली प्रभावी मांगलिक है (${if (bActive) "वधू" else "वर"}) और दूसरी सामान्य/अमांगलिक। विवाह से पूर्व २८ वर्ष पश्चात् प्रभाव, शनि/गुरु दृष्टि एवं विद्वान परामर्श अवश्य लें।"
        }

        // Navamsa (D-9) Lagna comparison
        val bD9Lagna = KundliVedicAnalysis.navamsaRashiIndex(brideChart.lagnaRashiIndex, brideChart.lagnaDegree)
        val gD9Lagna = KundliVedicAnalysis.navamsaRashiIndex(groomChart.lagnaRashiIndex, groomChart.lagnaDegree)
        val d9LordB = rashiLordIndex[bD9Lagna]
        val d9LordG = rashiLordIndex[gD9Lagna]
        val d9Rel = naturalRelation[d9LordB][d9LordG]
        val navamsaNote = when {
            d9LordB == d9LordG || d9Rel == 1 ->
                "दोनों के नवमांश लग्नेश (${planetNames[d9LordB]} व ${planetNames[d9LordG]}) समान अथवा मित्र हैं — दीर्घकालिक दांपत्य व आंतरिक समझ के लिए शुभ संकेत।"
            d9Rel == 0 ->
                "दोनों के नवमांश लग्नेश (${planetNames[d9LordB]} व ${planetNames[d9LordG]}) सम संबंध में हैं — आपसी संवाद व सम्मान से संतुलन सुदृढ़ रहेगा।"
            else ->
                "नवमांश लग्नेशों (${planetNames[d9LordB]} व ${planetNames[d9LordG]}) में वैर भाव है — सप्तम भाव व शुक्र/गुरु के बल का विस्तृत परीक्षण कराएँ।"
        }

        return DualChartMilanResult(
            brideChart = brideChart,
            groomChart = groomChart,
            brideMoonRashiIdx = bMoon.rashiIndex,
            brideMoonNakIdx = bNakIdx,
            brideMoonPada = bPada,
            groomMoonRashiIdx = gMoon.rashiIndex,
            groomMoonNakIdx = gNakIdx,
            groomMoonPada = gPada,
            brideManglik = bManglik,
            groomManglik = gManglik,
            mutualManglikStatus = mStatus,
            mutualManglikNote = mNote,
            brideD9LagnaName = rashiNames[bD9Lagna],
            groomD9LagnaName = rashiNames[gD9Lagna],
            navamsaNote = navamsaNote,
            ashtakoota = milan,
        )
    }

    fun formatShareableMilanReport(result: DualChartMilanResult): String = buildString {
        appendLine("॥ श्री गणेशाय नमः ॥")
        appendLine("Mahadev jyotish kender — पं. नागिंदर शर्मा (7529051071)")
        appendLine("अष्टकूट गुण मिलान एवं कुंडली मिलान प्रतिवेदन")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("वधू (कन्या): ${result.brideChart.personName.ifBlank { "वधू" }}")
        appendLine("• लग्न: ${rashiNames[result.brideChart.lagnaRashiIndex]} | चंद्र राशि: ${rashiNames[result.brideMoonRashiIdx]} | नक्षत्र: ${all27Nakshatras[result.brideMoonNakIdx].nameHindi} (पाद ${result.brideMoonPada})")
        appendLine("• मांगलिक स्थिति: ${result.brideManglik.severity.labelHindi} | नवमांश (D-9): ${result.brideD9LagnaName}")
        appendLine()
        appendLine("वर: ${result.groomChart.personName.ifBlank { "वर" }}")
        appendLine("• लग्न: ${rashiNames[result.groomChart.lagnaRashiIndex]} | चंद्र राशि: ${rashiNames[result.groomMoonRashiIdx]} | नक्षत्र: ${all27Nakshatras[result.groomMoonNakIdx].nameHindi} (पाद ${result.groomMoonPada})")
        appendLine("• मांगलिक स्थिति: ${result.groomManglik.severity.labelHindi} | नवमांश (D-9): ${result.groomD9LagnaName}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("कुल गुणांक: ${formatScore(result.ashtakoota.totalScore)} / 36 — ${result.ashtakoota.verdictTitle}")
        result.ashtakoota.kootas.forEach { k ->
            appendLine("• ${k.nameHindi}: ${formatScore(k.earnedScore)}/${formatScore(k.maxScore)}" + if (!k.doshaLabel.isNullOrBlank()) " [${k.doshaLabel}]" else "")
        }
        appendLine()
        appendLine("मांगलिक मिलान: ${result.mutualManglikStatus.labelHindi}")
        appendLine(result.mutualManglikNote)
        appendLine()
        appendLine("नवमांश (D-9) सामंजस्य: ${result.navamsaNote}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        append("व्यक्तिगत परामर्श हेतु संपर्क: पं. नागिंदर शर्मा • 7529051071")
    }

    val milanGuideChapter: Chapter = Chapter(
        id = "sp_kundali_milan",
        index = 127,
        label = "शोध २७ • कुंडली मिलान",
        title = "अष्टकूट गुण मिलान एवं कुंडली मिलान",
        subtitle = "वर्ण, वश्य, तारा, योनि, ग्रह मैत्री, गण, भकूट व नाड़ी — ३६ गुण शास्त्रीय गणना",
        readMinutes = 8,
        blocks = listOf(
            ContentBlock(
                ContentBlockType.PARAGRAPH,
                "वैदिक ज्योतिष में विवाह से पूर्व वर और वधू की जन्म-राशि (चंद्र राशि) तथा जन्म-नक्षत्र के आधार पर पारंपरिक 'अष्टकूट गुण मिलान' किया जाता है। इसमें ८ कूटों (विभागों) के कुल ३६ गुणों (अंकों) की गणना होती है। यह प्रत्येक कूट अपने-अपने क्रमिक अंक १ से ८ तक रखता है: १ + २ + ३ + ४ + ५ + ६ + ७ + ८ = ३६।",
            ),
            ContentBlock(
                ContentBlockType.HIGHLIGHT,
                "१८ से कम: न्यून मिलान | १८–२४: मध्यम / मान्य | २५–३२: उत्तम | ३३–३६: अत्युत्तम। परंपरागत रूप से १८+ गुण को प्रारंभिक स्वीकृति माना जाता है, परंतु अकेला गुणांक कभी निर्णायक नहीं होता।",
                label = "३६ गुण फल वर्गीकरण",
            ),

            ContentBlock(ContentBlockType.SUBHEADING, "आठ कूटों का शास्त्रीय विवरण"),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "कार्य-संस्कार, अहं संतुलन एवं आध्यात्मिक झुकाव का संकेतक। जल राशियाँ (कर्क, वृश्चिक, मीन) ब्राह्मण; अग्नि राशियाँ (मेष, सिंह, धनु) क्षत्रिय; पृथ्वी राशियाँ (वृष, कन्या, मकर) वैश्य; तथा वायु राशियाँ (मिथुन, तुला, कुंभ) शूद्र मानी जाती हैं। वर का वर्ण वधू के समकक्ष या उच्च होने पर १ अंक मिलता है।",
                label = "१. वर्ण कूट (अधिकतम १ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "पारस्परिक आकर्षण, सहयोग और स्वभावगत लचीलेपन का परीक्षण। पाँच वर्ग हैं — चतुष्पद, मानव (द्विपद), जलचर, वनचर (सिंह) एवं कीट (वृश्चिक)। धनु और मकर राशियों के १५° पर वश्य वर्ग बदलता है।",
                label = "२. वश्य कूट (अधिकतम २ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "सौभाग्य, मानसिक शांति और स्वास्थ्य की अनुकूलता। दोनों जन्म-नक्षत्रों से एक-दूसरे तक गिनकर ९ से भाग देने पर विपत (३), प्रत्यक (५) और वध (७) तारा अशुभ तथा शेष ६ तारा शुभ मानी जाती हैं। प्रत्येक शुभ दिशा के १.५ अंक मिलते हैं।",
                label = "३. तारा कूट (अधिकतम ३ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "१४ पशु-योनियों (अश्व, गज, मेष, सर्प, श्वान, मार्जार, मूषक, गौ, महिष, व्याघ्र, मृग, वानर, नकुल, सिंह) के आधार पर दांपत्य स्नेह और स्वाभाविक आकर्षण। अश्व–महिष, गज–सिंह, मेष–वानर, सर्प–नकुल, श्वान–मृग, मार्जार–मूषक एवं गौ–व्याघ्र महावैर युग्म (० अंक) माने जाते हैं।",
                label = "४. योनि कूट (अधिकतम ४ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "दोनों चंद्र राशियों के स्वामी ग्रहों की नैसर्गिक मित्रता। इससे जीवनसाथी की मानसिक समझ, संवाद और पारिवारिक तालमेल का विचार किया जाता है। समान स्वामी या मित्र–मित्र = ५, मित्र–सम = ४, सम–सम = ३, मित्र–शत्रु = १, सम–शत्रु = ०.५, शत्रु–शत्रु = ०।",
                label = "५. ग्रह मैत्री कूट (अधिकतम ५ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "सभी २७ नक्षत्र तीन गणों में विभाजित हैं — देव, मनुष्य और राक्षस। समान गण पर पूरे ६ अंक, देव–मनुष्य पर ५ या ६, किंतु राक्षस और मनुष्य/देव के विपरीत संयोजन में ० या १ अंक (गण दोष) बन सकता है। उत्तम ग्रह मैत्री (≥ ४) से इसका प्रभाव काफी संतुलित माना जाता है।",
                label = "६. गण कूट (अधिकतम ६ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "दोनों चंद्र राशियों के बीच पारस्परिक दूरी (भाव संबंध) से आर्थिक समृद्धि, भावनात्मक जुड़ाव और पारिवारिक स्थिरता देखी जाती है। १/७, ३/११ एवं ४/१० शुभ (७ अंक); जबकि २/१२ (द्विर्द्वादश), ५/९ (नवपंचम) एवं ६/८ (षडाष्टक) भकूट दोष (० अंक) माने जाते हैं।",
                label = "७. भकूट कूट (अधिकतम ७ अंक)",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "तीन नाड़ियों — आदि (वात), मध्य (पित्त) और अंत्य (कफ) — को २७ नक्षत्रों में सर्प-क्रम से वितरित किया जाता है। भिन्न नाड़ी पर पूरे ८ अंक और समान नाड़ी होने पर ० अंक (नाड़ी दोष) मिलता है।",
                label = "८. नाड़ी कूट (अधिकतम ८ अंक)",
            ),

            ContentBlock(ContentBlockType.SUBHEADING, "नाड़ी दोष एवं भकूट दोष के प्रमुख शास्त्रीय परिहार"),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "यदि दोनों की चंद्र राशि समान हो किंतु जन्म नक्षत्र भिन्न हों, अथवा नक्षत्र समान हो किंतु चंद्र राशि या चरण (पाद) भिन्न हों, या राशि स्वामी एक ही ग्रह/परस्पर मित्र हों — तो कई शास्त्रीय परंपराओं में नाड़ी दोष का परिहार माना जाता है।",
                label = "नाड़ी दोष परिहार",
            ),
            ContentBlock(
                ContentBlockType.KEY_POINT,
                "यदि दोनों चंद्र राशियों का स्वामी एक ही ग्रह हो (जैसे मेष-वृश्चिक के मंगल, वृषभ-तुला के शुक्र, मकर-कुंभ के शनि) अथवा स्वामी परस्पर नैसर्गिक मित्र हों, या नवांश में शुभ संबंध हो — तो भकूट दोष की तीव्रता कम या भंग मानी जाती है।",
                label = "भकूट दोष परिहार",
            ),
            ContentBlock(
                ContentBlockType.HIGHLIGHT,
                "अष्टकूट गुण मिलान के साथ लग्न, सप्तम भाव, सप्तमेश, शुक्र (पुरुष के लिए) व गुरु (स्त्री के लिए), नवांश कुंडली (D-9), मंगल दोष (कुज दोष), दशा-गोचर तथा वास्तविक जीवन में आपसी सम्मान, संवाद और चिकित्सा जागरूकता का समन्वय ही सुखी दांपत्य का सच्चा आधार है।",
                label = "संतुलित शास्त्रीय दृष्टिकोण",
            ),
        ),
    )
}
