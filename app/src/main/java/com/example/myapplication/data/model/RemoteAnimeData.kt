package com.example.myapplication.data.model

data class RemoteAnimeData(
    val remoteId: Int,
    val origTitle: String,
    val ruTitle: String?,
    val posterOriginal: String?,
    val posterPreview: String?,
    val type: String?,
    val ratingScore: String?,
    val episodesTotal: Int?,
    val userStatus: String?,
    val animeStatus: String?
)

