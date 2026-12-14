package com.example.data.quran

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val latinName: String,
    val indonesianMeaning: String,
    val ayahCount: Int,
    val revelationPlace: String,
    val description: String = "",
    val audioFull01: String = "",
    val audioFull02: String = "",
    val audioFull03: String = "",
    val audioFull04: String = "",
    val audioFull05: String = "",
    val isAyahsCached: Boolean = false
) {
    fun getFullAudioUrl(qariId: String): String {
        val fromApi = when (qariId) {
            "01" -> audioFull01
            "02" -> audioFull02
            "03" -> audioFull03
            "04" -> audioFull04
            "05" -> audioFull05
            else -> audioFull05
        }
        if (fromApi.isNotBlank()) return fromApi
        val padded = number.toString().padStart(3, '0')
        val qariFolder = when (qariId) {
            "01" -> "Abdullah-Al-Juhany"
            "02" -> "Abdul-Muhsin-Al-Qasim"
            "03" -> "Abdurrahman-as-Sudais"
            "04" -> "Ibrahim-Al-Dossari"
            else -> "Misyari-Rasyid-Al-Afasi"
        }
        return "https://equran.nos.wjv-1.neo.id/audio-full/$qariFolder/$padded.mp3"
    }
}

@Entity(
    tableName = "ayahs",
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class AyahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val latinText: String,
    val indonesianTranslation: String,
    val audio01: String = "",
    val audio02: String = "",
    val audio03: String = "",
    val audio04: String = "",
    val audio05: String = ""
) {
    fun getAudioUrl(qariId: String): String {
        return when (qariId) {
            "01" -> audio01
            "02" -> audio02
            "03" -> audio03
            "04" -> audio04
            "05" -> audio05
            else -> ""
        }
    }
}
