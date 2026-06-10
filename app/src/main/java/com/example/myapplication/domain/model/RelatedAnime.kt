package com.example.myapplication.domain.model

data class RelatedAnime(
    val id: Int,
    val title: String,
    val relationType: String,
    val year: Int,
    val posterUrl: String?
)