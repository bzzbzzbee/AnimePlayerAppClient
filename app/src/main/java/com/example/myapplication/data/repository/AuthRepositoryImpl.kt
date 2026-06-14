package com.example.myapplication.data.repository


import com.example.myapplication.data.network.ShikimoriApiClient
import com.example.myapplication.data.repository.Util.safeApiCall
import com.example.myapplication.data.room.dao.AuthDao
import com.example.myapplication.data.room.entity.TokenEntity
import com.example.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepositoryImpl(
    private val apiClient: ShikimoriApiClient,
    private val authDao: AuthDao
) : AuthRepository {

    private val _isAuthorized = MutableStateFlow(false)
    override val isAuthorized: StateFlow<Boolean> = _isAuthorized.asStateFlow()

    override suspend fun checkAuthStatus() {
        val token = authDao.getToken()
        _isAuthorized.value = token != null
    }

    override suspend fun authenticateWithCode(code: String): Result<Unit> {
        return safeApiCall {
            val tokenDto = apiClient.exchangeCodeForToken(code)

            val profileDto = apiClient.getMyProfile(tokenDto.accessToken)

            val entity = TokenEntity(
                accessToken = tokenDto.accessToken,
                refreshToken = tokenDto.refreshToken,
                createdAt = tokenDto.createdAt,
                expiresIn = tokenDto.expiresIn,
                userId = profileDto.id,
                nickname = profileDto.nickname,
                avatarUrl = profileDto.fullAvatarUrl
            )

            authDao.saveToken(entity)

            _isAuthorized.value = true
        }
    }

    override suspend fun logout() {
        authDao.clearToken()
        _isAuthorized.value = false
    }

    override suspend fun getValidAccessToken(): String? {
        return authDao.getToken()?.accessToken
    }
}
