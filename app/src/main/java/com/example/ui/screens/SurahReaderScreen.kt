package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.InternationalQaris
import com.example.data.prefs.UserPreferences
import com.example.data.quran.AyahEntity
import com.example.data.quran.SurahEntity
import com.example.ui.components.FloatingReaderControls
import com.example.ui.components.MiniMurottalBar
import com.example.ui.components.MurottalPlaybackState
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.SurahDetailUiState

@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    uiState: SurahDetailUiState,
    prefs: UserPreferences,
    murottalState: MurottalPlaybackState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onPlaySurahFull: (SurahEntity) -> Unit,
    onPlayFromAyah: (SurahEntity, List<AyahEntity>, Int) -> Unit,
    onToggleMurottal: () -> Unit,
    onNextMurottal: () -> Unit,
    onPrevMurottal: () -> Unit,
    onCloseMurottal: () -> Unit,
    onBookmarkAyah: (Int, Int) -> Unit,
    onSaveLastRead: (Int, String, Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onOpenQariPicker: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var toolsExpanded by remember { mutableStateOf(false) }

    val activeSurah = when (uiState) {
        is SurahDetailUiState.Success -> uiState.surah
        is SurahDetailUiState.Error -> uiState.surah
        SurahDetailUiState.Loading -> null
    }
    val ayahs = (uiState as? SurahDetailUiState.Success)?.ayahs.orEmpty()
    val currentQari = remember(prefs.selectedQariId) {
        InternationalQaris.findById(prefs.selectedQariId)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Top Reader Bar
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke daftar surah"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSurah?.latinName ?: "Memuat Surah...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeSurah != null) {
                            Text(
                                text = "${activeSurah.indonesianMeaning} • ${activeSurah.ayahCount} Ayat",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenQariPicker,
                        modifier = Modifier.testTag("reader_qari_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Pilih Qari (${currentQari.name})",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            when (uiState) {
                SurahDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Memuat ayat suci & terjemahan...",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                is SurahDetailUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Gagal Memuat Surah",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onRetry) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is SurahDetailUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = if (murottalState.isVisible) 210.dp else 140.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Surah Header Banner
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                    MaterialTheme.colorScheme.surfaceContainer
                                                )
                                            )
                                        )
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.surah.arabicName,
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 36.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = "${uiState.surah.latinName} • ${uiState.surah.indonesianMeaning}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${uiState.surah.revelationPlace} • ${uiState.surah.ayahCount} Ayat • Qari: ${currentQari.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    if (uiState.surah.number != 1 && uiState.surah.number != 9) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                            fontFamily = AmiriArabicFamily,
                                            fontSize = 26.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        items(uiState.ayahs, key = { it.ayahNumber }) { ayah ->
                            val isBookmarked = "${ayah.surahNumber}:${ayah.ayahNumber}" in prefs.bookmarkedAyahKeys
                            val isCurrentlyPlaying = murottalState.isVisible &&
                                murottalState.surahNumber == ayah.surahNumber &&
                                murottalState.currentAyahNumber == ayah.ayahNumber &&
                                murottalState.isPlaying

                            AyahCard(
                                surah = uiState.surah,
                                ayah = ayah,
                                arabicFontSizeSp = prefs.arabicFontSizeSp,
                                showTransliteration = prefs.showTransliteration,
                                showTranslation = prefs.showTranslation,
                                isBookmarked = isBookmarked,
                                isCurrentlyPlaying = isCurrentlyPlaying,
                                onPlayAyah = {
                                    onPlayFromAyah(uiState.surah, uiState.ayahs, ayah.ayahNumber)
                                },
                                onToggleBookmark = {
                                    onBookmarkAyah(ayah.surahNumber, ayah.ayahNumber)
                                },
                                onMarkLastRead = {
                                    onSaveLastRead(uiState.surah.number, uiState.surah.latinName, ayah.ayahNumber)
                                },
                                onCopy = {
                                    val text = "${ayah.arabicText}\n\n${ayah.indonesianTranslation}\n(QS. ${uiState.surah.latinName}: ${ayah.ayahNumber})"
                                    copyToClipboard(context, text)
                                    onShowMessage("Ayat ${ayah.ayahNumber} disalin ke papan klip")
                                },
                                onShare = {
                                    val text = "${ayah.arabicText}\n\n\"${ayah.indonesianTranslation}\"\n(QS. ${uiState.surah.latinName}: ${ayah.ayahNumber})"
                                    shareText(context, text)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Floating Reader Stack (Mini Murottal + Floating Reader Dock)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MiniMurottalBar(
                state = murottalState,
                onTogglePlayPause = onToggleMurottal,
                onNext = onNextMurottal,
                onPrevious = onPrevMurottal,
                onClose = onCloseMurottal,
                onOpenSurah = { /* Already in reader or switch */ },
                modifier = Modifier.padding(bottom = 8.dp)
            )

            FloatingReaderControls(
                isPlayingCurrentSurah = murottalState.isVisible &&
                    murottalState.surahNumber == surahNumber &&
                    murottalState.isPlaying,
                hasPreviousSurah = surahNumber > 1,
                hasNextSurah = surahNumber < 114,
                isToolsExpanded = toolsExpanded,
                arabicFontSizeSp = prefs.arabicFontSizeSp,
                showTransliteration = prefs.showTransliteration,
                showTranslation = prefs.showTranslation,
                onToggleTools = { toolsExpanded = !toolsExpanded },
                onPlayPauseSurah = {
                    val isSameSurah = murottalState.isVisible && murottalState.surahNumber == surahNumber
                    if (isSameSurah) {
                        onToggleMurottal()
                    } else if (activeSurah != null) {
                        onPlaySurahFull(activeSurah)
                    }
                },
                onPreviousSurah = { if (surahNumber > 1) onNavigateSurah(surahNumber - 1) },
                onNextSurah = { if (surahNumber < 114) onNavigateSurah(surahNumber + 1) },
                onFontSizeChange = onFontSizeChange,
                onToggleTransliteration = onToggleTransliteration,
                onToggleTranslation = onToggleTranslation,
                onSaveLastRead = {
                    if (activeSurah != null) {
                        val targetAyah = ayahs.firstOrNull()?.ayahNumber ?: 1
                        onSaveLastRead(activeSurah.number, activeSurah.latinName, targetAyah)
                    }
                }
            )
        }
    }
}

@Composable
private fun AyahCard(
    surah: SurahEntity,
    ayah: AyahEntity,
    arabicFontSizeSp: Int,
    showTransliteration: Boolean,
    showTranslation: Boolean,
    isBookmarked: Boolean,
    isCurrentlyPlaying: Boolean,
    onPlayAyah: () -> Unit,
    onToggleBookmark: () -> Unit,
    onMarkLastRead: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val borderColor = if (isCurrentlyPlaying) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
    }
    val containerColor = if (isCurrentlyPlaying) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${surah.number}_${ayah.ayahNumber}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ayah.ayahNumber.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayAyah) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Putar ayat ${ayah.ayahNumber}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onMarkLastRead) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdded,
                            contentDescription = "Tandai terakhir baca ayat ${ayah.ayahNumber}",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Simpan ayat ${ayah.ayahNumber}",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Salin ayat ${ayah.ayahNumber}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Bagikan ayat ${ayah.ayahNumber}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.arabicText,
                    fontFamily = AmiriArabicFamily,
                    fontSize = arabicFontSizeSp.sp,
                    lineHeight = (arabicFontSizeSp * 1.75f).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showTransliteration && ayah.latinText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.latinText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showTranslation && ayah.indonesianTranslation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.indonesianTranslation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Al-Qur'an", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan Ayat Suci"))
}
