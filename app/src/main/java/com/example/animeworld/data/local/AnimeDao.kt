package com.example.animeworld.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {
    @Query("SELECT * FROM anime ORDER BY CASE WHEN rank IS NULL THEN 1 ELSE 0 END, rank ASC, title ASC")
    fun observeAll(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE id = :id")
    fun observeById(id: Int): Flow<AnimeEntity?>

    @Query("SELECT * FROM anime WHERE id = :id")
    suspend fun getById(id: Int): AnimeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AnimeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AnimeEntity)

    @Transaction
    suspend fun upsertMerge(item: AnimeEntity) {
        val existing = getById(item.id)
        if (existing == null) {
            upsert(item)
        } else {
            upsert(
                existing.copy(
                    title = item.title.ifEmpty { existing.title },
                    episodes = item.episodes ?: existing.episodes,
                    score = item.score ?: existing.score,
                    rank = item.rank ?: existing.rank,
                    imageUrl = item.imageUrl ?: existing.imageUrl,
                    synopsis = item.synopsis ?: existing.synopsis,
                    genres = item.genres ?: existing.genres,
                    trailerUrl = item.trailerUrl ?: existing.trailerUrl,
                    trailerEmbedUrl = item.trailerEmbedUrl ?: existing.trailerEmbedUrl,
                    mainCast = item.mainCast ?: existing.mainCast
                )
            )
        }
    }
}

