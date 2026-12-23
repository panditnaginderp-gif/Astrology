package com.example.data

object NocturneInteractiveData {

    val mandalaPlanets: Map<String, MandalaPlanetMeta> = mapOf(
        "surya" to MandalaPlanetMeta(
            id = "surya",
            angleDeg = -90f,
            classicalNote = "सूर्य कुंडली में स्वाभाविक पाप ग्रह की श्रेणी में आता है, परंतु केंद्र-त्रिकोण भावाधिपत्य व बल के अनुसार राजयोग एवं शासन-प्रतिष्ठा में सहायक होता है।",
            accentHex = 0xFFE07A5F,
        ),
        "chandra" to MandalaPlanetMeta(
            id = "chandra",
            angleDeg = -50f,
            classicalNote = "चंद्रमा की शुभता उसके पक्ष और बल पर निर्भर करती है। बलवान चंद्रमा स्वाभाविक शुभ ग्रह है—जो गुरु से गजकेसरी या शकट योग तथा शनि से विष योग के प्रसंग में प्रमुख है।",
            accentHex = 0xFF7CC4E8,
        ),
        "mangal" to MandalaPlanetMeta(
            id = "mangal",
            angleDeg = -10f,
            classicalNote = "मेष, वृश्चिक या मकर राशि में केंद्र भाव (१, ४, ७, १०) में स्थित होने पर मंगल 'रुचक' पंचमहापुरुष योग बनाता है। केंद्र स्वामी होने से इस पर केंद्राधिपति दोष लागू नहीं होता।",
            accentHex = 0xFFE07A5F,
        ),
        "budh" to MandalaPlanetMeta(
            id = "budh",
            angleDeg = 30f,
            classicalNote = "बुध की प्रकृति उसके साथ स्थित ग्रहों से प्रभावित होती है। मिथुन या कन्या राशि में केंद्र भाव में होने पर 'भद्र' पंचमहापुरुष योग तथा धन योगों में व्यापारिक आय का कारक बनता है।",
            accentHex = 0xFF7CC4E8,
        ),
        "guru" to MandalaPlanetMeta(
            id = "guru",
            angleDeg = 70f,
            classicalNote = "गुरु धन और समृद्धि का प्रमुख कारक है। धनु, मीन या कर्क राशि में केंद्र में 'हंस योग' और चंद्रमा से केंद्र में 'गजकेसरी योग' बनाता है; गुरु की दृष्टि शुभ प्रभाव प्रदान करती है।",
            accentHex = 0xFF52D19C,
        ),
        "shukra" to MandalaPlanetMeta(
            id = "shukra",
            angleDeg = 110f,
            classicalNote = "वृषभ, तुला या मीन राशि में केंद्र भाव में होने पर 'मालव्य' पंचमहापुरुष योग का निर्माण करता है। कुछ लग्नों में केंद्र स्वामी होने पर केंद्राधिपति दोष का विचार किया जाता है।",
            accentHex = 0xFF52D19C,
        ),
        "shani" to MandalaPlanetMeta(
            id = "shani",
            angleDeg = 150f,
            classicalNote = "मकर, कुंभ या तुला में केंद्र में होने पर 'शश' पंचमहापुरुष योग बनाता है। चंद्रमा से युति को विष योग तथा इसकी दृष्टि को अनुशासन व उत्तरदायित्व से जोड़ा जाता है।",
            accentHex = 0xFFE07A5F,
        ),
        "rahu" to MandalaPlanetMeta(
            id = "rahu",
            angleDeg = 190f,
            classicalNote = "केतु के साथ अक्ष बनाकर आधुनिक प्रचलित कालसर्प योग की परिभाषा में आता है, यद्यपि प्राचीन प्रमुख होरा ग्रंथों में इसके प्रचलित फलादेश स्पष्ट स्थापित नहीं हैं।",
            accentHex = 0xFFDFAA5B,
        ),
        "ketu" to MandalaPlanetMeta(
            id = "ketu",
            angleDeg = 230f,
            classicalNote = "राहु के विपरीत अक्ष पर स्थित रहकर आध्यात्मिक अंतर्ज्ञान से जुड़ा है। इसके लिए मंत्र जाप व पारंपरिक शांति कर्म का विधान विभिन्न परंपराओं में मिलता है।",
            accentHex = 0xFFDFAA5B,
        ),
    )

