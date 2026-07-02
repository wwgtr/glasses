package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteQuoteDao {
    @Query("SELECT * FROM favorite_quotes ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteQuote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favoriteQuote: FavoriteQuote)

    @Query("DELETE FROM favorite_quotes WHERE quoteText = :quoteText")
    suspend fun deleteFavorite(quoteText: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_quotes WHERE quoteText = :quoteText)")
    fun isFavoriteFlow(quoteText: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_quotes WHERE quoteText = :quoteText)")
    suspend fun isFavoriteDirect(quoteText: String): Boolean
}
