package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.prefs.AdzanMode
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesRepository
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object AdzanNotificationHelper {
    const val CHANNEL_ID_SOUND = "adzan_sound_channel"
    const val CHANNEL_ID_SILENT = "adzan_silent_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val soundChannel = NotificationChannel(
                CHANNEL_ID_SOUND,
                context.getString(R.string.channel_adzan_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_adzan_desc)
                enableVibration(true)
                setSound(soundUri, audioAttrs)
            }

            val silentChannel = NotificationChannel(
                CHANNEL_ID_SILENT,
                "Pengingat Sholat (Senyap)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi pengingat waktu sholat tanpa suara adzan."
                setSound(null, null)
            }

            manager.createNotificationChannel(soundChannel)
            manager.createNotificationChannel(silentChannel)
        }
    }

    fun showAdzanNotification(
        context: Context,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        playAdzanSound: Boolean
    ) {
        ensureChannels(context)
        val openIntent = PendingIntent.getActivity(
            context,
            prayerName.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopSoundIntent = PendingIntent.getBroadcast(
            context,
            9901,
            Intent(context, AdzanReceiver::class.java).apply {
                action = AdzanReceiver.ACTION_STOP_ADZAN
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (playAdzanSound) CHANNEL_ID_SOUND else CHANNEL_ID_SILENT
        val message = if (prayerName == "Subuh") {
            "Waktu Sholat Subuh ($prayerTime) untuk wilayah $cityName telah tiba. Ash-shalatu khairum minan-naum."
        } else {
            "Waktu Sholat $prayerName ($prayerTime) untuk wilayah $cityName telah tiba. Hayya 'alash-shalah."
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Waktu Sholat $prayerName • $prayerTime")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openIntent)

        if (playAdzanSound) {
            builder.addAction(
                android.R.drawable.ic_media_pause,
                "Hentikan Suara",
                stopSoundIntent
            )
            AdzanAudioPlayer.playAlertChime(context)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(3000 + prayerName.hashCode().and(0xFF), builder.build())
    }
}

object AdzanAudioPlayer {
    private var player: MediaPlayer? = null

    fun playAlertChime(context: Context) {
        stop()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = false
                setOnPreparedListener {
                    it.start()
                }
                setOnCompletionListener {
                    stop()
                }
                prepareAsync()
            }
            player = mp
        }
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }
}

object AdzanScheduler {
    private val prayerKeys = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")

    fun scheduleAll(context: Context, prefs: UserPreferences) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = Calendar.getInstance()
        val method = PrayerCalcMethod.fromId(prefs.calculationMethod)
        val tzHours = PrayerTimesCalculator.defaultTimeZoneHours()

        val todaySchedule = PrayerTimesCalculator.calculateForDate(
            year = now.get(Calendar.YEAR),
            month = now.get(Calendar.MONTH) + 1,
            day = now.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneHours = tzHours,
            method = method
        )

        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowSchedule = PrayerTimesCalculator.calculateForDate(
            year = tomorrow.get(Calendar.YEAR),
            month = tomorrow.get(Calendar.MONTH) + 1,
            day = tomorrow.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneHours = tzHours,
            method = method
        )

        prayerKeys.forEachIndexed { index, key ->
            val mode = when (key) {
                "Subuh" -> prefs.adzanFajr
                "Dzuhur" -> prefs.adzanDhuhr
                "Ashar" -> prefs.adzanAsr
                "Maghrib" -> prefs.adzanMaghrib
                else -> prefs.adzanIsha
            }

            val requestCode = 5100 + index
            val pendingIntent = buildPendingIntent(
                context = context,
                requestCode = requestCode,
                prayerKey = key,
                prayerTime = todaySchedule.mandatoryPrayers[index].formatted,
                cityName = prefs.cityName,
                playSound = mode == AdzanMode.ADZAN_SOUND
            )

            alarmManager.cancel(pendingIntent)
            if (mode == AdzanMode.SILENT) return@forEachIndexed

            val todayPrayer = todaySchedule.mandatoryPrayers[index]
            var triggerCal = todayPrayer.toCalendarOn(now)
            var formattedTime = todayPrayer.formatted
            if (triggerCal.timeInMillis <= now.timeInMillis + 3000L) {
                val nextDayPrayer = tomorrowSchedule.mandatoryPrayers[index]
                triggerCal = nextDayPrayer.toCalendarOn(tomorrow)
                formattedTime = nextDayPrayer.formatted
            }

            val updatedPi = buildPendingIntent(
                context = context,
                requestCode = requestCode,
                prayerKey = key,
                prayerTime = formattedTime,
                cityName = prefs.cityName,
                playSound = mode == AdzanMode.ADZAN_SOUND
            )

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }

            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    updatedPi
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    updatedPi
                )
            }
        }
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        prayerKey: String,
        prayerTime: String,
        cityName: String,
        playSound: Boolean
    ): PendingIntent {
        val intent = Intent(context, AdzanReceiver::class.java).apply {
            action = AdzanReceiver.ACTION_TRIGGER_ADZAN
            putExtra(AdzanReceiver.EXTRA_PRAYER_NAME, prayerKey)
            putExtra(AdzanReceiver.EXTRA_PRAYER_TIME, prayerTime)
            putExtra(AdzanReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdzanReceiver.EXTRA_PLAY_SOUND, playSound)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class AdzanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_STOP_ADZAN -> {
                AdzanAudioPlayer.stop()
            }
            ACTION_TRIGGER_ADZAN -> {
                val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Sholat"
                val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: "--:--"
                val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "Indonesia"
                val playSound = intent.getBooleanExtra(EXTRA_PLAY_SOUND, true)

                AdzanNotificationHelper.showAdzanNotification(
                    context = context,
                    prayerName = prayerName,
                    prayerTime = prayerTime,
                    cityName = cityName,
                    playAdzanSound = playSound
                )

                // Reschedule next day's alarm & refresh widget
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        val prefs = UserPreferencesRepository(context).preferencesFlow.first()
                        AdzanScheduler.scheduleAll(context, prefs)
                        PrayerWidgetProvider.updateAllWidgets(context)
                    }
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_ADZAN = "com.example.prayer.ACTION_TRIGGER_ADZAN"
        const val ACTION_STOP_ADZAN = "com.example.prayer.ACTION_STOP_ADZAN"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_PLAY_SOUND = "extra_play_sound"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val prefs = UserPreferencesRepository(context).preferencesFlow.first()
                    AdzanScheduler.scheduleAll(context, prefs)
                    PrayerWidgetProvider.updateAllWidgets(context)
                }
                pendingResult.finish()
            }
        }
    }
}
