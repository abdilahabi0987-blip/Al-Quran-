package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nurul_qolbi_prefs")

enum class AdzanMode(val label: String) {
    ADZAN_SOUND("Suara Adzan"),
    NOTIFICATION_ONLY("Notifikasi Saja"),
    SILENT("Nonaktif")
}

data class UserPreferences(
    val darkMode: Boolean = true,
    val arabicFontSizeSp: Int = 28,
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
    val selectedQariId: String = "05", // 05 = Mishary Rashid Alafasy
    val cityName: String = "Jakarta Pusat",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val calculationMethod: String = "KEMENAG",
    val hijriOffsetDays: Int = 0,
    val adzanFajr: AdzanMode = AdzanMode.ADZAN_SOUND,
    val adzanDhuhr: AdzanMode = AdzanMode.ADZAN_SOUND,
    val adzanAsr: AdzanMode = AdzanMode.ADZAN_SOUND,
    val adzanMaghrib: AdzanMode = AdzanMode.ADZAN_SOUND,
    val adzanIsha: AdzanMode = AdzanMode.ADZAN_SOUND,
    val lastReadSurahNumber: Int = 1,
    val lastReadSurahName: String = "Al-Fatihah",
    val lastReadAyahNumber: Int = 1,
    val favoriteDoaIds: Set<String> = emptySet(),
    val bookmarkedAyahKeys: Set<String> = emptySet() // format "surah:ayah"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ARABIC_FONT_SIZE = intPreferencesKey("arabic_font_size")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SELECTED_QARI_ID = stringPreferencesKey("selected_qari_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val HIJRI_OFFSET_DAYS = intPreferencesKey("hijri_offset_days")
        val ADZAN_FAJR = stringPreferencesKey("adzan_fajr")
        val ADZAN_DHUHR = stringPreferencesKey("adzan_dhuhr")
        val ADZAN_ASR = stringPreferencesKey("adzan_asr")
        val ADZAN_MAGHRIB = stringPreferencesKey("adzan_maghrib")
        val ADZAN_ISHA = stringPreferencesKey("adzan_isha")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_SURAH_NAME = stringPreferencesKey("last_read_surah_name")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val FAVORITE_DOA_IDS = stringSetPreferencesKey("favorite_doa_ids")
        val BOOKMARKED_AYAH_KEYS = stringSetPreferencesKey("bookmarked_ayah_keys")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28,
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            selectedQariId = prefs[Keys.SELECTED_QARI_ID] ?: "05",
            cityName = prefs[Keys.CITY_NAME] ?: "Jakarta Pusat",
            latitude = prefs[Keys.LATITUDE] ?: -6.2088,
            longitude = prefs[Keys.LONGITUDE] ?: 106.8456,
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: "KEMENAG",
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET_DAYS] ?: 0,
            adzanFajr = parseAdzanMode(prefs[Keys.ADZAN_FAJR]),
            adzanDhuhr = parseAdzanMode(prefs[Keys.ADZAN_DHUHR]),
            adzanAsr = parseAdzanMode(prefs[Keys.ADZAN_ASR]),
            adzanMaghrib = parseAdzanMode(prefs[Keys.ADZAN_MAGHRIB]),
            adzanIsha = parseAdzanMode(prefs[Keys.ADZAN_ISHA]),
            lastReadSurahNumber = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadSurahName = prefs[Keys.LAST_READ_SURAH_NAME] ?: "Al-Fatihah",
            lastReadAyahNumber = prefs[Keys.LAST_READ_AYAH] ?: 1,
            favoriteDoaIds = prefs[Keys.FAVORITE_DOA_IDS] ?: emptySet(),
            bookmarkedAyahKeys = prefs[Keys.BOOKMARKED_AYAH_KEYS] ?: emptySet()
        )
    }

    private fun parseAdzanMode(raw: String?): AdzanMode {
        return raw?.let { runCatching { AdzanMode.valueOf(it) }.getOrNull() } ?: AdzanMode.ADZAN_SOUND
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setArabicFontSize(sizeSp: Int) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20, 44) }
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLITERATION] = show }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setSelectedQari(qariId: String) {
        context.dataStore.edit { it[Keys.SELECTED_QARI_ID] = qariId }
    }

    suspend fun setLocation(cityName: String, lat: Double, lng: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = cityName
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lng
        }
    }

    suspend fun setCalculationMethod(method: String) {
        context.dataStore.edit { it[Keys.CALCULATION_METHOD] = method }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET_DAYS] = offset.coerceIn(-2, 2) }
    }

    suspend fun setAdzanMode(prayerKey: String, mode: AdzanMode) {
        context.dataStore.edit { prefs ->
            when (prayerKey) {
                "Subuh" -> prefs[Keys.ADZAN_FAJR] = mode.name
                "Dzuhur" -> prefs[Keys.ADZAN_DHUHR] = mode.name
                "Ashar" -> prefs[Keys.ADZAN_ASR] = mode.name
                "Maghrib" -> prefs[Keys.ADZAN_MAGHRIB] = mode.name
                "Isya" -> prefs[Keys.ADZAN_ISHA] = mode.name
            }
        }
    }

    suspend fun updateLastRead(surahNumber: Int, surahName: String, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_SURAH_NAME] = surahName
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun toggleFavoriteDoa(doaId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_DOA_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(doaId)) current.remove(doaId)
            prefs[Keys.FAVORITE_DOA_IDS] = current
        }
    }

    suspend fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        val key = "$surahNumber:$ayahNumber"
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_AYAH_KEYS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.BOOKMARKED_AYAH_KEYS] = current
        }
    }
}
