package com.example.myapplication.data.datasource

import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeGenre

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
}