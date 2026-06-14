package com.example.myapplication.presentation.animelist


import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.example.myapplication.domain.model.AppError
import com.example.myapplication.domain.repository.AnimeRepository
import com.example.myapplication.presentation.root.NavEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AnimeListViewModelImpl(
    private val componentContext: ComponentContext, private val animeRepository: AnimeRepository
) : AnimeListViewModel, ComponentContext by componentContext {
    private val scope = coroutineScope()

    private var currentPage = 1
    private var isPaginationEndReached = false

    private val _state = MutableStateFlow(AnimeListViewModel.State())
    override val state: StateFlow<AnimeListViewModel.State> = _state.asStateFlow()
    private val _navigationEvents = Channel<NavEvent>(Channel.BUFFERED)
    override val navigationEvents: Flow<NavEvent> =
        _navigationEvents.receiveAsFlow()

    init {
        scope.launch {
            animeRepository.getCachedGenres().collect { genresList ->
                _state.value = _state.value.copy(availableGenres = genresList)
            }
        }

        scope.launch {
            animeRepository.syncGenres()
        }

        scope.launch {
            animeRepository.getAllUserLists()
        }

        onIntent(AnimeListViewModel.Intent.LoadFirstPage)
    }

    override fun onIntent(intent: AnimeListViewModel.Intent) {
        when (intent) {
            AnimeListViewModel.Intent.LoadFirstPage -> loadCatalog(isRefresh = true)

            AnimeListViewModel.Intent.LoadNextPage -> loadCatalog(isRefresh = false)

            AnimeListViewModel.Intent.ExecuteSearch -> loadCatalog(isRefresh = true)

            is AnimeListViewModel.Intent.ChangeSearchQuery -> {
                _state.value = _state.value.copy(searchQuery = intent.query)

                scope.launch {
                    delay(300L)
                    loadCatalog(isRefresh = true)
                }
            }

            is AnimeListViewModel.Intent.SelectType -> _state.value =
                _state.value.copy(selectedType = intent.type)

            is AnimeListViewModel.Intent.SelectStatus -> _state.value =
                _state.value.copy(selectedStatus = intent.status)

            is AnimeListViewModel.Intent.ChangeYearFrom -> _state.value =
                _state.value.copy(yearFrom = intent.year)

            is AnimeListViewModel.Intent.ChangeYearTo -> _state.value =
                _state.value.copy(yearTo = intent.year)

            is AnimeListViewModel.Intent.ClickAnime -> scope.launch {
                _navigationEvents.send(NavEvent.OpenDetails(intent.animeId))
            }

            AnimeListViewModel.Intent.ResetFilters -> {
                _state.value = _state.value.copy(
                    searchQuery = "",
                    selectedType = null,
                    selectedStatus = null,
                    selectedGenre = null,
                    yearFrom = "",
                    yearTo = "",
                    selectedOrder = "По популярности"
                )
                loadCatalog(isRefresh = true)
            }

            is AnimeListViewModel.Intent.SelectGenre -> _state.value =
                _state.value.copy(selectedGenre = intent.genre)

            is AnimeListViewModel.Intent.SelectOrder -> _state.value =
                _state.value.copy(selectedOrder = intent.orderName)
        }
    }

    private fun loadCatalog(isRefresh: Boolean) {
        if (_state.value.isFirstPageLoading || _state.value.isNextPageLoading) return
        if (!isRefresh && isPaginationEndReached) return

        scope.launch {
            if (isRefresh) {
                currentPage = 1
                isPaginationEndReached = false
                _state.value = _state.value.copy(
                    isFirstPageLoading = true, error = null, animeList = emptyList()
                )
            } else {
                _state.value = _state.value.copy(isNextPageLoading = true, error = null)
            }

            val currentState = _state.value

            animeRepository.getAnimeList(
                searchQuery = currentState.searchQuery.ifEmpty { null },
                page = currentPage,
                genreId = currentState.selectedGenre?.id,
                type = currentState.selectedType,
                status = currentState.selectedStatus,
                yearFrom = currentState.yearFrom,
                yearTo = currentState.yearTo,
                order = currentState.selectedOrder
            ).onSuccess { newItems ->
                if (newItems.isEmpty()) {
                    isPaginationEndReached = true
                } else {
                    currentPage++
                }

                _state.value = _state.value.copy(
                    isFirstPageLoading = false,
                    isNextPageLoading = false,
                    animeList = if (isRefresh) newItems else _state.value.animeList + newItems,
                    error = null
                )
            }.onFailure { exception ->
                val appError = exception as? AppError ?: AppError.Unknown("Сбой загрузки")
                _state.value = _state.value.copy(
                    isFirstPageLoading = false,
                    isNextPageLoading = false,
                    error = appError.localizedMessageText
                )
            }
        }
    }
}

class FakeAnimeListViewModel(
    initialState: AnimeListViewModel.State
) : AnimeListViewModel {

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<AnimeListViewModel.State> = _state.asStateFlow()
    override val navigationEvents: Flow<NavEvent>
        get() = TODO("Not yet implemented")

    override fun onIntent(intent: AnimeListViewModel.Intent) {
        println("Превью поймало действие: $intent")
    }
}