package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShikimoriDetailsDto(
    @SerialName("id") val id: Int,
    @SerialName("russian") val russian: String?,
    @SerialName("name") val name: String,
    @SerialName("image") val image: ImageDto?,
    @SerialName("score") val score: String?,
    @SerialName("status") val status: String,
    @SerialName("episodes") val episodes: Int,
    @SerialName("episodes_aired") val episodesAired: Int,
    @SerialName("aired_on") val airedOn: String?,
    @SerialName("rating") val rating: String?,
    @SerialName("genres") val genres: List<ShikimoriGenreShortDto> = emptyList(),
    @SerialName("description") val description: String?,
    @SerialName("user_rate") val userRate: ShikimoriUserRateDto? = null
)

@Serializable
data class ShikimoriGenreShortDto(
    @SerialName("russian") val russian: String
)

@Serializable
data class ShikimoriRelatedDto(
    @SerialName("relation_russian") val relationRu: String?,
    @SerialName("anime") val anime: ShikimoriAnimeDto?
)

@Serializable
data class ShikimoriUserRateShortDto(
    @SerialName("status") val status: String
)