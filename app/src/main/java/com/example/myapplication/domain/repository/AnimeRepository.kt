package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.AnimeDetails
import com.example.myapplication.domain.model.Genre
import com.example.myapplication.domain.model.RelatedAnime
import kotlinx.coroutines.flow.Flow

interface AnimeRepository {
    suspend fun getAnimeList(
        searchQuery: String?,
        page: Int,
        genreId: Int?,
        type: String?,
        status: String?,
        yearFrom: String?,
        yearTo: String?,
        order: String
    ): Result<List<Anime>>

    suspend fun getCachedGenres(): Flow<List<Genre>>

    suspend fun syncGenres(): Result<Unit>

    suspend fun getAnimeDetails(id: Int): Result<AnimeDetails>

}