package com.example.myapplication.data.repository


import com.example.myapplication.domain.model.AppError
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import java.io.IOException

object Util {
    suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: Exception) {
            Result.failure(
                when (e) {
                    is IOException -> AppError.NetworkConnection
                    is RedirectResponseException -> AppError.Unknown("Перенаправление сервера")
                    is ClientRequestException -> when (e.response.status.value) {
                        401, 403 -> AppError.Unauthorized
                        404 -> AppError.NotFound
                        else -> AppError.Unknown("Ошибка клиента: ${e.response.status.value}")
                    }
                    is ServerResponseException -> AppError.ServerUnavailable
                    else -> AppError.Unknown(e.localizedMessage ?: "Неизвестный сбой")
                }
            )
        }
    }
}