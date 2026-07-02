package com.example

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.database.AppDatabase
import com.example.database.SanctuaryData

class SanctuarySyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.i("SanctuarySyncWorker", "SanctuarySyncWorker background job started...")
        return try {
            val result = ImamAliScraper.scrapeAllData()
            
            val db = AppDatabase.getDatabase(applicationContext)
            val dao = db.sanctuaryDao()
            
            // Save Hijri and Event
            val sanctuaryData = SanctuaryData(
                hijri = result.hijri,
                event = result.event,
                lastUpdated = System.currentTimeMillis()
            )
            dao.insertSanctuaryData(sanctuaryData)
            
            // Save audio tracks if found
            val allTracks = result.audioSections.values.flatten()
            if (allTracks.isNotEmpty()) {
                dao.clearAllAudioTracks()
                dao.insertAudioTracks(allTracks)
            }
            
            Log.i("SanctuarySyncWorker", "Sanctuary background sync successful.")
            Result.success()
        } catch (e: Exception) {
            Log.e("SanctuarySyncWorker", "Sync fails with error: ${e.message}", e)
            Result.retry()
        }
    }
}
