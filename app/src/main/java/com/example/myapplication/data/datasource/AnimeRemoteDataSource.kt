package com.example.myapplication.data.datasource

import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeDetails
import com.example.myapplication.data.model.RemoteAnimeGenre
import com.example.myapplication.data.model.RemoteRelatedAnime
import com.example.myapplication.data.model.RemoteUserRate

interface AnimeRemoteDataSource {
    suspend fun fetchAnimeList(
        searchQuery: String?,
        page: Int,
        genreId: Int?,
        type: String?,
        status: String?,
        yearFrom: String?,
        yearTo: String?,
        order: String
    ): List<RemoteAnimeData>

    suspend fun fetchAnimeGenres(): List<RemoteAnimeGenre>

    suspend fun fetchAnimeDetails(id: Int): RemoteAnimeDetails
    suspend fun fetchRelatedAnime(id: Int): List<RemoteRelatedAnime>

    suspend fun fetchAllUserRates(userId: Int): List<RemoteUserRate>

    suspend fun updateUserRate(userId:Int, animeId: Int, status: String): Result<Unit>
}