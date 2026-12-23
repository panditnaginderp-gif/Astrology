package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyDayAttributes(
    val dayOfWeek: Int,
    val dayNameHindi: String,
    val rulingPlanetHindi: String,
    val auspiciousColorHindi: String,
    val auspiciousColorEnglish: String,
    val auspiciousColorHex: Long,
    val gemstoneHindi: String,
    val gemstoneEnglish: String,
    val gemstoneHintHindi: String,
    val directionHindi: String,
    val mantraHindi: String,
    val luckyNumber: Int,
)

data class VedicQuote(
    val sanskrit: String,
    val meaningHindi: String,
    val source: String,
)

data class DailyRashiHoroscope(
    val rashiIndex: Int,
    val rashiNameHindi: String,
    val lordHindi: String,
    val overall: String,
    val careerFinance: String,
    val relationshipHealth: String,
    val luckyTip: String,
    val energyScore: Int, // 1..5
)

data class DailyHoroscopeSnapshot(
    val dateLabelHindi: String,
    val dayAttributes: DailyDayAttributes,
    val quote: VedicQuote,
    val horoscope: DailyRashiHoroscope,
)

object DailyHoroscopeData {

    private val dayMap: Map<Int, DailyDayAttributes> = mapOf(
        Calendar.SUNDAY to DailyDayAttributes(
            dayOfWeek = Calendar.SUNDAY,
            dayNameHindi = "रविवार",
            rulingPlanetHindi = "सूर्य देव",
            auspiciousColorHindi = "स्वर्णिम केसरिया",
            auspiciousColorEnglish = "Saffron Gold",
            auspiciousColorHex = 0xFFE68A2E,
            gemstoneHindi = "माणिक्य (Ruby)",
            gemstoneEnglish = "Ruby",
            gemstoneHintHindi = "तांबा या स्वर्ण में, ज्योतिष परामर्श पश्चात्",
            directionHindi = "पूर्व दिशा",
            mantraHindi = "ॐ घृणि सूर्याय नमः",
            luckyNumber = 1,
        ),
        Calendar.MONDAY to DailyDayAttributes(
            dayOfWeek = Calendar.MONDAY,
            dayNameHindi = "सोमवार",
            rulingPlanetHindi = "चंद्र देव",
            auspiciousColorHindi = "शुभ्र श्वेत / मोती",
            auspiciousColorEnglish = "Pearl White",
            auspiciousColorHex = 0xFFEAEFF7,
            gemstoneHindi = "मोती (Pearl)",
            gemstoneEnglish = "Pearl",
            gemstoneHintHindi = "चांदी की अंगूठी में, सोमवार प्रातः",
            directionHindi = "उत्तर-पश्चिम",
            mantraHindi = "ॐ सोमाय नमः",
            luckyNumber = 2,
        ),
        Calendar.TUESDAY to DailyDayAttributes(
            dayOfWeek = Calendar.TUESDAY,
            dayNameHindi = "मंगलवार",
            rulingPlanetHindi = "मंगल देव",
            auspiciousColorHindi = "सिंदूरी लाल / मूंगा",
            auspiciousColorEnglish = "Coral Red",
            auspiciousColorHex = 0xFFD9534F,
            gemstoneHindi = "लाल मूंगा (Red Coral)",
            gemstoneEnglish = "Red Coral",
            gemstoneHintHindi = "तांबे या स्वर्ण में, परामर्श उपरांत",
            directionHindi = "दक्षिण दिशा",
            mantraHindi = "ॐ अं अंगारकाय नमः",
            luckyNumber = 9,
        ),
        Calendar.WEDNESDAY to DailyDayAttributes(
            dayOfWeek = Calendar.WEDNESDAY,
            dayNameHindi = "बुधवार",
            rulingPlanetHindi = "बुध देव",
            auspiciousColorHindi = "पन्ना हरा",
            auspiciousColorEnglish = "Emerald Green",
            auspiciousColorHex = 0xFF34A874,
            gemstoneHindi = "पन्ना (Emerald)",
            gemstoneEnglish = "Emerald",
            gemstoneHintHindi = "स्वर्ण या चांदी में, कनिष्ठिका अंगुली",
            directionHindi = "उत्तर दिशा",
            mantraHindi = "ॐ बुं बुधाय नमः",
            luckyNumber = 5,
        ),
        Calendar.THURSDAY to DailyDayAttributes(
            dayOfWeek = Calendar.THURSDAY,
            dayNameHindi = "गुरुवार",
            rulingPlanetHindi = "बृहस्पति देव",
            auspiciousColorHindi = "पीतांबर पीला",
            auspiciousColorEnglish = "Sacred Yellow",
            auspiciousColorHex = 0xFFE6BE45,
            gemstoneHindi = "पुखराज (Yellow Sapphire)",
            gemstoneEnglish = "Yellow Sapphire",
            gemstoneHintHindi = "स्वर्ण में तर्जनी अंगुली, परामर्श पश्चात्",
            directionHindi = "ईशान (उत्तर-पूर्व)",
            mantraHindi = "ॐ बृं बृहस्पतये नमः",
            luckyNumber = 3,
        ),
        Calendar.FRIDAY to DailyDayAttributes(
            dayOfWeek = Calendar.FRIDAY,
            dayNameHindi = "शुक्रवार",
            rulingPlanetHindi = "शुक्र देव",
            auspiciousColorHindi = "श्वेत-गुलाबी / क्रीम",
            auspiciousColorEnglish = "Ivory & Rose",
            auspiciousColorHex = 0xFFEFA5BA,
            gemstoneHindi = "हीरा / ओपल (Opal)",
            gemstoneEnglish = "Diamond / Opal",
            gemstoneHintHindi = "चांदी या प्लैटिनम में, शुक्रवार प्रातः",
            directionHindi = "आग्नेय (दक्षिण-पूर्व)",
            mantraHindi = "ॐ शुं शुक्राय नमः",
            luckyNumber = 6,
        ),
        Calendar.SATURDAY to DailyDayAttributes(
            dayOfWeek = Calendar.SATURDAY,
            dayNameHindi = "शनिवार",
            rulingPlanetHindi = "शनि देव",
            auspiciousColorHindi = "नीला / श्याम",
            auspiciousColorEnglish = "Royal Indigo",
            auspiciousColorHex = 0xFF4C6FB3,
            gemstoneHindi = "नीलम (Blue Sapphire)",
            gemstoneEnglish = "Blue Sapphire",
            gemstoneHintHindi = "केवल विशेषज्ञ परीक्षण उपरांत पंचधातु/चांदी",
            directionHindi = "पश्चिम दिशा",
            mantraHindi = "ॐ शं शनैश्चराय नमः",
            luckyNumber = 8,
        ),
    )

