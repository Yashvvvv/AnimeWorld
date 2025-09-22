package com.example.animeworld.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anime")
data class AnimeEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val episodes: Int?,
    val score: Double?,
    val rank: Int?,
    val imageUrl: String?,
    // Detail fields (nullable when list is first loaded)
    val synopsis: String? = null,
    val genres: String? = null, // comma-separated
    val trailerUrl: String? = null,
    val trailerEmbedUrl: String? = null,
    val mainCast: String? = null // comma-separated top character names
)
