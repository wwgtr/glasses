package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sanctuary_data")
data class SanctuaryData(
    @PrimaryKey val id: String = "latest",
    val hijri: String,
    val event: String,
    val lastUpdated: Long
)
