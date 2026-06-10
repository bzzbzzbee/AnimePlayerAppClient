package com.example.myapplication.data.datasource

import com.example.myapplication.data.model.RemoteAnimeData
import com.example.myapplication.data.model.RemoteAnimeDetails
import com.example.myapplication.data.model.RemoteAnimeGenre
import com.example.myapplication.data.model.RemoteRelatedAnime
import com.example.myapplication.data.model.ShikimoriAnimeDto
import com.example.myapplication.data.model.ShikimoriDetailsDto
import com.example.myapplication.data.model.ShikimoriGenreDto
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
            descriptionText = description
        )
    }

    private fun ShikimoriAnimeDto.toRemoteData(): RemoteAnimeData {
        return RemoteAnimeData(
            remoteId = this.id,
            origTitle = this.englishName,
            ruTitle = this.russianName,
            posterOriginal = this.image?.originalUrl,
            posterPreview = this.image?.previewUrl,
            type = this.type,
            ratingScore = this.score,
            episodesTotal = this.episodes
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