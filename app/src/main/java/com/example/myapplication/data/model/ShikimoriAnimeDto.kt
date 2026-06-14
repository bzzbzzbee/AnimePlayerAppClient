package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShikimoriAnimeDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val englishName: String,
    @SerialName("russian") val russianName: String?,
    @SerialName("image") val image: ImageDto?,
    @SerialName("kind") val type: String?,
    @SerialName("score") val score: String?,
    @SerialName("episodes") val episodes: Int?,
    @SerialName("status") val status: String? = null,
    @SerialName("user_rate") val userRate: ShikimoriUserRateShortDto? = null
)

@Serializable
data class ImageDto(
    @SerialName("original") val original: String?, @SerialName("preview") val preview: String?
){
    val originalUrl: String?
        get() = original?.let { path ->
            if (path.startsWith("http")) path else "https://shikimori.one$path"
        }
    val previewUrl: String?
        get() = preview?.let { path ->
            if (path.startsWith("http")) path else "https://shikimori.one$path"
        }
}