package com.example.data

object TreatiseChaptersPart2 {

    val chapters: List<Chapter> = listOf(
        Chapter(
            id = "ch6",
            index = 6,
            label = "अध्याय ६",
            title = "योगों के फल में ग्रहों की शक्ति का महत्व",
            subtitle = "राशि बल, भाव स्थिति, दृष्टि, युति और षड्बल",
            readMinutes = 3,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "अब एक अत्यंत महत्वपूर्ण विषय समझते हैं। किसी भी योग का वास्तविक फल उसके निर्माण करने वाले ग्रहों की शक्ति पर निर्भर करता है। इसके लिए मुख्य रूप से पाँच बातों का विचार किया जाता है।"),
                ContentBlock(ContentBlockType.KEY_POINT, "यदि ग्रह अपनी स्वराशि, उच्च राशि अथवा मूल त्रिकोण में स्थित हो, तो उसे विशेष बल प्राप्त हो सकता है। इसके विपरीत नीच राशि अथवा शत्रु राशि में स्थित ग्रह की शक्ति और फल देने की क्षमता का अलग से परीक्षण करना चाहिए।", label = "पहली — राशि बल"),
                ContentBlock(ContentBlockType.KEY_POINT, "ग्रह किस भाव में स्थित है, यह उसके फल का महत्वपूर्ण आधार है। उदाहरण के लिए, दशम भाव में स्थित ग्रह का संबंध कर्म, व्यवसाय और सामाजिक प्रतिष्ठा से हो सकता है।", label = "दूसरी — भाव स्थिति"),
                ContentBlock(ContentBlockType.KEY_POINT, "ग्रहों की दृष्टि योग के परिणामों को प्रभावित करती है। जैसे गुरु की दृष्टि किसी ग्रह या भाव को शुभ प्रभाव प्रदान कर सकती है, जबकि शनि की दृष्टि उस क्षेत्र में अनुशासन, विलंब या उत्तरदायित्व बढ़ा सकती है। लेकिन किसी भी ग्रह की दृष्टि को बिना अन्य कारकों के केवल शुभ या अशुभ नहीं मानना चाहिए।", label = "तीसरी — दृष्टि"),
                ContentBlock(ContentBlockType.KEY_POINT, "जब दो या अधिक ग्रह एक ही भाव अथवा राशि में स्थित होते हैं, तब उनकी युति बनती है। युति में ग्रहों की प्रकृति, अंशात्मक दूरी, बल और भावाधिपत्य का विचार आवश्यक होता है।", label = "चौथी — युति"),
                ContentBlock(ContentBlockType.KEY_POINT, "ग्रहों के बल का निर्धारण करने के लिए षड्बल, अवस्था, दिग्बल, कालबल और अन्य पारंपरिक बलों का परीक्षण किया जाता है।", label = "पाँचवीं — ग्रह बल"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "इस प्रकार किसी भी योग का सही फलादेश करने के लिए केवल योग का नाम जानना पर्याप्त नहीं है। उस योग के पीछे कार्य करने वाले ग्रहों की वास्तविक शक्ति को समझना आवश्यक है।", label = "निष्कर्ष सूत्र"),
            ),
        ),
        Chapter(
            id = "ch7",
            index = 7,
            label = "अध्याय ७",
            title = "दशा और गोचर में योगों का फल",
            subtitle = "योगों के फल प्रकट होने का काल-निर्धारण",
            readMinutes = 2,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "अब प्रश्न उठता है कि जन्मकुंडली में बना हुआ योग अपना फल कब प्रदान करता है? वैदिक ज्योतिष में इसका विचार मुख्य रूप से दशा और गोचर के माध्यम से किया जाता है।"),
                ContentBlock(ContentBlockType.SUBHEADING, "दशा का विचार"),
                ContentBlock(ContentBlockType.PARAGRAPH, "जब किसी योग का निर्माण करने वाले ग्रह की महादशा अथवा अंतरदशा आती है, तब उस ग्रह से संबंधित फल प्रकट होने की संभावना मानी जाती है।"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "उदाहरण के लिए, यदि किसी कुंडली में राज योग का निर्माण गुरु और दशमेश के संबंध से हुआ है, तो गुरु अथवा संबंधित ग्रह की अनुकूल दशा में पद, प्रतिष्ठा और कार्यक्षेत्र में उन्नति के परिणाम प्राप्त हो सकते हैं।", label = "दशा उदाहरण"),
                ContentBlock(ContentBlockType.SUBHEADING, "गोचर का विचार"),
                ContentBlock(ContentBlockType.PARAGRAPH, "गोचर में ग्रहों की वर्तमान स्थिति का जन्मकुंडली के ग्रहों, भावों और दशा से संबंध देखकर फलादेश किया जाता है।"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "उदाहरण के लिए, यदि गोचर गुरु जन्मकुंडली के पंचम भाव, पंचमेश अथवा संबंधित कारक ग्रह को अनुकूल रूप से प्रभावित करता है, तो शिक्षा, बुद्धि और संतान से संबंधित विषयों में अनुकूल परिस्थितियाँ बन सकती हैं।", label = "गोचर उदाहरण"),
                ContentBlock(ContentBlockType.PARAGRAPH, "इस प्रकार दशा और गोचर का संयुक्त अध्ययन करके योगों के फल का समय निर्धारित करने का प्रयास किया जाता है।"),
            ),
        ),
        Chapter(
            id = "ch8",
            index = 8,
            label = "अध्याय ८",
            title = "योगों से संबंधित पारंपरिक उपाय",
            subtitle = "मंत्र, दान, व्रत एवं रत्न धारण में सावधानी",
            readMinutes = 2,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "अब हम ग्रहों और योगों से संबंधित पारंपरिक उपायों पर चर्चा करेंगे। वैदिक ज्योतिष में मंत्र जाप, दान, व्रत, पूजा और धार्मिक अनुष्ठानों का उल्लेख मिलता है।"),
                ContentBlock(ContentBlockType.KEY_POINT, "गुरु ग्रह के लिए गुरुवार को पीली वस्तुओं और चने की दाल का दान करने की परंपरा है।", label = "गुरु"),
                ContentBlock(ContentBlockType.KEY_POINT, "शुक्र ग्रह के लिए शुक्रवार को सफेद वस्तुओं का दान किया जाता है।", label = "शुक्र"),
                ContentBlock(ContentBlockType.KEY_POINT, "चंद्रमा के लिए सोमवार का व्रत, चंद्र मंत्र जाप और शिव आराधना की परंपरा है।", label = "चंद्रमा"),
                ContentBlock(ContentBlockType.KEY_POINT, "शनि के लिए सेवा, दान, अनुशासन और जरूरतमंद व्यक्तियों की सहायता को महत्व दिया जाता है।", label = "शनि"),
                ContentBlock(ContentBlockType.KEY_POINT, "राहु और केतु के लिए मंत्र जाप तथा संबंधित धार्मिक शांति कर्मों का विधान विभिन्न परंपराओं में मिलता है।", label = "राहु एवं केतु"),
                ContentBlock(ContentBlockType.SUBHEADING, "रत्न धारण करने से पहले सावधानी"),
                ContentBlock(ContentBlockType.PARAGRAPH, "लेकिन रत्न धारण करने से पहले विशेष सावधानी आवश्यक है। पुखराज, हीरा, मोती और गोमेद जैसे रत्न केवल ग्रह के स्वाभाविक कारकत्व के आधार पर धारण नहीं करने चाहिए। इसके लिए लग्न, ग्रह का भावाधिपत्य, उसकी स्थिति, बल और संपूर्ण कुंडली का परीक्षण आवश्यक है।"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "साथ ही यह भी समझना चाहिए कि इन पारंपरिक उपायों से ज्योतिषीय फल निश्चित रूप से बदलते हैं, इसका आधुनिक वैज्ञानिक प्रमाण उपलब्ध नहीं है। इसलिए इन्हें धार्मिक और पारंपरिक आस्था के उपायों के रूप में समझना अधिक उचित है।", label = "संतुलित दृष्टिकोण"),
            ),
        ),
        Chapter(
            id = "ch9",
            index = 9,
            label = "अध्याय ९",
            title = "उदाहरण द्वारा योगों का विश्लेषण",
            subtitle = "धनु लग्न कुंडली में गजकेसरी एवं कालसर्प अक्ष का परीक्षण",
            readMinutes = 2,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "अब एक उदाहरण के माध्यम से समझते हैं कि कुंडली में योगों का विश्लेषण किस प्रकार किया जाता है।"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "मान लीजिए किसी जन्मकुंडली में धनु लग्न है। गुरु प्रथम भाव में धनु राशि में स्थित है और चंद्रमा सप्तम भाव में मिथुन राशि में स्थित है।", label = "धनु लग्न उदाहरण"),
                ContentBlock(ContentBlockType.PARAGRAPH, "इस स्थिति में गुरु और चंद्रमा एक-दूसरे से सप्तम केंद्र संबंध में हैं। इसलिए यहाँ गजकेसरी योग का निर्माण माना जाएगा।"),
                ContentBlock(ContentBlockType.PARAGRAPH, "गुरु अपनी स्वराशि धनु में होने के कारण बलवान है। ऐसी स्थिति में ज्ञान, शिक्षा, व्यक्तित्व और सामाजिक प्रतिष्ठा से संबंधित शुभ संभावनाओं का विचार किया जा सकता है।"),
                ContentBlock(ContentBlockType.SUBHEADING, "कालसर्प अक्ष का परीक्षण"),
                ContentBlock(ContentBlockType.PARAGRAPH, "अब इसी कुंडली में यदि राहु और केतु के बीच सभी सात ग्रह एक ही ओर स्थित हों, तो आधुनिक प्रचलित परिभाषा के अनुसार कालसर्प योग की स्थिति मानी जा सकती है।"),
                ContentBlock(ContentBlockType.PARAGRAPH, "लेकिन केवल इसके आधार पर वैवाहिक जीवन, स्वास्थ्य अथवा करियर में बाधाओं की निश्चित भविष्यवाणी नहीं करनी चाहिए। इसके लिए सप्तम भाव, सप्तमेश, लग्न, अष्टम भाव, संबंधित कारक ग्रह और दशा का अलग-अलग विश्लेषण करना आवश्यक है।"),
                ContentBlock(ContentBlockType.KEY_POINT, "यही शास्त्रीय ज्योतिष के व्यवस्थित फलादेश की पद्धति है।", label = "पद्धति सार"),
            ),
        ),
        Chapter(
            id = "ch10",
            index = 10,
            label = "अध्याय १०",
            title = "शास्त्रीय ग्रंथों में योगों का आधार",
            subtitle = "बृहत् पराशर होरा शास्त्र, फलदीपिका, जातक पारिजात व बृहत् जातक",
            readMinutes = 2,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "भारतीय ज्योतिष में योगों का अध्ययन करने के लिए अनेक महत्वपूर्ण ग्रंथ उपलब्ध हैं। इनमें प्रमुख हैं —"),
                ContentBlock(ContentBlockType.KEY_POINT, "इसमें ग्रहों के स्वभाव, भावाधिपत्य, दृष्टि, दशा तथा विभिन्न राजयोगों और अन्य योगों का विस्तृत विवेचन मिलता है।", label = "प्रथम — बृहत् पराशर होरा शास्त्र"),
                ContentBlock(ContentBlockType.KEY_POINT, "महर्षि मंत्रेश्वर द्वारा रचित इस ग्रंथ में ग्रहों के फल, भाव विचार और विभिन्न योगों का वर्णन मिलता है।", label = "द्वितीय — फलदीपिका"),
                ContentBlock(ContentBlockType.KEY_POINT, "इस ग्रंथ में ग्रहों की स्थिति, योग निर्माण, ग्रह बल तथा जन्मकुंडली के फलादेश का विस्तृत विवेचन किया गया है।", label = "तृतीय — जातक पारिजात"),
                ContentBlock(ContentBlockType.KEY_POINT, "वराहमिहिर द्वारा रचित इस महत्वपूर्ण ग्रंथ में जातक ज्योतिष के अनेक मूल सिद्धांतों का वर्णन मिलता है।", label = "चतुर्थ — बृहत् जातक"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "इन ग्रंथों का अध्ययन करते समय मूल संस्कृत श्लोक, अध्याय, श्लोक संख्या तथा उपलब्ध पाठांतरों का मिलान करना आवश्यक है। किसी योग के संबंध में केवल प्रचलित आधुनिक परिभाषा को प्राचीन ग्रंथों का सिद्धांत नहीं मान लेना चाहिए।", label = "शोध सिद्धांत"),
            ),
        ),
        Chapter(
            id = "conclusion",
            index = 11,
            label = "उपसंहार",
            title = "उपसंहार",
            subtitle = "समन्वित ज्योतिषीय विश्लेषण का अंतिम सार",
            readMinutes = 2,
            blocks = listOf(
                ContentBlock(ContentBlockType.PARAGRAPH, "अंत में हम यह समझते हैं कि भारतीय ज्योतिष में योग केवल ग्रहों का सामान्य संयोजन नहीं है, बल्कि यह ग्रहों, भावों, राशियों और उनके पारस्परिक संबंधों का एक व्यवस्थित अध्ययन है।"),
                ContentBlock(ContentBlockType.HIGHLIGHT, "किसी भी योग का फल निर्धारित करने के लिए उसके निर्माण करने वाले ग्रहों की प्रकृति, भावाधिपत्य, राशि, बल, दृष्टि, युति, दशा और गोचर का समन्वित विचार आवश्यक है।", label = "मूल मंत्र"),
                ContentBlock(ContentBlockType.PARAGRAPH, "एक ही योग दो अलग-अलग जन्मकुंडलियों में अलग-अलग परिणाम दे सकता है। इसलिए कुंडली का फलादेश करते समय किसी एक योग को देखकर निष्कर्ष निकालना उचित नहीं है।"),
                ContentBlock(ContentBlockType.PARAGRAPH, "वास्तविक ज्योतिषीय अध्ययन वही है, जिसमें प्रत्येक ग्रह और प्रत्येक भाव का स्वतंत्र परीक्षण करने के बाद सभी योगों का समन्वित विश्लेषण किया जाए।"),
                ContentBlock(ContentBlockType.PARAGRAPH, "इसी सिद्धांत के आधार पर हम जन्मकुंडली के शुभ, अशुभ और मिश्रित योगों को अधिक व्यवस्थित ढंग से समझ सकते हैं।"),
                ContentBlock(ContentBlockType.KEY_POINT, "धन्यवाद।", label = "॥ इति शुभम् ॥"),
            ),
        ),
    )
}

