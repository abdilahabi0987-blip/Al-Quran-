package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.components.MurottalPlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object MurottalController {
    private val _state = MutableStateFlow(MurottalPlaybackState())
    val state: StateFlow<MurottalPlaybackState> = _state.asStateFlow()

    internal var currentPlaylistUrls: List<String> = emptyList()
    internal var currentPlaylistAyahNumbers: List<Int?> = emptyList()
    internal var currentIndex: Int = 0

    internal fun updateState(transform: (MurottalPlaybackState) -> MurottalPlaybackState) {
        _state.value = transform(_state.value)
    }

    fun playSurahFull(
        context: Context,
        surahNumber: Int,
        surahName: String,
        totalAyahs: Int,
        qariId: String,
        fullAudioUrl: String
    ) {
        val qari = InternationalQaris.findById(qariId)
        currentPlaylistUrls = listOf(fullAudioUrl)
        currentPlaylistAyahNumbers = listOf(null)
        currentIndex = 0
        _state.value = MurottalPlaybackState(
            isVisible = true,
            isPlaying = false,
            isBuffering = true,
            surahNumber = surahNumber,
            surahName = surahName,
            currentAyahNumber = null,
            totalAyahs = totalAyahs,
            qariName = qari.name,
            progress = 0f,
            errorMessage = null
        )
        sendCommand(context, MurottalPlaybackService.ACTION_PLAY_URL, fullAudioUrl)
    }

    fun playFromAyah(
        context: Context,
        surahNumber: Int,
        surahName: String,
        startAyahNumber: Int,
        ayahUrls: List<Pair<Int, String>>,
        qariId: String
    ) {
        val qari = InternationalQaris.findById(qariId)
        if (ayahUrls.isEmpty()) return
        val startIdx = ayahUrls.indexOfFirst { it.first == startAyahNumber }.coerceAtLeast(0)
        currentPlaylistUrls = ayahUrls.map { it.second }
        currentPlaylistAyahNumbers = ayahUrls.map { it.first }
        currentIndex = startIdx

        val targetUrl = currentPlaylistUrls[startIdx]
        val targetAyah = currentPlaylistAyahNumbers[startIdx]

        _state.value = MurottalPlaybackState(
            isVisible = true,
            isPlaying = false,
            isBuffering = true,
            surahNumber = surahNumber,
            surahName = surahName,
            currentAyahNumber = targetAyah,
            totalAyahs = ayahUrls.size,
            qariName = qari.name,
            progress = 0f,
            errorMessage = null
        )
        sendCommand(context, MurottalPlaybackService.ACTION_PLAY_URL, targetUrl)
    }

    fun togglePlayPause(context: Context) {
        sendCommand(context, MurottalPlaybackService.ACTION_TOGGLE)
    }

    fun nextTrack(context: Context) {
        sendCommand(context, MurottalPlaybackService.ACTION_NEXT)
    }

    fun previousTrack(context: Context) {
        sendCommand(context, MurottalPlaybackService.ACTION_PREV)
    }

    fun stop(context: Context) {
        sendCommand(context, MurottalPlaybackService.ACTION_STOP)
        _state.value = MurottalPlaybackState()
    }

    private fun sendCommand(context: Context, action: String, url: String? = null) {
        val intent = Intent(context, MurottalPlaybackService::class.java).apply {
            this.action = action
            if (url != null) putExtra(MurottalPlaybackService.EXTRA_URL, url)
        }
        if (action == MurottalPlaybackService.ACTION_PLAY_URL) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } else {
            context.startService(intent)
        }
    }
}

class MurottalPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var progressJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_URL -> {
                val url = intent.getStringExtra(EXTRA_URL)
                if (!url.isNullOrBlank()) {
                    startForeground(NOTIFICATION_ID, buildNotification())
                    playUrl(url)
                }
            }
            ACTION_TOGGLE -> togglePlayPause()
            ACTION_NEXT -> playOffset(1)
            ACTION_PREV -> playOffset(-1)
            ACTION_STOP -> {
                stopPlayback()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun playUrl(url: String) {
        progressJob?.cancel()
        releasePlayer()

        MurottalController.updateState {
            it.copy(isVisible = true, isBuffering = true, isPlaying = false, errorMessage = null, progress = 0f)
        }
        updateNotification()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.start()
                MurottalController.updateState {
                    it.copy(isBuffering = false, isPlaying = true, errorMessage = null)
                }
                updateNotification()
                startProgressUpdates()
            }
            setOnCompletionListener {
                val nextIdx = MurottalController.currentIndex + 1
                if (nextIdx < MurottalController.currentPlaylistUrls.size) {
                    MurottalController.currentIndex = nextIdx
                    val nextAyah = MurottalController.currentPlaylistAyahNumbers.getOrNull(nextIdx)
                    val nextUrl = MurottalController.currentPlaylistUrls[nextIdx]
                    MurottalController.updateState {
                        it.copy(currentAyahNumber = nextAyah, progress = 0f)
                    }
                    playUrl(nextUrl)
                } else {
                    MurottalController.updateState {
                        it.copy(isPlaying = false, isBuffering = false, progress = 1f)
                    }
                    updateNotification()
                }
            }
            setOnErrorListener { _, _, _ ->
                MurottalController.updateState {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Gagal memutar audio. Periksa koneksi internet."
                    )
                }
                updateNotification()
                true
            }
        }

        mediaPlayer = player
        runCatching {
            player.setDataSource(url)
            player.prepareAsync()
        }.onFailure {
            MurottalController.updateState {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "URL audio tidak tersedia."
                )
            }
            updateNotification()
        }
    }

    private fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                MurottalController.updateState { it.copy(isPlaying = false) }
            } else {
                mp.start()
                MurottalController.updateState { it.copy(isPlaying = true) }
                startProgressUpdates()
            }
            updateNotification()
        }
    }

    private fun playOffset(delta: Int) {
        val urls = MurottalController.currentPlaylistUrls
        if (urls.isEmpty()) return
        val newIndex = (MurottalController.currentIndex + delta).coerceIn(0, urls.lastIndex)
        if (newIndex == MurottalController.currentIndex && delta != 0 && urls.size == 1) {
            mediaPlayer?.seekTo(0)
            return
        }
        MurottalController.currentIndex = newIndex
        val nextAyah = MurottalController.currentPlaylistAyahNumbers.getOrNull(newIndex)
        MurottalController.updateState {
            it.copy(currentAyahNumber = nextAyah, progress = 0f)
        }
        playUrl(urls[newIndex])
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null) {
                    val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                    if (playing) {
                        val dur = runCatching { mp.duration }.getOrDefault(0)
                        val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                        if (dur > 0) {
                            MurottalController.updateState {
                                it.copy(progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    private fun stopPlayback() {
        progressJob?.cancel()
        releasePlayer()
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_murottal_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.channel_murottal_desc)
                setShowBadge(false)
            }
            manager?.createNotificationChannel(channel)
        }
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val state = MurottalController.state.value
        val title = if (state.currentAyahNumber != null) {
            "QS. ${state.surahName} • Ayat ${state.currentAyahNumber}"
        } else {
            "QS. ${state.surahName.ifBlank { "Al-Qur'an" }}"
        }
        val subtitle = if (state.isBuffering) "Memuat murottal..." else state.qariName

        val openAppIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, MurottalPlaybackService::class.java).apply { action = ACTION_TOGGLE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            12,
            Intent(this, MurottalPlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setContentIntent(openAppIntent)
            .setOngoing(state.isPlaying || state.isBuffering)
            .addAction(
                if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (state.isPlaying) "Jeda" else "Putar",
                toggleIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Tutup",
                stopIntent
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        stopPlayback()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "murottal_playback_channel"
        const val NOTIFICATION_ID = 2001
        const val ACTION_PLAY_URL = "com.example.audio.ACTION_PLAY_URL"
        const val ACTION_TOGGLE = "com.example.audio.ACTION_TOGGLE"
        const val ACTION_NEXT = "com.example.audio.ACTION_NEXT"
        const val ACTION_PREV = "com.example.audio.ACTION_PREV"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        const val EXTRA_URL = "extra_url"
    }
}
