package com.example.data.quran

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuranRepository(
    private val dao: QuranDao,
    private val api: QuranApiService
) {
    val allSurahs: Flow<List<SurahEntity>> = dao.observeAllSurahs()

    fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>> =
        dao.observeAyahsBySurah(surahNumber)

    suspend fun ensureInitialSeed() = withContext(Dispatchers.IO) {
        if (dao.getSurahCount() == 0) {
            dao.insertSurahs(QuranSeedData.all114Surahs())
            dao.insertAyahs(QuranSeedData.offlineSeedAyahs())
        }
    }

    suspend fun refreshSurahIndexFromNetwork() = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getAllSurahs()
            if (response.code == 200 && response.data.isNotEmpty()) {
                val mapped = response.data.map { dto ->
                    val existing = dao.getSurahByNumber(dto.nomor)
                    SurahEntity(
                        number = dto.nomor,
                        arabicName = dto.nama,
                        latinName = dto.namaLatin,
                        indonesianMeaning = dto.arti,
                        ayahCount = dto.jumlahAyat,
                        revelationPlace = dto.tempatTurun,
                        description = dto.deskripsi ?: existing?.description.orEmpty(),
                        audioFull01 = dto.audioFull?.get("01").orEmpty(),
                        audioFull02 = dto.audioFull?.get("02").orEmpty(),
                        audioFull03 = dto.audioFull?.get("03").orEmpty(),
                        audioFull04 = dto.audioFull?.get("04").orEmpty(),
                        audioFull05 = dto.audioFull?.get("05").orEmpty(),
                        isAyahsCached = existing?.isAyahsCached ?: false
                    )
                }
                dao.insertSurahs(mapped)
            }
        }
    }

    suspend fun getSurah(surahNumber: Int): SurahEntity? = withContext(Dispatchers.IO) {
        ensureInitialSeed()
        dao.getSurahByNumber(surahNumber)
    }

    suspend fun loadSurahDetail(surahNumber: Int): Result<SurahEntity> = withContext(Dispatchers.IO) {
        ensureInitialSeed()
        val cachedSurah = dao.getSurahByNumber(surahNumber)
        val cachedAyahs = dao.getAyahsBySurahSync(surahNumber)

        if (cachedSurah != null && cachedSurah.isAyahsCached && cachedAyahs.size >= cachedSurah.ayahCount) {
            return@withContext Result.success(cachedSurah)
        }

        val networkResult = runCatching {
            val response = api.getSurahDetail(surahNumber)
            val dto = response.data
            val updatedSurah = SurahEntity(
                number = dto.nomor,
                arabicName = dto.nama,
                latinName = dto.namaLatin,
                indonesianMeaning = dto.arti,
                ayahCount = dto.jumlahAyat,
                revelationPlace = dto.tempatTurun,
                description = dto.deskripsi.orEmpty().replace(Regex("<[^>]*>"), ""),
                audioFull01 = dto.audioFull?.get("01").orEmpty(),
                audioFull02 = dto.audioFull?.get("02").orEmpty(),
                audioFull03 = dto.audioFull?.get("03").orEmpty(),
                audioFull04 = dto.audioFull?.get("04").orEmpty(),
                audioFull05 = dto.audioFull?.get("05").orEmpty(),
                isAyahsCached = true
            )
            val ayahs = dto.ayat.map { a ->
                AyahEntity(
                    surahNumber = dto.nomor,
                    ayahNumber = a.nomorAyat,
                    arabicText = a.teksArab,
                    latinText = a.teksLatin,
                    indonesianTranslation = a.teksIndonesia,
                    audio01 = a.audio?.get("01").orEmpty(),
                    audio02 = a.audio?.get("02").orEmpty(),
                    audio03 = a.audio?.get("03").orEmpty(),
                    audio04 = a.audio?.get("04").orEmpty(),
                    audio05 = a.audio?.get("05").orEmpty()
                )
            }
            dao.insertSurah(updatedSurah)
            dao.deleteAyahsForSurah(dto.nomor)
            dao.insertAyahs(ayahs)
            updatedSurah
        }

        if (networkResult.isSuccess) {
            networkResult
        } else if (cachedSurah != null && cachedAyahs.isNotEmpty()) {
            // Serve offline seed ayahs seamlessly even if offline
            Result.success(cachedSurah)
        } else {
            networkResult
        }
    }
}
