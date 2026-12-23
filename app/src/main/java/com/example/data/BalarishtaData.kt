package com.example.data

data class InfantHealthStep(
    val number: Int,
    val title: String,
    val summary: String,
    val classicalFocus: String,
)

data class PlanetBodyPartEntry(
    val planet: String,
    val bodyParts: String,
    val sensitivityNote: String,
    val remedyHint: String,
    val accentHex: Long,
)

data class BalarishtaCheckItem(
    val id: String,
    val label: String,
    val detail: String,
    val isCancellation: Boolean,
)

data class ProtectiveRemedyEntry(
    val planet: String,
    val mantra: String,
    val practice: String,
    val dayAndDonation: String,
)

object BalarishtaData {

    val medicalDisclaimer: String =
        "यह खंड केवल पारंपरिक ज्योतिषीय अध्ययन और आस्था के संदर्भ में है। नवजात या शिशु के ज्वर, श्वास कष्ट, पीलिया, निर्जलीकरण, सुस्ती या किसी भी शारीरिक लक्षण में तुरंत योग्य बाल रोग विशेषज्ञ (Pediatrician) से परामर्श लें और आधुनिक चिकित्सा व टीकाकरण को सदैव सर्वोच्च प्राथमिकता दें।"

    val analysisSteps: List<InfantHealthStep> = listOf(
        InfantHealthStep(
            number = 1,
            title = "लग्न एवं लग्नेश की जीवनी शक्ति",
            summary = "लग्न शिशु का शरीर और रोग-प्रतिरोधक क्षमता दर्शाता है। लग्नेश का स्वराशि, उच्च या शुभ ग्रह से दृष्ट होना प्रथम सुरक्षा कवच माना जाता है।",
            classicalFocus = "प्रथम भाव, लग्नेश बल एवं नवांश स्थिति",
        ),
        InfantHealthStep(
            number = 2,
            title = "६, ८ एवं १२वें भाव का समन्वित विचार",
            summary = "छठा भाव संक्रमण व रोग, अष्टम भाव आकस्मिक बाधा व आयु, तथा द्वादश भाव व्यय व चिकित्सालय से जोड़ा जाता है। इन भावों में पाप-युति होने पर देखभाल बढ़ाई जाती है।",
            classicalFocus = "त्रिक भाव, षष्ठेश-अष्टमेश एवं उन पर दृष्टि",
        ),
        InfantHealthStep(
            number = 3,
            title = "ग्रह एवं शरीर अंग संबंध",
            summary = "सूर्य (हृदय/नेत्र), चंद्रमा (मन/रक्त/जल), मंगल (रक्त/ऊष्मा), बुध (स्नायु/त्वचा), गुरु (यकृत/पोषण), शुक्र (गला/प्रजनन) एवं शनि (अस्थि/वायु) से अंग संवेदनशीलता देखी जाती है।",
            classicalFocus = "नवग्रह कारकत्व एवं पीड़ित ग्रह का अंग क्षेत्र",
        ),
        InfantHealthStep(
            number = 4,
            title = "प्रारंभिक दशा एवं चंद्र गोचर",
            summary = "जन्म समय सक्रिय विंशोत्तरी महादशा, अंतरदशा और चंद्रमा के गोचर से यह परखा जाता है कि किन वर्षों में अतिरिक्त स्वच्छता, पोषण और स्वास्थ्य सतर्कता उपयोगी है।",
            classicalFocus = "दशानाथ बल, अष्टमेश दशा एवं गोचर संबंध",
        ),
        InfantHealthStep(
            number = 5,
            title = "बालारिष्ट योगों का निष्पक्ष परीक्षण",
            summary = "शास्त्रों में कृष्ण पक्ष षष्ठी से शुक्ल पक्ष दशमी के बीच क्षीण चंद्रमा, ६-८-१२ में पाप पीड़ित चंद्रमा, सूर्योदय/सूर्यास्त संधि काल (±४८ मिनट) और पाप-कर्तरी देखे जाते हैं।",
            classicalFocus = "चंद्र बल, संधि काल, पाप-युति एवं ग्रहण योग",
        ),
        InfantHealthStep(
            number = 6,
            title = "अरिष्ट भंग एवं शुभ संरक्षण",
            summary = "किसी भी चुनौतीपूर्ण योग से पहले उसका निरस्तीकरण अवश्य जाँचें। केंद्र में बलवान गुरु, शुक्र या बुध, पूर्ण चंद्रमा अथवा बली लग्नेश को अरिष्ट भंग माना गया है।",
            classicalFocus = "गुरु/शुभ केंद्र दृष्टि, उच्च लग्नेश एवं पूर्ण चंद्र",
        ),
    )