    val kundaliPresets: List<KundaliPreset> = listOf(
        KundaliPreset(
            id = "gajakesari",
            buttonLabel = "गजकेसरी",
            title = "गजकेसरी योग (अध्याय ९ उदाहरण)",
            category = YogaCategory.SHUBH,
            lagnaLabel = "धनु लग्न चक्र (राशि ९ प्रथम भाव में)",
            lagnaRashiNumber = 9,
            rule = "नियम: गुरु, चंद्रमा से प्रथम, चतुर्थ, सप्तम या दशम स्थान (केंद्र) में हो।",
            description = "यहाँ धनु लग्न के प्रथम भाव में स्वराशि का गुरु स्थित है और सप्तम भाव (मिथुन) में चंद्रमा। दोनों परस्पर सप्तम केंद्र संबंध में होने से गजकेसरी योग बनता है, जो ज्ञान, शिक्षा और प्रतिष्ठा का संकेत देता है।",
            caution = "यदि इसी कुंडली में सातों ग्रह राहु-केतु के एक ओर हों, तो प्रचलित कालसर्प योग भी बन सकता है—किंतु बिना सप्तम भाव, सप्तमेश, अष्टम भाव व दशा देखे बाधा की भविष्यवाणी न करें।",
            activeHouses = setOf(1, 7),
            secondaryHouses = setOf(4, 10),
            axisPair = 1 to 7,
            housePlanets = mapOf(
                1 to listOf("गुरु (स्व)"),
                7 to listOf("चंद्रमा"),
            ),
        ),
        KundaliPreset(
            id = "rajyoga",
            buttonLabel = "राजयोग",
            title = "धर्म-कर्माधिपति राजयोग",
            category = YogaCategory.SHUBH,
            lagnaLabel = "केंद्र (१०) व त्रिकोण (५ / ९) स्वामी संबंध",
            lagnaRashiNumber = 9,
            rule = "नियम: केंद्र (१, ४, ७, १०) और त्रिकोण (१, ५, ९) भावों के स्वामियों की युति, दृष्टि या राशि परिवर्तन।",
            description = "प्रस्तुत उदाहरण में पंचमेश और दशमेश की दशम भाव में युति तथा नवमेश का दृष्टि-संबंध दिखाया गया है। यह पद-प्रतिष्ठा, नेतृत्व और प्रशासनिक क्षमता का प्रमुख संकेत है।",
            caution = "राजयोग का प्रभावी फल तभी प्राप्त होता है, जब संबंधित ग्रह पर्याप्त बलवान हों और उनकी अनुकूल महादशा या अंतरदशा आए।",
            activeHouses = setOf(10, 4),
            secondaryHouses = setOf(1, 5, 9),
            axisPair = 4 to 10,
            housePlanets = mapOf(
                10 to listOf("पंचमेश", "दशमेश"),
                4 to listOf("नवमेश"),
            ),
        ),
        KundaliPreset(
            id = "dhana",
            buttonLabel = "धन योग",
            title = "धन योग (२-५-९-११ संबंध)",
            category = YogaCategory.SHUBH,
            lagnaLabel = "द्वितीय (धन) व एकादश (लाभ) समन्वय",
            lagnaRashiNumber = 9,
            rule = "नियम: द्वितीय, पंचम, नवम, दशम व एकादश भावों के स्वामियों के बीच शुभ संबंध।",
            description = "द्वितीयेश और एकादशेश का आपस में या त्रिकोणेश (पंचम/नवम स्वामी) से संबंध आर्थिक उन्नति व संपत्ति संचय के अवसर देता है। इसमें गुरु धन-समृद्धि, शुक्र भौतिक सुख व बुध व्यापारिक आय का कारक है।",
            caution = "धन योग का वास्तविक आर्थिक फल ग्रहों की शक्ति, दशा और संबंधित भावों की समग्र स्थिति पर निर्भर करता है।",
            activeHouses = setOf(2, 11),
            secondaryHouses = setOf(5, 9),
            axisPair = 2 to 11,
            housePlanets = mapOf(
                11 to listOf("द्वितीयेश", "एकादशेश"),
                5 to listOf("गुरु/बुध"),
            ),
        ),
        KundaliPreset(
            id = "hamsa",
            buttonLabel = "हंस योग",
            title = "हंस पंचमहापुरुष योग",
            category = YogaCategory.SHUBH,
            lagnaLabel = "केंद्र भाव में उच्च या स्वराशि का गुरु",
            lagnaRashiNumber = 9,
            rule = "नियम: गुरु धनु, मीन (स्वराशि) या कर्क (उच्च) राशि में केंद्र भाव (१, ४, ७, १०) में स्थित हो।",
            description = "प्रस्तुत स्थिति में चतुर्थ केंद्र भाव में उच्च या स्वराशि का गुरु स्थित है। यह योग ज्ञान, धर्म, शिक्षा, सदाचार और आध्यात्मिक उन्नति से संबंधित विशेष संभावनाओं को दर्शाता है।",
            caution = "स्वाभाविक शुभ ग्रह के केंद्राधिपत्य और अन्य ग्रहों की दृष्टि का परीक्षण कर ही फल की गहराई का अनुमान लगाएँ।",
            activeHouses = setOf(4),
            secondaryHouses = setOf(1, 7, 10),
            axisPair = null,
            housePlanets = mapOf(
                4 to listOf("गुरु (स्व)"),
            ),
        ),
        KundaliPreset(
            id = "sakata",
            buttonLabel = "शकट योग",
            title = "शकट योग (मिश्रित योग)",
            category = YogaCategory.MISHRIT,
            lagnaLabel = "गुरु, चंद्रमा से छठे या आठवें भाव में",
            lagnaRashiNumber = 9,
            rule = "नियम: जब गुरु, चंद्रमा से षष्ठ (६) या अष्टम (८) स्थान में स्थित हो।",
            description = "यहाँ चंद्रमा द्वितीय भाव में और गुरु उससे आठवें (नवम भाव में) स्थित है। इसे जीवन में आर्थिक उतार-चढ़ाव तथा सफलता-असफलता के क्रम से जोड़ा जाता है।",
            caution = "यदि गुरु केंद्र भाव (१, ४, ७, १०) में स्थित हो अथवा अन्य शुभ प्रभाव प्राप्त कर रहा हो, तो शकट योग के परिणामों में परिवर्तन हो सकता है।",
            activeHouses = setOf(2, 9),
            secondaryHouses = emptySet(),
            axisPair = 2 to 9,
            housePlanets = mapOf(
                2 to listOf("चंद्रमा"),
                9 to listOf("गुरु (८वाँ)"),
            ),
        ),
        KundaliPreset(
            id = "vipareeta",
            buttonLabel = "विपरीत राजयोग",
            title = "विपरीत राजयोग (हर्ष, सरल, विमल)",
            category = YogaCategory.MISHRIT,
            lagnaLabel = "त्रिक भाव (६, ८, १२) स्वामियों की स्थिति",
            lagnaRashiNumber = 9,
            rule = "नियम: षष्ठेश छठे (हर्ष), अष्टमेश आठवें (सरल) या द्वादशेश बारहवें (विमल) में अथवा अन्य त्रिक भावों में हों।",
            description = "ये योग कठिन परिस्थितियों से उबरने, विरोधियों पर विजय, संघर्ष के बाद सफलता और आत्मनिर्भरता का संकेत देते हैं।",
            caution = "विभिन्न ग्रंथों में इसके नियमों में भिन्नताएँ हैं; अतः केवल षष्ठेश और अष्टमेश की सामान्य युति को हर स्थिति में विपरीत राजयोग घोषित नहीं करना चाहिए।",
            activeHouses = setOf(6, 8, 12),
            secondaryHouses = emptySet(),
            axisPair = null,
            housePlanets = mapOf(
                6 to listOf("हर्ष"),
                8 to listOf("सरल"),
                12 to listOf("विमल"),
            ),
        ),
        KundaliPreset(
            id = "visha",
            buttonLabel = "विष योग",
            title = "विष योग (चुनौतीपूर्ण योग)",
            category = YogaCategory.ASHUBH,
            lagnaLabel = "चंद्रमा और शनि की युति",
            lagnaRashiNumber = 9,
            rule = "नियम: चंद्रमा (मन) और शनि (विलंब, उत्तरदायित्व) की एक ही भाव में युति या विशेष संबंध।",
            description = "प्रस्तुत उदाहरण में चतुर्थ (मन-सुख) भाव में चंद्र और शनि की युति है। इसे मानसिक गंभीरता, चिंता, जिम्मेदारी या भावनात्मक दबाव की संभावना से जोड़ा जाता है।",
            caution = "केवल युति से फल तय न करें—चंद्र स्थिति, शनि बल, शुभ दृष्टि व दशा देखें। राहु या मंगल के साथ चंद्र युति को एक ही शास्त्रीय विष योग मानना उचित नहीं।",
            activeHouses = setOf(4),
            secondaryHouses = emptySet(),
            axisPair = null,
            housePlanets = mapOf(
                4 to listOf("चंद्र + शनि"),
            ),
        ),
    )

