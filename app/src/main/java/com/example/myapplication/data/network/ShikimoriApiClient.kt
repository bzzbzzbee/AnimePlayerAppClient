package com.example.myapplication.data.network

import android.util.Log
import com.example.myapplication.data.model.ShikimoriAnimeDto
import com.example.myapplication.data.model.ShikimoriDetailsDto
import com.example.myapplication.data.model.ShikimoriGenreDto
import com.example.myapplication.data.model.ShikimoriRelatedDto
import com.example.myapplication.data.model.ShikimoriTokenDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters

class ShikimoriApiClient(private val httpClient: HttpClient) {

    private val baseUrl = "https://shikimori.one"

    suspend fun getAnimeList(
        searchQuery: String? = null,
        order: String? = "popularity",
        page: Int = 1,
        limit: Int = 20,
        genreId: Int? = null,
        kind: String? = null,
        status: String? = null,
        dates: String? = null,
    ): List<ShikimoriAnimeDto> {
        val response = httpClient.get("$baseUrl/api/animes") {
            header("User-Agent", "AnimePlayerApp/1.0 (Android)")

            parameter("page", page)
            parameter("limit", limit)
            parameter("order", order)

            searchQuery?.let { parameter("search", it) }
            genreId?.let { parameter("genre", it) }
            kind?.let { parameter("kind", it) }
            status?.let { parameter("status", it) }
            dates?.let { parameter("season", it) }
        }


        val rawJson = response.bodyAsText()
        Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${response.status.value}")
        Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")

        return response.body()
    }

    suspend fun getGenres(): List<ShikimoriGenreDto> {
        return httpClient.get("$baseUrl/api/genres") {
            header("User-Agent", "YummyAnimePlayerAppV1/1.0 (Android)")
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun getAnimeDetails(id: Int): ShikimoriDetailsDto {
        return httpClient.get("$baseUrl/api/animes/$id") {
            header("User-Agent", "YummyAnimePlayerAppV1/1.0 (Android; your.email@example.com)")
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun getRelatedAnime(id: Int): List<ShikimoriRelatedDto> {
        return httpClient.get("$baseUrl/api/animes/$id/related") {
            header("User-Agent", "YummyAnimePlayerAppV1/1.0 (Android; your.email@example.com)")
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun exchangeCodeForToken(code: String): ShikimoriTokenDto {
        // Внимание: Перед запуском вам нужно будет зарегистрировать приложение
        // в настройках вашего профиля Shikimori (раздел "Приложения")
        // и вставить сюда полученные Client ID и Client Secret!
        return httpClient.submitForm(
            url = "$baseUrl/oauth/token", formParameters = Parameters.build {
                append("grant_type", "authorization_code")
                append("client_id", "ВАШ_CLIENT_ID_ИЗ_НАСТРОЕК_ШИКИМОРИ")
                append("client_secret", "ВАШ_CLIENT_SECRET_ИЗ_НАСТРОЕК_ШИКИМОРИ")
                append("code", code)
                append(
                    "redirect_uri", "urn:ietf:wg:oauth:2.0:oob"
                ) // Стандартный редирект для WebView/Desktop приложений
            }) {
            header("User-Agent", "YummyAnimePlayerAppV1/1.0 (Android)")
        }.body()
    }
}
