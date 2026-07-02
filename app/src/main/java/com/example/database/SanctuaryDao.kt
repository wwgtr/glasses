package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SanctuaryDao {
    @Query("SELECT * FROM sanctuary_data WHERE id = 'latest' LIMIT 1")
    fun getSanctuaryDataFlow(): Flow<SanctuaryData?>

    @Query("SELECT * FROM sanctuary_data WHERE id = 'latest' LIMIT 1")
    suspend fun getSanctuaryDataDirect(): SanctuaryData?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSanctuaryData(data: SanctuaryData)

    @Query("SELECT * FROM live_audio_tracks")
    fun getAllAudioTracksFlow(): Flow<List<LiveAudioTrack>>

    @Query("SELECT * FROM live_audio_tracks WHERE section = :section")
    suspend fun getAudioTracksBySection(section: String): List<LiveAudioTrack>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudioTracks(tracks: List<LiveAudioTrack>)

    @Query("DELETE FROM live_audio_tracks")
    suspend fun clearAllAudioTracks()
}
