package com.example.myapplication.data.network

import android.util.Log
import com.example.myapplication.data.model.ShikimoriAnimeDto
import com.example.myapplication.data.model.ShikimoriDetailsDto
import com.example.myapplication.data.model.ShikimoriGenreDto
import com.example.myapplication.data.model.ShikimoriRelatedDto
import com.example.myapplication.data.model.ShikimoriTokenDto
import com.example.myapplication.data.model.ShikimoriUserAnimeRateDto
import com.example.myapplication.data.model.ShikimoriUserDto
import com.example.myapplication.data.model.ShikimoriUserRateData
import com.example.myapplication.data.model.ShikimoriUserRateDto
import com.example.myapplication.data.model.ShikimoriUserRateRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.ContentType.Application
import io.ktor.http.Parameters
import io.ktor.http.contentType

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
        dates: String? = null
    ): List<ShikimoriAnimeDto> {
        val response = httpClient.get("$baseUrl/api/animes") {
            header("User-Agent", "AnimePlayerApp")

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
            header("User-Agent", "AnimePlayerApp")
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun getAnimeDetails(id: Int): ShikimoriDetailsDto {
        return httpClient.get("$baseUrl/api/animes/$id") {
            header("User-Agent", "AnimePlayerApp/1.0 (Android; your.email@example.com)")
        }.also {
            it.request
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun getRelatedAnime(id: Int): List<ShikimoriRelatedDto> {
        return httpClient.get("$baseUrl/api/animes/$id/related") {
            header("User-Agent", "AnimePlayerApp/1.0 (Android; your.email@example.com)")
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun exchangeCodeForToken(code: String): ShikimoriTokenDto {
        return httpClient.submitForm(
            url = "$baseUrl/oauth/token", formParameters = Parameters.build {
                append("grant_type", "authorization_code")
                append("client_id", "HRUGBjjiy30OEQCA3Fqazs7Sc8XMxW59Cq_juT3PQto")
                append("client_secret", "aqN4Fug2n91U4imzUv02MVSG8woHdtNPWo_Q4y-ubuE")
                append("code", code)
                append("redirect_uri", "urn:ietf:wg:oauth:2.0:oob")
            }) {
            header("User-Agent", "AnimePlayerApp")
        }.body()
    }

    suspend fun upsertUserRate(dto: ShikimoriUserRateData): ShikimoriUserRateDto {
        return httpClient.post("$baseUrl/api/v2/user_rates") {
            header("User-Agent", "AnimePlayerApp")
            setBody(ShikimoriUserRateRequest(dto))

            contentType(Application.Json)
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun getUserAnimeRates(userId: Int, limit: Int = 1000): List<ShikimoriUserAnimeRateDto> {
        return httpClient.get("$baseUrl/api/users/$userId/anime_rates") {
            header("User-Agent", "AnimePlayerApp")
            parameter("limit", limit)
        }.also {
            val rawJson = it.bodyAsText()
            Log.d("SHIKIMORI_DEBUG", "anime_rates - Статус ответа: ${it.status.value}")
            Log.d("SHIKIMORI_DEBUG", "Сырой JSON от сервера: $rawJson")
        }.body()
    }

    suspend fun deleteUserRate(rateId: Int) {
        httpClient.delete("$baseUrl/api/v2/user_rates/$rateId") {
            header("User-Agent", "AnimePlayerApp")
        }
    }

    suspend fun getMyProfile(token: String? = null): ShikimoriUserDto {
        return httpClient.get("$baseUrl/api/users/whoami") {
            token?.let { header("Authorization", "Bearer $it") }
            header("User-Agent", "AnimePlayerApp")
        }.body()
    }

}
