package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.AnimeRemoteDataSource
import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeDetails
import com.example.myapplication.data.model.RemoteRelatedAnime
import com.example.myapplication.data.model.RemoteUserRate
import com.example.myapplication.data.repository.Util.safeApiCall
import com.example.myapplication.data.room.dao.AuthDao
import com.example.myapplication.data.room.dao.GenreDao
import com.example.myapplication.data.room.entity.GenreEntity
import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.AnimeDetails
import com.example.myapplication.domain.model.Genre
import com.example.myapplication.domain.model.RelatedAnime
import com.example.myapplication.domain.model.ReleaseStatus
import com.example.myapplication.domain.model.UserAnimeList
import com.example.myapplication.domain.model.UserListStatus
import com.example.myapplication.domain.repository.AnimeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

class AnimeRepositoryImpl(
    private val remoteDataSource: AnimeRemoteDataSource,
    private val genreDao: GenreDao,
    private val authDao: AuthDao
) : AnimeRepository {

    private val userRatesCache = ConcurrentHashMap<Int, String>()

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

            coroutineScope {
                getAllUserLists()
            }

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

    override suspend fun changeAnimeStatus(
        animeId: Int, status: UserListStatus
    ): Result<Unit> {
        return safeApiCall {

            val statusText = when (status) {
                UserListStatus.Planned -> "planned"
                UserListStatus.Watched -> "completed"
                UserListStatus.Dropped -> "dropped"
                UserListStatus.None -> "delete"
            }

            val userId = authDao.getToken()?.userId ?: 0

            remoteDataSource.updateUserRate(userId, animeId, statusText)
        }
    }

    override suspend fun getAllUserLists(): Result<List<UserAnimeList>> {
        return safeApiCall {
            val token = authDao.getToken()

            val list = token?.let { remoteDataSource.fetchAllUserRates(it.userId) } ?: emptyList()

            userRatesCache.clear()

            list.map { dto ->
                userRatesCache[dto.anime.remoteId] = dto.status
                dto.toDomain()
            }
        }
    }

    private fun String?.toUserListStatus(): UserListStatus = when (this) {
        "planned" -> UserListStatus.Planned
        "completed", "watched" -> UserListStatus.Watched
        "dropped" -> UserListStatus.Dropped
        else -> UserListStatus.None
    }

    private fun String?.toReleaseStatus(): ReleaseStatus = when (this) {
        "released" -> ReleaseStatus.Released
        "ongoing" -> ReleaseStatus.Ongoing
        "anons" -> ReleaseStatus.Anons
        else -> ReleaseStatus.Unknown
    }

    private fun RemoteUserRate.toDomain(): UserAnimeList = UserAnimeList(
        status = status.toUserListStatus(), anime = anime.toDomain()
    )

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
            relatedAnime = relatedAnimes.map { it.toRelatedAnime() },
            userStatus = userStatus.toUserListStatus()
        )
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
            id = remoteId,
            title = ruTitle ?: origTitle,
            searchQuery = origTitle,
            posterUrl = posterOriginal,
            rating = ratingScore ?: "0.0",
            totalEpisodes = episodesTotal ?: 0,
            userStatus = userRatesCache[remoteId].toUserListStatus(),
            releaseStatus = animeStatus.toReleaseStatus()
        )
    }
}