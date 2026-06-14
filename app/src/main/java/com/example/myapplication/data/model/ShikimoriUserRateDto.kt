package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShikimoriUserRateRequest(
    @SerialName("user_rate") val userRate: ShikimoriUserRateData
)

@Serializable
data class ShikimoriUserRateDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("target_id") val targetId: Int? = null,
    @SerialName("target_type") val targetType: String = "Anime",
    @SerialName("status") val status: String? = null,
    @SerialName("score") val score: Int? = 0,
    @SerialName("episodes") val episodes: Int? = 0
)

@Serializable
data class ShikimoriUserRateData(
    @SerialName("target_id") val targetId: Int,
    @SerialName("target_type") val targetType: String = "Anime",
    @SerialName("status") val status: String,
    @SerialName("user_id") val userId: Int
)

@Serializable
data class ShikimoriUserAnimeRateDto(
    @SerialName("id") val id: Int,
    @SerialName("status") val status: String,
    @SerialName("anime") val anime: ShikimoriAnimeDto
)
