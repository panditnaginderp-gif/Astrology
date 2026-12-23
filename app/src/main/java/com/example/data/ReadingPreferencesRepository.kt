package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.readingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jyotish_reading_prefs"
)

class ReadingPreferencesRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_CHAPTERS = stringSetPreferencesKey("completed_chapters")
        val BOOKMARKED_CHAPTERS = stringSetPreferencesKey("bookmarked_chapters")
        val LAST_READ_CHAPTER = stringPreferencesKey("last_read_chapter")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val prefsFlow: Flow<UserReadingPrefs> = context.readingDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            val modeName = prefs[Keys.READER_THEME] ?: ReaderThemeMode.IVORY.name
            val mode = runCatching { ReaderThemeMode.valueOf(modeName) }
                .getOrDefault(ReaderThemeMode.IVORY)
            UserReadingPrefs(
                completedChapterIds = prefs[Keys.COMPLETED_CHAPTERS] ?: emptySet(),
                bookmarkedChapterIds = prefs[Keys.BOOKMARKED_CHAPTERS] ?: emptySet(),
                lastReadChapterId = prefs[Keys.LAST_READ_CHAPTER] ?: "intro",
                fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 17f).coerceIn(15f, 24f),
                readerThemeMode = mode,
                languageCode = prefs[Keys.LANGUAGE_CODE] ?: AppLanguage.HINDI.code,
            )
        }

    suspend fun setLastReadChapter(chapterId: String) {
        context.readingDataStore.edit { it[Keys.LAST_READ_CHAPTER] = chapterId }
    }

    suspend fun toggleBookmark(chapterId: String) {
        context.readingDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_CHAPTERS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(chapterId)) current.remove(chapterId)
            prefs[Keys.BOOKMARKED_CHAPTERS] = current
        }
    }

    suspend fun toggleCompleted(chapterId: String) {
        context.readingDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHAPTERS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(chapterId)) current.remove(chapterId)
            prefs[Keys.COMPLETED_CHAPTERS] = current
        }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.readingDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(15f, 24f) }
    }

    suspend fun setReaderTheme(mode: ReaderThemeMode) {
        context.readingDataStore.edit { it[Keys.READER_THEME] = mode.name }
    }

    suspend fun setLanguageCode(code: String) {
        context.readingDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }
}
