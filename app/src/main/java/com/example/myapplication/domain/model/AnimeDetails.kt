package com.example.myapplication.domain.model

data class AnimeDetails(
    val id: Int,
    val titleRu: String,
    val titleEn: String,
    val posterUrl: String?,
    val rating: String,
    val status: String,
    val episodesIssued: Int,
    val episodesTotal: Int,
    val airedDate: String,
    val ageRating: String,
    val genres: List<String>,
    val description: String,
    val nextEpisodeDate: String?,
    val relatedAnime: List<RelatedAnime>
)

data class RelatedAnime(
    val id: Int,
    val title: String,
    val relationType: String,
    val year: Int,
    val posterUrl: String?
)