    val vedicQuotes: List<VedicQuote> = listOf(
        VedicQuote(
            sanskrit = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
            meaningHindi = "आपका अधिकार केवल निष्ठापूर्वक कर्म करने में है, फल की चिंता किए बिना संतुलित भाव से कर्तव्य निभाएँ।",
            source = "श्रीमद्भगवद्गीता २.४७",
        ),
        VedicQuote(
            sanskrit = "विद्या ददाति विनयं विनयाद्याति पात्रताम्।",
            meaningHindi = "सच्ची विद्या विनम्रता प्रदान करती है, और विनम्रता से पात्रता, सम्मान तथा सुख की प्राप्ति होती है।",
            source = "हितोपदेश",
        ),
        VedicQuote(
            sanskrit = "आ नो भद्राः क्रतवो यन्तु विश्वतः।",
            meaningHindi = "हमारे जीवन में सभी दिशाओं से शुभ, कल्याणकारी और सकारात्मक विचार निरंतर आएँ।",
            source = "ऋग्वेद १.८९.१",
        ),
        VedicQuote(
            sanskrit = "सत्यमेव जयते नानृतम्।",
            meaningHindi = "अंततः सदैव सत्य की ही विजय होती है, असत्य की नहीं — धैर्य और धर्म का मार्ग न छोड़ें।",
            source = "मुण्डकोपनिषद् ३.१.६",
        ),
        VedicQuote(
            sanskrit = "योगः कर्मसु कौशलम्।",
            meaningHindi = "अपने प्रत्येक कार्य को शांत चित्त, एकाग्रता और निपुणता से करना ही सच्चा योग है।",
            source = "श्रीमद्भगवद्गीता २.५०",
        ),
        VedicQuote(
            sanskrit = "धैर्यं सर्वत्र साधनम्।",
            meaningHindi = "धैर्य और संयम प्रत्येक परिस्थिति में सफलता का सबसे बड़ा आधार होते हैं।",
            source = "चाणक्य नीति",
        ),
        VedicQuote(
            sanskrit = "तमसो मा ज्योतिर्गमय।",
            meaningHindi = "हे प्रभो! हमें अज्ञान के अंधकार से ज्ञान और विवेक के प्रकाश की ओर अग्रसर करें।",
            source = "बृहदारण्यकोपनिषद् १.३.२८",
        ),
        VedicQuote(
            sanskrit = "उद्यमेन हि सिध्यन्ति कार्याणि न मनोरथैः।",
            meaningHindi = "कार्य निरंतर परिश्रम और सही प्रयास से सिद्ध होते हैं, केवल इच्छा करने मात्र से नहीं।",
            source = "हितोपदेश",
        ),
        VedicQuote(
            sanskrit = "मन एव मनुष्याणां कारणं बन्धमोक्षयोः।",
            meaningHindi = "मन ही मनुष्य के सुख-दुःख, बंधन और उन्नति का मुख्य कारण है — विचार शुद्ध रखें।",
            source = "अमृतबिन्दु उपनिषद्",
        ),
        VedicQuote(
            sanskrit = "शुभं करोति कल्याणमारोग्यं धनसम्पदः।",
            meaningHindi = "ज्ञान का दीप सभी के जीवन में कल्याण, उत्तम स्वास्थ्य और समृद्धि का संचार करता है।",
            source = "दीप ज्योति मंत्र",
        ),
    )

