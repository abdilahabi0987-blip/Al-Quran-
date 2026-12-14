package com.example

import android.app.Application
import com.example.data.prefs.UserPreferencesRepository
import com.example.data.quran.QuranApiService
import com.example.data.quran.QuranDatabase
import com.example.data.quran.QuranRepository
import com.example.prayer.AdzanNotificationHelper
import com.example.prayer.AdzanScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NurulQolbiApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var preferencesRepository: UserPreferencesRepository
        private set
    lateinit var quranRepository: QuranRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = UserPreferencesRepository(this)
        val db = QuranDatabase.getInstance(this)
        quranRepository = QuranRepository(db.quranDao(), QuranApiService.create())

        AdzanNotificationHelper.ensureChannels(this)

        appScope.launch {
            quranRepository.ensureInitialSeed()
            val prefs = preferencesRepository.preferencesFlow.first()
            AdzanScheduler.scheduleAll(this@NurulQolbiApp, prefs)
        }
    }
}
