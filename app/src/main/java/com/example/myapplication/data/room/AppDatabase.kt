package com.example.myapplication.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.room.dao.AuthDao
import com.example.myapplication.data.room.dao.GenreDao
import com.example.myapplication.data.room.entity.GenreEntity
import com.example.myapplication.data.room.entity.TokenEntity

@Database(
    entities = [GenreEntity::class, TokenEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun genreDao(): GenreDao
    abstract fun authDao(): AuthDao
}