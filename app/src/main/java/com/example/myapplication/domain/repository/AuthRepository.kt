package com.example.myapplication.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val isAuthorized: StateFlow<Boolean>

    suspend fun checkAuthStatus()

    suspend fun authenticateWithCode(code: String): Result<Unit>

    suspend fun logout()

    suspend fun getValidAccessToken(): String?
}
