package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.AnimeRemoteDataSource
import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeDetails
import com.example.myapplication.data.model.RemoteRelatedAnime
import com.example.myapplication.data.repository.Util.safeApiCall
import com.example.myapplication.data.room.dao.GenreDao
import com.example.myapplication.data.room.entity.GenreEntity
import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.AnimeDetails
import com.example.myapplication.domain.model.Genre
import com.example.myapplication.domain.model.RelatedAnime
import com.example.myapplication.domain.repository.AnimeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
                    id = dto.id, nameEn = dto.name, nameRu = dto.russian
                )
            }

            genreDao.clearGenres()
            genreDao.insertGenres(entities)
        }
    }

    override suspend fun getAnimeDetails(id: Int): Result<AnimeDetails> {
        return safeApiCall {
            coroutineScope {
                val detailsDeferred = async { remoteDataSource.fetchAnimeDetails(id) }
                val relatedDeferred = async { remoteDataSource.fetchRelatedAnime(id) }

                val details = detailsDeferred.await()
                val relatedAnimes = relatedDeferred.await()

                details.toAnimeDetails(relatedAnimes)
            }
        }
    }

    private fun RemoteAnimeDetails.toAnimeDetails(relatedAnimes: List<RemoteRelatedAnime>): AnimeDetails {
        return AnimeDetails(
            id = remoteId,
            titleRu = ruTitle ?: origTitle,
            titleEn = origTitle,
            posterUrl = posterUrl,
            rating = ratingScore ?: "0.0",
            status = statusText,
            episodesIssued = episodesAired,
            episodesTotal = episodesTotal,
            airedDate = airedDate ?: "Неизвестно",
            ageRating = ageRating ?: "PG-13",
            genres = genresList,
            description = descriptionText ?: "Описание отсутствует.",
            nextEpisodeDate = null,
            relatedAnime = relatedAnimes.map { it.toRelatedAnime() })
    }

    private fun RemoteRelatedAnime.toRelatedAnime(): RelatedAnime {
        return RelatedAnime(
            id = remoteId,
            title = title,
            relationType = relationType,
            year = 0,
            posterUrl = posterUrl
        )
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