    val planetBodyParts: List<PlanetBodyPartEntry> = listOf(
        PlanetBodyPartEntry(
            planet = "सूर्य",
            bodyParts = "हृदय, नेत्र, सिर एवं अस्थि तंत्र",
            sensitivityNote = "अधिक ऊष्मा, तेज ज्वर या नेत्र-हृदय संवेदनशीलता पर ध्यान दें।",
            remedyHint = "प्रातः सूर्य अर्घ्य, आदित्य हृदय स्तोत्र",
            accentHex = 0xFFE5A93B,
        ),
        PlanetBodyPartEntry(
            planet = "चंद्रमा",
            bodyParts = "मन, फेफड़े, रक्त प्रवाह व जल तत्व",
            sensitivityNote = "सर्दी-जुकाम, कफ, नींद और जल संतुलन का विशेष ध्यान रखें।",
            remedyHint = "शिव अभिषेक, सोमवार दूध-चावल दान",
            accentHex = 0xFF9AC5E8,
        ),
        PlanetBodyPartEntry(
            planet = "मंगल",
            bodyParts = "रक्त, मांसपेशियाँ, पित्त एवं शारीरिक ऊर्जा",
            sensitivityNote = "चोट, जलन, चकत्ते या रक्त विकार से सावधानी रखें।",
            remedyHint = "हनुमान चालीसा पाठ, लाल मसूर दान",
            accentHex = 0xFFE07A5F,
        ),
        PlanetBodyPartEntry(
            planet = "बुध",
            bodyParts = "स्नायु तंत्र, वाणी, कान एवं त्वचा",
            sensitivityNote = "त्वचा एलर्जी, वाणी विकास या पाचन-स्नायु संवेदनशीलता पर ध्यान दें।",
            remedyHint = "गणेश आराधना, हरी मूँग दान",
            accentHex = 0xFF52D19C,
        ),
        PlanetBodyPartEntry(
            planet = "गुरु",
            bodyParts = "यकृत, पोषण, वसा एवं रोग-प्रतिरोधक क्षमता",
            sensitivityNote = "वजन वृद्धि, पीलिया या यकृत-पाचन स्वास्थ्य का नियमित परीक्षण कराएँ।",
            remedyHint = "गुरुवार पीली वस्तु दान, विष्णु सहस्रनाम",
            accentHex = 0xFFDFAA5B,
        ),
        PlanetBodyPartEntry(
            planet = "शुक्र",
            bodyParts = "गला, ग्रंथियाँ, गुर्दे एवं सौंदर्य तत्व",
            sensitivityNote = "गले के संक्रमण, श्वसन नमी और पोषण संतुलन पर ध्यान दें।",
            remedyHint = "सफेद वस्तु दान, माँ लक्ष्मी स्मरण",
            accentHex = 0xFFD9A6D0,
        ),
        PlanetBodyPartEntry(
            planet = "शनि",
            bodyParts = "हड्डियाँ, दाँत, जोड़ एवं वात संतुलन",
            sensitivityNote = "दाँत निकलने, कैल्शियम, दीर्घ थकान और ठंड से बचाव रखें।",
            remedyHint = "शनिवार दीपदान, तिल व सेवा कार्य",
            accentHex = 0xFF7CC4E8,
        ),
        PlanetBodyPartEntry(
            planet = "राहु",
            bodyParts = "श्वास, त्वचा एवं अस्पष्ट एलर्जी",
            sensitivityNote = "अचानक एलर्जी, धुआँ/धूल संवेदनशीलता और संक्रमण से सुरक्षा रखें।",
            remedyHint = "महामृत्युंजय मंत्र, पक्षियों को अन्न",
            accentHex = 0xFF8EA4C8,
        ),
        PlanetBodyPartEntry(
            planet = "केतु",
            bodyParts = "सूक्ष्म प्रतिरोधक क्षमता एवं आंत्र तंत्र",
            sensitivityNote = "पेट के संक्रमण, कीटाणु बचाव और नियमित टीकाकरण पर जोर दें।",
            remedyHint = "गणेश संकटनाशन स्तोत्र, कंबल-तिल दान",
            accentHex = 0xFFBFA181,
        ),
    )

