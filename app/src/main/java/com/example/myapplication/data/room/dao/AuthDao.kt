package com.example.myapplication.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.room.entity.TokenEntity

@Dao
interface AuthDao {
    @Query("SELECT * FROM auth_tokens WHERE id = 1 LIMIT 1")
    suspend fun getToken(): TokenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveToken(token: TokenEntity)

    @Query("DELETE FROM auth_tokens")
    suspend fun clearToken()
}
