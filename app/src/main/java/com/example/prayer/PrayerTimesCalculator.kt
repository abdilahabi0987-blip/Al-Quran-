package com.example.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerCalcMethod(
    val id: String,
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null,
    val ihtiyatMinutes: Int = 2
) {
    KEMENAG("KEMENAG", "Kemenag RI (20° / 18°)", 20.0, 18.0, null, 2),
    MWL("MWL", "Muslim World League (18° / 17°)", 18.0, 17.0, null, 1),
    UMM_AL_QURA("UMM_AL_QURA", "Umm Al-Qura, Makkah", 18.5, 0.0, 90, 0),
    EGYPT("EGYPT", "Egyptian General Authority", 19.5, 17.5, null, 1),
    ISNA("ISNA", "ISNA Amerika Utara (15° / 15°)", 15.0, 15.0, null, 0);

    companion object {
        fun fromId(id: String): PrayerCalcMethod = entries.firstOrNull { it.id == id } ?: KEMENAG
    }
}

data class PrayerTimeEntry(
    val key: String,
    val displayName: String,
    val hour: Int,
    val minute: Int,
    val isMandatory: Boolean
) {
    val formatted: String
        get() = "%02d:%02d".format(hour, minute)

    fun toCalendarOn(baseCal: Calendar): Calendar {
        return (baseCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}

data class DailyPrayerSchedule(
    val imsak: PrayerTimeEntry,
    val subuh: PrayerTimeEntry,
    val terbit: PrayerTimeEntry,
    val dhuha: PrayerTimeEntry,
    val dzuhur: PrayerTimeEntry,
    val ashar: PrayerTimeEntry,
    val maghrib: PrayerTimeEntry,
    val isya: PrayerTimeEntry
) {
    val mandatoryPrayers: List<PrayerTimeEntry>
        get() = listOf(subuh, dzuhur, ashar, maghrib, isya)

    val allEntries: List<PrayerTimeEntry>
        get() = listOf(imsak, subuh, terbit, dhuha, dzuhur, ashar, maghrib, isya)
}

data class NextPrayerStatus(
    val nextPrayer: PrayerTimeEntry,
    val isTomorrow: Boolean,
    val remainingSeconds: Long
) {
    val countdownFormatted: String
        get() {
            val h = remainingSeconds / 3600
            val m = (remainingSeconds % 3600) / 60
            val s = remainingSeconds % 60
            return "%02d:%02d:%02d".format(h, m, s)
        }
}

object PrayerTimesCalculator {

    fun calculateForDate(
        year: Int,
        month: Int, // 1-12
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double = defaultTimeZoneHours(),
        method: PrayerCalcMethod = PrayerCalcMethod.KEMENAG
    ): DailyPrayerSchedule {
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = computeSunAngleTime(jd, latitude, method.fajrAngle, isMorning = true)
        var sunrise = computeSunAngleTime(jd, latitude, 0.833, isMorning = true)
        var dhuha = computeSunAngleTime(jd, latitude, -4.5, isMorning = true)
        var dhuhr = computeMidDay(jd)
        var asr = computeAsrTime(jd, latitude, shadowFactor = 1.0)
        var maghrib = computeSunAngleTime(jd, latitude, 0.833, isMorning = false)
        var isha = if (method.ishaIntervalMinutes != null) {
            maghrib + method.ishaIntervalMinutes / 60.0
        } else {
            computeSunAngleTime(jd, latitude, method.ishaAngle, isMorning = false)
        }

        val offset = timeZoneHours - longitude / 15.0
        fajr = fixHour(fajr + offset)
        sunrise = fixHour(sunrise + offset)
        dhuha = fixHour(dhuha + offset)
        dhuhr = fixHour(dhuhr + offset)
        asr = fixHour(asr + offset)
        maghrib = fixHour(maghrib + offset)
        isha = fixHour(isha + offset)

        val ihtiyatHours = method.ihtiyatMinutes / 60.0
        val fajrEntry = toEntry("Subuh", "Subuh", fajr + ihtiyatHours, true)
        val imsakEntry = toEntry("Imsak", "Imsak", fajr + ihtiyatHours - 10.0 / 60.0, false)
        val terbitEntry = toEntry("Terbit", "Terbit", sunrise, false)
        val dhuhaEntry = toEntry("Dhuha", "Dhuha", dhuha, false)
        val dzuhurEntry = toEntry("Dzuhur", "Dzuhur", dhuhr + ihtiyatHours, true)
        val asharEntry = toEntry("Ashar", "Ashar", asr + ihtiyatHours, true)
        val maghribEntry = toEntry("Maghrib", "Maghrib", maghrib + ihtiyatHours, true)
        val isyaEntry = toEntry("Isya", "Isya", isha + ihtiyatHours, true)

        return DailyPrayerSchedule(
            imsak = imsakEntry,
            subuh = fajrEntry,
            terbit = terbitEntry,
            dhuha = dhuhaEntry,
            dzuhur = dzuhurEntry,
            ashar = asharEntry,
            maghrib = maghribEntry,
            isya = isyaEntry
        )
    }

    fun calculateNextPrayer(
        now: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double = defaultTimeZoneHours(),
        method: PrayerCalcMethod = PrayerCalcMethod.KEMENAG
    ): NextPrayerStatus {
        val todaySchedule = calculateForDate(
            year = now.get(Calendar.YEAR),
            month = now.get(Calendar.MONTH) + 1,
            day = now.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            timeZoneHours = timeZoneHours,
            method = method
        )
        val nowMillis = now.timeInMillis
        for (prayer in todaySchedule.mandatoryPrayers) {
            val targetCal = prayer.toCalendarOn(now)
            if (targetCal.timeInMillis > nowMillis) {
                val diffSec = ((targetCal.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
                return NextPrayerStatus(prayer, isTomorrow = false, remainingSeconds = diffSec)
            }
        }

        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowSchedule = calculateForDate(
            year = tomorrow.get(Calendar.YEAR),
            month = tomorrow.get(Calendar.MONTH) + 1,
            day = tomorrow.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            timeZoneHours = timeZoneHours,
            method = method
        )
        val subuhTomorrowCal = tomorrowSchedule.subuh.toCalendarOn(tomorrow)
        val diffSec = ((subuhTomorrowCal.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        return NextPrayerStatus(tomorrowSchedule.subuh, isTomorrow = true, remainingSeconds = diffSec)
    }

    fun defaultTimeZoneHours(): Double {
        val tz = TimeZone.getDefault()
        return tz.getOffset(System.currentTimeMillis()) / 3600000.0
    }

    private fun toEntry(key: String, name: String, decimalHours: Double, mandatory: Boolean): PrayerTimeEntry {
        val normalized = fixHour(decimalHours + 0.5 / 60.0)
        val hour = floor(normalized).toInt().coerceIn(0, 23)
        val minute = floor((normalized - hour) * 60.0).toInt().coerceIn(0, 59)
        return PrayerTimeEntry(key, name, hour, minute, mandatory)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun computeMidDay(jd: Double): Double {
        val (_, eqTime) = sunPosition(jd + 0.5)
        return fixHour(12.0 - eqTime)
    }

    private fun computeSunAngleTime(jd: Double, lat: Double, angle: Double, isMorning: Boolean): Double {
        val (decl, eqTime) = sunPosition(jd + if (isMorning) 0.25 else 0.75)
        val noon = fixHour(12.0 - eqTime)
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(lat)) / (cosDeg(decl) * cosDeg(lat))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = acosDeg(clamped) / 15.0
        return if (isMorning) noon - t else noon + t
    }

    private fun computeAsrTime(jd: Double, lat: Double, shadowFactor: Double): Double {
        val (decl, eqTime) = sunPosition(jd + 0.625)
        val noon = fixHour(12.0 - eqTime)
        val angle = -acotDeg(shadowFactor + tanDeg(kotlin.math.abs(lat - decl)))
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(lat)) / (cosDeg(decl) * cosDeg(lat))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = acosDeg(clamped) / 15.0
        return noon + t
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double) = Math.toDegrees(atan(1.0 / x))
}
