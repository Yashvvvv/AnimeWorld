package com.example.animeworld.data.remote.model

data class TopAnimeResponse(
    val data: List<AnimeDto>
)

data class AnimeDto(
    val mal_id: Int,
    val title: String,
    val episodes: Int?,
    val score: Double?,
    val rank: Int?,
    val images: Images?
)

data class Images(
    val jpg: Jpg?
)

data class Jpg(
    val image_url: String?
)

