package com.example.animeworld.data.remote.model

data class AnimeCharactersResponse(
    val data: List<CharacterEntry>
)

data class CharacterEntry(
    val character: CharacterInfo?,
    val role: String?
)

data class CharacterInfo(
    val name: String?
)

