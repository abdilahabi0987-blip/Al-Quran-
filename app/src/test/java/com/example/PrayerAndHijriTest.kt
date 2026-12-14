package com.example

import com.example.data.doa.DoaRepository
import com.example.data.quran.QuranSeedData
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.PrayerCalcMethod
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.QiblaHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAndHijriTest {

    @Test
    fun jakartaPrayerTimesAreReasonable() {
        val schedule = PrayerTimesCalculator.calculateForDate(
            year = 2026,
            month = 12,
            day = 14,
            latitude = -6.2088,
            longitude = 106.8456,
            timeZoneHours = 7.0,
            method = PrayerCalcMethod.KEMENAG
        )
        assertTrue("Subuh hour should be 3 or 4, was ${schedule.subuh.hour}", schedule.subuh.hour in 3..4)
        assertTrue("Dzuhur hour should be 11 or 12, was ${schedule.dzuhur.hour}", schedule.dzuhur.hour in 11..12)
        assertTrue("Ashar hour should be 14 or 15, was ${schedule.ashar.hour}", schedule.ashar.hour in 14..15)
        assertTrue("Maghrib hour should be 17 or 18, was ${schedule.maghrib.hour}", schedule.maghrib.hour in 17..18)
        assertTrue("Isya hour should be 19 or 20, was ${schedule.isya.hour}", schedule.isya.hour in 19..20)
    }

    @Test
    fun hijriConversionProducesValidDate() {
        val hijri = HijriCalendarHelper.gregorianToHijri(year = 2026, month = 12, day = 14, offsetDays = 0)
        assertTrue("Hijri year should be 1448, was ${hijri.year}", hijri.year == 1448)
        assertTrue("Hijri month should be 1..12", hijri.month in 1..12)
        assertTrue("Hijri day should be 1..30", hijri.day in 1..30)
    }

    @Test
    fun qiblaBearingForJakartaIsWestNorthwest() {
        val bearing = QiblaHelper.calculateQiblaBearing(-6.2088, 106.8456)
        assertTrue("Jakarta Qibla bearing should be ~295 deg, was $bearing", bearing in 290f..300f)
    }

    @Test
    fun quranSeedContainsAll114SurahsAndDoaIsNonEmpty() {
        val surahs = QuranSeedData.all114Surahs()
        assertEquals(114, surahs.size)
        assertEquals("Al-Fatihah", surahs.first().latinName)
        assertEquals("An-Nas", surahs.last().latinName)
        assertTrue(DoaRepository.allDoas.size >= 25)
    }
}
