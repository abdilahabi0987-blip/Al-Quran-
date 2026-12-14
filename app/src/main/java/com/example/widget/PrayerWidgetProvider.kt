package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesRepository
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.PrayerCalcMethod
import com.example.prayer.PrayerTimesCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = runCatching {
                UserPreferencesRepository(context).preferencesFlow.first()
            }.getOrDefault(UserPreferences())
            appWidgetIds.forEach { widgetId ->
                updateSingleWidget(context, appWidgetManager, widgetId, prefs)
            }
            pendingResult.finish()
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, PrayerWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return@launch
                val prefs = runCatching {
                    UserPreferencesRepository(context).preferencesFlow.first()
                }.getOrDefault(UserPreferences())
                ids.forEach { id ->
                    updateSingleWidget(context, manager, id, prefs)
                }
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            prefs: UserPreferences
        ) {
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

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)
            views.setTextViewText(R.id.widget_city, prefs.cityName)
            views.setTextViewText(R.id.widget_hijri_date, hijri.formatted)
            views.setTextViewText(R.id.widget_masehi_date, HijriCalendarHelper.formatMasehiFull(now))

            val nextSuffix = if (next.isTomorrow) " (Besok)" else ""
            views.setTextViewText(
                R.id.widget_next_label,
                "Berikutnya: ${next.nextPrayer.displayName}$nextSuffix"
            )
            views.setTextViewText(R.id.widget_next_time, next.nextPrayer.formatted)

            views.setTextViewText(R.id.widget_time_subuh, schedule.subuh.formatted)
            views.setTextViewText(R.id.widget_time_dzuhur, schedule.dzuhur.formatted)
            views.setTextViewText(R.id.widget_time_ashar, schedule.ashar.formatted)
            views.setTextViewText(R.id.widget_time_maghrib, schedule.maghrib.formatted)
            views.setTextViewText(R.id.widget_time_isya, schedule.isya.formatted)

            // Highlight upcoming prayer column
            val colMap = mapOf(
                "Subuh" to R.id.widget_col_subuh,
                "Dzuhur" to R.id.widget_col_dzuhur,
                "Ashar" to R.id.widget_col_ashar,
                "Maghrib" to R.id.widget_col_maghrib,
                "Isya" to R.id.widget_col_isya
            )
            colMap.forEach { (key, viewId) ->
                val bg = if (key == next.nextPrayer.key) R.drawable.widget_pill_highlight else 0
                views.setInt(viewId, "setBackgroundResource", bg)
            }

            val launchIntent = PendingIntent.getActivity(
                context,
                1001,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launchIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