    val riskIndicators: List<BalarishtaCheckItem> = listOf(
        BalarishtaCheckItem(
            id = "risk_moon_trik",
            label = "चंद्रमा ६, ८ या १२वें भाव में पाप युत/दृष्ट",
            detail = "जन्मकुंडली में चंद्रमा पर शनि, मंगल, राहु या केतु का तीव्र प्रभाव।",
            isCancellation = false,
        ),
        BalarishtaCheckItem(
            id = "risk_moon_paksha",
            label = "क्षीण चंद्र पक्ष (कृष्ण षष्ठी – शुक्ल दशमी)",
            detail = "चंद्रमा की कला और प्रकाश बल अपेक्षाकृत कम होना।",
            isCancellation = false,
        ),
        BalarishtaCheckItem(
            id = "risk_sandhi",
            label = "सूर्योदय/सूर्यास्त संधि काल (±४८ मिनट)",
            detail = "संधि बेला में जन्म होने पर शास्त्रों में विशेष परीक्षण कहा गया है।",
            isCancellation = false,
        ),
        BalarishtaCheckItem(
            id = "risk_lagna_pap",
            label = "लग्न या सप्तम में अशुभ पाप-कर्तरी",
            detail = "लग्न भाव दोनों ओर से पाप ग्रहों के मध्य होना।",
            isCancellation = false,
        ),
        BalarishtaCheckItem(
            id = "risk_weak_lords",
            label = "दुर्बल लग्नेश व अष्टमेश की युति/दशा",
            detail = "लग्नेश नीच, अस्त या ६-८-१२ भावों में पीड़ित होना।",
            isCancellation = false,
        ),
    )

    val cancellationIndicators: List<BalarishtaCheckItem> = listOf(
        BalarishtaCheckItem(
            id = "cancel_guru_kendra",
            label = "केंद्र (१, ४, ७, १०) में बलवान बृहस्पति",
            detail = "गुरु की केंद्र स्थिति व अमृत दृष्टि प्रमुख अरिष्ट भंग योग मानी जाती है।",
            isCancellation = true,
        ),
        BalarishtaCheckItem(
            id = "cancel_shubh_kendra",
            label = "केंद्र में शुक्र या बुध का शुभ प्रभाव",
            detail = "लग्न या चंद्रमा पर शुभ ग्रहों की युति/दृष्टि रक्षात्मक मानी जाती है।",
            isCancellation = true,
        ),
        BalarishtaCheckItem(
            id = "cancel_full_moon",
            label = "शुक्ल पक्ष का पूर्ण/बलवान चंद्रमा",
            detail = "मित्र/स्वराशि या उच्च के शुभ चंद्रमा से मानसिक व शारीरिक बल मिलता है।",
            isCancellation = true,
        ),
        BalarishtaCheckItem(
            id = "cancel_lagnesh_strong",
            label = "लग्नेश का स्वराशि या उच्च राशि में बलवान होना",
            detail = "लग्नेश मजबूत होने पर शिशु की जीवन-शक्ति सुदृढ़ मानी जाती है।",
            isCancellation = true,
        ),
        BalarishtaCheckItem(
            id = "cancel_trikona_grace",
            label = "पंचम या नवम भाव में शुभ ग्रह की दृष्टि",
            detail = "त्रिकोण से मिलने वाला शुभ संबंध दीर्घकालिक सुरक्षा बढ़ाता है।",
            isCancellation = true,
        ),
    )

