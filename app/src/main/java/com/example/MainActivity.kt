package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppDestination
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.FloatingNavHub
import com.example.ui.components.MiniMurottalBar
import com.example.ui.components.QariPickerDialog
import com.example.ui.components.QiblaCompassDialog
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DoaLibraryScreen
import com.example.ui.screens.HomePrayerScreen
import com.example.ui.screens.QuranIndexScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.theme.NurulQolbiTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            NurulQolbiRoot()
        }
    }
}

private sealed interface ActiveScreen {
    data class MainTab(val tab: AppDestination) : ActiveScreen
    data class SurahReader(val surahNumber: Int) : ActiveScreen
    data object Settings : ActiveScreen
}

@Composable
private fun NurulQolbiRoot(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val prayerDashboard by viewModel.prayerDashboard.collectAsStateWithLifecycle()
    val surahDetailState by viewModel.surahDetailState.collectAsStateWithLifecycle()
    val murottalState by viewModel.murottalState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isLocating by viewModel.isLocating.collectAsStateWithLifecycle()

    var activeScreen by remember { mutableStateOf<ActiveScreen>(ActiveScreen.MainTab(AppDestination.PRAYER)) }
    var isFabExpanded by remember { mutableStateOf(false) }
    var showQiblaDialog by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showQariPicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Runtime notification permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            viewModel.showBanner("Izin notifikasi ditolak; pengingat Adzan tidak dapat tampil.")
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Coarse location permission launcher for GPS prayer location detection
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.detectCurrentLocation(context)
        } else {
            viewModel.showBanner("Izin lokasi ditolak. Silakan pilih kota secara manual.")
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val openSurah: (Int) -> Unit = { number ->
        viewModel.openSurah(number)
        activeScreen = ActiveScreen.SurahReader(number)
    }

    NurulQolbiTheme(darkTheme = prefs.darkMode) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 96.dp)
                )
            }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (val screen = activeScreen) {
                    is ActiveScreen.MainTab -> {
                        when (screen.tab) {
                            AppDestination.PRAYER -> HomePrayerScreen(
                                dashboard = prayerDashboard,
                                prefs = prefs,
                                onOpenCityPicker = { showCityPicker = true },
                                onOpenQibla = { showQiblaDialog = true },
                                onContinueQuran = { openSurah(prefs.lastReadSurahNumber) },
                                onTestAdzan = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.testAdzanNotification()
                                    }
                                },
                                onPinWidget = { viewModel.requestPinHomeWidget(context) },
                                onCycleAdzanMode = { key, mode -> viewModel.cycleAdzanMode(key, mode) },
                                onToggleTheme = { viewModel.setDarkMode(!prefs.darkMode) },
                                onOpenSettings = { activeScreen = ActiveScreen.Settings }
                            )

                            AppDestination.QURAN -> QuranIndexScreen(
                                surahs = surahs,
                                prefs = prefs,
                                onOpenSurah = openSurah,
                                onPlaySurah = { surah -> viewModel.playSurahFull(surah) },
                                onOpenQariPicker = { showQariPicker = true }
                            )

                            AppDestination.DOA -> DoaLibraryScreen(
                                prefs = prefs,
                                onToggleFavorite = { viewModel.toggleFavoriteDoa(it) },
                                onShowMessage = { viewModel.showBanner(it) }
                            )

                            AppDestination.CALENDAR -> CalendarScreen(
                                prefs = prefs,
                                onAdjustHijriOffset = { viewModel.setHijriOffset(it) }
                            )
                        }

                        // Bottom Interactive Floating Navigation & Mini Murottal Player
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(bottom = 86.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!isFabExpanded) {
                                MiniMurottalBar(
                                    state = murottalState,
                                    onTogglePlayPause = { viewModel.toggleMurottalPlayPause() },
                                    onNext = { viewModel.nextMurottalTrack() },
                                    onPrevious = { viewModel.prevMurottalTrack() },
                                    onClose = { viewModel.stopMurottal() },
                                    onOpenSurah = openSurah,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        FloatingNavHub(
                            currentRoute = screen.tab.route,
                            isExpanded = isFabExpanded,
                            onToggleExpand = { isFabExpanded = !isFabExpanded },
                            onNavigate = { dest -> activeScreen = ActiveScreen.MainTab(dest) },
                            onContinueLastRead = { openSurah(prefs.lastReadSurahNumber) },
                            onOpenQibla = { showQiblaDialog = true },
                            onOpenQariSelector = { showQariPicker = true },
                            onOpenSettings = { activeScreen = ActiveScreen.Settings },
                            lastReadSummary = "QS. ${prefs.lastReadSurahName} • Ayat ${prefs.lastReadAyahNumber}"
                        )
                    }

                    is ActiveScreen.SurahReader -> {
                        SurahReaderScreen(
                            surahNumber = screen.surahNumber,
                            uiState = surahDetailState,
                            prefs = prefs,
                            murottalState = murottalState,
                            onBack = { activeScreen = ActiveScreen.MainTab(AppDestination.QURAN) },
                            onRetry = { viewModel.openSurah(screen.surahNumber) },
                            onNavigateSurah = openSurah,
                            onPlaySurahFull = { surah -> viewModel.playSurahFull(surah) },
                            onPlayFromAyah = { surah, ayahs, ayahNum ->
                                viewModel.playFromAyah(surah, ayahs, ayahNum)
                            },
                            onToggleMurottal = { viewModel.toggleMurottalPlayPause() },
                            onNextMurottal = { viewModel.nextMurottalTrack() },
                            onPrevMurottal = { viewModel.prevMurottalTrack() },
                            onCloseMurottal = { viewModel.stopMurottal() },
                            onBookmarkAyah = { s, a -> viewModel.toggleAyahBookmark(s, a) },
                            onSaveLastRead = { s, name, a -> viewModel.saveLastRead(s, name, a) },
                            onFontSizeChange = { viewModel.setArabicFontSize(it) },
                            onToggleTransliteration = { viewModel.setShowTransliteration(it) },
                            onToggleTranslation = { viewModel.setShowTranslation(it) },
                            onOpenQariPicker = { showQariPicker = true },
                            onShowMessage = { viewModel.showBanner(it) }
                        )
                    }

                    ActiveScreen.Settings -> {
                        SettingsScreen(
                            prefs = prefs,
                            onBack = { activeScreen = ActiveScreen.MainTab(AppDestination.PRAYER) },
                            onToggleDarkMode = { viewModel.setDarkMode(it) },
                            onArabicFontSizeChange = { viewModel.setArabicFontSize(it) },
                            onOpenQariPicker = { showQariPicker = true },
                            onOpenCityPicker = { showCityPicker = true },
                            onSelectMethod = { viewModel.setCalculationMethod(it) },
                            onTestAdzan = { viewModel.testAdzanNotification() },
                            onPinWidget = { viewModel.requestPinHomeWidget(context) }
                        )
                    }
                }
            }
        }
    }

    if (showQiblaDialog) {
        QiblaCompassDialog(
            cityName = prefs.cityName,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            onDismiss = { showQiblaDialog = false }
        )
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCityName = prefs.cityName,
            isLocating = isLocating,
            onRequestGpsLocation = {
                val hasLoc = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasLoc) {
                    viewModel.detectCurrentLocation(context)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            onSelectCity = { city -> viewModel.selectCity(city) },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showQariPicker) {
        QariPickerDialog(
            selectedQariId = prefs.selectedQariId,
            onSelectQari = { qari -> viewModel.setSelectedQari(qari.id) },
            onDismiss = { showQariPicker = false }
        )
    }
}
