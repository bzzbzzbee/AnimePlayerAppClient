package com.example.myapplication.presentation.animelist

import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.Genre
import com.example.myapplication.presentation.root.NavEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AnimeListViewModel {
    val state: StateFlow<State>
    val navigationEvents: Flow<NavEvent>
    fun onIntent(intent: Intent)

    data class State(
        val isFirstPageLoading: Boolean = false,
        val isNextPageLoading: Boolean = false,
        val animeList: List<Anime> = emptyList(),
        val error: String? = null,


        val searchQuery: String = "",
        val selectedType: String? = null,
        val selectedStatus: String? = null,
        val yearFrom: String = "",
        val yearTo: String = "",

        val selectedGenre: Genre? = null,
        val availableGenres: List<Genre> = emptyList(),

        val selectedOrder: String = "По популярности"
    )

    sealed interface Intent {
        data object LoadFirstPage : Intent
        data object LoadNextPage : Intent

        data class ChangeSearchQuery(val query: String) : Intent
        data class SelectType(val type: String?) : Intent
        data class SelectStatus(val status: String?) : Intent
        data class SelectGenre(val genre: Genre?) : Intent
        data class ChangeYearFrom(val year: String) : Intent
        data class ChangeYearTo(val year: String) : Intent
        data class SelectOrder(val orderName: String) : Intent
        data object ExecuteSearch : Intent
        data object ResetFilters : Intent
        data class ClickAnime(val animeId: Int) : Intent
    }
}