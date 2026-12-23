package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

enum class ConsultationMode(val labelHindi: String, val labelEnglish: String) {
    PHONE_CALL("फ़ोन कॉल", "Phone Call"),
    WHATSAPP_CALL("WhatsApp कॉल", "WhatsApp Call"),
    CHAT_REPORT("मैसेज / PDF रिपोर्ट", "Chat / PDF Report"),
}

enum class PreferredTimeSlot(val labelHindi: String, val labelEnglish: String) {
    MORNING("प्रातः ९:०० – १२:००", "Morning 9 AM – 12 PM"),
    AFTERNOON("दोपहर १२:०० – ४:००", "Afternoon 12 PM – 4 PM"),
    EVENING("सायं ४:०० – ८:३०", "Evening 4 PM – 8:30 PM"),
}

data class ConsultationService(
    val id: String,
    val titleHindi: String,
    val subtitleHindi: String,
    val titleEnglish: String,
)

data class ConsultationBookingRequest(
    val fullName: String,
    val phoneNumber: String,
    val birthDate: String,
    val birthTime: String,
    val birthPlace: String,
    val service: ConsultationService,
    val mode: ConsultationMode,
    val timeSlot: PreferredTimeSlot,
    val question: String,
)

object ConsultAstrologerData {
    const val KENDER_NAME = "Mahadev jyotish kender"
    const val ASTROLOGER_NAME_EN = "Pandit Naginder Sharma"
    const val ASTROLOGER_NAME_HI = "पं. नागिंदर शर्मा"
    const val PHONE_DISPLAY = "7529051071"
    const val PHONE_TEL = "tel:+917529051071"
    const val WHATSAPP_NUMBER = "917529051071"
    const val AVAILABILITY_HI = "प्रतिदिन प्रातः ९:०० बजे से रात्रि ८:३० बजे तक (IST)"

    val services: List<ConsultationService> = listOf(
        ConsultationService(
            id = "full_kundli",
            titleHindi = "संपूर्ण जन्म कुंडली विश्लेषण",
            subtitleHindi = "लग्न, नवमांश, योग, राजयोग एवं जीवन दिशा",
            titleEnglish = "Full Birth Chart Reading",
        ),
        ConsultationService(
            id = "kundli_milan",
            titleHindi = "कुंडली मिलान एवं मांगलिक विचार",
            subtitleHindi = "अष्टकूट गुण मिलान, नाड़ी व मांगलिक परिहार",
            titleEnglish = "Kundli Milan & Manglik Analysis",
        ),
        ConsultationService(
            id = "career_finance",
            titleHindi = "करियर, व्यवसाय एवं धन योग",
            subtitleHindi = "नौकरी, व्यापार उन्नति, पदोन्नति व आर्थिक स्थिरता",
            titleEnglish = "Career, Business & Finance",
        ),
        ConsultationService(
            id = "dasha_gochar",
            titleHindi = "महादशा, गोचर एवं साढ़ेसाती",
            subtitleHindi = "विंशोत्तरी दशा, अंतर्दशा व शनि साढ़ेसाती मार्गदर्शन",
            titleEnglish = "Dasha, Transit & Sade Sati",
        ),
        ConsultationService(
            id = "muhurta_vastu",
            titleHindi = "शुभ मुहूर्त एवं वास्तु परामर्श",
            subtitleHindi = "विवाह, गृह प्रवेश, व्यापार आरंभ एवं वास्तु संतुलन",
            titleEnglish = "Muhurta & Vastu Consultation",
        ),
        ConsultationService(
            id = "remedies_puja",
            titleHindi = "ग्रह शांति, रत्न व मंत्र उपाय",
            subtitleHindi = "अनुष्ठान, रत्न परीक्षण, दान एवं वैदिक शांति विधि",
            titleEnglish = "Remedies, Gemstone & Puja",
        ),
    )

    fun formatQuickWhatsAppMessage(): String = buildString {
        appendLine("नमस्ते $ASTROLOGER_NAME_HI ($KENDER_NAME),")
        appendLine("मैं ज्योतिषीय परामर्श (Consultation) हेतु संपर्क करना चाहता/चाहती हूँ। कृपया उपलब्ध समय बताएँ।")
    }.trim()

    fun formatBookingMessage(req: ConsultationBookingRequest): String = buildString {
        appendLine("॥ श्री गणेशाय नमः ॥")
        appendLine("*परामर्श अनुरोध — $KENDER_NAME*")
        appendLine("ज्योतिषाचार्य: $ASTROLOGER_NAME_HI ($ASTROLOGER_NAME_EN)")
        appendLine("━━━━━━━━━━━━━━━━━━")
        appendLine("• नाम: ${req.fullName.trim()}")
        if (req.phoneNumber.isNotBlank()) {
            appendLine("• संपर्क नंबर: ${req.phoneNumber.trim()}")
        }
        appendLine("• सेवा विषय: ${req.service.titleHindi} (${req.service.titleEnglish})")
        appendLine("• परामर्श माध्यम: ${req.mode.labelHindi} (${req.mode.labelEnglish})")
        appendLine("• पसंदीदा समय: ${req.timeSlot.labelHindi}")
        if (req.birthDate.isNotBlank()) appendLine("• जन्म तिथि: ${req.birthDate.trim()}")
        if (req.birthTime.isNotBlank()) appendLine("• जन्म समय: ${req.birthTime.trim()}")
        if (req.birthPlace.isNotBlank()) appendLine("• जन्म स्थान: ${req.birthPlace.trim()}")
        if (req.question.isNotBlank()) {
            appendLine("• मुख्य प्रश्न: ${req.question.trim()}")
        }
        appendLine("━━━━━━━━━━━━━━━━━━")
        append("कृपया मेरा अपॉइंटमेंट समय निश्चित कर सूचित करें। धन्यवाद!")
    }

    fun dialAstrologer(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse(PHONE_TEL))
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "कॉल डायलर उपलब्ध नहीं है। नंबर: $PHONE_DISPLAY", Toast.LENGTH_LONG).show()
        }.isSuccess
    }

    fun openWhatsApp(context: Context, message: String): Boolean {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val waUri = Uri.parse("https://wa.me/$WHATSAPP_NUMBER?text=$encoded")

        // Prefer WhatsApp app directly, fallback to universal wa.me link / browser
        val directResult = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                setPackage("com.whatsapp")
            }
            context.startActivity(intent)
        }
        if (directResult.isSuccess) return true

        val businessResult = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                setPackage("com.whatsapp.w4b")
            }
            context.startActivity(intent)
        }
        if (businessResult.isSuccess) return true

        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
        }.onFailure {
            copyToClipboard(context, message, "परामर्श संदेश कॉपी किया गया!")
            Toast.makeText(
                context,
                "WhatsApp नहीं मिला। संदेश कॉपी हो गया है — $PHONE_DISPLAY पर भेजें।",
                Toast.LENGTH_LONG,
            ).show()
        }.isSuccess
    }

    fun openSms(context: Context, message: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:+91$PHONE_DISPLAY")).apply {
                putExtra("sms_body", message)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "SMS ऐप उपलब्ध नहीं है। नंबर: $PHONE_DISPLAY", Toast.LENGTH_LONG).show()
        }.isSuccess
    }

    fun copyToClipboard(context: Context, text: String, feedback: String = "नंबर कॉपी किया गया: $PHONE_DISPLAY") {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(KENDER_NAME, text))
        Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
    }
}
