package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NurulQolbiApp
import com.example.audio.InternationalQaris
import com.example.audio.MurottalController
import com.example.data.prefs.AdzanMode
import com.example.data.prefs.UserPreferences
import com.example.data.quran.AyahEntity
import com.example.data.quran.SurahEntity
import com.example.prayer.AdzanNotificationHelper
import com.example.prayer.AdzanScheduler
import com.example.prayer.CityLocation
import com.example.prayer.DailyPrayerSchedule
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.HijriDate
import com.example.prayer.IndonesianCities
import com.example.prayer.NextPrayerStatus
import com.example.prayer.PrayerCalcMethod
import com.example.prayer.PrayerTimesCalculator
import com.example.ui.components.MurottalPlaybackState
import com.example.widget.PrayerWidgetProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class PrayerDashboardState(
    val masehiDateFormatted: String = "",
    val hijriDate: HijriDate = HijriDate(1, 1, 1448),
    val schedule: DailyPrayerSchedule? = null,
    val nextPrayer: NextPrayerStatus? = null
)

sealed interface SurahDetailUiState {
    data object Loading : SurahDetailUiState
    data class Success(val surah: SurahEntity, val ayahs: List<AyahEntity>) : SurahDetailUiState
    data class Error(val message: String, val surah: SurahEntity?) : SurahDetailUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NurulQolbiApp
    private val prefsRepo = app.preferencesRepository
    private val quranRepo = app.quranRepository

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val surahs: StateFlow<List<SurahEntity>> = quranRepo.allSurahs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val murottalState: StateFlow<MurottalPlaybackState> = MurottalController.state

    private val _prayerDashboard = MutableStateFlow(PrayerDashboardState())
    val prayerDashboard: StateFlow<PrayerDashboardState> = _prayerDashboard.asStateFlow()

    private val _surahDetailState = MutableStateFlow<SurahDetailUiState>(SurahDetailUiState.Loading)
    val surahDetailState: StateFlow<SurahDetailUiState> = _surahDetailState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    private var activeSurahJob: Job? = null

    init {
        viewModelScope.launch {
            quranRepo.ensureInitialSeed()
            quranRepo.refreshSurahIndexFromNetwork()
        }
        startPrayerTicker()
    }

    private fun startPrayerTicker() {
        viewModelScope.launch {
            while (true) {
                val prefs = preferences.value
                val now = Calendar.getInstance()
                val method = PrayerCalcMethod.fromId(prefs.calculationMethod)
                val tzHours = PrayerTimesCalculator.defaultTimeZoneHours()

                val schedule = PrayerTimesCalculator.calculateForDate(
                    year = now.get(Calendar.YEAR),
                    month = now.get(Calendar.MONTH) + 1,
                    day = now.get(Calendar.DAY_OF_MONTH),
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    timeZoneHours = tzHours,
                    method = method
                )
                val next = PrayerTimesCalculator.calculateNextPrayer(
                    now = now,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    timeZoneHours = tzHours,
                    method = method
                )
                val hijri = HijriCalendarHelper.gregorianToHijri(
                    year = now.get(Calendar.YEAR),
                    month = now.get(Calendar.MONTH) + 1,
                    day = now.get(Calendar.DAY_OF_MONTH),
                    offsetDays = prefs.hijriOffsetDays
                )

                _prayerDashboard.value = PrayerDashboardState(
                    masehiDateFormatted = HijriCalendarHelper.formatMasehiFull(now),
                    hijriDate = hijri,
                    schedule = schedule,
                    nextPrayer = next
                )
                delay(1000L)
            }
        }
    }

