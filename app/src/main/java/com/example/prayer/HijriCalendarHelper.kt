package com.example.prayer

import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    val monthName: String
        get() = HijriCalendarHelper.hijriMonthNames.getOrElse(month - 1) { "" }

    val formatted: String
        get() = "$day $monthName $year H"
}

data class IslamicEvent(
    val title: String,
    val description: String,
    val isMajorHoliday: Boolean = true
)

object HijriCalendarHelper {

    val hijriMonthNames = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah"
    )

    val indonesianMasehiMonths = listOf(
        "Januari",
        "Februari",
        "Maret",
        "April",
        "Mei",
        "Juni",
        "Juli",
        "Agustus",
        "September",
        "Oktober",
        "November",
        "Desember"
    )

    val indonesianDayNames = listOf(
        "Ahad",
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu"
    )

    val shortDayHeaders = listOf("Ahd", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    fun formatMasehiFull(cal: Calendar): String {
        val dayName = indonesianDayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = indonesianMasehiMonths[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dayName, $day $month $year"
    }

    /**
     * Converts a Gregorian date to Hijri using the standard Kuwaiti / Civil Tabular algorithm
     * with optional +/- days adjustment to align with local Rukyatul Hilal / Kemenag RI.
     */
    fun gregorianToHijri(
        year: Int,
        month: Int, // 1..12
        day: Int,
        offsetDays: Int = 0
    ): HijriDate {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        val adjYear = cal.get(Calendar.YEAR)
        val adjMonth = cal.get(Calendar.MONTH) + 1
        val adjDay = cal.get(Calendar.DAY_OF_MONTH)

        var m = adjMonth
        var y = adjYear
        if (m < 3) {
            y -= 1
            m += 12
        }
        var a = floor(y / 100.0).toInt()
        var b = 2 - a + floor(a / 4.0).toInt()
        if (y < 1583) b = 0
        if (y == 1582) {
            if (m > 10) b = -10
            if (m == 10) {
                b = 0
                if (adjDay > 4) b = -10
            }
        }

        val jd = floor(365.25 * (y + 4716)).toInt() +
            floor(30.6001 * (m + 1)).toInt() +
            adjDay + b - 1524

        b = 0
        if (jd > 2299160) {
            a = floor((jd - 1867216.25) / 36524.25).toInt()
            b = 1 + a - floor(a / 4.0).toInt()
        }
        val bb = jd + b + 1524
        var cc = floor((bb - 122.1) / 365.25).toInt()
        val dd = floor(365.25 * cc).toInt()
        val ee = floor((bb - dd) / 30.6001).toInt()
        val gDay = (bb - dd) - floor(30.6001 * ee).toInt()
        var gMonth = ee - 1
        if (ee > 13) {
            cc += 1
            gMonth = ee - 13
        }
        val gYear = cc - 4716

        val iYear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochAstro
        val cyc = floor(z / 10631.0).toInt()
        z -= 10631 * cyc
        val j = floor((z - shift1) / iYear).toInt()
        val iy = 30 * cyc + j
        z -= floor(j * iYear + shift1)
        var im = floor((z + 28.5001) / 29.5).toInt()
        if (im == 13) im = 12
        val id = (z - floor(29.5001 * im - 29)).toInt().coerceIn(1, 30)

        // Keep gYear/gMonth/gDay unused check happy
        @Suppress("UNUSED_VARIABLE")
        val unused = gYear + gMonth + gDay

        return HijriDate(day = id, month = im, year = iy)
    }

    fun getIslamicEvent(hijri: HijriDate, dayOfWeek: Int): IslamicEvent? {
        return when (hijri.month to hijri.day) {
            1 to 1 -> IslamicEvent("1 Muharram • Tahun Baru Islam", "Momentum hijrah menuju ketakwaan yang lebih baik.")
            1 to 9 -> IslamicEvent("Puasa Tasu'a", "Puasa sunnah 9 Muharram mengiringi Asyura.", isMajorHoliday = false)
            1 to 10 -> IslamicEvent("Hari Asyura (10 Muharram)", "Puasa sunnah Asyura menghapus dosa setahun yang lalu.")
            3 to 12 -> IslamicEvent("Maulid Nabi Muhammad SAW", "Peringatan hari kelahiran Rasulullah SAW (12 Rabiul Awal).")
            7 to 27 -> IslamicEvent("Isra Mi'raj Nabi Muhammad SAW", "Peristiwa agung turunnya perintah sholat lima waktu.")
            8 to 15 -> IslamicEvent("Nisfu Sya'ban", "Pertengahan bulan Sya'ban menjelang datangnya Ramadhan.", isMajorHoliday = false)
            9 to 1 -> IslamicEvent("1 Ramadhan • Awal Puasa", "Dimulainya ibadah puasa wajib bulan suci Ramadhan.")
            9 to 17 -> IslamicEvent("Nuzulul Qur'an", "Peringatan turunnya wahyu pertama Al-Qur'an.")
            9 to 27 -> IslamicEvent("Malam Lailatul Qadar (Ganjil Akhir)", "10 malam terakhir Ramadhan yang lebih baik dari 1000 bulan.", isMajorHoliday = false)
            10 to 1 -> IslamicEvent("Hari Raya Idul Fitri 1 Syawal", "Hari kemenangan umat Islam setelah sebulan berpuasa.")
            10 to 2 -> IslamicEvent("Hari Raya Idul Fitri (Hari Kedua)", "Silaturahmi dan saling memaafkan.", isMajorHoliday = false)
            12 to 9 -> IslamicEvent("Puasa Arafah (9 Dzulhijjah)", "Puasa sunnah yang menghapus dosa setahun lalu dan yang akan datang.")
            12 to 10 -> IslamicEvent("Hari Raya Idul Adha 10 Dzulhijjah", "Hari Raya Kurban dan puncak ibadah haji.")
            12 to 11, 12 to 12, 12 to 13 -> IslamicEvent("Hari Tasyrik", "Hari penyembelihan kurban dan memperbanyak takbir; diharamkan berpuasa.", isMajorHoliday = false)
            else -> when {
                hijri.day in listOf(13, 14, 15) && !(hijri.month == 12 && hijri.day == 13) ->
                    IslamicEvent("Puasa Sunnah Ayyamul Bidh", "Puasa tiga hari pertengahan bulan Hijriah (13, 14, 15).", isMajorHoliday = false)
                dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY ->
                    IslamicEvent("Puasa Sunnah Senin-Kamis", "Amalan sunnah mingguan yang dianjurkan Rasulullah SAW.", isMajorHoliday = false)
                else -> null
            }
        }
    }
}
