package com.example.myapplication.presentation.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthViewModel {
    val state: StateFlow<State>
    fun onIntent(intent: Intent)

    data class State(
        val authUrl: String = "https://shikimori.io/oauth/authorize?client_id=HRUGBjjiy30OEQCA3Fqazs7Sc8XMxW59Cq_juT3PQto&redirect_uri=urn%3Aietf%3Awg%3Aoauth%3A2.0%3Aoob&response_type=code&scope=",
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSuccess: Boolean = false
    )

    sealed interface Intent {
        data class OnCodeReceived(val code: String) : Intent
        data object ClickBack : Intent
    }
}