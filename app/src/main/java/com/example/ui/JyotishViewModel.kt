package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.Chapter
import com.example.data.CustomKundliChart
import com.example.data.KundliMakerEngine
import com.example.data.MahadevJyotishDatabase
import com.example.data.ManglikAnalysis
import com.example.data.ReaderThemeMode
import com.example.data.ReadingPreferencesRepository
import com.example.data.SavedKundliEntity
import com.example.data.SavedKundliRepository
import com.example.data.TreatiseRepository
import com.example.data.UserReadingPrefs
import com.example.data.WorldCity
import com.example.data.YogaAndGrahaData
import com.example.data.YogaCategory
import com.example.data.YogaInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KundaliExplorerResult(
    val title: String,
    val badge: String,
    val distanceFromMoon: Int,
    val summary: String,
    val caution: String,
    val kind: YogaCategory?,
)

class JyotishViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ReadingPreferencesRepository(application.applicationContext)
    private val savedKundliRepo = SavedKundliRepository(
        MahadevJyotishDatabase.getInstance(application.applicationContext).savedKundliDao(),
    )

    val chapters: List<Chapter> = TreatiseRepository.allChapters
    val yogas: List<YogaInfo> = YogaAndGrahaData.allYogas
    val grahas = YogaAndGrahaData.allGrahas

    val readingPrefs: StateFlow<UserReadingPrefs> = prefsRepo.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserReadingPrefs(),
    )

    val savedKundlis: StateFlow<List<SavedKundliEntity>> = savedKundliRepo.allSavedKundlis.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showOnlyBookmarked = MutableStateFlow(false)
    val showOnlyBookmarked: StateFlow<Boolean> = _showOnlyBookmarked.asStateFlow()

    private val _selectedYogaCategory = MutableStateFlow<YogaCategory?>(null)
    val selectedYogaCategory: StateFlow<YogaCategory?> = _selectedYogaCategory.asStateFlow()

    private val _selectedHouse = MutableStateFlow(1)
    val selectedHouse: StateFlow<Int> = _selectedHouse.asStateFlow()

    private val _showKaalsarpAxis = MutableStateFlow(false)
    val showKaalsarpAxis: StateFlow<Boolean> = _showKaalsarpAxis.asStateFlow()

    private val _explorerMoonHouse = MutableStateFlow(7)
    val explorerMoonHouse: StateFlow<Int> = _explorerMoonHouse.asStateFlow()

    private val _explorerGuruHouse = MutableStateFlow(1)
    val explorerGuruHouse: StateFlow<Int> = _explorerGuruHouse.asStateFlow()

    private val _selectedMandalaGrahaId = MutableStateFlow("surya")
    val selectedMandalaGrahaId: StateFlow<String> = _selectedMandalaGrahaId.asStateFlow()

    private val _selectedPresetId = MutableStateFlow("gajakesari")
    val selectedPresetId: StateFlow<String> = _selectedPresetId.asStateFlow()

    private val _simRashiKey = MutableStateFlow("strong")
    val simRashiKey: StateFlow<String> = _simRashiKey.asStateFlow()

    private val _simAspectKey = MutableStateFlow("benefic")
    val simAspectKey: StateFlow<String> = _simAspectKey.asStateFlow()

    private val _simBalaKey = MutableStateFlow("high")
    val simBalaKey: StateFlow<String> = _simBalaKey.asStateFlow()

    private val _simDashaKey = MutableStateFlow("active")
    val simDashaKey: StateFlow<String> = _simDashaKey.asStateFlow()

    private val _activeCustomChart = MutableStateFlow<CustomKundliChart>(KundliMakerEngine.presetAriesManglik)
    val activeCustomChart: StateFlow<CustomKundliChart> = _activeCustomChart.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmarkedFilter() {
        _showOnlyBookmarked.value = !_showOnlyBookmarked.value
    }

    fun selectYogaCategory(category: YogaCategory?) {
        _selectedYogaCategory.value = category
    }

    fun selectHouse(house: Int) {
        _selectedHouse.value = house.coerceIn(1, 12)
    }

    fun setShowKaalsarpAxis(show: Boolean) {
        _showKaalsarpAxis.value = show
    }

    fun setExplorerMoonHouse(house: Int) {
        _explorerMoonHouse.value = house.coerceIn(1, 12)
    }

    fun setExplorerGuruHouse(house: Int) {
        _explorerGuruHouse.value = house.coerceIn(1, 12)
    }

    fun selectMandalaGraha(id: String) {
        _selectedMandalaGrahaId.value = id
    }

    fun selectKundaliPreset(presetId: String) {
        _selectedPresetId.value = presetId
        val preset = com.example.data.NocturneInteractiveData.kundaliPresets.find { it.id == presetId }
        if (preset != null) {
            _selectedHouse.value = preset.activeHouses.firstOrNull() ?: 1
        }
    }

    fun setSimRashi(key: String) { _simRashiKey.value = key }
    fun setSimAspect(key: String) { _simAspectKey.value = key }
    fun setSimBala(key: String) { _simBalaKey.value = key }
    fun setSimDasha(key: String) { _simDashaKey.value = key }

    fun updateActiveCustomChart(chart: CustomKundliChart) {
        _activeCustomChart.value = chart
    }

    fun saveKundli(
        personName: String,
        day: Int,
        month: Int,
        year: Int,
        hour: Int,
        minute: Int,
        city: WorldCity,
        chart: CustomKundliChart,
        manglik: ManglikAnalysis,
    ) {
        val moonPlacement = chart.placements.find { it.id == "moon" }
        val moonRashiIdx = moonPlacement?.rashiIndex ?: chart.lagnaRashiIndex
        val moonNak = moonPlacement?.nakshatraAndPada()?.first ?: (chart.panchanga?.moonNakshatraName ?: "अश्विनी")
        val entity = SavedKundliEntity(
            personName = personName.ifBlank { chart.personName.ifBlank { "निजी कुंडली" } },
            day = day,
            month = month,
            year = year,
            hour = hour,
            minute = minute,
            cityNameHindi = city.nameHindi,
            cityNameEnglish = city.nameEnglish,
            stateOrArea = city.stateOrArea,
            countryHindi = city.countryHindi,
            latitude = city.latitude,
            longitude = city.longitude,
            utcOffsetHours = city.utcOffsetHours,
            lagnaRashiIndex = chart.lagnaRashiIndex,
            lagnaDegree = chart.lagnaDegree,
            moonRashiIndex = moonRashiIdx,
            moonNakshatra = moonNak,
            manglikLabel = manglik.severity.labelHindi,
        )
        viewModelScope.launch {
            savedKundliRepo.saveKundli(entity)
        }
    }

    fun deleteSavedKundli(id: Long) {
        viewModelScope.launch {
            savedKundliRepo.deleteKundliById(id)
        }
    }

    fun evaluateGuruMoonYoga(moonHouse: Int, guruHouse: Int): KundaliExplorerResult {
        val distance = ((guruHouse - moonHouse + 12) % 12) + 1
        return when (distance) {
            1, 4, 7, 10 -> {
                val label = when (distance) {
                    1 -> "प्रथम (युति)"
                    4 -> "चतुर्थ"
                    7 -> "सप्तम"
                    else -> "दशम"
                }
                KundaliExplorerResult(
                    title = "गजकेसरी योग",
                    badge = "शुभ केंद्र संबंध ($label)",
                    distanceFromMoon = distance,
                    summary = "गुरु, चंद्रमा से $label केंद्र स्थान में स्थित है। यह स्थिति बुद्धिमत्ता, ज्ञान, विवेक, सामाजिक प्रतिष्ठा और सम्मान की संभावनाएँ उत्पन्न कर सकती है।",
                    caution = "वास्तविक फल निर्धारित करने के लिए दोनों ग्रहों की राशि, बल, पाप प्रभाव, भावाधिपत्य एवं दशा का परीक्षण आवश्यक है।",
                    kind = YogaCategory.SHUBH,
                )
            }
            6, 8 -> {
                val label = if (distance == 6) "छठे" else "आठवें"
                KundaliExplorerResult(
                    title = "शकट योग",
                    badge = "मिश्रित षडाष्टक ($label स्थान)",
                    distanceFromMoon = distance,
                    summary = "गुरु, चंद्रमा से $label भाव में स्थित है। इस स्थिति को आर्थिक उतार-चढ़ाव तथा सफलता और असफलता के बदलते क्रम से जोड़ा जाता है।",
                    caution = "यदि गुरु केंद्र में हो अथवा अन्य शुभ प्रभाव प्राप्त कर रहा हो, तो परिणामों में परिवर्तन हो सकता है। संपूर्ण कुंडली देखें।",
                    kind = YogaCategory.MISHRIT,
                )
            }
            else -> {
                KundaliExplorerResult(
                    title = "सामान्य अन्य भाव संबंध",
                    badge = "चंद्रमा से $distance वाँ भाव",
                    distanceFromMoon = distance,
                    summary = "इस स्थिति में न तो गुरु–चंद्र केंद्र संबंध (गजकेसरी) बन रहा है और न ही षष्ठ–अष्टम संबंध (शकट)।",
                    caution = "इसका अर्थ शुभ या अशुभ नहीं है — भावाधिपत्य, दृष्टि, राशि बल और दशा के आधार पर स्वतंत्र फल देखें।",
                    kind = null,
                )
            }
        }
    }

    fun markChapterOpened(chapterId: String) {
        viewModelScope.launch { prefsRepo.setLastReadChapter(chapterId) }
    }

    fun toggleBookmark(chapterId: String) {
        viewModelScope.launch { prefsRepo.toggleBookmark(chapterId) }
    }

    fun toggleCompleted(chapterId: String) {
        viewModelScope.launch { prefsRepo.toggleCompleted(chapterId) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setFontSize(sizeSp) }
    }

    fun setReaderTheme(mode: ReaderThemeMode) {
        viewModelScope.launch { prefsRepo.setReaderTheme(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguageCode(language.code) }
    }
}
