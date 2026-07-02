package com.example

import android.app.Application
import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.database.AppDatabase
import com.example.database.LiveAudioTrack
import com.example.database.SanctuaryData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

class SanctuaryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = try { AppDatabase.getDatabase(application) } catch (e: Exception) { null }
    private val dao = db?.sanctuaryDao()

    private val _uiState = MutableStateFlow(SanctuaryUiState())
    val uiState: StateFlow<SanctuaryUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    // Tracking downloaded offline audio files
    private val downloadFolder = File(application.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "HolySanctuaryAudios").apply {
        if (!exists()) mkdirs()
    }

    private val notificationManager = application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val CHANNEL_ID = "holy_sanctuary_playback_channel"
    private val NOTIFICATION_ID = 2026

    private val mediaReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.action?.let { action ->
                val groupTracks = _uiState.value.audioSections.values.flatten()
                val currentTrack = groupTracks.find { it.url == _uiState.value.currentPlayingUrl }
                when (action) {
                    "com.example.ACTION_PLAY_PAUSE" -> {
                        currentTrack?.let { playOrPauseTrack(it) }
                    }
                    "com.example.ACTION_STOP" -> {
                        stopPlayback()
                    }
                }
            }
        }
    }

    init {
        // 1. Observe Hijri & Events Flow from Room Database
        viewModelScope.launch {
            dao?.getSanctuaryDataFlow()?.collect { data ->
                _uiState.update { 
                    it.copy(
                        hijri = data?.hijri ?: "غير متوفر (يرجى التحديث)",
                        event = data?.event ?: "لا توجد أحداث مسجلة حالياً"
                    )
                }
            }
        }

        // 2. Observe Live Audio tracks Flow from Room Database and group them
        viewModelScope.launch {
            dao?.getAllAudioTracksFlow()?.collect { tracks ->
                val grouped = tracks.groupBy { it.section }
                _uiState.update { 
                    it.copy(audioSections = grouped)
                }
                scanDownloadedFiles()
            }
        }

        // 3. Scan already downloaded files off-line
        scanDownloadedFiles()

        // 4. Fire initial load from cache, or trigger scraper to sync if empty
        viewModelScope.launch {
            val existingData = dao?.getSanctuaryDataDirect()
            if (existingData == null) {
                refreshData()
            }
        }

        // 5. Schedule background recurring WorkManager (Hourly as requested)
        scheduleHourlySync()

        // 6. Register media controls receiver
        val filter = IntentFilter().apply {
            addAction("com.example.ACTION_PLAY_PAUSE")
            addAction("com.example.ACTION_STOP")
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            application.registerReceiver(mediaReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            application.registerReceiver(mediaReceiver, filter)
        }

        // 7. Create Notification Channel for Media
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مشغل العتبة العلوية",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "مشغل صوتيات وأدعية العتبة العلوية"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleHourlySync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicWorkRequest = PeriodicWorkRequestBuilder<SanctuarySyncWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(constraints).build()

        WorkManager.getInstance(getApplication())
            .enqueueUniquePeriodicWork(
                "SanctuaryHourlySync",
                ExistingPeriodicWorkPolicy.KEEP,
                periodicWorkRequest
            )
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // Fetch using OkHttp scraper
                val result = ImamAliScraper.scrapeAllData()
                
                // Save results in Room
                dao?.insertSanctuaryData(
                    SanctuaryData(
                        hijri = result.hijri,
                        event = result.event,
                        lastUpdated = System.currentTimeMillis()
                    )
                )

                val flatTracks = result.audioSections.values.flatten()
                if (flatTracks.isNotEmpty()) {
                    dao?.clearAllAudioTracks()
                    dao?.insertAudioTracks(flatTracks)
                }
                
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                if (e is kotlin.coroutines.cancellation.CancellationException) throw e
                Log.e("SanctuaryViewModel", "Failed refreshing holy state", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "فشل الاتصال بالخادم المبارك: ${e.message}") }
            }
        }
    }

    // --- AUDIO PLAYER LOGIC (Streaming & Offline Local playback) ---
    fun playOrPauseTrack(track: LiveAudioTrack) {
        val currentState = _uiState.value
        val playUrl = track.url

        if (currentState.currentPlayingUrl == playUrl) {
            // Already active track toggled
            if (currentState.isPlaying) {
                mediaPlayer?.pause()
                _uiState.update { it.copy(isPlaying = false) }
                updateNotification(track, false)
            } else {
                mediaPlayer?.start()
                _uiState.update { it.copy(isPlaying = true) }
                updateNotification(track, true)
            }
            return
        }

        // Play different track - reset player
        stopPlayback()
        _uiState.update { it.copy(currentPlayingUrl = playUrl, isPlaying = true) }
        updateNotification(track, true)

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )

                // Check cache. Use local file if downloaded
                val safeFileName = getSafeFileName(playUrl)
                val localFile = File(downloadFolder, safeFileName)
                
                if (localFile.exists() && localFile.length() > 0) {
                    setDataSource(localFile.absolutePath)
                    Log.i("SanctuaryViewModel", "Playing offline cached audio: ${localFile.absolutePath}")
                } else {
                    setDataSource(playUrl)
                    Log.i("SanctuaryViewModel", "Streaming online audio URL: $playUrl")
                }

                setOnPreparedListener {
                    start()
                    _uiState.update { it.copy(isPlaying = true) }
                    updateNotification(track, true)
                }

                setOnCompletionListener {
                    _uiState.update { it.copy(currentPlayingUrl = null, isPlaying = false) }
                    stopPlayback()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e("SanctuaryViewModel", "MediaPlayer error: what=$what, extra=$extra")
                    _uiState.update { it.copy(isPlaying = false, errorMessage = "خطأ في تشغيل المقطع الصوتي") }
                    stopPlayback()
                    true
                }

                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("SanctuaryViewModel", "Failed playing audio", e)
            _uiState.update { it.copy(isPlaying = false, currentPlayingUrl = null, errorMessage = "تعذر تشغيل الصوتيات") }
        }
    }

    fun stopPlayback() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
        _uiState.update { it.copy(currentPlayingUrl = null, isPlaying = false) }
        cancelNotification()
    }

    private fun updateNotification(track: LiveAudioTrack, isPlaying: Boolean) {
        val context = getApplication<Application>()
        
        val playPauseIntent = Intent("com.example.ACTION_PLAY_PAUSE")
        val playPausePendingIntent = PendingIntent.getBroadcast(
            context, 0, playPauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent("com.example.ACTION_STOP")
        val stopPendingIntent = PendingIntent.getBroadcast(
            context, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val openAppPendingIntent = PendingIntent.getActivity(
            context, 2, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIcon = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }

        val playPauseText = if (isPlaying) "إيقاف مؤقت" else "تشغيل"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(track.name)
            .setContentText(track.section)
            .setSubText("راديو العتبة العلوية المقدسة")
            .setContentIntent(openAppPendingIntent)
            .setOngoing(isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(playPauseIcon, playPauseText, playPausePendingIntent)
            .addAction(android.R.drawable.ic_delete, "إغلاق", stopPendingIntent)

        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    private fun cancelNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }

    // --- DOWNLOAD LOGIC ---
    fun downloadTrack(track: LiveAudioTrack) {
        val context = getApplication<Application>()
        val url = track.url
        val safeFileName = getSafeFileName(url)
        val fileTarget = File(downloadFolder, safeFileName)

        if (fileTarget.exists()) {
            Toast.makeText(context, "الملف محمل مسبقاً بالفعل في جهازك", Toast.LENGTH_SHORT).show()
            scanDownloadedFiles()
            return
        }

        _uiState.update { it.copy(downloadingUrls = it.downloadingUrls + url) }
        Toast.makeText(context, "جاري تحضير وتنزيل: ${track.name}", Toast.LENGTH_SHORT).show()

        try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(track.name)
                .setDescription("تحميل مقاطع العتبة العلوية المقدسة الصوتية")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationUri(Uri.fromFile(fileTarget))
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
            
            downloadManager.enqueue(request)

            // Simplistic poller/handler for download completion or we scan the folder
            viewModelScope.launch {
                // Wait for up to 60 seconds checking if file gets completed recursively
                var elapsed = 0
                while (elapsed < 60) {
                    kotlinx.coroutines.delay(1500)
                    elapsed += 1
                    if (fileTarget.exists() && fileTarget.length() > 50000) { // arbitrary threshold for downloaded file
                        break
                    }
                }
                scanDownloadedFiles()
                _uiState.update { it.copy(downloadingUrls = it.downloadingUrls - url) }
            }
        } catch (e: Exception) {
            if (e is kotlin.coroutines.cancellation.CancellationException) throw e
            _uiState.update { it.copy(downloadingUrls = it.downloadingUrls - url) }
            Toast.makeText(context, "فشل بدء التنزيل: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun deleteDownloadedTrack(track: LiveAudioTrack) {
        val file = File(downloadFolder, getSafeFileName(track.url))
        if (file.exists()) {
            file.delete()
        }
        scanDownloadedFiles()
        Toast.makeText(getApplication(), "تم حذف المقطع المنزّل وحفظ المساحة بنجاح", Toast.LENGTH_SHORT).show()
    }

    private fun scanDownloadedFiles() {
        viewModelScope.launch {
            val filesList = downloadFolder.listFiles() ?: emptyArray()
            val names = filesList.filter { it.isFile && it.length() > 0 }.map { it.name }.toSet()
            
            // Re-map containing files to tracks by matching names
            // All urls are mapped to safe file names
            _uiState.update { state ->
                val groupTracks = state.audioSections.values.flatten()
                val downloadedUrls = groupTracks.filter { track ->
                    names.contains(getSafeFileName(track.url))
                }.map { it.url }.toSet()
                state.copy(downloadedUrls = downloadedUrls)
            }
        }
    }

    private fun getSafeFileName(url: String): String {
        // Generates clean file name from hash or url path to avoid corruption
        val cleanName = url.substringAfterLast("/").substringBefore("?")
        return if (cleanName.contains(".mp3") || cleanName.contains(".wav")) {
            cleanName
        } else {
            "track_${url.hashCode()}.mp3"
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
        try {
            getApplication<Application>().unregisterReceiver(mediaReceiver)
        } catch (e: Exception) {}
    }
}

data class SanctuaryUiState(
    val hijri: String = "غير متوفر",
    val event: String = "لايوجد حدث مسجل لهذا اليوم",
    val audioSections: Map<String, List<LiveAudioTrack>> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentPlayingUrl: String? = null,
    val isPlaying: Boolean = false,
    val downloadedUrls: Set<String> = emptySet(),
    val downloadingUrls: Set<String> = emptySet()
)
