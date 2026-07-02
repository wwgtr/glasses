package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_quotes")
data class FavoriteQuote(
    @PrimaryKey
    val quoteText: String,
    val timestamp: Long = System.currentTimeMillis()
)