    val panchamahapurushaRows: List<PanchamahapurushaRow> = listOf(
        PanchamahapurushaRow("१. रुचक योग", "मंगल", "मेष, वृश्चिक (स्व) / मकर (उच्च)", "केंद्र (१, ४, ७, १०)", "साहस, पराक्रम, नेतृत्व, भूमि और प्रशासनिक क्षमता।"),
        PanchamahapurushaRow("२. भद्र योग", "बुध", "मिथुन अथवा कन्या (स्व/उच्च)", "केंद्र (१, ४, ७, १०)", "बुद्धि, वाणी, व्यापार, लेखन, गणना और संचार क्षमता।"),
        PanchamahapurushaRow("३. हंस योग", "गुरु", "धनु, मीन (स्व) / कर्क (उच्च)", "केंद्र (१, ४, ७, १०)", "ज्ञान, धर्म, शिक्षा, सदाचार और आध्यात्मिक उन्नति।"),
        PanchamahapurushaRow("४. मालव्य योग", "शुक्र", "वृषभ, तुला (स्व) / मीन (उच्च)", "केंद्र (१, ४, ७, १०)", "सौंदर्य, कला, वैभव, सुख-सुविधाएँ और दांपत्य जीवन।"),
        PanchamahapurushaRow("५. शश योग", "शनि", "मकर, कुंभ (स्व) / तुला (उच्च)", "केंद्र (१, ४, ७, १०)", "अनुशासन, संगठन क्षमता, प्रशासन, परिश्रम और दीर्घकालिक उपलब्धियाँ।"),
    )

