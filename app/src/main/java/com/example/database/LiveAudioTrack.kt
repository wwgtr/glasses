package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "live_audio_tracks")
data class LiveAudioTrack(
    @PrimaryKey val url: String,
    val name: String,
    val section: String
)