    private val overallThemes: List<String> = listOf(
        "आज आत्मविश्वास और मानसिक स्पष्टता में वृद्धि होगी; रुके हुए कार्यों में गति आने के संकेत हैं।",
        "धैर्य और विवेक से निर्णय लेने पर दिन अनुकूल रहेगा। जल्दबाज़ी में प्रतिक्रिया देने से बचें।",
        "रचनात्मक ऊर्जा और नए विचार आपको आगे बढ़ाएँगे; वरिष्ठों से सहयोग प्राप्त होगा।",
        "संतुलित दिनचर्या से मन शांत रहेगा। किसी शुभ समाचार या सार्थक संवाद की संभावना है।",
        "व्यावहारिक दृष्टिकोण अपनाने से जटिल विषय आसानी से सुलझेंगे। शाम का समय अधिक अनुकूल रहेगा।",
        "सकारात्मक संपर्क और योजनाबद्ध कार्य से लाभ मिलेगा। अनावश्यक विवादों से दूर रहें।",
    )

    private val careerThemes: List<String> = listOf(
        "कार्यक्षेत्र में आपकी मेहनत की सराहना होगी। वित्तीय निर्णयों में दीर्घकालिक योजना लाभ देगी।",
        "नौकरी या व्यवसाय में नए अवसरों पर विचार होगा। खर्च और बचत के बीच संतुलन बनाए रखें।",
        "महत्वपूर्ण कागज़ी कार्य व समझौतों को ध्यान से जाँचकर आगे बढ़ाएँ; निवेश में संयम रखें।",
        "टीमवर्क और स्पष्ट संवाद से लक्ष्यों की पूर्ति सहज होगी। पुराना अटका धन मिलने के योग हैं।",
        "तकनीकी या बौद्धिक कार्यों में विशेष सफलता के संकेत हैं। अनावश्यक ऋण से बचें।",
        "व्यवसाय विस्तार की चर्चा शुभ रहेगी। वरिष्ठ अधिकारी अथवा मार्गदर्शक की सलाह उपयोगी होगी।",
    )

    private val relationHealthThemes: List<String> = listOf(
        "परिवार के साथ मधुर समय बीतेगा। पर्याप्त जल पीएँ और प्रातः हल्का व्यायाम करें।",
        "प्रियजनों की भावनाओं का सम्मान करें; वाणी में सौम्यता रिश्तों को और मजबूत बनाएगी।",
        "मित्रों का सहयोग मन प्रसन्न करेगा। नींद पूरी लें तथा आंखों व मानसिक विश्राम पर ध्यान दें।",
        "दांपत्य व पारिवारिक सामंजस्य अनुकूल रहेगा। सात्विक भोजन व ध्यान ऊर्जा बढ़ाएगा।",
        "पुरानी गलतफहमियाँ संवाद से दूर हो सकती हैं। तनाव से बचने हेतु प्राणायाम लाभकारी रहेगा।",
        "घर में सकारात्मक वातावरण रहेगा। बाहर के तले-भुने भोजन से परहेज़ करना शुभ होगा।",
    )

