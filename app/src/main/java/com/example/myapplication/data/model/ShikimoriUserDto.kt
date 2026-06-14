package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShikimoriUserDto(
    @SerialName("id") val id: Int,
    @SerialName("nickname") val nickname: String,
    @SerialName("avatar") val avatarUrl: String? = null,
    @SerialName("image") val image: ShikimoriUserImageDto? = null,
    @SerialName("sex") val sex: String? = null,
    @SerialName("website") val website: String? = null
) {
    val fullAvatarUrl: String?
        get() {
            val rawUrl = avatarUrl ?: image?.x160 ?: image?.preview
            return when {
                rawUrl == null -> null
                rawUrl.startsWith("http") -> rawUrl
                else -> "https://shikimori.one$rawUrl"
            }
        }
}

@Serializable
data class ShikimoriUserImageDto(
    @SerialName("x160") val x160: String? = null,
    @SerialName("x48") val x48: String? = null,
    @SerialName("preview") val preview: String? = null
)

