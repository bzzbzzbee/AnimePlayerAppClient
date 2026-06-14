package com.example.myapplication.presentation.animedetail

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.example.myapplication.domain.model.AppError
import com.example.myapplication.domain.repository.AnimeRepository
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.presentation.root.NavEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AnimeDetailsViewModelImpl(
    private val animeId: Int,
    private val componentContext: ComponentContext,
    private val animeRepository: AnimeRepository,
    private val authRepository: AuthRepository
) : AnimeDetailsViewModel, ComponentContext by componentContext {
    private val scope = coroutineScope()

    private val _state = MutableStateFlow(AnimeDetailsViewModel.State())
    override val state: StateFlow<AnimeDetailsViewModel.State> = _state.asStateFlow()
    private val _navigationEvents = Channel<NavEvent>(Channel.BUFFERED)
    override val navigationEvents: Flow<NavEvent> =
        _navigationEvents.receiveAsFlow()

    init {
        onIntent(AnimeDetailsViewModel.Intent.LoadDetails)
        loadUserProgress()
    }

    override fun onIntent(intent: AnimeDetailsViewModel.Intent) {
        when (intent) {
            AnimeDetailsViewModel.Intent.LoadDetails -> fetchDetails()

            AnimeDetailsViewModel.Intent.ClickPlay -> {
                val lastEpisode = _state.value.lastWatchedEpisode
                if (lastEpisode != null) {
                    println("Запуск плеера: Продолжаем просмотр с ${lastEpisode + 1} серии")
                } else {
                    println("Запуск плеера: Смотрим с 1 серии")
                }
            }

            AnimeDetailsViewModel.Intent.ClickSelectEpisode -> {
                println("Пользователь нажал 'Выбрать серию' — открываем список эпизодов")
            }

            is AnimeDetailsViewModel.Intent.ChangeUserStatus -> {
                scope.launch {
                    if (!authRepository.isAuthorized.value) {
                        _navigationEvents.send(NavEvent.OpenAuthTab)
                    } else {
                        animeRepository.changeAnimeStatus(animeId, intent.status)
                            .onSuccess {
                                _state.value = _state.value.copy(userListStatus = intent.status)
                            }
                            .onFailure {
                                println("Не удалось обновить статус на сервере")
                            }
                    }
                }
            }

            AnimeDetailsViewModel.Intent.ClickBack -> scope.launch {
                    _navigationEvents.send(NavEvent.Close)
            }

            is AnimeDetailsViewModel.Intent.ClickRelatedAnime -> scope.launch {
                _navigationEvents.send(NavEvent.OpenDetails(intent.animeId))
            }
        }
    }

    private fun fetchDetails() {
        if (_state.value.isLoading) return

        scope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            animeRepository.getAnimeDetails(animeId)
                .onSuccess { details ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        anime = details,
                        userListStatus = details.userStatus,
                        error = null
                    )
                }
                .onFailure { exception ->
                    val appError =
                        exception as? AppError ?: AppError.Unknown("Сбой загрузки карточки")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = appError.localizedMessageText
                    )
                }
        }
    }

    private fun loadUserProgress() {
        val fakeLastWatchedEpisode = null

        _state.value = _state.value.copy(
            lastWatchedEpisode = fakeLastWatchedEpisode
        )
    }
}
