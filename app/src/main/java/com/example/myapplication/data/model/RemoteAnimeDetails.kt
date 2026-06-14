package com.example.myapplication.data.model

data class RemoteAnimeDetails(
    val remoteId: Int,
    val ruTitle: String?,
    val origTitle: String,
    val posterUrl: String?,
    val ratingScore: String?,
    val statusText: String,
    val episodesTotal: Int,
    val episodesAired: Int,
    val airedDate: String?,
    val ageRating: String?,
    val genresList: List<String>,
    val descriptionText: String?,
    val userStatus: String?
)

data class RemoteRelatedAnime(
    val remoteId: Int,
    val title: String,
    val relationType: String,
    val posterUrl: String?
)