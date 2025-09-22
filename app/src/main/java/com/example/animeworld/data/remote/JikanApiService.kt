package com.example.animeworld.data.remote

import com.example.animeworld.data.remote.model.AnimeCharactersResponse
import com.example.animeworld.data.remote.model.AnimeDetailResponse
import com.example.animeworld.data.remote.model.TopAnimeResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {
    @GET("top/anime")
    suspend fun getTopAnime(@Query("page") page: Int = 1): TopAnimeResponse

    @GET("anime/{id}")
    suspend fun getAnimeDetail(@Path("id") id: Int): AnimeDetailResponse

    @GET("anime/{id}/characters")
    suspend fun getAnimeCharacters(@Path("id") id: Int): AnimeCharactersResponse

    companion object {
        const val BASE_URL = "https://api.jikan.moe/v4/"
    }
}