object TreatiseRepository {
    val allChapters: List<Chapter> = TreatiseChaptersPart1.chapters + TreatiseChaptersPart2.chapters

    val tenMainChapters: List<Chapter> = allChapters.filter { it.index in 1..10 }

    val specialChapters: List<Chapter> = (
        SpecialArticlesPart1.articles +
            SpecialArticlesPart2.articles +
            listOf(SpecialArticleCareer.article) +
            SpecialArticlesPart3.articles +
            SpecialArticlesPart4.articles +
            SpecialArticlesPart5.articles +
            SpecialArticlesPart6.articles +
            SpecialArticlesPart7.articles +
            listOf(AshtakootaMilanCalculator.milanGuideChapter) +
            SpecialArticlesPart8.articles +
            SpecialArticlesPart9.articles +
            listOf(
                GrahaRemedyDashaData.grahaShantiRatnaChapter,
                GrahaRemedyDashaData.vimshottariDashaChapter,
            )
        ).sortedBy { it.index }

    val combinedChapters: List<Chapter> = allChapters + specialChapters

    fun getChapterById(id: String): Chapter =
        combinedChapters.find { it.id == id } ?: allChapters.first()

    fun getNextChapter(currentId: String): Chapter? {
        val list = if (specialChapters.any { it.id == currentId }) specialChapters else allChapters
        val idx = list.indexOfFirst { it.id == currentId }
        return if (idx in 0 until list.lastIndex) list[idx + 1] else null
    }

    fun getPreviousChapter(currentId: String): Chapter? {
        val list = if (specialChapters.any { it.id == currentId }) specialChapters else allChapters
        val idx = list.indexOfFirst { it.id == currentId }
        return if (idx > 0) list[idx - 1] else null
    }
}