    fun openSurah(surahNumber: Int) {
        activeSurahJob?.cancel()
        activeSurahJob = viewModelScope.launch {
            _surahDetailState.value = SurahDetailUiState.Loading
            launch {
                val result = quranRepo.loadSurahDetail(surahNumber)
                if (result.isFailure) {
                    val surah = quranRepo.getSurah(surahNumber)
                    val current = _surahDetailState.value
                    if (current !is SurahDetailUiState.Success || current.ayahs.isEmpty()) {
                        _surahDetailState.value = SurahDetailUiState.Error(
                            message = result.exceptionOrNull()?.localizedMessage
                                ?: "Gagal memuat ayat. Pastikan koneksi internet aktif.",
                            surah = surah
                        )
                    }
                }
            }

            quranRepo.observeAyahs(surahNumber).collectLatest { ayahs ->
                val surah = quranRepo.getSurah(surahNumber)
                if (surah != null && ayahs.isNotEmpty()) {
                    _surahDetailState.value = SurahDetailUiState.Success(surah, ayahs)
                }
            }
        }
    }

    fun playSurahFull(surah: SurahEntity) {
        val qariId = preferences.value.selectedQariId
        if (qariId == "06") {
            // For Maher Al-Muaiqly, stream ayah-by-ayah if ayahs loaded, else fallback to Al-Afasy full
            val current = _surahDetailState.value
            if (current is SurahDetailUiState.Success && current.surah.number == surah.number) {
                playFromAyah(surah, current.ayahs, 1)
                return
            }
        }
        val url = surah.getFullAudioUrl(qariId)
        MurottalController.playSurahFull(
            context = app,
            surahNumber = surah.number,
            surahName = surah.latinName,
            totalAyahs = surah.ayahCount,
            qariId = qariId,
            fullAudioUrl = url
        )
    }

    fun playFromAyah(surah: SurahEntity, ayahs: List<AyahEntity>, startAyahNumber: Int) {
        val qariId = preferences.value.selectedQariId
        val playlist = ayahs.map { ayah ->
            val apiUrl = ayah.getAudioUrl(qariId)
            val resolved = apiUrl.ifBlank {
                InternationalQaris.buildAyahAudioUrl(qariId, surah.number, ayah.ayahNumber)
            }
            ayah.ayahNumber to resolved
        }
        MurottalController.playFromAyah(
            context = app,
            surahNumber = surah.number,
            surahName = surah.latinName,
            startAyahNumber = startAyahNumber,
            ayahUrls = playlist,
            qariId = qariId
        )
    }

