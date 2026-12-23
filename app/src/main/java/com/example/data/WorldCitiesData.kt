package com.example.data

enum class CityRegion(val labelHindi: String) {
    ALL("सभी"),
    INDIA("भारत"),
    ASIA("एशिया"),
    EUROPE("यूरोप"),
    AMERICAS("अमेरिका"),
    OCEANIA_AFRICA("ऑस्ट्रेलिया/अफ्रीका"),
}

data class WorldCity(
    val nameHindi: String,
    val nameEnglish: String,
    val countryHindi: String,
    val region: CityRegion,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double,
    val stateOrArea: String = "",
)

object WorldCitiesData {
    val allCities: List<WorldCity> = (
        IndiaCitiesDirectory.cities + GlobalCitiesDirectory.cities
        ).distinctBy { "${it.nameEnglish.lowercase()}_${it.stateOrArea.lowercase()}_${it.countryHindi}" }

    fun formatUtcOffset(offset: Double): String {
        val sign = if (offset >= 0) "+" else "-"
        val absVal = kotlin.math.abs(offset)
        val hours = absVal.toInt()
        val mins = kotlin.math.round((absVal - hours) * 60).toInt()
        return if (mins == 0) "UTC$sign$hours" else String.format("UTC%s%d:%02d", sign, hours, mins)
    }
}
