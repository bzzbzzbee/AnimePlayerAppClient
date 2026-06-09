package com.example.myapplication.domain.model

data class Anime(
    val id: Int,
    val title: String,
    val searchQuery: String,
    val posterUrl: String?,
    val rating: String,
    val totalEpisodes: Int
)