    fun toggleMurottalPlayPause() = MurottalController.togglePlayPause(app)
    fun nextMurottalTrack() = MurottalController.nextTrack(app)
    fun prevMurottalTrack() = MurottalController.previousTrack(app)
    fun stopMurottal() = MurottalController.stop(app)

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setArabicFontSize(sizeSp: Int) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
    }

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTransliteration(show) }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTranslation(show) }
    }

    fun setSelectedQari(qariId: String) {
        viewModelScope.launch {
            prefsRepo.setSelectedQari(qariId)
            val qari = InternationalQaris.findById(qariId)
            showBanner("Qari dipilih: ${qari.name}")
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefsRepo.setLocation(city.name, city.latitude, city.longitude)
            val updated = preferences.value.copy(
                cityName = city.name,
                latitude = city.latitude,
                longitude = city.longitude
            )
            AdzanScheduler.scheduleAll(app, updated)
            PrayerWidgetProvider.updateAllWidgets(app)
            showBanner("Lokasi diatur ke ${city.name}")
        }
    }

    @SuppressLint("MissingPermission")
    fun detectCurrentLocation(context: Context) {
        _isLocating.value = true
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                viewModelScope.launch {
                    if (location != null) {
                        val cityName = resolveCityName(context, location.latitude, location.longitude)
                        prefsRepo.setLocation(cityName, location.latitude, location.longitude)
                        val updated = preferences.value.copy(
                            cityName = cityName,
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        AdzanScheduler.scheduleAll(app, updated)
                        PrayerWidgetProvider.updateAllWidgets(app)
                        showBanner("Lokasi terdeteksi: $cityName")
                    } else {
                        showBanner("Lokasi GPS tidak tersedia. Pilih kota secara manual.")
                    }
                    _isLocating.value = false
                }
            }
            .addOnFailureListener {
                _isLocating.value = false
                showBanner("Gagal mendeteksi GPS. Silakan pilih kota secara manual.")
            }
    }

    private suspend fun resolveCityName(context: Context, lat: Double, lng: Double): String =
        withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale("id", "ID")).getFromLocation(lat, lng, 1)
                val addr = addresses?.firstOrNull()
                addr?.subAdminArea ?: addr?.locality ?: addr?.adminArea
            }.getOrNull() ?: findNearestKnownCity(lat, lng)
        }

    private fun findNearestKnownCity(lat: Double, lng: Double): String {
        val nearest = IndonesianCities.cities.minByOrNull { city ->
            abs(city.latitude - lat) + abs(city.longitude - lng)
        }
        return nearest?.name ?: "Lokasi Saat Ini"
    }

    fun setCalculationMethod(methodId: String) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(methodId)
            val updated = preferences.value.copy(calculationMethod = methodId)
            AdzanScheduler.scheduleAll(app, updated)
            PrayerWidgetProvider.updateAllWidgets(app)
        }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            prefsRepo.setHijriOffset(offset)
            PrayerWidgetProvider.updateAllWidgets(app)
        }
    }

    fun cycleAdzanMode(prayerKey: String, currentMode: AdzanMode) {
        val next = when (currentMode) {
            AdzanMode.ADZAN_SOUND -> AdzanMode.NOTIFICATION_ONLY
            AdzanMode.NOTIFICATION_ONLY -> AdzanMode.SILENT
            AdzanMode.SILENT -> AdzanMode.ADZAN_SOUND
        }
        viewModelScope.launch {
            prefsRepo.setAdzanMode(prayerKey, next)
            val current = preferences.value
            val updated = when (prayerKey) {
                "Subuh" -> current.copy(adzanFajr = next)
                "Dzuhur" -> current.copy(adzanDhuhr = next)
                "Ashar" -> current.copy(adzanAsr = next)
                "Maghrib" -> current.copy(adzanMaghrib = next)
                else -> current.copy(adzanIsha = next)
            }
            AdzanScheduler.scheduleAll(app, updated)
            showBanner("Adzan $prayerKey: ${next.label}")
        }
    }

    fun testAdzanNotification() {
        val nextPrayer = _prayerDashboard.value.nextPrayer?.nextPrayer
        val name = nextPrayer?.displayName ?: "Maghrib"
        val time = nextPrayer?.formatted ?: "18:00"
        AdzanNotificationHelper.showAdzanNotification(
            context = app,
            prayerName = name,
            prayerTime = time,
            cityName = preferences.value.cityName,
            playAdzanSound = true
        )
        showBanner("Uji notifikasi Adzan $name dikirim")
    }

    fun requestPinHomeWidget(context: Context) {
        PrayerWidgetProvider.updateAllWidgets(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(AppWidgetManager::class.java)
            val provider = ComponentName(context, PrayerWidgetProvider::class.java)
            if (manager != null && manager.isRequestPinAppWidgetSupported) {
                manager.requestPinAppWidget(provider, null, null)
                showBanner("Konfirmasi penambahan Widget Layar Utama di launcher Anda.")
                return
            }
        }
        showBanner("Widget diperbarui! Tekan lama layar utama Anda lalu pilih Widget 'Nurul Qolbi'.")
    }

    fun saveLastRead(surahNumber: Int, surahName: String, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.updateLastRead(surahNumber, surahName, ayahNumber)
            showBanner("Ditandai terakhir baca: QS. $surahName ayat $ayahNumber")
        }
    }

    fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.toggleAyahBookmark(surahNumber, ayahNumber)
        }
    }

    fun toggleFavoriteDoa(doaId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavoriteDoa(doaId)
        }
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun clearBanner() {
        _statusBanner.value = null
    }
}
