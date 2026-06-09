package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.AnimeRemoteDataSource
import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.repository.Util.safeApiCall
import com.example.myapplication.data.room.dao.GenreDao
import com.example.myapplication.data.room.entity.GenreEntity
import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.Genre
import com.example.myapplication.domain.repository.AnimeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnimeRepositoryImpl(
    private val remoteDataSource: AnimeRemoteDataSource, private val genreDao: GenreDao
) : AnimeRepository {

    override suspend fun getAnimeList(
        searchQuery: String?,
        page: Int,
        genreId: Int?,
        type: String?,
        status: String?,
        yearFrom: String?,
        yearTo: String?,
        order: String
    ): Result<List<Anime>> {
        return safeApiCall {
            val dataList = remoteDataSource.fetchAnimeList(
                searchQuery = searchQuery,
                page = page,
                genreId = genreId,
                type = type,
                status = status,
                yearFrom = yearFrom,
                yearTo = yearTo,
                order = order
            )
            dataList.map { data -> data.toDomain() }
        }
    }

    override suspend fun getCachedGenres(): Flow<List<Genre>> {
        return genreDao.getGenresFlow().map { entityList ->
            entityList.map { entity ->
                Genre(id = entity.id, name = entity.nameRu)
            }
        }
    }

    override suspend fun syncGenres(): Result<Unit> {
        return safeApiCall {
            val remoteGenres = remoteDataSource.fetchAnimeGenres()

            val entities = remoteGenres.map { dto ->
                    GenreEntity(
                        id = dto.id,
                        nameEn = dto.name,
                        nameRu = dto.russian
                    )
                }

            genreDao.clearGenres()
            genreDao.insertGenres(entities)
        }
    }

    private fun RemoteAnimeData.toDomain(): Anime {
        return Anime(
            id = this.remoteId,
            title = this.ruTitle ?: this.origTitle,
            searchQuery = this.origTitle,
            posterUrl = this.posterOriginal,
            rating = this.ratingScore ?: "0.0",
            totalEpisodes = this.episodesTotal ?: 0
        )
    }
}