    val protectiveRemedies: List<ProtectiveRemedyEntry> = listOf(
        ProtectiveRemedyEntry(
            planet = "सूर्य",
            mantra = "ॐ घृणि सूर्याय नमः",
            practice = "प्रातः सूर्य को अर्घ्य दें एवं आदित्य हृदय स्तोत्र का पाठ करें।",
            dayAndDonation = "रविवार • गेहूँ, गुड़ या ताँबे की वस्तु",
        ),
        ProtectiveRemedyEntry(
            planet = "चंद्रमा",
            mantra = "ॐ सों सोमाय नमः",
            practice = "शिवलिंग पर जल-दूध अर्पण एवं सौम्य, शांत घरेलू वातावरण रखें।",
            dayAndDonation = "सोमवार • चावल, दूध या सफेद वस्त्र",
        ),
        ProtectiveRemedyEntry(
            planet = "मंगल",
            mantra = "ॐ अंग अंगारकाय नमः",
            practice = "हनुमान चालीसा का नियमित पाठ और सुरक्षा-संयमित दिनचर्या।",
            dayAndDonation = "मंगलवार • लाल मसूर, गुड़ या फल",
        ),
        ProtectiveRemedyEntry(
            planet = "बुध",
            mantra = "ॐ बुं बुधाय नमः",
            practice = "श्री गणेश आराधना, तुलसी सेवा एवं शुद्ध स्वच्छता का पालन।",
            dayAndDonation = "बुधवार • हरी मूँग, हरी सब्जी या शिक्षा सामग्री",
        ),
        ProtectiveRemedyEntry(
            planet = "गुरु (बृहस्पति)",
            mantra = "ॐ बृं बृहस्पतये नमः",
            practice = "विष्णु सहस्रनाम पाठ, गुरुजनों का सम्मान व सात्विक भोजन।",
            dayAndDonation = "गुरुवार • चने की दाल, हल्दी, केला या पीले वस्त्र",
        ),
        ProtectiveRemedyEntry(
            planet = "शुक्र",
            mantra = "ॐ शुं शुक्राय नमः",
            practice = "घर में स्वच्छता, सुगंधित शांति एवं माँ दुर्गा/लक्ष्मी का स्मरण।",
            dayAndDonation = "शुक्रवार • सफेद मिठाई, खीर या वस्त्र",
        ),
        ProtectiveRemedyEntry(
            planet = "शनि",
            mantra = "ॐ शं शनैश्चराय नमः",
            practice = "सात्विक सेवा, पीपल के नीचे दीपक व वृद्धजनों की सहायता।",
            dayAndDonation = "शनिवार • काले तिल, सरसों तेल या कंबल",
        ),
        ProtectiveRemedyEntry(
            planet = "राहु",
            mantra = "ॐ भ्रां भ्रीं भ्रौं सः राहवे नमः",
            practice = "महामृत्युंजय मंत्र का जप एवं भगवान शिव का रुद्राभिषेक।",
            dayAndDonation = "शनिवार/बुधवार • पक्षियों को दाना, सात अनाज",
        ),
        ProtectiveRemedyEntry(
            planet = "केतु",
            mantra = "ॐ स्रां स्रीं स्रौं सः केतवे नमः",
            practice = "गणेश संकटनाशन स्तोत्र एवं शांत आध्यात्मिक प्रार्थना।",
            dayAndDonation = "मंगलवार/शनिवार • कंबल, तिल या श्वान सेवा",
        ),
    )

    val mahamrityunjayaMantra =
        "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम्।\nउर्वारुकमिव बन्धनान् मृत्योर्मुक्षीय मामृतात्॥"

    data class ClassicalBalarishtaYoga(
        val name: String,
        val rule: String,
        val outcomeNote: String,
        val isCancellation: Boolean,
    )

