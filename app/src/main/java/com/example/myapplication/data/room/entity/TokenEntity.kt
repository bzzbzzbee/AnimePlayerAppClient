package com.example.myapplication.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auth_tokens")
data class TokenEntity(
    @PrimaryKey val id: Int = 1,
    val accessToken: String,
    val refreshToken: String,
    val createdAt: Long,
    val expiresIn: Long,
    val userId: Int,
    val nickname: String,
    val avatarUrl: String?
)