    val rashiStrengthOptions = listOf(
        PhaladeshOption("strong", "स्वराशि / उच्च / मूल त्रिकोण", 30),
        PhaladeshOption("medium", "मित्र या सम राशि", 18),
        PhaladeshOption("weak", "नीच अथवा शत्रु राशि", 6),
    )

    val aspectOptions = listOf(
        PhaladeshOption("benefic", "शुभ दृष्टि / युति", 25),
        PhaladeshOption("mixed", "मिश्रित या तटस्थ", 15),
        PhaladeshOption("afflicted", "पाप प्रभाव / अस्त दबाव", 4),
    )

    val balaOptions = listOf(
        PhaladeshOption("high", "पर्याप्त षड्बल व अवस्था", 20),
        PhaladeshOption("moderate", "मध्यम पारंपरिक बल", 12),
        PhaladeshOption("low", "निर्बल / बलहीन", 4),
    )

    val dashaOptions = listOf(
        PhaladeshOption("active", "अनुकूल दशा + शुभ गोचर", 25),
        PhaladeshOption("partial", "दशा अनुकूल, गोचर सामान्य", 14),
        PhaladeshOption("dormant", "दशा अनुपस्थित", 3),
    )

    fun evaluatePhaladesh(
        rashiKey: String,
        aspectKey: String,
        balaKey: String,
        dashaKey: String,
    ): PhaladeshEvaluation {
        val rScore = rashiStrengthOptions.find { it.key == rashiKey }?.score ?: 30
        val aScore = aspectOptions.find { it.key == aspectKey }?.score ?: 25
        val bScore = balaOptions.find { it.key == balaKey }?.score ?: 20
        val dScore = dashaOptions.find { it.key == dashaKey }?.score ?: 25
        val total = (rScore + aScore + bScore + dScore).coerceIn(0, 100)

        return when {
            dashaKey == "dormant" -> PhaladeshEvaluation(
                scorePercent = total,
                statusBadge = "सुप्त अवस्था (दशा प्रतीक्षित)",
                headline = "कुंडली में योग विद्यमान है, पर फल अभी प्रकट नहीं",
                scoreLabel = "सक्रियता: सीमित (दशा अनुपस्थित)",
                explanation = "अध्याय ७ के अनुसार जन्मकुंडली में योग केवल संभावना के रूप में रहता है। जब तक निर्माणकर्ता ग्रह की महादशा-अंतरदशा और अनुकूल गोचर नहीं आते, तब तक उसका पूर्ण फल प्रकट नहीं होता।",
                kind = YogaCategory.MISHRIT,
            )
            total >= 80 -> PhaladeshEvaluation(
                scorePercent = total,
                statusBadge = "सशक्त एवं सक्रिय फल",
                headline = "प्रबल शास्त्रीय समर्थन एवं समयबद्ध फल-प्राप्ति",
                scoreLabel = "समन्वित बल: उत्तम ($total%)",
                explanation = "राशि बल (स्व/उच्च), शुभ दृष्टि, पर्याप्त षड्बल तथा अनुकूल दशा-गोचर सभी एक साथ सहायक हैं। ऐसी स्थिति में संबंधित योग (जैसे राजयोग, धन योग या गजकेसरी) के सकारात्मक फल स्पष्ट रूप से उभर सकते हैं।",
                kind = YogaCategory.SHUBH,
            )
            total >= 50 -> PhaladeshEvaluation(
                scorePercent = total,
                statusBadge = "मध्यम / मिश्रित फल",
                headline = "अंशतः फल-प्राप्ति या परिश्रम के बाद परिणाम",
                scoreLabel = "समन्वित बल: मध्यम ($total%)",
                explanation = "योग बना हुआ है, परंतु किसी एक स्तंभ (जैसे राशि बल या पाप दृष्टि) में कमी होने से फल विलंब से अथवा आंशिक रूप से मिल सकता है। संपूर्ण कुंडली के अन्य भावों का मिलान आवश्यक है।",
                kind = YogaCategory.MISHRIT,
            )
            else -> PhaladeshEvaluation(
                scorePercent = total,
                statusBadge = "निष्प्रभावी / अवरुद्ध योग",
                headline = "केवल योग का नाम पर्याप्त नहीं—बल अत्यंत न्यून",
                scoreLabel = "समन्वित बल: कमजोर ($total%)",
                explanation = "नीच/शत्रु राशि, तीव्र पाप प्रभाव और बलहीन अवस्था के कारण योग अपनी पूर्ण शुभ क्षमता प्रकट करने में असमर्थ हो जाता है। यही कारण है कि दो कुंडलियों में एक ही नाम के योग भिन्न फल देते हैं।",
                kind = YogaCategory.ASHUBH,
            )
        }
    }
}
