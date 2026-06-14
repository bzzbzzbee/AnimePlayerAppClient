package com.example.myapplication.data.datasource

import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeDetails
import com.example.myapplication.data.model.RemoteAnimeGenre
import com.example.myapplication.data.model.RemoteRelatedAnime
import com.example.myapplication.data.model.RemoteUserRate
import com.example.myapplication.data.model.ShikimoriAnimeDto
import com.example.myapplication.data.model.ShikimoriDetailsDto
import com.example.myapplication.data.model.ShikimoriGenreDto
import com.example.myapplication.data.model.ShikimoriUserRateData
import com.example.myapplication.data.network.ShikimoriApiClient

class ShikimoriDataSourceImpl(
    private val apiClient: ShikimoriApiClient
) : AnimeRemoteDataSource {

    override suspend fun fetchAnimeList(
        searchQuery: String?,
        page: Int,
        genreId: Int?,
        type: String?,
        status: String?,
        yearFrom: String?,
        yearTo: String?,
        order: String
    ): List<RemoteAnimeData> {
        val mappedOrder = when (order) {
            "По рейтингу" -> "ranked"
            "По алфавиту" -> "name"
            "По дате выхода" -> "aired_on"
            "По сериям" -> "episodes"
            else -> "popularity"
        }

        val mappedKind = when (type) {
            "TV Сериал" -> "tv"
            "Фильм" -> "movie"
            "OVA" -> "ova"
            "Спешл" -> "special"
            else -> null
        }

        val mappedStatus = when (status) {
            "Онгоинг" -> "ongoing"
            "Вышел" -> "released"
            "Анонс" -> "anons"
            else -> null
        }

        val datesParam = if (!yearFrom.isNullOrEmpty() || !yearTo.isNullOrEmpty()) {
            val from = yearFrom?.ifEmpty { "1917" } ?: "1917"
            val to = yearTo?.ifEmpty { "2030" } ?: "2030"
            "${from}_${to}"
        } else {
            null
        }

        val dtoList = apiClient.getAnimeList(
            searchQuery = searchQuery,
            page = page,
            genreId = genreId,
            kind = mappedKind,
            status = mappedStatus,
            dates = datesParam,
            order = mappedOrder
        )

        return dtoList.map { dto -> dto.toRemoteData() }
    }

    override suspend fun fetchAnimeGenres(): List<RemoteAnimeGenre> {
        val dtoLList = apiClient.getGenres()
        return dtoLList.filter { it.entryType == "Anime" }.map { dto -> dto.toRemoteAnimeGenre() }
    }

    override suspend fun fetchAnimeDetails(id: Int): RemoteAnimeDetails {
        val dto = apiClient.getAnimeDetails(id)
        return dto.toRemoteData()
    }

    override suspend fun fetchRelatedAnime(id: Int): List<RemoteRelatedAnime> {
        val list = apiClient.getRelatedAnime(id)
        return list.mapNotNull { dto ->
            val animeDto = dto.anime ?: return@mapNotNull null
            RemoteRelatedAnime(
                remoteId = animeDto.id,
                title = animeDto.russianName ?: animeDto.englishName,
                relationType = dto.relationRu ?: "Связанное",
                posterUrl = animeDto.image?.originalUrl
            )
        }
    }

    override suspend fun fetchAllUserRates(userId: Int): List<RemoteUserRate> {
        val list = apiClient.getUserAnimeRates(userId)

        return list.map { dto ->
            RemoteUserRate(
                anime = dto.anime.toRemoteData(),
                status = dto.status
            )
        }
    }

    override suspend fun updateUserRate(userId: Int, animeId: Int, status: String): Result<Unit> {
        return try {
            if (status == "delete") {
                val details = apiClient.getAnimeDetails(animeId)
                val rateId = details.userRate?.id

                if (rateId != null) {
                    apiClient.deleteUserRate(rateId = rateId)
                }
            } else {
                val requestDto = ShikimoriUserRateData(
                    userId = userId,
                    targetId = animeId,
                    targetType = "Anime",
                    status = status
                )
                apiClient.upsertUserRate(dto = requestDto)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun ShikimoriDetailsDto.toRemoteData(): RemoteAnimeDetails {
        return RemoteAnimeDetails(
            remoteId = id,
            ruTitle = russian,
            origTitle = name,
            posterUrl = image?.originalUrl,
            ratingScore = score,
            statusText = status,
            episodesTotal = episodes,
            episodesAired = episodesAired,
            airedDate = airedOn,
            ageRating = rating,
            genresList = genres.map { it.russian },
            descriptionText = description,
            userStatus = userRate?.status
        )
    }

    private fun ShikimoriAnimeDto.toRemoteData(): RemoteAnimeData {
        return RemoteAnimeData(
            remoteId = id,
            origTitle = englishName,
            ruTitle = russianName,
            posterOriginal = image?.originalUrl,
            posterPreview = image?.previewUrl,
            type = type,
            ratingScore = score,
            episodesTotal = episodes,
            userStatus = userRate?.status,
            animeStatus = status
        )
    }

    private fun ShikimoriGenreDto.toRemoteAnimeGenre(): RemoteAnimeGenre {
        return RemoteAnimeGenre(
            id = id,
            name = name,
            russian = russian
        )
    }
}