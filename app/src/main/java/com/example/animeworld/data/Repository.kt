package com.example.animeworld.data

import com.example.animeworld.data.local.AnimeDao
import com.example.animeworld.data.local.AnimeEntity
import com.example.animeworld.data.remote.JikanApiService
import kotlinx.coroutines.flow.Flow

class Repository(
    private val api: JikanApiService,
    private val dao: AnimeDao
) {
    fun observeTopAnime(): Flow<List<AnimeEntity>> = dao.observeAll()

    fun observeAnime(id: Int): Flow<AnimeEntity?> = dao.observeById(id)

    suspend fun refreshTopAnime() {
        val response = api.getTopAnime()
        val entities = response.data.map { dto ->
            AnimeEntity(
                id = dto.mal_id,
                title = dto.title,
                episodes = dto.episodes,
                score = dto.score,
                rank = dto.rank,
                imageUrl = dto.images?.jpg?.image_url,
                synopsis = null,
                genres = null,
                trailerUrl = null,
                trailerEmbedUrl = null,
                mainCast = null
            )
        }
        dao.upsertAll(entities)
    }

    suspend fun refreshAnimeDetail(id: Int) {
        val detail = api.getAnimeDetail(id).data
        val genres = detail.genres?.map { it.name }?.joinToString(", ")
        val trailerUrl = detail.trailer?.url
        val trailerEmbedUrl = detail.trailer?.embed_url
        val imageUrl = detail.images?.jpg?.image_url
        // characters
        val characters = runCatching { api.getAnimeCharacters(id).data }.getOrNull()
        val mainCast = characters
            ?.filter { it.role?.equals("Main", ignoreCase = true) == true }
            ?.mapNotNull { it.character?.name }
            ?.take(6)
            ?.joinToString(", ")

        dao.upsertMerge(
            AnimeEntity(
                id = detail.mal_id,
                title = detail.title,
                episodes = detail.episodes,
                score = detail.score,
                rank = null,
                imageUrl = imageUrl,
                synopsis = detail.synopsis,
                genres = genres,
                trailerUrl = trailerUrl,
                trailerEmbedUrl = trailerEmbedUrl,
                mainCast = mainCast
            )
        )
    }
}