    val namedYogasAndCancellations: List<ClassicalBalarishtaYoga> = listOf(
        ClassicalBalarishtaYoga(
            name = "चंद्राष्टम / त्रिक भाव अरिष्ट",
            rule = "जन्मकुंडली में चंद्रमा ६, ८ या १२वें भाव में हो और उस पर पाप ग्रहों (शनि, मंगल, राहु-केतु) की युति या दृष्टि हो।",
            outcomeNote = "पारंपरिक मत से प्रारंभिक वर्षों में सर्दी, कफ, संक्रमण और मानसिक-शारीरिक कोमलता के प्रति विशेष सजगता रखी जाती है।",
            isCancellation = false,
        ),
        ClassicalBalarishtaYoga(
            name = "क्षीण चंद्र पक्ष योग",
            rule = "कृष्ण पक्ष की षष्ठी से शुक्ल पक्ष की दशमी के मध्य जन्म होने पर चंद्रमा का पक्ष बल अपेक्षाकृत कम माना जाता है।",
            outcomeNote = "यदि शुभ ग्रहों की दृष्टि हो तो प्रभाव स्वतः शांत हो जाता है।",
            isCancellation = false,
        ),
        ClassicalBalarishtaYoga(
            name = "संधि काल जन्म विचार",
            rule = "सूर्योदय या सूर्यास्त के लगभग ४८ मिनट पहले या बाद का जन्म तथा गंडांत नक्षत्र संधि।",
            outcomeNote = "केवल संधि काल होने से अरिष्ट नहीं माना जाता; लग्नेश और गुरु के बल का परीक्षण अनिवार्य है।",
            isCancellation = false,
        ),
        ClassicalBalarishtaYoga(
            name = "पाप-कर्तरी लग्न योग",
            rule = "लग्न (प्रथम भाव) के दोनों ओर — द्वादश और द्वितीय भाव में — पाप ग्रह स्थित हों और शुभ दृष्टि का अभाव हो।",
            outcomeNote = "शिशु के पोषण, स्वच्छता व नियमित बाल-रोग विशेषज्ञ जाँच पर अतिरिक्त ध्यान दिया जाता है।",
            isCancellation = false,
        ),
        ClassicalBalarishtaYoga(
            name = "गुरु केंद्र अरिष्ट भंग योग",
            rule = "केंद्र (१, ४, ७, १०) में बलवान बृहस्पति स्थित होकर लग्न या चंद्रमा पर शुभ दृष्टि डाले।",
            outcomeNote = "बृहत् पराशर परंपरा में इसे प्रमुख सुरक्षा कवच व बालारिष्ट निवारक योग माना गया है।",
            isCancellation = true,
        ),
        ClassicalBalarishtaYoga(
            name = "शुभ ग्रह केंद्र संरक्षण",
            rule = "लग्न या चंद्रमा से केंद्र में बली शुक्र या बुध स्थित हों और अशुभ ग्रहों से मुक्त हों।",
            outcomeNote = "प्रतिकूल योगों के प्रभाव को कम कर सुदृढ़ रोग-प्रतिरोधक क्षमता का संकेत देता है।",
            isCancellation = true,
        ),
        ClassicalBalarishtaYoga(
            name = "बली लग्नेश व पूर्ण चंद्र योग",
            rule = "लग्नेश स्वराशि/उच्च राशि में हो तथा शुक्ल पक्ष का पूर्ण या मित्र-क्षेत्री चंद्रमा केंद्र-त्रिकोण में हो।",
            outcomeNote = "शिशु की शारीरिक जीवन शक्ति एवं आरोग्य वृद्धि का श्रेष्ठ शास्त्रीय आधार।",
            isCancellation = true,
        ),
    )

    val practicalCareChecklist: List<String> = listOf(
        "राष्ट्रीय टीकाकरण सारणी के अनुसार शिशु के सभी टीके समय पर लगवाएँ।",
        "ज्वर, साँस लेने में तकलीफ, पीलिया, उल्टी-दस्त या अधिक सुस्ती दिखने पर तुरंत बाल रोग विशेषज्ञ से मिलें।",
        "शिशु के कक्ष की स्वच्छता, हाथ धोने की आदत और सुरक्षित पेयजल/पोषण का नियमित पालन करें।",
        "बिना चिकित्सकीय सलाह के नवजात को कोई जड़ी-बूटी, घट्टी या असुरक्षित धातु/ताबीज न पहनाएँ/खिलाएँ।",
    )
}