    private val luckyTips: List<String> = listOf(
        "प्रातः सूर्य देव को अर्घ्य देकर दिन का आरंभ करें।",
        "घर से निकलने से पूर्व माता-पिता या बड़ों का आशीर्वाद लें।",
        "आज किसी जरूरतमंद की यथाशक्ति सहायता करना अत्यंत शुभ है।",
        "मुख्य कार्य से पहले १० बार इष्ट मंत्र का शांत जप करें।",
        "क्रोध पर नियंत्रण रखें और दिन के मध्य में थोड़ा विश्राम अवश्य लें।",
        "सायंकाल घर में दीप प्रज्वलित कर शांति की प्रार्थना करें।",
    )

    fun snapshotFor(rashiIndex: Int, calendar: Calendar = Calendar.getInstance()): DailyHoroscopeSnapshot {
        val safeRashi = rashiIndex.coerceIn(0, 11)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val dayAttr = dayMap[dayOfWeek] ?: dayMap.getValue(Calendar.SUNDAY)

        val dateFormat = SimpleDateFormat("d MMMM yyyy", Locale("hi", "IN"))
        val dateLabel = "${dayAttr.dayNameHindi}, ${dateFormat.format(calendar.time)}"

        val quote = vedicQuotes[(dayOfYear + dayOfWeek) % vedicQuotes.size]

        val lordIdx = AshtakootaMilanCalculator.rashiLordIndex[safeRashi]
        val lordName = AshtakootaMilanCalculator.planetNames[lordIdx]
        val rashiName = AshtakootaMilanCalculator.rashiNames[safeRashi]

        val seed = dayOfYear + safeRashi * 7
        val energy = 3 + ((seed + dayOfWeek) % 3) // 3..5 stars

        val horoscope = DailyRashiHoroscope(
            rashiIndex = safeRashi,
            rashiNameHindi = rashiName,
            lordHindi = lordName,
            overall = overallThemes[seed % overallThemes.size],
            careerFinance = careerThemes[(seed + 2) % careerThemes.size],
            relationshipHealth = relationHealthThemes[(seed + 4) % relationHealthThemes.size],
            luckyTip = luckyTips[(seed + dayOfWeek) % luckyTips.size],
            energyScore = energy,
        )

        return DailyHoroscopeSnapshot(
            dateLabelHindi = dateLabel,
            dayAttributes = dayAttr,
            quote = quote,
            horoscope = horoscope,
        )
    }

    fun formatShareText(snapshot: DailyHoroscopeSnapshot): String = buildString {
        appendLine("॥ श्री गणेशाय नमः ॥")
        appendLine("${ConsultAstrologerData.KENDER_NAME} — ${ConsultAstrologerData.ASTROLOGER_NAME_HI}")
        appendLine("दैनिक राशिफल एवं वैदिक सुभाषित (${snapshot.dateLabelHindi})")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("राशि: ${snapshot.horoscope.rashiNameHindi} (स्वामी: ${snapshot.horoscope.lordHindi})")
        appendLine("• सामान्य: ${snapshot.horoscope.overall}")
        appendLine("• करियर/धन: ${snapshot.horoscope.careerFinance}")
        appendLine("• परिवार/स्वास्थ्य: ${snapshot.horoscope.relationshipHealth}")
        appendLine("• आज का सुझाव: ${snapshot.horoscope.luckyTip}")
        appendLine()
        appendLine("शुभ रंग: ${snapshot.dayAttributes.auspiciousColorHindi}")
        appendLine("आज का रत्न: ${snapshot.dayAttributes.gemstoneHindi}")
        appendLine("शुभ अंक: ${snapshot.dayAttributes.luckyNumber} | दिशा: ${snapshot.dayAttributes.directionHindi}")
        appendLine("मंत्र: ${snapshot.dayAttributes.mantraHindi}")
        appendLine()
        appendLine("आज का वैदिक सुभाषित:")
        appendLine("“${snapshot.quote.sanskrit}”")
        appendLine("${snapshot.quote.meaningHindi} — ${snapshot.quote.source}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        append("परामर्श: ${ConsultAstrologerData.PHONE_DISPLAY}")
    }
}
