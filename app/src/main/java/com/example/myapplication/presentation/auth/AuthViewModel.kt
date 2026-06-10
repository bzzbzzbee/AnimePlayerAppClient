package com.example.myapplication.presentation.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthViewModel {
    val state: StateFlow<State>
    fun onIntent(intent: Intent)

    data class State(
        val authUrl: String = "https://shikimori.one",
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSuccess: Boolean = false
    )

    sealed interface Intent {
        data class OnCodeReceived(val code: String) : Intent
        data object ClickBack : Intent
    }
}