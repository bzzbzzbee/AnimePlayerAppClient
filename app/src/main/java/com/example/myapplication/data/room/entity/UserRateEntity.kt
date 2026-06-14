package com.example.myapplication.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_anime_rates")
data class UserRateEntity(
    @PrimaryKey val animeId: Int,
    val status: String,
    val score: Int = 0,
    val episodesWatched: Int = 0
)
