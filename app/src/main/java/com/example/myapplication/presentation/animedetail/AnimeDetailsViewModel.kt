package com.example.myapplication.presentation.animedetail

import com.example.myapplication.domain.model.AnimeDetails
import com.example.myapplication.presentation.root.NavEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AnimeDetailsViewModel {
    val state: StateFlow<State>
    val navigationEvents: Flow<NavEvent>
    fun onIntent(intent: Intent)
    data class State(
        val isLoading: Boolean = false,
        val anime: AnimeDetails? = null,
        val error: String? = null,

        val lastWatchedEpisode: Int? = null,
        val userListStatus: UserListStatus = UserListStatus.None
    )

    sealed interface UserListStatus {
        data object None : UserListStatus
        data object Planned : UserListStatus
        data object Watched : UserListStatus
        data object Dropped : UserListStatus
    }

    sealed interface Intent {
        data object LoadDetails : Intent

        data object ClickPlay : Intent
        data object ClickSelectEpisode : Intent

        data class ChangeUserStatus(val status: UserListStatus) : Intent

        data object ClickBack : Intent
        data class ClickRelatedAnime(val animeId: Int) : Intent
    }

}