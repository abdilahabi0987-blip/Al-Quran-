package com.example.audio

data class QariInfo(
    val id: String,
    val name: String,
    val origin: String,
    val style: String,
    val equranAudioKey: String,
    val everyAyahFolder: String
)

object InternationalQaris {
    val list: List<QariInfo> = listOf(
        QariInfo(
            id = "05",
            name = "Syaikh Misyari Rasyid Al-Afasy",
            origin = "Kuwait",
            style = "Murattal Merdu & Jelas",
            equranAudioKey = "05",
            everyAyahFolder = "Alafasy_128kbps"
        ),
        QariInfo(
            id = "03",
            name = "Syaikh Abdurrahman As-Sudais",
            origin = "Masjidil Haram, Makkah",
            style = "Imam Besar Makkah",
            equranAudioKey = "03",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps"
        ),
        QariInfo(
            id = "01",
            name = "Syaikh Abdullah Al-Juhany",
            origin = "Masjidil Haram, Makkah",
            style = "Tegas & Berwibawa",
            equranAudioKey = "01",
            everyAyahFolder = "Abdullaah_3awwaad_Al-Juhaynee_128kbps"
        ),
        QariInfo(
            id = "02",
            name = "Syaikh Abdul Muhsin Al-Qasim",
            origin = "Masjid Nabawi, Madinah",
            style = "Tenang & Khusyuk",
            equranAudioKey = "02",
            everyAyahFolder = "Muhsin_Al_Qasim_192kbps"
        ),
        QariInfo(
            id = "04",
            name = "Syaikh Ibrahim Al-Dossari",
            origin = "Arab Saudi",
            style = "Tartil Klasik",
            equranAudioKey = "04",
            everyAyahFolder = "Ibrahim_Akhdar_32kbps"
        ),
        QariInfo(
            id = "06",
            name = "Syaikh Maher Al-Muaiqly",
            origin = "Masjidil Haram, Makkah",
            style = "Halus & Menyentuh Hati",
            equranAudioKey = "05", // fallback full-surah stream; per-ayah uses EveryAyah Maher folder
            everyAyahFolder = "MaherAlMuaiqly128kbps"
        )
    )

    fun findById(id: String): QariInfo = list.firstOrNull { it.id == id } ?: list.first()

    fun buildAyahAudioUrl(qariId: String, surahNumber: Int, ayahNumber: Int): String {
        val qari = findById(qariId)
        val sss = surahNumber.toString().padStart(3, '0')
        val aaa = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/${qari.everyAyahFolder}/$sss$aaa.mp3"
    }
}
